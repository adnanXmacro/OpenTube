// Single source of truth for the backend address.
// Change it with NEXT_PUBLIC_API_BASE_URL (see .env.example) - no code edits needed.
// On Android WebView, 127.0.0.1 is more reliable than localhost.
export const API_BASE_URL = (
  process.env.NEXT_PUBLIC_API_BASE_URL || 'http://127.0.0.1:8000'
).replace(/\/+$/, '');
