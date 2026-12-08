# EC Fishing release guide

## iOS version and build numbers

The App Store version is the number people see. In Xcode, **Version** sets `MARKETING_VERSION`, which becomes `CFBundleShortVersionString` in the bundle. Use major, minor, and patch numbers. For example, use `1.0.1` for fixes or small polish after 1.0, `1.1` for new features or a larger catalog, and `2.0` for a major product change. Match the app’s version to the version entered in App Store Connect. [Apple’s version number guide](https://developer.apple.com/help/glossary/version-number/)

The build number identifies an individual upload. In Xcode, **Build** sets `CURRENT_PROJECT_VERSION`, which becomes `CFBundleVersion`. Use a single integer that increases with each upload. If 4 is the highest build used, upload `1.1 (5)`, then `1.1 (6)` if another build is needed. Check App Store Connect before choosing the number and confirm the processed build after upload. [Apple’s distribution guide](https://developer.apple.com/documentation/xcode/preparing-your-app-for-distribution)

## EC Fishing versions

| Platform | Version | Status |
| --- | --- | --- |
| iPhone and iPad | `1.3 (7)` | Uploaded to App Store Connect on December 7, 2026. Processing at the upload check. |
| iPhone | `1.3 (6)` | Waiting for App Review with manual release selected at the December 7, 2026 check. |
| Android | `1.3` (version code `3`) | Local statewide update. |
| iPhone | `1.2 (5)` | Released on the U.S. App Store on December 7, 2026. |
| iPhone | `1.1 (4)` | Earlier candidate with a signed local export and physical iPhone walkthrough. The App Store Connect draft moved to 1.2. |
| iPhone | `1.0 (3)` | First U.S. App Store release on December 6, 2026. |
| Android | `1.2` (version code `2`) | Local build with 34 spots. Google Play distribution was paused. |

[App Store listing](https://apps.apple.com/us/app/ec-fishing/id6843752918) · [App Store record](APP_STORE.md) · [Changelog](../CHANGELOG.md)

## Release an iOS update

1. Review the changes since the previous App Store release and write the customer-facing notes in the changelog. Check the existing iPhone app record, then set the version and the next unused build number in Xcode. Record the Git commit used to make the archive.
2. Archive the Release configuration, validate it in Xcode Organizer, upload it, and wait for processing. Confirm the processed version and build before adding it to the internal QA group. [TestFlight guide](TESTFLIGHT.md)
3. On a physical iPhone, verify launch, search, live conditions, directions, and saved details offline. Upgrade from the live App Store version and confirm saved spots and appearance carry over. Check any new parking routes against their actual entrances. Record the build, OS, device, and results. [Device verification](APP_STORE.md#iphone-12-update)
4. In the existing App Store Connect record, create the iOS version and select the tested build. Add What’s New, check that the description and screenshots reflect the shipping features, and confirm the release setting before submission. [EC Fishing in App Store Connect](https://appstoreconnect.apple.com/apps/6843752918/distribution/info) · [Apple’s update steps](https://developer.apple.com/help/app-store-connect/update-your-app/create-a-new-version/)
5. After release, confirm the version on the U.S. App Store and add the date to the changelog. Update the README when the public scope or install links change.

## First native iPad update

On December 7, 2026, build `1.3 (6)` ran in portrait and landscape on an iPad Pro 13-inch (M5) simulator with iPadOS 27.0. The UI check searched for Navarre, opened the selected spot, saved and reopened it, and opened Directions. An iPad mini (A17 Pro) simulator displayed the compact Explore layout in Dark appearance.

Xcode validated and uploaded build `1.3 (7)` to the existing EC Fishing record. Build 6 is still selected for the version in review. Apple requires removing the existing submission from review to replace its build. [EC Fishing 1.3 in App Store Connect](https://appstoreconnect.apple.com/apps/6843752918/distribution/ios/version/inflight)

- On a physical iPad, check Explore in portrait, landscape, and a narrow window. Select a result, open its details and parking directions, then save and reopen it. Check the intro and visit planning sheet at a large text size.
- Upgrade from the App Store iPhone build on iPad and confirm saved spots and appearance carry over.
- Add the native iPad screenshots to the existing iOS App Store record. Apple requires at least one screenshot in the 13-inch iPad slot. Capture Explore with the map and results visible, then check the screenshot and the iPhone gallery in the product page preview. [Apple screenshot specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications/)

## GitHub releases

Use platform-prefixed tags such as `ios-v1.0` and `ios-v1.1`. Point the tag at the commit that produced the shipped archive. For an older release, confirm the source revision from the archive or release records before tagging it.

Draft the GitHub release from that tag. Include the platform, version and build, a short list of changes from the changelog, and the App Store link. Publish the GitHub release after the store version is live. [GitHub release guide](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository)
