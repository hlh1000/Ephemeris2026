#!/usr/bin/env node
/**
 * Builds a single, completely self-contained HTML file (ephemeris_v1.6.10.1.html)
 * from index.html and the vendored Swiss Ephemeris WASM + ephemeris data files.
 *
 * The generated file has zero external or relative file dependencies, no ES
 * module imports, and no fetch() calls, so it runs directly via file:// on
 * desktop and mobile browsers without a web server.
 *
 * Usage: node build-standalone.mjs
 */

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));

const indexPath = path.join(__dirname, "index.html");
const iconSvgPath = path.join(__dirname, "icon.svg");
const sweApiPath = path.join(__dirname, "vendor/swisseph/src/swisseph.js");
const sweWasmJsPath = path.join(__dirname, "vendor/swisseph/wasm/swisseph.js");
const sweWasmBinPath = path.join(__dirname, "vendor/swisseph/wasm/swisseph.wasm");
const sweDataBinPath = path.join(__dirname, "vendor/swisseph/wasm/swisseph.data");
const outPath = path.join(__dirname, "ephemeris_v1.6.10.1.html");

const indexHtml = fs.readFileSync(indexPath, "utf8");
const iconSvg = fs.readFileSync(iconSvgPath, "utf8");
const sweApiRaw = fs.readFileSync(sweApiPath, "utf8");
const sweWasmJsRaw = fs.readFileSync(sweWasmJsPath, "utf8");
const sweWasmB64 = fs.readFileSync(sweWasmBinPath).toString("base64");
const sweDataB64 = fs.readFileSync(sweDataBinPath).toString("base64");

function escapeClosingScript(js) {
  return js.replace(/<\/script/gi, "<\\/script");
}

// Convert Emscripten wasm/swisseph.js from ES module to plain function
let wasmJsInline = sweWasmJsRaw
  .replace(/\bexport\s+default\s+Swisseph\s*;?\s*$/, "")
  .replace(/\bimport\.meta\.url\b/g, '(globalThis.location ? globalThis.location.href : "file:///")');

// Convert src/swisseph.js wrapper from ES module to plain class and wire
// in-memory WASM + preloaded ephemeris .data buffers (zero fetch() calls)
let apiJsInline = sweApiRaw
  .replace(/^import\s+WasmSwissEph\s+from\s+['"][^'"]+['"];?\s*$/m, "const WasmSwissEph = Swisseph;")
  .replace(/\bexport\s+default\s+SwissEph\s*;?\s*$/, "")
  .replace(/\bimport\.meta\.url\b/g, '(globalThis.location ? globalThis.location.href : "file:///")');

const initNeedle = "this.#module = await WasmSwissEph(moduleConfig);";
if (!apiJsInline.includes(initNeedle)) {
  throw new Error("Could not find WasmSwissEph(moduleConfig) call in vendor/swisseph/src/swisseph.js");
}

apiJsInline = apiJsInline.replace(
  initNeedle,
  `const __wasmBytes = __decodeBase64(__SWISSEPH_WASM_B64);
    const __dataBytes = __decodeBase64(__SWISSEPH_DATA_B64);
    moduleConfig.instantiateWasm = (info, receiveInstance) => {
      WebAssembly.instantiate(__wasmBytes, info).then(res => receiveInstance(res.instance));
      return {};
    };
    moduleConfig.getPreloadedPackage = () => __dataBytes.buffer;
    this.#module = await WasmSwissEph(moduleConfig);`
);

const scriptOpenRe = /<script\s+type="module">\s*\nimport\s+SwissEph\s+from\s+['"]\.\/vendor\/swisseph\/src\/swisseph\.js['"];?/;
if (!scriptOpenRe.test(indexHtml)) {
  throw new Error("Could not find vendored SwissEph module script tag in index.html");
}

// Inline SVG favicon and strip external manifest/icon/SW references
const iconDataUri = "data:image/svg+xml;base64," + Buffer.from(iconSvg, "utf8").toString("base64");
let standaloneHtml = indexHtml
  .replace(/<link\s+rel="manifest"[^>]*>\n?/g, "")
  .replace(/<link\s+rel="apple-touch-icon"[^>]*>\n?/g, "")
  .replace(/<link\s+rel="icon"[^>]*>/g, `<link rel="icon" type="image/svg+xml" href="${iconDataUri}">`);

// Remove Service Worker registration block (not applicable to file:// standalone)
standaloneHtml = standaloneHtml.replace(
  /\n*if\s*\("serviceWorker"\s+in\s+navigator[\s\S]*?\}\s*\n(?=<\/script>)/,
  "\n"
);

// Replace module script with non-module async IIFE containing embedded engine + data
const embeddedHeader = `<script>
(async function() {
"use strict";
function __decodeBase64(b64) {
  const bin = atob(b64);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}
const __SWISSEPH_WASM_B64 = "${sweWasmB64}";
const __SWISSEPH_DATA_B64 = "${sweDataB64}";
${escapeClosingScript(wasmJsInline)}
${escapeClosingScript(apiJsInline)}
`;

standaloneHtml = standaloneHtml.replace(scriptOpenRe, () => embeddedHeader);

const closingTag = "</script>\n</body>";
if (!standaloneHtml.includes(closingTag)) {
  throw new Error("Could not find closing </script></body> in index.html");
}
standaloneHtml = standaloneHtml.replace(closingTag, "})();\n</script>\n</body>");

fs.writeFileSync(outPath, standaloneHtml, "utf8");
const sizeMB = (Buffer.byteLength(standaloneHtml, "utf8") / (1024 * 1024)).toFixed(2);
console.log(`Built ${path.basename(outPath)} (${sizeMB} MB)`);
