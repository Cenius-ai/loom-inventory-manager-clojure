#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

echo "=== Loom: Installing ==="

# 1. Verify Clojure
command -v clojure >/dev/null 2>&1 || { echo "ERROR: clojure CLI not found"; exit 1; }
echo "  clojure $(clojure --version 2>&1 | head -1)"

# 2. Build Tailwind CSS (standalone CLI)
echo ""
echo "=== Building CSS ==="
if [ -f ./tailwindcss-linux-x64 ]; then
  ./tailwindcss-linux-x64 -i src/frontend/styles.css -o resources/public/css/tailwind.css --minify
else
  echo "  WARNING: tailwindcss-linux-x64 not found; CSS may be missing"
  mkdir -p resources/public/css
  touch resources/public/css/tailwind.css
fi

# 3. Pre-download Clojure JVM dependencies
echo ""
echo "=== Resolving Clojure dependencies ==="
clojure -P -M:run

# 4. Seed the database (exits after seeding)
echo ""
echo "=== Seeding demo data ==="
clojure -M:seed

echo ""
echo "=== Loom install complete ==="
echo "Run the server:  clojure -M:run"
echo "Then open:       http://localhost:3000"
