# NetworkModeApp

A Quick Settings tile that toggles the preferred network mode between
**5G / LTE** and **LTE only**. The entire repository has been generated
using Hy4 flash, and reviewed using DeepSeek V4.1 Flash.

It must be installed as a privileged system app, because the telephony APIs it
uses (`setAllowedNetworkTypesForReason` / `getAllowedNetworkTypesForReason`)
are `signature|privileged` and unavailable to a normal `adb install`.

The app is granted its privileged permissions through a privapp-permissions
allowlist.

Place it at `/system/etc/permissions/privapp-permissions-networkmode.xml` and the APK in
`/system/priv-app/`.

```xml
<?xml version="1.0" encoding="utf-8"?>
<permissions>
    <privapp-permissions package="com.android.networkmodetile">
        <permission name="android.permission.MODIFY_PHONE_STATE"/>
        <permission name="android.permission.READ_PRIVILEGED_PHONE_STATE"/>
    </privapp-permissions>
</permissions>
```

## Build

Requires Gradle 8.7+ and JDK 17/21.

```sh
gradle assembleRelease
