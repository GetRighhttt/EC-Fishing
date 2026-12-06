# Florida Fishing App Store preparation

Stefan Bayne · December 6, 2026

## App and developer information

| Field | Draft |
| --- | --- |
| App name | Florida Fishing |
| Subtitle | Public shore fishing spots |
| Platform | iPhone |
| Version and proposed first build | 1.0 (1) |
| Proposed bundle ID | `GetRight.FloridaFishing` |
| Proposed SKU | `florida-fishing-ios` |
| Proposed copyright | 2026 Stefan Bayne |
| Primary language and category | English (U.S.), Sports |
| Developer contact | Stefan Bayne. Confirm the public support contact and use the seller name shown in App Store Connect. |
| Price and release | Proposed free download and manual release. Confirm storefronts and release settings in App Store Connect. |

Look for an existing app record before creating one. Confirm name availability, the bundle ID, team, and the next unused build number. Keep the support contact distinct from the private reviewer contact. [Required App Store Connect fields](https://developer.apple.com/help/app-store-connect/reference/app-information/required-localizable-and-editable-properties)

## Listing copy

**Description**

Find public places to fish from shore around Fort Walton Beach and Okaloosa Island.

Browse a map of public piers and shoreline spots, or search by town or spot name. See where to park, where fishing is permitted, and which confirmed piers include license coverage with admission. Spot pages link to the park or pier operator for current hours, fees, and access notices.

Save places you want to visit and open their access details offline. Check today’s local weather forecast and tide predictions where station coverage is available. Open Apple Maps when you’re ready to drive to the parking entrance.

**Promotional text**

Find a public fishing spot near your Florida stay. Check parking, pier access, and local tides before you head out.

**Keywords**

`pier,shore,saltwater,tides,okaloosa,fort walton,emerald coast,angler,park`

## Review notes draft

Florida Fishing helps visitors find shore fishing access in the Fort Walton Beach and Okaloosa Island area. No account or payment is required to use the app. Park admission, parking, and fishing licenses are handled by the responsible operators and agencies outside the app.

1. Open **Explore**, then search for **Liza Jackson Park**.
2. Open the spot to see its fishing and parking details. Scroll to **Today’s weather** and **Tide predictions**. The tide section names the Mary Esther, Santa Rosa Sound station.
3. Tap **Save**, then open **Saved** and reopen the spot.
4. Tap **Directions** to see the Liza Jackson Park entrance. **Open in Apple Maps** hands off to the Maps app.

Location permission is optional. The user can continue with town or spot search if they decline. Internet access is needed for live MapKit imagery, National Weather Service forecasts and alerts, NOAA tide predictions, and external links. The included catalog and saved details remain available offline.

The location listings are original summaries supported by linked public operator sources. Weather forecasts and alerts come from the National Weather Service. Tide predictions come from NOAA CO-OPS. Maps and driving directions use Apple services.

The attached walkthrough, `florida-fishing-iphone-dark.mov`, shows these steps on an iPhone 17 Pro running iOS 27.3 with Florida Fishing 1.0 (1).

Attach the [Dark walkthrough](../media/2026-12-06/videos/florida-fishing-iphone-dark.mov) in App Review Information and confirm the build number in the notes matches the submitted binary. The [Light walkthrough](../media/2026-12-06/videos/florida-fishing-iphone-light.mov) shows The Island Pier and its license coverage. [Apple review information guidance](https://developer.apple.com/help/app-review/before-submitting-for-review/complete-review/)

## Privacy and content rights

- Publish the privacy and support drafts at stable HTTPS URLs and link to both in the app. Put the privacy URL in App Privacy and the support URL in the iOS version metadata. Verify both links on the release build and signed-out browser. [App privacy setup](https://developer.apple.com/help/app-store-connect/manage-app-information/manage-app-privacy/) · [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/)
- Walk through the App Privacy questionnaire after checking the built app. Use the intended data inventory, which includes local bookmarks and preferences, optional map location, direct NWS and NOAA requests for public spot coordinates or station IDs, and external links. NOAA’s published privacy notice describes collection of routine connection information including IP addresses on its site. Verify API handling and the label treatment of third-party service data before selecting any claim about data collection. [App Privacy Details](https://developer.apple.com/app-store/app-privacy-details/) · [NWS privacy notice](https://www.weather.gov/privacy) · [NOAA CO-OPS privacy notice](https://tidesandcurrents.noaa.gov/privacy.html) · [Apple Maps privacy](https://www.apple.com/legal/privacy/data/en/apple-maps/)
- Document the content rights for the original icon and copy, operator facts and source links, Apple Maps, NWS weather and alerts, and NOAA CO-OPS predictions. Use the catalog source notes to support the content-rights declaration. Complete Apple’s age-rating questionnaire against the release features. [NOAA data terms](https://www.tidesandcurrents.noaa.gov/disclaimers.html) · [Apple age ratings](https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions/)
- Confirm export compliance for the actual binary. If the implementation uses only exempt encryption, such as system HTTPS, set the applicable property after review. [Apple export compliance](https://developer.apple.com/documentation/security/complying-with-encryption-export-regulations)

## Release evidence

- Sign the intended build and verify a physical iPhone install. Record the exact device and OS. Archive and validate with Xcode Organizer.
- Capture Explore in Light mode, Spot Details with nearby tides, and Saved or Explore in Dark mode. The [physical iPhone set](../media/2026-12-06/README.md) contains 20 inspected 1206 × 2622 screenshots. Five are marked as listing candidates for the iPhone with Dynamic Island medium display slot. Confirm the required slots against the final listing and retake any screen that changes. An iPhone 17 Pro Max capture at 1320 × 2868 is an accepted large-iPhone portrait size as of this plan. Use the specification for the device actually used. [Apple screenshot sizes](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications/)
- Record the first-review walkthrough on a physical iPhone. Begin before launch, search and select a spot, show access details, save and reopen it, then show the directions destination. Review the saved video, attach it, and reference it in the notes.
- Verify the current App Store Connect record, test build, selected screenshots, metadata, age rating, privacy label, and release settings before submitting. Development-signed build 1.0 (1) has a local archive and ran on an iPhone 17 Pro. Distribution validation, the remaining physical-device checks, public URLs, and uploading and selecting the release media in App Store Connect are pending. See the [device QA record](ENGINEERING.md#first-build-qa).


## Preflight record

December 6, 2026 · iPhone release only

| Item | Status |
| --- | --- |
| Listing and review copy | Complete as a draft. The review steps match the Dark walkthrough and describe the five-spot build. |
| Screenshots and walkthrough | Five 1206 × 2622 iPhone PNG candidates with no alpha. Two physical iPhone walkthroughs are saved. The iPad compatibility check is in the media index. |
| Local archive | Verified `GetRight.FloridaFishing`, iOS 27.1 SDK, version 1.0 (1), iPhone device family, bundled privacy manifest, and intended encryption flag. The archive uses development signing. App Store distribution validation remains open. |
| Public support and privacy | Both drafts are on disk with the confirmed support address. Publish both pages and add the public policy link in the app. |
| App Store Connect | Confirm the app record and name, next build number, reviewer contact, storefronts, age rating, content rights, privacy answers, and manual release setting. |
| Release scope and QA | The archive has five spots. The product plan targets 10–15 source-checked records for public release. Decide the release scope before finalizing the listing and media. The engineering QA record lists the remaining device checks. |
