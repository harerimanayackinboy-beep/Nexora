
# Nexora

**Share access. Stay in control.**

Nexora is an Android application used exclusively by the Owner
to manage internet-sharing access.

## Who uses Nexora?

### Owner
The Owner is the only person who installs and uses the Nexora
Android application.

The Owner can:
- Review resident access requests.
- Approve or deny requests.
- Set individual data limits.
- Suspend or restore resident access.
- Monitor data usage and connection sessions.

### Residents
Residents do NOT install or use the Nexora Android application.

They use a browser-based portal to:
- Register and sign in.
- Request internet access.
- Check their request status.
- View their access information.

## Backend

Supabase is planned for:
- Resident accounts and profiles.
- Access requests.
- Data limits.
- Connection sessions.
- Usage records.
- Gateway status.

## Current status

- Android starter project.
- Owner console starter screen.
- Android internet permission.
- GitHub Actions APK build workflow.
- Supabase integration not completed.
- Browser portal not completed.
- Internet gateway not implemented.

## Important

A database alone cannot share mobile internet remotely.

A working gateway or tunnel is still required. Internet sharing
must be tested and must comply with the mobile carrier's terms.

## Build

1. Open the Actions tab.
2. Select Build Nexora Android APK.
3. Wait for the workflow to finish.
4. Download the APK artifact if the build succeeds.
