#!/usr/bin/env bash
# Builds the static dashboard into dashboard/out for web hosting / APK.
# Static export: `next.config.ts` -> output: "export"
# On ARM64 Linux hosts, the native @next/swc-linux-arm64-gnu binary crashes with SIGBUS
# during load. Force the WASM bindings instead, and use webpack because Turbopack needs
# native bindings.
set -euo pipefail
cd "$(dirname "$0")/../dashboard"
npm ci
# For hosted webapp: when the user opens the hosted URL on their device, `localhost:8000`
# resolves to that device's own Python backend (running via the APK / Chaquopy).
# For local dev / Android WebView builds you may override via NEXT_PUBLIC_API_BASE_URL.
NEXT_TEST_WASM=1 NEXT_PUBLIC_API_BASE_URL="${NEXT_PUBLIC_API_BASE_URL:-http://localhost:8000}" npm run build -- --webpack
test -f out/index.html && echo "OK: dashboard/out ready"
