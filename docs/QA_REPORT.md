# AquaZen — Release Verification & QA Report (`docs/QA_REPORT.md`)

- **App ID:** `com.pmdeveloper.aquazen` (v1.0.0, `targetSdk 36`)
- **Signing Keystore:** `aquazen-release-upload.jks` (`alias: upload_key`, SHA-256 `36:2B:E9:64:DF:39:7C:C8:7B:2E:7B:37:EF:CB:CE:64:E8:2C:F7:E1:62:F8:CB:E1:4A:0F:9E:88:CD:59:DF:AD`)

## Checks & Measured Results
1. **Pure-Java Unit Suite (`HostAquaPuzzleTest`):** `4 / 4 PASSED` (deterministic level generator guarantees mixed start & opening hint, pour contiguous top run rules, exact undo state restoration, extra vial limit, win condition).
2. **Release Build & Verification (`gradle.bat assembleRelease bundleRelease`):**
   - `BUILD SUCCESSFUL` in 1m 45s (R8 minified + resource shrinking + Google Play Billing `8.0.0` `ProductType.INAPP` + `AdMobGameAdManager` + procedural `AudioTrack` SFX + `ic_app_logo_3d` + adaptive mipmaps).
   - `release_out/aquazen-release.aab`: 4,078,814 bytes (`jarsigner -verify` exit 0).
   - `release_out/aquazen-release.apk`: 2,281,835 bytes (`zipalign -c -P 16 4` exit 0, `apksigner verify` exit 0).
3. **Real-Device Install & Launch Check (`220333QAG`, `adb-fae1903e-lAK3vV._adb-tls-connect._tcp`):**
   - `adb install -r release_out/aquazen-release.apk`: `Performing Streamed Install` -> `Success`.
   - `adb shell am start -n com.pmdeveloper.aquazen/.MainActivity`: Started cleanly; `logcat` (`AndroidRuntime:E FATAL:E`) showed zero app crashes (note: physical lockscreen active during session).
4. **Visual Assets Inspection:** Inspected [icon_512.png](file:///C:/Users/pmand/Documents/Codex/aquazen/playstore_assets/icon_512.png) and [screen_01_en.png](file:///C:/Users/pmand/Documents/Codex/aquazen/playstore_assets/screen_01_en.png) — lagoon-cyan frosted glass vials icon with zero text/digits, crisp 2.5D satin dock buttons.
