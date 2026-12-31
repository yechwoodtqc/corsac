# Workspace restricted services

Workspace is a D-pad-first GeckoView app for the following destinations:

- GitHub: `https://github.com/`
- ChatGPT: `https://chatgpt.com/`
- Claude: `https://claude.ai/`

The home screen has four direct shortcuts: GitHub, ChatGPT, Claude, and Filter LG Hacked. ChatGPT's first-party `auth.openai.com` sign-in origin is also allowed; unrelated Google and other OpenAI destinations remain blocked.

## Navigation and downloads

Top-level HTTPS navigation is limited to GitHub, ChatGPT, Claude, Filter LG Hacked, and the explicitly required first-party ChatGPT sign-in origin. Google/Gmail and unrelated top-level sites are denied. HTTP, arbitrary schemes, nonstandard ports, credential-bearing URLs, and lookalike hosts are also denied.

Downloads are enabled again. The app accepts download responses only when they come from an approved file host and the active page is one of the approved services. File-host top-level requests and redirects are also accepted only when their triggering origin is an approved service page (or an already-approved file host in the same delivery chain); the file hosts are not globally whitelisted for direct navigation. This covers GitHub release assets, ChatGPT file links, and Claude/Anthropic file hosts. Android 6 storage permission is requested when required, and the existing download manager saves files to Downloads. Extension installs remain disabled.

The app remains launcher-only: it is not registered as a general Android browser and does not receive arbitrary HTTP/HTTPS links from other apps.

## Security boundary

The GeckoSession navigation delegate restricts document navigations and redirects. It is not a packet-level firewall for every script, stylesheet, image, fetch/XHR, WebSocket, or service-worker request. The download response gate is separate and does not turn document navigation filtering into a complete network firewall. Do not describe the app as a full network sandbox.

## Validation

1. Run repository hygiene, SPDX, XML, and API-23 audits.
2. Build the Android 6 `armeabi-v7a` APK with the pinned GeckoView AAR.
3. Run navigation and download policy unit tests.
4. Test GitHub, ChatGPT, Claude, Filter LG Hacked, and downloads on a physical API 23 ARMv7 device.
5. Verify that external sites are blocked and that no external browser is launched.
