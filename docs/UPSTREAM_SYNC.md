# Running and updating the backend

1. Add upstream once (replace the URL; see NOTICE.md):
       git submodule add <UPSTREAM_REPO_URL> backend/upstream
2. Follow the upstream README to install and start its backend (Python 3.10+, FFmpeg
   on PATH per upstream docs). Default address: http://localhost:8000
3. Point the UI at it: `dashboard/.env.local` -> NEXT_PUBLIC_API_BASE_URL=<address>
   (no trailing slash). Restart/rebuild the dashboard; this value is build-time.

## When upstream changes
    git submodule update --remote backend/upstream
    git add backend/upstream && git commit -m "chore: bump upstream backend"
Then diff upstream `dashboard/lib/api.ts` against ours:
- Same endpoints/shapes -> nothing else to do.
- Changed endpoints/shapes -> edit ONLY `dashboard/lib/api.ts` (and `lib/config.ts`),
  update `docs/BACKEND_CONTRACT.md`, run `npm run build`.
Upstream UI changes (pages/components) are intentionally NOT merged; OpenTube owns
its UI.

## Hot swapping
Changing the backend address needs no code change, only the env var (rebuild for
production builds). Changing response shapes needs a code change in lib/api.ts.

## Device backend / APK (on hold)

The APK build bundled whatever is in `backend/upstream` at build time (Gradle copies
`moviebox_api_server.py` and `moviebox_api/`). The Android APK path is **on hold** while we
ship the hosted webapp. When resumed: bump the submodule -> check `lib/api.ts` still matches ->
bump `versionCode` and `version.json` -> rebuild and publish a new APK release.

For the hosted webapp, the same caveat applies to the *Python backend the user runs on their
device*: after bumping upstream, verify `lib/api.ts` matches, rebuild the static export, and
redeploy. The UI itself needs no APK rebuild.
