# NetworkModeApp

A Quick Settings tile that toggles the preferred network mode between **5G / LTE**
and **LTE only** by flipping the NR bit of the `USER` allowed-network-types
bitmask on the default data subscription.

This is the **priv-app** alternative to patching SystemUI: it builds with plain
Android Studio/Gradle — no AOSP tree, no platform keys, no `m SystemUI`.

## Build

GitHub Actions (` .github/workflows/build.yml`) builds `app-debug.apk` on every
push to `main` and on manual dispatch. Download the artifact from the Actions tab.

Locally: install Gradle 8.7 and JDK 17, then:

```sh
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Why it must be a privileged system app

The tile needs:

- `android.permission.MODIFY_PHONE_STATE` — to call
  `TelephonyManager.setAllowedNetworkTypesForReason()`
- `android.permission.READ_PRIVILEGED_PHONE_STATE` — to call
  `getAllowedNetworkTypesForReason()`

Both are `signature|privileged`. A normal `adb install` app cannot get them.
A `privapp-permissions` allowlist grants them to any app placed in
`/system/priv-app`, regardless of signing key — so the debug APK is fine.

## Install (Magisk module recommended)

Create a Magisk module with this layout:

```
/system/priv-app/NetworkModeTile/NetworkModeTile.apk      (rename app-debug.apk)
/system/etc/permissions/privapp-permissions-networkmode.xml
```

`privapp-permissions-networkmode.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<permissions>
    <privapp-permissions package="com.blair.networkmodetile">
        <permission name="android.permission.MODIFY_PHONE_STATE"/>
        <permission name="android.permission.READ_PRIVILEGED_PHONE_STATE"/>
    </privapp-permissions>
</permissions>
```

Set APK mode `0644` and directory mode `0755`. Flash the module in Magisk and
reboot. Then add **Network mode** from the Quick Settings tile editor.

Without root, you need a custom recovery to write `/system`, and verified boot
may complain. Do not simply `adb install` the APK — it will show the tile but
throw `SecurityException` on tap.

If you place the APK under `/system_ext/priv-app` instead, put the XML under
`/system_ext/etc/permissions/`.

## Behaviour notes

- Tap: read the current USER bitmask, seed `LTE` if it is `0`, toggle the NR bit,
  write it back. LTE and all other allowed RATs are preserved.
- Long press: opens `Settings.ACTION_NETWORK_OPERATOR_SETTINGS` for the default
  data SIM via the `QS_TILE_PREFERENCES` activity. Android 15 `TileService` has
  no `onLongClick()`, so this is the documented custom-tile hook.
- Refresh: on QS open (`onStartListening()`) and after each tap. The
  `AllowedNetworkTypesListener` callback is `@SystemApi`/hidden and therefore
  deliberately not used, so a mode change made in Settings will not be
  reflected until the tile is reopened or tapped.
- `SubscriptionManager.getDefaultDataSubscriptionId()` needs no permission.
- `Settings.EXTRA_SUB_ID` is public API (`android.provider.extra.SUB_ID`).

## Package name

`com.blair.networkmodetile` — keep it in sync with the allowlist XML if you
change `applicationId` in `app/build.gradle`.
