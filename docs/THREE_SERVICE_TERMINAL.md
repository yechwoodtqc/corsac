# Workspace restricted services

Workspace is a D-pad-first GeckoView app for the following destinations:

- GitHub: `https://github.com/`
- ChatGPT: `https://chatgpt.com/`
- Claude: `https://claude.ai/`
- Google Account sign-in and Gmail: `accounts.google.com`, `myaccount.google.com`, and `mail.google.com`

The fixed top row has direct GitHub, ChatGPT, Claude, and Gmail shortcuts. ChatGPT's first-party `auth.openai.com` sign-in origin is also allowed; other OpenAI destinations remain blocked.

## Navigation and downloads

Top-level HTTPS navigation is limited to the three requested services, Gmail, and the Google account sign-in pages needed to access Gmail. Unrelated Google products such as Drive are not included as allowed destinations. HTTP, arbitrary schemes, nonstandard ports, credential-bearing URLs, lookalike hosts, and unrelated top-level sites are denied.

Downloads are enabled again. The app accepts download responses only when they come from an approved file host and the active page is one of the approved services. File-host top-level requests and redirects are also accepted only when their triggering origin is an approved service page (or an already-approved file host in the same delivery chain); the file hosts are not globally whitelisted for direct navigation. This covers GitHub release assets, ChatGPT file links, Claude/Anthropic file hosts, and Gmail attachment hosts. Android 6 storage permission is requested when required, and the existing download manager saves files to Downloads. Extension installs remain disabled.

The app remains launcher-only: it is not registered as a general Android browser and does not receive arbitrary HTTP/HTTPS links from other apps.

## Google sign-in limitation

Google may reject OAuth sign-in inside an embedded GeckoView browser with its embedded-user-agent restriction. The app now permits Google Account and Gmail pages and will attempt the normal in-app sign-in flow, but the app cannot override Google's server-side policy. If Google rejects the embedded sign-in, there is no reliable in-app workaround that preserves the no-external-browser requirement.

## Security boundary

The GeckoSession navigation delegate restricts document navigations and redirects. It is not a packet-level firewall for every script, stylesheet, image, fetch/XHR, WebSocket, or service-worker request. The download response gate is separate and does not turn document navigation filtering into a complete network firewall. Do not describe the app as a full network sandbox.

## Validation

1. Run repository hygiene, SPDX, XML, and API-23 audits.
2. Build the Android 6 `armeabi-v7a` APK with the pinned GeckoView AAR.
3. Run navigation and download policy unit tests.
4. Test GitHub, ChatGPT, Claude, Google Account, Gmail, and downloads on a physical API 23 ARMv7 device.
5. Verify that external sites are blocked and that no external browser is launched.
