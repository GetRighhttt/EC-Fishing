# EC Fishing App Store record

Stefan Bayne · December 6, 2026

EC Fishing 1.2 went live in the U.S. App Store on December 7, 2026. The first release, 1.0, went live on December 6. See the release guide when preparing an update. [App Store listing](https://apps.apple.com/us/app/ec-fishing/id6843752918) · [Release guide](RELEASES.md)

## December 13 status and bugfix preparation

An App Store Connect check on December 13, 2026 showed iOS `1.3.1 (8)` and Mac `1.0 (1)` as Ready for Distribution. Earlier draft statuses below are historical.

The iOS `1.3.2` draft is in Prepare for Submission. Its U.S. English description and What's New explain the Explore map-selection fix. The description also tells customers we're keeping a close eye on the app as we add features. Xcode validated and uploaded build 9 on December 13, and App Store Connect showed Ready to Submit after processing. [Bugfix release notes and review draft](RELEASES.md#december-13-map-selection-bugfix-preparation) · [Map regression evidence](MAP_PIN_REGRESSION.md)

The Mac `1.0.1` draft is in Prepare for Submission. Its U.S. English description and What's New cover the same map-selection fix for mouse clicks. Build 2 passed both map and sidebar selection on Mac and Apple's archive validation. Xcode uploaded it on December 13, and App Store Connect showed Ready to Submit after processing. [Mac patch record](RELEASES.md#december-13-mac-map-selection-patch)

## iPhone 1.2 update

December 7, 2026 · EC Fishing 1.2 (5)

- Apple’s U.S. storefront reports 1.2 with a release timestamp of December 7, 2026 at 5:34 p.m. Central. The listing covers 34 spots, five-day conditions, satellite imagery, parking previews, visit planning, NOAA water readings, and the intro. [Apple storefront lookup](https://itunes.apple.com/lookup?id=6843752918&country=us&entity=software)
- Xcode 27.2 built and exported the signed iPhone archive for `GetRight.FloridaFishing`. The archive uses the iOS 27.2 SDK, supports iOS 17 and later, includes the privacy manifest, and declares no non-exempt encryption. Apple validated and processed build 5, which was selected for 1.2 before submission.
- Build 5 launched on an iPhone 17 Pro running iOS 27.3. Four tests using a separate QA app built from the same 1.2 source in Release configuration passed on that phone. They covered Navarre tides, saving and reopening a spot, directions, visit planning and measured water at M.B. Miller County Pier, and salinity at Little Jetties Fishing Pier.
- On December 7, 2026, the physical iPhone 17 Pro upgraded from App Store 1.0 (3) to TestFlight 1.2 (5). The installed versions were verified before and after the upgrade. Stefan confirmed Dark appearance and the spot saved in 1.0 carried over.
- The U.S. listing was prepared with ten physical iPhone screenshots in the iPhone with Dynamic Island (medium display) slot. The sequence opens with the statewide map, Plan a visit, and parking directions. The angler header appeared in the iPhone product-page preview. [1.2 store media](../media/2026-12-06/ec-fishing-1.2-5/README.md)
- The public support and privacy pages describe visit sharing and NOAA water readings. Both were verified without sign-in after publication on December 7, 2026. The App Privacy label shows Data Not Collected. [Public support](https://ec-fishing-help.neongrant3.chatgpt.site/) · [Public privacy policy](https://ec-fishing-help.neongrant3.chatgpt.site/privacy/)
- TestFlight build 1.2 (5) was assigned to the internal QA group for the pre-release checks. [TestFlight](https://appstoreconnect.apple.com/teams/75a3062a-3a6d-41d4-b807-afe6b8d10573/apps/6843752918/testflight)

## iPhone 1.1 update

December 6, 2026 · EC Fishing 1.1 (4)

- Before the draft became 1.2, it held the 1.1 description, promotional text, keywords, What's New, and App Review notes, with manual release selected. The upload history then ended at 1.0 (3).
- The Release archive uses Xcode 27.1 and the iOS 27.1 SDK. The iPhone app has bundle ID `GetRight.FloridaFishing`, version 1.1 (4), a minimum OS of iOS 17, and a privacy manifest. The archive declares no non-exempt encryption. Local App Store distribution export succeeded after the parking catalog corrections. Apple-side validation and upload are pending.
- The 1.1 gallery contains 29 physical iPhone screenshots and a ten-image sequence for the medium iPhone slot. App Store Connect still has the eight inherited 1.0 screenshots. [1.1 screenshot gallery](../media/2026-12-06/ec-fishing-1.1-4/README.md) · [Apple screenshot specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications/)
- The physical iPhone check covered live conditions, saved spots offline, and opening Apple Maps. The navigation audit corrected three parking destinations. [Release device checks](ENGINEERING.md#iphone-11-release-checks)
- The local reviewer clip is `ec-fishing-1.1-walkthrough.mp4`. The draft’s review attachment field is empty. [Reviewer walkthrough](../media/2026-12-06/ec-fishing-1.1-4/ec-fishing-1.1-walkthrough.mp4)
- The public support and privacy URLs both loaded without sign-in. The local drafts describe the updated catalog, map style preference, parking lookup, and Look Around for publication with 1.1. [Support draft](SUPPORT.md) · [Privacy draft](PRIVACY.md) · [Public support](https://ec-fishing-help.neongrant3.chatgpt.site/) · [Public privacy policy](https://ec-fishing-help.neongrant3.chatgpt.site/privacy/)

### What’s New

- Explore 34 public fishing spots across Florida’s Gulf coast, the Keys, and the Atlantic coast. Filter by region or town.
- Check up to five days of hourly weather and tide predictions where data is available.
- Switch to satellite imagery, see parking and fishing pins where available, and preview some spots with Look Around.

### 1.1 App Review notes

EC Fishing helps anglers find public pier and shore fishing access along Florida’s coast. The app requires no account or purchase. Park admission, parking fees, and fishing licenses are handled by the operators or agencies.

1. Open Explore, choose **All regions**, and search for **Navarre Beach Fishing Pier**. Open the spot, check the access details, and tap **Save**.
2. Scroll to the conditions calendar and choose a later date. Check the hourly National Weather Service forecast and the NOAA tide predictions for the selected date.
3. Open **Saved** and reopen the pier. Tap **Directions** to see the parking destination. **Open in Apple Maps** hands off to Maps.

Location permission is optional and is used to center the Explore map. The catalog and saved access details work offline. Map imagery, parking lookup, Look Around, forecasts, tides, and external links need an internet connection.

The walkthrough `ec-fishing-1.1-walkthrough.mp4` shows launch through the parking preview on an iPhone 17 Pro running iOS 27.3 with build 1.1 (4). [Reviewer walkthrough](../media/2026-12-06/ec-fishing-1.1-4/ec-fishing-1.1-walkthrough.mp4)

## App and developer information

| Field | 1.0 submission |
| --- | --- |
| App name | EC Fishing |
| Subtitle | Emerald Coast Shore Fishing |
| Platform | iPhone |
| Version and build selected at preflight | 1.0 (3) |
| Registered bundle ID | `GetRight.FloridaFishing` |
| SKU | `florida-fishing-ios` |
| Proposed copyright | 2026 Stefan Bayne |
| Primary language and category | English (U.S.), Sports |
| Developer contact | Stefan Bayne. Public support is stefanbusiness95@gmail.com. |
| Price and release | Free download, United States storefront only, and manual release. Mac and Vision Pro compatibility distribution is off. |

Use the existing app record for updates. Check the next unused build number before uploading and use the designated reviewer contact fields. [EC Fishing in App Store Connect](https://appstoreconnect.apple.com/apps/6843752918/distribution/info) · [Required App Store Connect fields](https://developer.apple.com/help/app-store-connect/reference/app-information/required-localizable-and-editable-properties)

## Listing copy

**Description**

Find public shores and piers to fish from along Northwest Florida’s Gulf coast, from Navarre to South Walton.

Browse a map of public piers and shoreline spots, or search by town or spot name. See where to park, where fishing is permitted, and which confirmed piers include license coverage with admission. Spot pages link to the park or pier operator for current hours, fees, and access notices.

Save places you want to visit and open their access details offline. Check today’s local weather forecast and tide predictions where station coverage is available. Open Apple Maps when you’re ready to drive to the parking entrance.

**Promotional text**

Find a public fishing spot near your Florida stay. Check parking, pier access, and local tides before you head out.

**Keywords**

`pier,shore,saltwater,tides,okaloosa,fort walton,emerald coast,angler,park`

## Review notes draft

EC Fishing helps visitors find public shore and pier fishing on Northwest Florida’s Gulf coast. No account or payment is required to use the app. Park admission, parking, and fishing licenses are handled by the responsible operators and agencies outside the app.

1. Open **Explore**, then search for **Navarre Beach Fishing Pier**.
2. Open the spot to see its fishing and parking details. Scroll to **Today’s weather** and **Tide predictions**. The tide section names the Navarre Beach station.
3. Tap **Save**, then open **Saved** and reopen the spot.
4. Tap **Directions** to see the Navarre Beach Fishing Pier parking destination. **Open in Apple Maps** hands off to the Maps app.

Location permission is optional. The user can continue with town or spot search if they decline. Internet access is needed for live MapKit imagery, National Weather Service forecasts and alerts, NOAA tide predictions, and external links. The included catalog and saved details remain available offline.

The location listings are original summaries supported by linked public operator sources. Weather forecasts and alerts come from the National Weather Service. Tide predictions come from NOAA CO-OPS. Maps and driving directions use Apple services.

The [Navarre Beach walkthrough](../media/2026-12-06/ec-fishing-1.0-3/ec-fishing-northwest-walkthrough.mov) shows the steps on an iPhone 17 Pro running iOS 27.3 with EC Fishing 1.0 (3). The five-spot [build 2 walkthroughs](../media/2026-12-06/ec-fishing-1.0-2/README.md) are retained as QA history. [Apple review information guidance](https://developer.apple.com/help/app-review/before-submitting-for-review/complete-review/)


## Privacy and content rights

- Publish the privacy and support drafts at stable HTTPS URLs and link to both in the app. Put the privacy URL in App Privacy and the support URL in the iOS version metadata. Verify both links on the release build and signed-out browser. [App privacy setup](https://developer.apple.com/help/app-store-connect/manage-app-information/manage-app-privacy/) · [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/)
- Walk through the App Privacy questionnaire after checking the built app. Use the intended data inventory, which includes local bookmarks and preferences, optional map location, direct NWS and NOAA requests for public spot coordinates or station IDs, and external links. NOAA’s published privacy notice describes collection of routine connection information including IP addresses on its site. Verify API handling and the label treatment of third-party service data before selecting any claim about data collection. [App Privacy Details](https://developer.apple.com/app-store/app-privacy-details/) · [NWS privacy notice](https://www.weather.gov/privacy) · [NOAA CO-OPS privacy notice](https://tidesandcurrents.noaa.gov/privacy.html) · [Apple Maps privacy](https://www.apple.com/legal/privacy/data/en/apple-maps/)
- Document the content rights for the original icon and copy, operator facts and source links, Apple Maps, NWS weather and alerts, and NOAA CO-OPS predictions. Use the catalog source notes to support the content-rights declaration. Apple calculated 4+ for this build. The account holder confirmed the third-party content declaration, and it was saved in App Store Connect. [NOAA data terms](https://www.tidesandcurrents.noaa.gov/disclaimers.html) · [Apple age ratings](https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions/)
- Confirm export compliance for the actual binary. If the implementation uses only exempt encryption, such as system HTTPS, set the applicable property after review. [Apple export compliance](https://developer.apple.com/documentation/security/complying-with-encryption-export-regulations)

## Release evidence

- Sign the intended build and verify a physical iPhone install. Record the exact device and OS. Archive and validate with Xcode Organizer.
- Capture Explore in Light mode, Spot Details with nearby tides, and Saved or Explore in Dark mode. The [physical iPhone set](../media/2026-12-06/README.md) contains 20 inspected 1206 × 2622 screenshots. Five are marked as listing candidates for the iPhone with Dynamic Island medium display slot. Confirm the required slots against the final listing and retake any screen that changes. An iPhone 17 Pro Max capture at 1320 × 2868 is an accepted large-iPhone portrait size as of this plan. Use the specification for the device actually used. [Apple screenshot sizes](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications/)
- Record the first-review walkthrough on a physical iPhone. Begin before launch, search and select a spot, show access details, save and reopen it, then show the directions destination. Review the saved video, attach it, and reference it in the notes.
- Verify the current App Store Connect record, test build, selected screenshots, metadata, age rating, privacy label, and release settings before submitting. The pre-rename development build 1.0 (1) ran on an iPhone 17 Pro. EC Fishing 1.0 (2) archived and installed on the same device. Build 1.0 (3) passed Light and Dark walkthroughs on the physical iPhone. Xcode completed App Store distribution signing and Apple accepted the build for processing. See the [device QA record](ENGINEERING.md#first-build-qa).


## Preflight record

December 6, 2026 · iPhone release only

| Item | Status |
| --- | --- |
| Listing and review copy | Saved in the iOS draft with the Emerald Coast Shore Fishing subtitle, Sports category, and manual release. The description and reviewer notes cover the Northwest Florida build and the Navarre Beach review flow. |
| Screenshots and walkthrough | The [expanded-build media](../media/2026-12-06/ec-fishing-1.0-3/README.md) contains 20 physical iPhone screenshots and the Navarre Beach walkthrough. Eight build-3 screenshots are placed in the U.S. draft’s iPhone with Dynamic Island (medium display) slot, in their numbered order. The header is attached and visible in Apple’s device preview. The Navarre Beach walkthrough is attached to App Review Information and named in the review notes. The private App Review contact fields were saved with Stefan’s approval and verified after reload. |
| Local archive | Verified `GetRight.FloridaFishing`, iOS 27.1 SDK, version 1.0 (3), iPhone device family, bundled privacy manifest, and intended encryption flag. Xcode distribution export and upload succeeded. |
| Public support and privacy | Published and verified without sign-in. Both links are saved in App Store Connect and in the app’s About screen. [Support](https://ec-fishing-help.neongrant3.chatgpt.site/) · [Privacy policy](https://ec-fishing-help.neongrant3.chatgpt.site/privacy/) |
| App Privacy label | Published Data Not Collected with Stefan’s approval. Build 3 links only Apple frameworks and integrates no third-party SDK, analytics, or advertising. Search, saved spot IDs, appearance, and the optional map-centering location are processed on device. Weather and tides send public spot coordinates, station IDs, and dates directly to public APIs. The policy discloses routine connection information those services may receive. [Apple App Privacy details](https://developer.apple.com/app-store/app-privacy-details/) |
| App Store Connect | Registered the explicit App ID `GetRight.FloridaFishing` on the matching Apple team and verified it in the New App form. Verified the EC Fishing iOS 1.0 draft in Prepare for Submission under Apple ID 6843752918. Build 1.0 (2) is selectable as the five-spot test build. Apple processed build 1.0 (3), and it is selected on the iOS 1.0 draft. The release remains in Prepare for Submission. Apple calculated a 4+ rating. |
| Internal TestFlight | Build 1.0 (3) is assigned to the EC Fishing Internal QA group with manual build selection. Stefan’s developer account is the only tester. App Store Connect shows Installed, and TestFlight displayed Open for build 1.0 (3) on the paired iPhone. The physical iPhone walkthrough and offline saved-spot behavior were verified on the TestFlight install. See the [device QA record](ENGINEERING.md#testflight-device-qa). [Internal testing group](https://appstoreconnect.apple.com/teams/75a3062a-3a6d-41d4-b807-afe6b8d10573/apps/6843752918/testflight/groups/7c44d1d3-86f6-4d19-9aed-463923974ad1) |
| Release scope and QA | Stefan approved an expanded Northwest Florida Gulf coast catalog. Build 1.0 (3) holds ten source-checked spots from Navarre to South Walton. All ten NWS hourly forecasts returned data. Navarre Beach returned both NOAA hourly and high/low predictions. Apple Maps routes reached the corrected access points for Okaloosa Day Use Area and Thomas Pilcher Park. |
