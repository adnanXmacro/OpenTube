# OpenTube

Open source web dashboard for browsing and streaming, built with Next.js 16,
React 19 and Tailwind CSS 4. It is a rebranded, UI-focused derivative of the
`dashboard/` of an MIT-licensed upstream project (see `NOTICE.md`).

OpenTube is only the **frontend**. It talks over plain HTTP/JSON to a compatible
backend whose endpoints are listed in `docs/BACKEND_CONTRACT.md`. The backend is
kept separate and untouched (`backend/`), so it can be updated or swapped without
touching the UI.

## Quick start

    cd dashboard
    cp .env.example .env.local     # set NEXT_PUBLIC_API_BASE_URL
    npm install
    npm run dev                    # http://localhost:3000
    npm run build                  # production build check

Backend setup: `docs/UPSTREAM_SYNC.md`.

## Web app hosting

The dashboard is built as a fully static export (`next.config.ts` → `output: "export"`).
It can be hosted on any static host — **Cloudflare Pages**, **GitHub Pages**, Netlify, Vercel,
or a plain static file server. Deployment steps: `docs/ANDROID_BUILD.md` (web section) / `scripts/build_web.sh`.

Because the export is fully static, UI updates ship as a redeploy in seconds instead of an
Android APK rebuild.

## Layout

    dashboard/        Next.js app (app/, components/, lib/)
    scripts/          build helpers
    backend/          upstream backend as a git submodule (not edited here)
    docs/             handoff + backend contract + upstream sync guides

## Before first push

Fill the placeholders listed in `docs/PLACEHOLDERS.md`.

## For AI assistants / new contributors

Read `docs/AI_HANDOFF.md` first.

## License

MIT - see `LICENSE` and `NOTICE.md`.
