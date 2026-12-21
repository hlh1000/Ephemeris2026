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

fs.writeFileSync(targetPath, html, "utf8");
console.log("Injected AndroidWidgetBridge sync into staged index.html");
