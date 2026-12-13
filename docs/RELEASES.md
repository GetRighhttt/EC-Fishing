# EC Fishing release guide

## iOS version and build numbers

The App Store version is the number people see. In Xcode, **Version** sets `MARKETING_VERSION`, which becomes `CFBundleShortVersionString` in the bundle. Use major, minor, and patch numbers. For example, use `1.0.1` for fixes or small polish after 1.0, `1.1` for new features or a larger catalog, and `2.0` for a major product change. Match the app’s version to the version entered in App Store Connect. [Apple’s version number guide](https://developer.apple.com/help/glossary/version-number/)

The build number identifies an individual upload. In Xcode, **Build** sets `CURRENT_PROJECT_VERSION`, which becomes `CFBundleVersion`. Use a single integer that increases with each upload. If 4 is the highest build used, upload `1.1 (5)`, then `1.1 (6)` if another build is needed. Check App Store Connect before choosing the number and confirm the processed build after upload. [Apple’s distribution guide](https://developer.apple.com/documentation/xcode/preparing-your-app-for-distribution)

## December 13 map-selection bugfix preparation

The iOS target is `1.3.2 (9)`, bundle ID `GetRight.FloridaFishing`. On December 13, App Store Connect showed iOS `1.3.1 (8)` and Mac `1.0 (1)` as Ready for Distribution. Xcode uploaded build 9 at 4:01 a.m. Central. App Store Connect finished processing and showed Ready to Submit. The iOS `1.3.2` draft is in Prepare for Submission. [App Store Connect draft](https://appstoreconnect.apple.com/apps/6843752918/distribution/ios/version/inflight)

The candidate fixes map-pin highlighting and camera centering, with more padding around search results. The signed iOS Release archive came from `49b5f2c` and is available in Xcode Organizer. Xcode exported an App Store-signed IPA locally, and Apple's archive validation passed on December 13.

Both Explore UI tests passed on an iPhone 17 Pro running iOS 27.3 with the app installed from the `1.3.2 (9)` archive. One test switched between two Navarre pins and back. The other checked selection, camera centering, and Directions on two piers. [Map regression note](MAP_PIN_REGRESSION.md)

### Description addition and What's New

The U.S. English description and What's New were saved and verified by reloading the draft.

**Description addition**

> In this update, we fixed an issue where tapping a fishing spot could leave the previous pin highlighted or fail to center the map. We're keeping a close eye on how the app works as we add new features.

**What's New**

> Fixed an issue where tapping a fishing spot could leave the previous pin highlighted or fail to center the map.

### App Review notes draft

EC Fishing helps anglers find public shore and pier fishing along Florida's coast. This update fixes selecting spots on the Explore map. No account or purchase is required.

1. Open Explore, choose All regions, and search for Navarre.
2. Tap a visible fishing pin. Its selection ring and spot details should update, and the camera should center on that spot.
3. Tap a different pin without relaunching. Check that selection moves to the new spot, then open its details and Directions.
4. Return to Explore, pan the map, and repeat the selection. Clear the search to browse the full catalog.

Map imagery and routes need an internet connection. Location permission is optional for this flow.

## December 13 Mac map-selection patch

The Mac Catalyst `1.0.1 (2)` archive comes from `35709c5` and is available in Xcode Organizer. It includes arm64 and x86_64 and targets macOS 14 or later. The signed archive ran on an M4 MacBook Air with macOS 27.2.1. Repeated clicks on the two Navarre map pins and their sidebar rows moved the ring, sidebar highlight, spot card, and map center together. Apple validation passed on December 13. [Map regression note](MAP_PIN_REGRESSION.md)

Xcode uploaded build 2 at 4:11 a.m. Central on December 13. App Store Connect showed the upload Complete and the build Ready to Submit. The Mac `1.0.1` draft is in Prepare for Submission. Its U.S. English description and What's New were saved and verified after reload. [Mac App Store Connect draft](https://appstoreconnect.apple.com/apps/6843752918/distribution/macos/version/inflight)

### Mac description addition

> In this update, we fixed an issue where clicking a fishing spot could leave the previous pin highlighted or fail to center the map. We're keeping a close eye on how the app works as we add new features.

### Mac What's New

> Fixed an issue where clicking a fishing spot could leave the previous pin highlighted or fail to center the map.

## EC Fishing versions

| Platform | Version | Status |
| --- | --- | --- |
| iPhone and iPad | `1.3.2 (9)` | Validated, uploaded, and processed December 13. Build Ready to Submit. Draft in Prepare for Submission. |
| iPhone and iPad | `1.3.1 (8)` | Ready for Distribution in App Store Connect, verified December 13, 2026. |
| Mac | `1.0.1 (2)` | Validated, uploaded, and processed December 13. Build Ready to Submit. Draft in Prepare for Submission. |
| Mac | `1.0 (1)` | Ready for Distribution in App Store Connect, verified December 13, 2026. Mac Catalyst supports macOS 14 and later on Apple silicon and Intel. |
| iPhone and iPad | `1.3 (7)` | Ready for Distribution in App Store Connect. |
| iPhone | `1.3 (6)` | Earlier iPhone build withdrawn from review on December 7, 2026. |
| Android | `1.4` (version code `4`) | Local debug build for the Galaxy S21 FE. |
| Android | `1.3` (version code `3`) | Earlier local statewide update. |
| iPhone | `1.2 (5)` | Released on the U.S. App Store on December 7, 2026. |
| iPhone | `1.1 (4)` | Earlier candidate with a signed local export and physical iPhone walkthrough. The App Store Connect draft moved to 1.2. |
| iPhone | `1.0 (3)` | First U.S. App Store release on December 6, 2026. |
| Android | `1.2` (version code `2`) | Local build with 34 spots. Google Play distribution was paused. |

[App Store listing](https://apps.apple.com/us/app/ec-fishing/id6843752918) · [App Store record](APP_STORE.md) · [Changelog](../CHANGELOG.md)

## December 9 release candidates

Xcode 27.2 built both candidates from `d6fe711` with the new EC icon and the version and Mac Catalyst settings in the working tree. Both platforms use the existing `GetRight.FloridaFishing` bundle ID.

- iOS `1.3.1 (8)` installed as an update to the local `1.3 (8)` build and launched on an iPhone 17 Pro. The update adds the EC icon and a refresh button for live conditions.
- Mac `1.0 (1)` ran on an Apple silicon MacBook Air with macOS 27.2.1. In Explore, select Navarre Beach Fishing Pier, open its details, refresh conditions, and open Directions. The spot reopened from Saved. Directions showed the public lot name and an Apple Maps link.
- The Mac archive contains arm64 and x86_64 binaries. Use the `EC Fishing Mac App Store` provisioning profile for distribution signing. The existing Mac Installer Distribution certificate signs the installer.
- The iOS draft uses ten iPhone screenshots and five 13-inch iPad screenshots. The Mac draft has six 2560 × 1600 screenshots in gallery order. The Mac reviewer walkthrough is pending. [iOS draft](https://appstoreconnect.apple.com/apps/6843752918/distribution/ios/version/inflight) · [Mac draft](https://appstoreconnect.apple.com/apps/6843752918/distribution/macos/version/inflight) · [Mac screenshots](../media/2026-12-09/ec-fishing-mac-1.0-1)

## Release an iOS update

1. Review the changes since the previous App Store release and write the customer-facing notes in the changelog. Check the existing iPhone app record, then set the version and the next unused build number in Xcode. Record the Git commit used to make the archive.
2. Archive the Release configuration, validate it in Xcode Organizer, upload it, and wait for processing. Confirm the processed version and build before adding it to the internal QA group. [TestFlight guide](TESTFLIGHT.md)
3. On a physical iPhone, verify launch, search, live conditions, directions, and saved details offline. Upgrade from the live App Store version and confirm saved spots and appearance carry over. Check any new parking routes against their actual entrances. Record the build, OS, device, and results. [Device verification](APP_STORE.md#iphone-12-update)
4. In the existing App Store Connect record, create the iOS version and select the tested build. Add What’s New, check that the description and screenshots reflect the shipping features, and confirm the release setting before submission. [EC Fishing in App Store Connect](https://appstoreconnect.apple.com/apps/6843752918/distribution/info) · [Apple’s update steps](https://developer.apple.com/help/app-store-connect/update-your-app/create-a-new-version/)
5. After release, confirm the version on the U.S. App Store and add the date to the changelog. Update the README when the public scope or install links change.

## First native iPad update

On December 7, 2026, build `1.3 (6)` ran in portrait and landscape on an iPad Pro 13-inch (M5) simulator with iPadOS 27.0. The UI check searched for Navarre, opened the selected spot, saved and reopened it, and opened Directions. An iPad mini (A17 Pro) simulator displayed the compact Explore layout in Dark appearance.

Xcode validated and uploaded build `1.3 (7)` to the existing EC Fishing record. After build 6 was withdrawn, build 7 was selected and five 13-inch iPad screenshots were added. The gallery shows Explore, spot access, parking and the walk to the fishing spot, conditions, and Plan a visit. The iPhone gallery has ten screenshots. [EC Fishing 1.3 in App Store Connect](https://appstoreconnect.apple.com/apps/6843752918/distribution/ios/version/deliverable)

- On a physical iPad, check Explore in portrait, landscape, and a narrow window. Select a result, open its details and parking directions, then save and reopen it. Check the intro and visit planning sheet at a large text size.
- Upgrade from the App Store iPhone build on iPad and confirm saved spots and appearance carry over.

## GitHub releases

Use platform-prefixed tags such as `ios-v1.0` and `ios-v1.1`. Point the tag at the commit that produced the shipped archive. For an older release, confirm the source revision from the archive or release records before tagging it.

Draft the GitHub release from that tag. Include the platform, version and build, a short list of changes from the changelog, and the App Store link. Publish the GitHub release after the store version is live. [GitHub release guide](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository)
