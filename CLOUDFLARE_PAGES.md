# Cloudflare Pages Deployment for OpenTube

The dashboard (`dashboard/`) is a fully static Next.js export (`output: "export"` in `next.config.ts`). 
`npm run build` generates `dashboard/out/` which is self-contained HTML/JS/CSS ready for any static host.

## Option A: Cloudflare Pages via GitHub Connect (recommended)

1. Push this repo to GitHub.
2. Go to Cloudflare Dashboard → Workers & Pages → Create → Pages → Connect to Git.
3. Select the `gentle-lovelace` repo (or your fork).
4. Configure build:
   - **Framework preset**: None (or "Next.js")
   - **Build command**: `cd dashboard && NEXT_TEST_WASM=1 NEXT_PUBLIC_API_BASE_URL=http://localhost:8000 npm run build -- --webpack`
   - **Build output directory**: `dashboard/out`
   - **Root directory**: `/` (repo root)
5. Save & Deploy.

Every push to `main` triggers an automatic redeploy.

## Option B: Cloudflare Pages via Wrangler CLI

```bash
# From repo root
cd dashboard
npx wrangler pages deploy out --project-name=opentube --commit-dirty
```

## Option C: GitHub Pages

See `.github/workflows/pages.yml`. Push to `main` triggers the GitHub Actions workflow that builds and deploys to GitHub Pages.

## Backend connectivity

The frontend calls the device-local Python backend via `NEXT_PUBLIC_API_BASE_URL=http://localhost:8000`.

When the user opens the hosted URL **on their Android device**, `localhost:8000` resolves to the device itself — the Python backend running inside the OpenTube APK (via Chaquopy) on that same device. This is the same model as the original Android app: APK runs the backend on `127.0.0.1:8000`, frontend makes API calls to `localhost:8000`.

## UI Updates

Since this is a static export hosted on Pages, UI changes deploy in seconds (rebuild + redeploy). No Android APK rebuild needed for frontend updates.

## Files changed during this pivot

| File | Change |
|------|--------|
| `dashboard/app/layout.tsx` | title/description: OpenStream → OpenTube |
| `dashboard/app/page.tsx` | component name + header text: OpenStream → OpenTube |
| `dashboard/package.json` | name: openstream-dashboard → opentube-dashboard |
| `dashboard/README.md` | title: OpenTube dashboard |
| `README.md` | project title + webapp hosting focus |
| `NOTICE.md` | OpenStream → OpenTube |
| `docs/AI_HANDOFF.md` | rebrand + webapp deployment note |
| `version.json` | downloadUrl now references OpenTube webapp |
| `.github/workflows/pages.yml` | NEW: GitHub Pages CI/CD workflow |
| `PROGRESS_NOTES.md` | updated with pivot status |
