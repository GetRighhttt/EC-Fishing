# EC Fishing App Store record

Stefan Bayne · December 6, 2026

EC Fishing 1.0 went live in the U.S. App Store on December 6, 2026. The preflight record below describes the state before submission. See the release guide when preparing an update. [App Store listing](https://apps.apple.com/us/app/ec-fishing/id6843752918) · [Release guide](RELEASES.md)

## iPhone 1.2 update

December 6, 2026 · EC Fishing 1.2 (5)

- The former 1.1 draft is now the 1.2 draft. The description, What's New, and App Review notes cover visit planning, the intro, and NOAA water readings. Manual release is selected. [1.2 draft](https://appstoreconnect.apple.com/apps/6843752918/distribution/ios/version/inflight)
- Xcode 27.2 built and exported the signed iPhone archive for `GetRight.FloridaFishing`. The archive uses the iOS 27.2 SDK, supports iOS 17 and later, includes the privacy manifest, and declares no non-exempt encryption. Apple validated and processed build 5. It is selected in the 1.2 draft, which is in **Prepare for Submission**.
- Build 5 launched on an iPhone 17 Pro running iOS 27.3. Four tests using a separate QA app built from the same 1.2 source in Release configuration passed on that phone. They covered Navarre tides, saving and reopening a spot, directions, visit planning and measured water at M.B. Miller County Pier, and salinity at Little Jetties Fishing Pier.
- On December 7, 2026, the physical iPhone 17 Pro upgraded from App Store 1.0 (3) to TestFlight 1.2 (5). The installed versions were verified before and after the upgrade. Stefan confirmed Dark appearance and the spot saved in 1.0 carried over.
- Ten physical iPhone screenshots are saved in the U.S. draft's iPhone with Dynamic Island (medium display) slot. The sequence opens with the statewide map, Plan a visit, and parking directions. The angler header is attached and the iPhone product-page preview shows both the profile and reel. The saved 1.1 walkthrough remains part of the 1.1 record. [1.2 store media](../media/2026-12-06/ec-fishing-1.2-5/README.md)
- The public support and privacy pages describe visit sharing and NOAA water readings. Both were verified without sign-in after publication on December 7, 2026. The App Privacy label shows Data Not Collected. [Public support](https://ec-fishing-help.neongrant3.chatgpt.site/) · [Public privacy policy](https://ec-fishing-help.neongrant3.chatgpt.site/privacy/)
- TestFlight build 1.2 (5) is available to the existing single-tester internal QA group. [TestFlight](https://appstoreconnect.apple.com/teams/75a3062a-3a6d-41d4-b807-afe6b8d10573/apps/6843752918/testflight)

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
