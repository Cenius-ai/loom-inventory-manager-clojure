# Loom — Installation Guide

## Prerequisites

| Tool | Minimum Version | Check |
|------|----------------|-------|
| Java JDK | 17 | `java -version` |
| Clojure CLI | 1.11 | `clojure --version` |
| Node.js | 18 | `node --version` |
| npm | 9 | `npm --version` |

All four must be on your PATH before starting.

## Step 1: Install dependencies, build frontend, seed data

From the project root:

```bash
bash install.sh
```

This single command runs:
1. **npm ci** — installs JavaScript dependencies (Tailwind CSS, shadow-cljs, React, Reagent, re-frame, fonts)
2. **Tailwind CSS build** — compiles `src/frontend/styles.css` → `resources/public/css/tailwind.css`
3. **ClojureScript compilation** — `shadow-cljs release app` → `resources/public/js/main.js`
4. **Clojure dep resolution** — `clojure -P` pre-downloads all JVM libraries
5. **Database seed** — creates SQLite tables and inserts demo products, inventory, and adjustments

The script is idempotent — safe to run multiple times. It exits cleanly after seeding (does not start the server).

### Manual steps (if you prefer)

```bash
npm ci
npx tailwindcss -i src/frontend/styles.css -o resources/public/css/tailwind.css --minify
npx shadow-cljs release app
clojure -P -M:run
clojure -M:seed
```

## Step 2: Start the server

```bash
clojure -M:run
```

The server binds **0.0.0.0:3000** (honors `$PORT` if set). You should see:

```
Loom inventory manager starting…
Database initialized, tables + seed ready.
Listening on 0.0.0.0:3000
```

## Step 3: Open the app

Navigate to **http://localhost:3000** in your browser.

No login required — the app launches with seeded demo data and is fully functional immediately.

## Development (optional)

For frontend development with hot-reload:

```bash
# Terminal 1: Backend
clojure -M:run

# Terminal 2: Frontend watch
npx shadow-cljs watch app

# Terminal 3: CSS watch
npx tailwindcss -i src/frontend/styles.css -o resources/public/css/tailwind.css --watch
```

## Resetting

Delete the database file and re-seed:

```bash
rm -f loom.db
clojure -M:seed
```

## Troubleshooting

| Symptom | Likely Fix |
|---------|-----------|
| `clojure: command not found` | Install Clojure CLI: https://clojure.org/guides/install_clojure |
| `Could not locate ring/adapter/jetty__init.class` | Run `clojure -P -M:run` to download deps |
| Port 3000 already in use | Set `PORT=3001 clojure -M:run` or kill the existing process |
| Blank page at `/` | Ensure `resources/public/js/main.js` exists — re-run `npx shadow-cljs release app` |
| `npm: command not found` | Install Node.js: https://nodejs.org |
