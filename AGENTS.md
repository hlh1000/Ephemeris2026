# AGENTS.md

## Repo Snapshot
- **Purpose:** Offline astrology PWA and standalone HTML app providing Swiss Ephemeris day views (adjusted for local coordinates), monthly GMT ephemeris tables, lunar & planetary aspects, and a Tarot decan draw.
- **Stack / Entry Points:** `index.html` (~2,416 lines, vanilla HTML/CSS/JS + ES module `vendor/swisseph/src/swisseph.js` + WASM `1800–2399` data) | PWA (`sw.js`, `manifest.json`, icons) | Standalone bundler (`build-standalone.mjs` → `ephemeris_v1.6.6.html`, ~3.7 MB)
- **Key Features in `index.html`:** Day view + local ASC (`ascendantGMT`), monthly GMT ephemeris table + row-tap superscripts, lunar & planet-to-planet aspect timelines, whole-sign witness & enclosure calculations, eclipse state (`evalEclipseState`), 78-card Tarot decan draw (`build78Deck`, `drawTarotCard`), and theme/hue/transparency/radius/texture controls.
- **Active Branch Rule:** Never commit directly to `main`; inspect and edit on the active working branch.

## Hard Invariants (Do Not Break)
- Offline/WASM loading with zero external CDN or API calls (`sw.js` precaches assets for PWA; `ephemeris_v1.6.6.html` inlines base64 WASM and `.data` for `file://` use) & accurate 7-planet calculations (`BASE_BODIES`: `Sun`, `Moon`, `Mercury`, `Venus`, `Mars`, `Jupiter`, `Saturn`) plus `North Node` (`NODE_BODY`) via `swisseph-wasm`.
- Mobile viewport readability and `localStorage` persistence — do not rename `planets_coords`, `planets_theme`, `planets_hue`, `planets_transp`, `planets_radius`, or `planets_texture`.
- Keep `build-standalone.mjs` hooks intact in `index.html` (`<script type="module">\nimport SwissEph from './vendor/swisseph/src/swisseph.js';`, the `if ("serviceWorker" in navigator ...)` block immediately before `</script>`, and closing `</script>\n</body>`) so `node build-standalone.mjs` succeeds.
- Bump `CACHE_NAME` in `sw.js` (currently `"ephemeris-offline-v1"`) when updating precached assets (`index.html`, `manifest.json`, icons, or `vendor/swisseph/`) so installed PWAs refresh their cache.
- No hardcoded API keys or secrets in code or sandbox configs.

## Model & Swarm Roles
- **Coordinator (Carbon / Neon):** Audit this file against the actual codebase first. Report drift, map blast radius, and flag single-file or shared-state edit conflicts before spawning workers. Wait for approval on multi-file or structural changes.
- **Workers (Helium):** Stay strictly inside assigned file/line boundaries. Do not refactor unrelated code, rename public globals, or add unrequested dependencies.
- **Verifier:** Run the verification check below and list leftover risks or manual test steps before finishing.

## Editing & Architecture Rules
- **Single-file / tightly coupled files:** Serialize edits; never assign two parallel workers to the same file. Treat `index.html`, `sw.js`, `build-standalone.mjs`, and the generated `ephemeris_v1.6.6.html` as tightly coupled.
- **Scope discipline:** Minimal diff over full rewrites. Preserve existing naming, formatting, and comments unless the task explicitly changes them.
- **Stubs & unknowns:** If an endpoint, credential, or hardware resource is not live yet, leave it stubbed/mocked and document what is missing—never invent fake URLs, keys, or passing test claims.

## Verification Check
- **Automated / CLI:** `node --check build-standalone.mjs && node --check sw.js` (and `node build-standalone.mjs` whenever `index.html` changes)
- **Manual / Smoke Check:** Serve the repo over HTTP to verify `index.html` loads Swiss Ephemeris and registers `sw.js` offline, or open `ephemeris_v1.6.6.html` directly via `file://` and confirm day view, monthly table row tap, and Tarot Draw work with no console errors.

## Out of Bounds
- `vendor/swisseph/` (vendored `swisseph-wasm` wrapper, Emscripten glue, `.wasm`, `.data`, and `LICENSE`)
- `ephemeris_v1.5.15.html` (legacy snapshot)
- `ephemeris_v1.6.6.html` (generated artifact — edit `index.html` and rerun `node build-standalone.mjs` instead of editing directly)
- `LICENSE` and `THIRD_PARTY_LICENSES` (unless explicitly updating license notices)
