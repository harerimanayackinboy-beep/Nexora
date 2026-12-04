
# Nexora

**Share access. Stay in control.**

Nexora is an Android project designed to manage consent-based internet-sharing access within a small community.

## Planned features

- Owner approval for connection requests
- Individual data limits
- Usage tracking
- Automatic access suspension when a limit is reached
- Reconnection when internet coverage returns

## Current status

- Android starter project
- First home screen
- GitHub Actions APK build workflow
- Internet gateway not connected yet
- Authentication and database not connected yet

## Important technical information

Nexora cannot create internet coverage where there is no mobile or Wi-Fi signal.

A cloud database cannot continue using a phone's SIM when that phone is switched off. Actual internet sharing requires an always-on gateway and must comply with the mobile carrier's terms.

## Build

1. Open the repository's Actions tab.
2. Select the Android build workflow.
3. Wait for the build to finish.
4. Download the `nexora-debug-apk` artifact if the build succeeds.
