# AGENTS.md

## Repo Snapshot
- **Purpose:** Offline astrology PWA and standalone HTML app providing Swiss Ephemeris day views (adjusted for local coordinates), monthly GMT ephemeris tables, lunar & planetary aspects, and a Tarot decan draw.
- **Stack / Entry Points:** `index.html` (vanilla HTML/CSS/JS + ES module `vendor/swisseph/src/swisseph.js` + WASM `1800–2399` data) | PWA (`sw.js`, `manifest.json`) | Standalone bundler (`build-standalone.mjs` → `ephemeris_v1.6.6.html`)
- **Active Branch Rule:** Never commit directly to `main`; inspect and edit on the active working branch.

## Hard Invariants (Do Not Break)
- Offline/WASM loading with zero external CDN or API calls (`sw.js` precaches assets for PWA; `ephemeris_v1.6.6.html` inlines base64 WASM and `.data` for `file://` use) & accurate 7-planet calculations (`Sun`, `Moon`, `Mercury`, `Venus`, `Mars`, `Jupiter`, `Saturn`) plus `North Node` via `swisseph-wasm`.
- Mobile viewport readability and local coordinate caching for offline day-view calculations.
- Keep `build-standalone.mjs` hooks intact in `index.html` (the vendored `SwissEph` module script tag, Service Worker registration block, and closing `</script>\n</body>`) so `node build-standalone.mjs` succeeds.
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
