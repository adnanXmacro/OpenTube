# OpenTube Project - Progress Notes

> **CURRENT DIRECTION: Hosted webapp (static export) + on-device Python backend.**
> The Android APK path is on hold. This file records everything done so far and what to do next.

## Project Overview

**OpenTube** is a movie/series browsing + streaming frontend.

- **Frontend**: Next.js 16 static export (`dashboard/`), hosted on a static host (Cloudflare Pages / GitHub Pages).
- **Backend**: Python `moviebox_api_server` (from `moviebox-internal-api`) running **on the user's device** on `http://localhost:8000`.
- **Data flow**: Hosted UI (browser/WebView) → `fetch http://localhost:8000/...` → device-local Python backend → content.

Because `localhost` in the browser means "the device the browser is on", the hosted UI works as long as
the user runs the Python backend on that same device (today: the OpenTube APK via Chaquopy; later: any
native wrapper, Termux, etc.).

---

## WHY THE PIVOT (what we learned)

The Android APK built and installed, but the UI rendered unstyled/white and "nothing was functional".
Root causes worth remembering:

1. **`@next/swc-linux-arm64-gnu` (native SWC) SIGBUS** on this ARM64 host during `next build`.
   - Workaround (kept): `NEXT_TEST_WASM=1 next build --webpack` → WASM SWC + webpack.
2. **Chaquopy Python version drift**: the toolchain only has system Python 3.8.10, while `fastapi`/`pydantic`
   latest need ≥3.11. Fixed by `chaquopy version = "3.8"` + `fastapi>=0.103,<0.104` + `pydantic>=1.10,<2`.
3. **Android WebView `localhost` flakiness** vs `127.0.0.1` — config default switched to `127.0.0.1`.
4. The APK still shipped a broken-looking UI on the test device after several fixes.

Conclusion: the native/APK toolchain is the expensive, fragile part. Moving the **UI** to a hosted static
site removes the SWC/Chaquopy/Kotlin failure surface entirely and makes UI iterations take seconds
(redeploy) instead of minutes (APK rebuild). The Python backend + local API model is unchanged.

---

## ✅ DONE (as of this note)

### 1. Frontend archived + verified
- `dashboard/` Next.js 16.2.1 app builds successfully as a static export:
  ```
  cd dashboard
  NEXT_TEST_WASM=1 NEXT_PUBLIC_API_BASE_URL=http://localhost:8000 npm run build -- --webpack
  ```
  Result: exit 0, `dashboard/out/` generated (7 static pages: `/`, `/detail`, `/watch`, `/profile`, `404`, `_not-found`).
- `dashboard/package.json` `build` script is `NEXT_TEST_WASM=1 next build --webpack`.
- `scripts/build_web.sh` uses the same flags (sets `NEXT_PUBLIC_API_BASE_URL` default `http://127.0.0.1:8000`).

### 2. Rebrand OpenStream → **OpenTube** (frontend/source complete)
| File | Change |
|------|--------|
| `dashboard/app/layout.tsx` | `title` + `description` = OpenTube |
| `dashboard/app/page.tsx` | component `OpenTubeDashboard`, header `Open<span class="text-yellow-500">Tube</span>` |
| `dashboard/package.json` | `name` = `opentube-dashboard` |
| `dashboard/README.md` | "OpenTube dashboard" |
| `README.md` | project title + webapp hosting section |
| `NOTICE.md` | OpenTube attribution |
| `docs/AI_HANDOFF.md` | rebrand + webapp deployment notes |
| `version.json` | `downloadUrl` → OpenTube webapp |
| `CLOUDFLARE_PAGES.md` | NEW: hosting + connectivity + change log |

**Logo unchanged** (yellow rounded square + lucide `Play` icon + "Open**Tube**" wordmark; "Tube" in yellow).
**Generated `out/index.html` verified**: `<title>OpenTube</title>`, header shows `OpenTube`.

### 3. Deployment scaffolding
- `.github/workflows/pages.yml` → builds `dashboard/out` and publishes to GitHub Pages on push to `main`.
- `CLOUDFLARE_PAGES.md` → step-by-step for Cloudflare Pages (GitHub connect + Wrangler CLI).

---

## ⏭️ TODO / NEXT STEPS

1. **Pick a host** (Cloudflare Pages recommended for speed; GitHub Pages via the workflow already present).
2. **Set the build env** for the chosen host:
   - `NEXT_TEST_WASM=1`
   - `NEXT_PUBLIC_API_BASE_URL=http://localhost:8000`
   - Build command: `cd dashboard && npm ci && npm run build -- --webpack`
   - Output dir: `dashboard/out`
3. **Deploy** and open the URL on the device **with the device backend running**. If the backend isn't
   running, the UI will render but data calls fail — that is expected (see "Backend connectivity").
4. **APK/WebView wrap (later)**: point a thin WebView shell at the hosted URL; keep the Chaquopy Python
   backend running on `127.0.0.1:8000`. UI updates then need no APK rebuild.
5. Optional cleanups: replace default `app/favicon.ico` with an OpenTube icon; pin `hls.js`/`dashjs`
   to npm deps instead of jsDelivr `@latest`; trim create-next-app leftovers in `globals.css`.

---

## Build / archaeology notes (keep for context)

- **SIGBUS (ARM64)**: use `NEXT_TEST_WASM=1 next build --webpack`. Turbopack needs native bindings and fails;
  webpack + WASM SWC works.
- **Chaquopy**: `version` must match host Python (3.8.10 here); use py3.8-wheel-available deps
  (`fastapi>=0.103,<0.104`, `pydantic>=1.10,<2`).
- **Kotlin**: `setImmersive` collided with `AppCompatActivity`; renamed to `setImmersiveMode`.
- **Gradle task order**: `preBuild` → `syncBackend`/`syncDashboard`; `merge*PythonSources` → `syncBackend`.
- **Offline Maven**: repo at `/root/maven/localMvnRepository/` has AGP 8.11.0, Kotlin 1.9.22; use those.
- **APK (historical)**: `cd android && gradle assembleDebug --no-daemon` produced `app-debug.apk` (~29.9 MB).
  The APK is **on hold** but the project is intact under `android/`.
- **API base URL**: hosted UI should use `http://localhost:8000`; the Android WebView build historically
  used `http://127.0.0.1:8000` for reliability. Both mean "this device".

## Rules recap

- Do not edit `backend/upstream/` or generated `android/app/src/main/python/` copies.
- Keep `LICENSE` + `NOTICE.md`; fill placeholders before a public push (`docs/PLACEHOLDERS.md`).
- Endpoint paths/params in `lib/api.ts` mirror `docs/BACKEND_CONTRACT.md` — don't change casually.
