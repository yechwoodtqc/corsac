# Three-Service Terminal Security and Implementation Status

This branch converts Corsac into a D-pad-first launcher for GitHub, ChatGPT and Claude.

## Fixed service destinations

- `https://github.com/`
- `https://chatgpt.com/`
- `https://claude.ai/`

Document navigations are restricted to HTTPS on these three registrable domains and their subdomains. Nonstandard ports, URL user-info, HTTP, arbitrary schemes, lookalike hosts and unknown top-level destinations are denied. Only the internal `about:blank`, `about:home`, `about:newtab` and Corsac error document are permitted as local Gecko documents.

The Android manifest is launcher-only. It intentionally does not advertise HTTP/HTTPS VIEW or BROWSABLE intent filters, a Custom Tabs service, or file-opening entry points. Cleartext traffic is disabled. Only INTERNET and ACCESS_NETWORK_STATE permissions remain.

## Critical security boundary

The GeckoSession NavigationDelegate policy governs document navigations and redirects. It does **not** by itself constitute a complete network firewall for subresources. Scripts, stylesheets, images, fetch/XHR, WebSockets, service workers and other requests may use third-party hosts without causing a document navigation.

A bundled GeckoView WebExtension using `webRequest.onBeforeRequest` with blocking permission is the planned next enforcement layer. It must be installed before the first service page is loaded and must enforce a separately reviewed resource-host allowlist while denying third-party main-frame and sub-frame loads. Do not describe the app as fully site-locked, and do not distribute it as meeting the strict isolation requirement, until this layer is implemented and tested against all three services.

The resource-host allowlist must be derived from captured requests while loading the three services, not guessed. Google authentication domains must remain excluded because this build has no external-browser handoff and embedded Google OAuth is not supported.

## UI direction

- Native three-button service launcher.
- Fixed GitHub / ChatGPT / Claude switcher in the top toolbar.
- No address/search bar, tab tray, menu, extension controls or browser chrome.
- D-pad focus styling and focus links between the service switcher and GeckoView.
- Downloads and external response handling disabled.

## Validation still required

1. Run repository hygiene, SPDX and XML/API-23 audits.
2. Build the Android 6 `armeabi-v7a` APK with the pinned GeckoView AAR.
3. Run the navigation policy unit tests.
4. Add and verify the bundled request-blocking extension before calling the app site-locked.
5. Test D-pad navigation, keyboard entry, session persistence and all three websites on a physical API 23 ARMv7 device.
6. Verify Google sign-in is rejected and no external browser is launched.
