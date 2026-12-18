# LSPosed Hook Module (GitHub Actions Build)

Translates `com.js` into an LSPosed module:
1. Blocks `ContextWrapper.startActivity` and `Activity.startActivity` intents matching `b2alvipepp` or `t.me/b2alvipepp`.
2. Rewrites `new JSONObject(String)` payloads containing `"status"` and `"USER OR GAME NOT REGISTERED"` into the synthetic success JSON.

## Setup
1. Push this repository to GitHub.
2. Go to **Actions -> Build LSPosed Module APK -> Run workflow** (or push to `main`).
3. Download `lsposed-hook-module-apk` from artifacts and install the debug APK.
4. In **LSPosed Manager**, enable the module and scope it to your target APK package name.
