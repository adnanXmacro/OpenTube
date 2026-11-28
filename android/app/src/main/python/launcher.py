"""OpenTube on-device launcher.

Starts, inside the app process:
  * the UNMODIFIED upstream backend (moviebox_api_server.app) on 127.0.0.1:8000
  * a tiny static file server for the bundled dashboard on 127.0.0.1:3000

Both are on the same host (127.0.0.1), so they are same-site and login cookies work.
Do not edit upstream files; configure it only through environment variables here.
"""
import functools
import http.server
import os
import threading

API_PORT = 8000
WEB_PORT = 3000

_started = False
_lock = threading.Lock()


class _QuietHandler(http.server.SimpleHTTPRequestHandler):
    """Serve static dashboard files with explicit, WebView-safe MIME types."""

    def log_message(self, *args):  # keep logcat clean
        pass

    def end_headers(self):
        # Disable caching so a rebuilt APK's assets are always re-fetched.
        self.send_header("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0")
        self.send_header("Pragma", "no-cache")
        self.send_header("Expires", "0")
        super().end_headers()

    def guess_type(self, path):
        import mimetypes
        ext = os.path.splitext(path)[1].lower()
        # Explicit, browser-safe types for the Next.js static export.
        explicit = {
            ".css": "text/css; charset=utf-8",
            ".js": "application/javascript; charset=utf-8",
            ".json": "application/json; charset=utf-8",
            ".woff2": "font/woff2",
            ".woff": "font/woff",
            ".svg": "image/svg+xml",
            ".html": "text/html; charset=utf-8",
        }
        if ext in explicit:
            return explicit[ext]
        return super().guess_type(path)


def _serve_static(www_dir):
    handler = functools.partial(_QuietHandler, directory=www_dir)
    httpd = http.server.ThreadingHTTPServer(("127.0.0.1", WEB_PORT), handler)
    httpd.serve_forever()


def _serve_api():
    import uvicorn
    import moviebox_api_server as upstream  # upstream file, bundled unmodified

    config = uvicorn.Config(
        upstream.app,
        host="127.0.0.1",
        port=API_PORT,
        log_level="warning",
        loop="asyncio",
        http="h11",
    )
    uvicorn.Server(config).run()


def start(www_dir, data_dir):
    """Called from Kotlin. Returns immediately; servers run in daemon threads."""
    global _started
    with _lock:
        if _started:
            return
        _started = True

    os.makedirs(data_dir, exist_ok=True)
    os.chdir(data_dir)  # upstream writes local_history.json relative to cwd

    origins = f"http://127.0.0.1:{WEB_PORT},http://localhost:{WEB_PORT}"
    os.environ.setdefault("CORS_ORIGINS", origins)
    os.environ.setdefault("FRONTEND_URL", f"http://127.0.0.1:{WEB_PORT}")

    threading.Thread(target=_serve_static, args=(www_dir,), daemon=True).start()
    threading.Thread(target=_serve_api, daemon=True).start()
