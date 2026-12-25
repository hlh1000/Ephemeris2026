
I wanted an astrology app that only held particular information, conveniently, so I made this html app with Gemini. It pulls swiss ephemeris data, adjusts for your location on a day-to-day viewer, and displays ephemeris table data for any month in GMT. You can tap the row and it displays  relevant superscript data to view, instead of having to refer higher up on the table, as on a ephemeris document.

It's kind of in response to how much work I did mentally the past year in particular. I got less interested in chart techniques and more in drawing from simpler facts (e.g. an ingress means all month charts will have that signature). I had such a good idea of where things were I didn't look at charts very often. So I wanted something I could open and springboard into doing all the more detailed mental work without charting, e.g. the ASC, days of ingress, speed, exact degree, as well as putting ephemeris and local momentary data together, something you have to reach for, either between apps, thru multiple tabs, or setting multiple instances to run each. I was curious enough to put what data I wanted comfortably together. 

Because it bundles the Swiss Ephemeris WebAssembly engine and ephemeris data files (`1800–2399`) directly in the app, it runs completely offline with full Swiss Ephemeris accuracy and no external CDN or API calls. The app tries to pull your location and caches your last known coordinates locally for offline use.

### Offline Usage

- **GitHub Pages / PWA (`index.html`)**: Open the hosted site once while online (or Add to Home Screen). A Service Worker (`sw.js`) caches the app, icons, Swiss Ephemeris WASM engine, and ephemeris data files (`vendor/swisseph/`) so it continues working completely offline.
- **Standalone single file (`ephemeris_v1.6.18.2.html`)**: Download and open `ephemeris_v1.6.18.2.html` directly from your filesystem (`file://`) in any modern browser—no web server or internet connection required. To regenerate it after editing `index.html`, run:
  ```bash
  node build-standalone.mjs
  ```

You can draw a Tarot Card by pushing the Tarot Draw button. Every card will list in a column until you press refresh. Press refresh to shuffle the deck. The 2-10 pip cards are assigned their decan signification.

## License

This project is licensed under the **GNU Affero General Public License v3.0 (AGPL-3.0)** — see the [LICENSE](LICENSE) file for details.

This software uses the [Swiss Ephemeris](https://www.astro.com/swisseph/) library and ephemeris data developed by Astrodienst AG (loaded via [`swisseph-wasm`](https://github.com/prolaxu/swisseph-wasm)), used under the terms of the AGPL-3.0 license. See [THIRD_PARTY_LICENSES](THIRD_PARTY_LICENSES) for upstream copyright and license notices.
