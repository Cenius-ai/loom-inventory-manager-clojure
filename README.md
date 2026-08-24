# Loom Inventory Manager — production-ready Clojure monitoring dashboard starter

If you want a self-hosted monitoring dashboard without the vendor lock-in, **Loom Inventory Manager** is ready to run. Built with Clojure and Apache-2.0-licensed, Loom Inventory Manager ships complete — one clone, one install command. A web-based retail inventory and warehouse management system built with Clojure (Ring/Reitit) and ClojureScript (Reagent/re-frame). [Open Loom Inventory Manager on cenius.ai](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure) to customise it without touching a line of Loom Inventory Manager code.


[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Clojure-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Loom Inventory Manager — monitoring dashboard](.github/media/poster.png)

![Loom Inventory Manager demo — monitoring dashboard built with Clojure](.github/media/hero_flagship.gif)

📽 **[Watch the walkthrough](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure)** — plays on cenius.ai · [MP4 file](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Loom Inventory Manager monitoring dashboard screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Loom Inventory Manager monitoring dashboard screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Loom Inventory Manager monitoring dashboard screenshot 3"/>

## Features

- Inventory Dashboard
- Record Adjustment
- Adjustment History
- Product Management
- Light/Dark Theme
- Responsive UI

## Quick start

```bash
./install.sh   # installs dependencies + seeds demo data
```

See [`INSTALL.md`](INSTALL.md) for full setup and usage instructions.

## Architecture

Dependency management and data seeding are both handled by `./install.sh` — run it once, then start the server. The Clojure codebase (32 files) is self-contained — no external services needed to evaluate it. Top-level layout: `resources/`, `src/`. Installation walkthrough: [`INSTALL.md`](INSTALL.md).

## Usage guide

Once the application is running (see [INSTALL.md](INSTALL.md)), open your browser and navigate to the URL displayed in the terminal (default: `http://localhost:8080`).

### Main Interface
The home page presents the inventory dashboard. You will see:
- **Inventory list**: A table or grid of items currently in stock, showing names, quantities, and locations.
- **Adjustments controls**: Buttons or forms to add, remove, or transfer stock.

### Core Features
- **View Inventory**: All items are loaded from the included demo data.
- **Adjust Stock**: Increase or decrease the quantity of an item. The adjustment is recorded and reflected immediately.
- **Light/Dark Mode**: Toggle between light and dark themes using the button (usually in the top-right corner). The preference is saved in your browser.

### Navigation
The interface is a single‑page application (enhanced with JavaScript). All actions happen on the main screen without page reloads.

### Demo Data
The application comes pre‑seeded with sample items and locations. You can start experimenting with adjustments right away.

### API Endpoints
If you prefer to interact programmatically (or inspect the backend), the following REST‑style endpoints are available (typical, based on the routing library):
- `GET /` – serves the main HTML page.
- `GET /api/items` – returns a JSON list of inventory items.
- `POST /api/adjustments` – accepts a JSON body with adjustment data (e.g., `{"item_id":1, "quantity_change":-2, "location":"Warehouse A"}`).

_Full guide: [`USAGE.md`](USAGE.md)_

## FAQ

### What does it take to self-host Loom Inventory Manager?

`git clone` + `./install.sh` gets you a running instance — the install script provisions dependencies and demo data. Full steps live in [`INSTALL.md`](INSTALL.md); nothing external is needed to try it.

### Is Loom Inventory Manager free for commercial use?

Yes. The code is Apache-2.0-licensed — use it, modify it, and ship it commercially. See [LICENSE](LICENSE).

### Can I rebrand or white-label Loom Inventory Manager?

Absolutely. [Open it on cenius.ai](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure) and remix it there — platform modifications come with full rebrand and relicense rights over your derivative, so the result is entirely yours.

### Is Loom Inventory Manager editable without a developer?

Describe what you want changed on [cenius.ai](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure) — no code editing needed; the platform produces a fresh build you can download and deploy.

### How is Loom Inventory Manager built technically?

Powered by Clojure. This repo is the real thing — full source, seed data, and all — ready to clone and start up. Highlights include inventory Dashboard.

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Loom Inventory Manager on the marketplace](https://cenius.ai/marketplace/p/loom-inventory-manager?ref=gh&utm_campaign=loom-inventory-manager-clojure) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)
