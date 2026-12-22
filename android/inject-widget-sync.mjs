#!/usr/bin/env node
/**
 * Injects a tiny widget-sync hook into the staged APK copy of index.html
 * (leaving the repository's index.html untouched) so AndroidWidgetBridge
 * receives exact Swiss Ephemeris WASM calculations for the home screen widget.
 */
import fs from "node:fs";

const targetPath = process.argv[2];
if (!targetPath) {
  console.error("Usage: node inject-widget-sync.mjs <staged-index.html>");
  process.exit(1);
}

let html = fs.readFileSync(targetPath, "utf8");

const needle = "function renderAll() {\n  document.getElementById(\"t\").textContent = fmtTopDateHeader(viewDate);";
if (!html.includes(needle)) {
  throw new Error("Could not find renderAll() anchor in staged index.html");
}

const syncHelper = `
function __syncAndroidWidget() {
  try {
    if (!window.AndroidWidgetBridge || typeof window.AndroidWidgetBridge.updateWidget !== "function") return;
    const nowDt = new Date();
    const items = computeLunarSchedule(nowDt, 2);
    const first = items.length ? items[0] : null;
    const prevAnchor = first ? (first.kind === "voc" ? nowDt : first.dt) : nowDt;
    const prevEv = findMostRecentAspectBefore(prevAnchor);

    const lastPlanet = prevEv ? (prevEv.planetName || "") : "";
    const lastAspect = prevEv ? (prevEv.aspectName || "") : "";
    const lastMoonSign = prevEv ? (prevEv.moonSign || "") : "";
    const lastPlanetSign = prevEv ? (prevEv.planetSign || "") : "";
    const lastTime = prevEv ? fmtBriefDateTime(prevEv.dt) : "—";

    let heroLabel = "NEXT MOON";
    let heroIsVoc = false;
    let heroPlanet = "";
    let heroAspect = "";
    let heroMoonSign = "";
    let heroPlanetSign = "";
    let heroNextSign = "";
    let heroTime = "None in 30d";
    let heroVocUntilMs = 0;

    if (first) {
      if (first.kind === "voc") {
        heroLabel = "VOID OF COURSE";
        heroIsVoc = true;
        heroMoonSign = first.moonSign || "";
        heroNextSign = first.nextSignAbbr || "";
        heroTime = fmtBriefDateTime(first.dt);
        heroVocUntilMs = first.dt ? first.dt.getTime() : 0;
      } else {
        heroLabel = "NEXT MOON";
        heroIsVoc = false;
        heroPlanet = first.planetName || "";
        heroAspect = first.aspectName || "";
        heroMoonSign = first.moonSign || "";
        heroPlanetSign = first.planetSign || "";
        heroTime = fmtBriefDateTime(first.dt);
        heroVocUntilMs = 0;
      }
    }

    const hasCoords = Boolean(coords && typeof coords.lat === "number" && typeof coords.lon === "number");
    const ascLon = hasCoords ? ascendantGMT(nowDt, coords.lat, coords.lon) : 0;
    const ascSplit = splitLon(ascLon);
    const ascSign = ascSplit.abbr || "Ari";
    const ascDeg = \`\${ascSplit.degInSign}°\${String(ascSplit.arcmin).padStart(2, "0")}′\`;

    window.AndroidWidgetBridge.updateWidget(
      lastPlanet,
      lastAspect,
      lastMoonSign,
      lastPlanetSign,
      lastTime,
      heroLabel,
      heroIsVoc,
      heroPlanet,
      heroAspect,
      heroMoonSign,
      heroPlanetSign,
      heroNextSign,
      heroTime,
      heroVocUntilMs,
      ascSign,
      ascDeg,
      hasCoords,
      hasCoords ? coords.lat : 0,
      hasCoords ? coords.lon : 0
    );
  } catch (_) {}
}
`;

html = html.replace(
  needle,
  syncHelper +
    "\nfunction renderAll() {\n  document.getElementById(\"t\").textContent = fmtTopDateHeader(viewDate);\n  setTimeout(__syncAndroidWidget, 0);"
);

const themeAnchor = "  const meta = document.getElementById(\"themeColorMeta\");\n  if (meta) meta.setAttribute(\"content\", pageBg);";
if (html.includes(themeAnchor)) {
  const themeSync = `
function __cssColorToHex(c) {
  if (!c) return "#f6f7f9";
  c = String(c).trim();
  if (/^#[0-9a-fA-F]{6}$/.test(c)) return c;
  const m = c.match(/^hsl\\(\\s*([\\d.]+)\\s*,\\s*([\\d.]+)%\\s*,\\s*([\\d.]+)%\\s*\\)$/i);
  if (m) {
    const h = (((parseFloat(m[1]) % 360) + 360) % 360) / 360;
    const s = Math.max(0, Math.min(1, parseFloat(m[2]) / 100));
    const l = Math.max(0, Math.min(1, parseFloat(m[3]) / 100));
    const q = l < 0.5 ? l * (1 + s) : l + s - l * s;
    const p = 2 * l - q;
    const hue2rgb = t => {
      if (t < 0) t += 1;
      if (t > 1) t -= 1;
      if (t < 1/6) return p + (q - p) * 6 * t;
      if (t < 1/2) return q;
      if (t < 2/3) return p + (q - p) * (2/3 - t) * 6;
      return p;
    };
    const toHex = x => Math.round(x * 255).toString(16).padStart(2, "0");
    return "#" + toHex(hue2rgb(h + 1/3)) + toHex(hue2rgb(h)) + toHex(hue2rgb(h - 1/3));
  }
  return "#f6f7f9";
}
function __syncAndroidSystemBars(pageBg) {
  try {
    if (window.AndroidWidgetBridge && typeof window.AndroidWidgetBridge.setSystemBarColor === "function") {
      window.AndroidWidgetBridge.setSystemBarColor(__cssColorToHex(pageBg));
    }
  } catch (_) {}
}
`;
  html = html.replace(
    themeAnchor,
    themeAnchor + "\n  __syncAndroidSystemBars(pageBg);"
  );
  html = html.replace("function applyClasses() {", themeSync + "\nfunction applyClasses() {");
  console.log("Injected Android system bar color sync into staged index.html");
}

fs.writeFileSync(targetPath, html, "utf8");
console.log("Injected AndroidWidgetBridge sync into staged index.html");
