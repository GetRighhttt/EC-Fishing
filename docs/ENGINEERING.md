# EC Fishing engineering and verification

Stefan Bayne · December 6, 2026

## iPhone project

Use a standalone Xcode project with SwiftUI, MapKit, and the system networking stack. Start with iOS 17 as the proposed deployment target to use the modern SwiftUI map APIs. Recheck Apple’s submission SDK and deployment requirements when preparing the actual archive. Use the device team already associated with Stefan’s developer account after confirming the bundle ID and signing in Xcode. [Apple upload requirements](https://developer.apple.com/support/upcoming-requirements/)

Use MVVM with explicit screen models. Explore owns search, filtering, selected spot, and bookmark actions. The view owns keyboard focus, map camera, and navigation presentation. Spot Details owns loading, retry, and cancellation for weather, alerts, and tide predictions. Saved reads the same catalog and bookmark store. Put each feature’s SwiftUI motion in its own animation extension file. Add Swift documentation comments to the main types and boundaries using the nearby project convention, with `- Author: Stefan Bayne` and `- Since: YYYY-MM-DD` for the actual file date.

## Data and service boundaries

| Area | Approach |
| --- | --- |
| Bundled catalog | Use our own checked records with stable spot IDs. Decode records into domain models, then map into explicit UI models. Store fishing and parking coordinates separately. Include an area identifier, town aliases, water body, access type, license coverage as covered, separate license, or unknown, source links, last verification date, and an optional NOAA station ID, display name, local time zone, and supported prediction intervals. Keep the same spot IDs as areas grow. |
| Spot sources | Use the FWC Pier Finder for discovery, then verify each entry against the managing city, county, or park. Record sources for hours, permitted areas, parking, and license coverage. The FWC layer has no published reuse terms in its item metadata. Use original summaries and individually checked facts for launch. |
| Saved | Persist spot IDs and appearance on-device. The bundled catalog supplies offline spot detail. If a saved ID is missing after a catalog update, keep the store readable and explain that the spot is unavailable. |
| Map and directions | Use the platform map and hand off to Apple Maps. Give the visitor a manual search path at launch and after denying location. Keep device location in memory while it is needed. Give each area a default map region so adding destinations does not scatter the first map view. |
| NWS weather and alerts | Look up the selected catalog spot on `/points/{latitude},{longitude}` and use its returned `forecastHourly` URL. Check active alerts at the same public point. Use an operator-verified shore access point if an offshore pin maps to a marine-only grid. Send an identifying User-Agent with the confirmed support contact. Honor cache headers and refresh the point-to-grid lookup periodically. Display forecast periods for the spot’s local day, retain the issue time, and keep missing precipitation values unknown. |
| NOAA tides | Fetch only for a spot with a verified station. Send the station ID and request dates. Use hourly predictions for the graph where NOAA supplies them. Show a high/low list when that is the only supported interval. Interpret timestamps in UTC and display the time at the spot, using America/Chicago for Fort Walton Beach and nearby launch spots. Label tides as predictions in feet relative to MLLW. Keep lookup state local to the detail screen. |
| Network recovery | Cancel conditions requests when the spot changes or the detail closes. Let weather, alerts, and tides load and fail independently. Keep spot details visible. Show a retry and an official link when live data fails. Mark cached forecasts with their issue time and validity. Keep an empty alert response distinct from an unavailable or expired alert check. |

Credit NOAA CO-OPS and link the prediction station. Live requests on December 6, 2026 returned hourly and high/low predictions for Okaloosa Island (8729547) and Mary Esther (8729572). East Pass at Destin (8729511) returned high/low only. The older Fort Walton Beach datum station (8729554) returned neither for the sample request. Use the named station that fits the spot’s water body and exposure. A nearby bay station can be a poor choice for an open Gulf pier. Leave tides unavailable until a suitable station is documented. [NOAA station selection](https://tidesandcurrents.noaa.gov/stations.html?sort=1&type=Tide+Predictions) · [NOAA predictions help](https://tidesandcurrents.noaa.gov/noaatidepredictionshelp.html) · [NOAA API](https://api.tidesandcurrents.noaa.gov/api/prod/) · [NOAA data terms](https://www.tidesandcurrents.noaa.gov/disclaimers.html)

An NWS sample point in Fort Walton Beach returned the Mobile office grid, America/Chicago, hourly temperature, wind, precipitation probability, a short forecast, and a point alert response. Confirm each launch spot individually. Treat these as shore-area forecasts and link to official beach or marine guidance when the spot calls for it. [NWS forecast API](https://www.weather.gov/documentation/services-web-api) · [NWS beach forecast guidance](https://www.weather.gov/tae/ripcurrentawareness)

For initial parking checks, distinguish the Island Pier’s Boardwalk parking, the Ross Marler visitor lot, and the signed Okaloosa Day Use Area entrance on US 98. Test each destination from both approaches when practical. [Island Pier county page](https://myokaloosa.com/parks/pier) · [Ross Marler Park](https://www.myokaloosa.com/parks/ross-marler) · [Okaloosa Day Use Area](https://www.nps.gov/guis/planyourvisit/okaloosa-day-use-area.htm)

## Build order after documentation review

1. Create the Xcode project, app icon, static launch screen, documented domain types, and source catalog. Build the Explore map and list with the first five Fort Walton Beach-area spots.
2. Add spot details, directions, bookmarking, and appearance controls. Wire optional location and verify the denied and approximate-location paths.
3. Add National Weather Service conditions and NOAA tide predictions with independent retry. Verify both palettes, Reduce Motion, VoiceOver, and Dynamic Type on the physical iPhone.
4. Verify the remaining spot entries, build a signed release candidate, and capture the App Store materials from that build.

## Physical-device verification

Record the device model, OS, version and build, date, expected result, and observed result. Use the physical iPhone when available. Mark unrun checks as pending.

| Check | Pass condition |
| --- | --- |
| Launch and theme | Static launch hands off without a blank flash. System, Light, and Dark cover the map and every screen. Relaunch keeps the chosen mode. |
| Search and selection | Search Fort Walton Beach, Okaloosa Island, Navarre, Destin, Niceville, and Santa Rosa Beach. The map frames the filtered results when you return from the list, and clearing search restores the regional view. |
| Optional location | Decline the prompt and keep browsing. Test approximate location and unavailable location states. |
| Access and navigation | Check both license-covered piers, Henderson Beach’s required day-use reservation, and visitor parking at the new sites. Confirm Apple Maps resolves each published parking destination. Okaloosa Day Use Area and Thomas Pilcher Park use checked access coordinates because the street addresses resolve to highway segments. |
| Saved and offline | Save a spot, relaunch, go offline, and read the spot’s access details. Removing it updates both tabs. |
| Weather and alerts | Check the next hours against the NWS point forecast. Verify Central Time and missing rain values. Exercise an active alert, an empty response, a failed request, and expired cached data. Check that an alert failure never reads like an all-clear. |
| Tides | Confirm named station and Central Time against NOAA, including a device set to Eastern Time. Verify the high/low-only view without an hourly curve. Lose connectivity, confirm the rest of the page still works, then recover through retry. |
| Accessibility | Increase Dynamic Type, navigate by VoiceOver, and turn on Reduce Motion. Filters and map alternatives remain usable, and the save action gives an accessible confirmation. |
| Release build | Archive and validate using the intended team. Capture and inspect listing screenshots and the review walkthrough. |

The app needs location permission only for recentering on the visitor. Audit the release for network requests and the manifest. Confirm applicable required-reason APIs, the App Privacy answers, and the published policy against the code that ships.

## First build QA

December 6, 2026 · iPhone 17 Pro running iOS 27.3 · Florida Fishing 1.0 (1), before the EC Fishing rename

- Built the Release configuration with Xcode 27.1, installed it on the physical iPhone, and launched it. Captured and inspected the native Explore screen in Light and Dark. The map loaded, displayed the five catalog pins, and showed the selected spot.
- Ran the app’s catalog and network decoders against the bundled records and live services. All five spots returned hourly NWS forecasts. Point alerts decoded, including empty results. Both assigned stations returned hourly and high/low tide predictions. The Destin sample verified a high/low-only station.
- Created a local Release archive. App Store distribution validation and upload remain pending. The installed build uses development signing.
- Still to verify on the physical release candidate: each parking route in Apple Maps, offline use, denied and approximate location, an alert failure, Dynamic Type, VoiceOver, and Reduce Motion.

The [December 6 capture set](../media/2026-12-06/README.md) records both appearances on the physical iPhone, including search, filtering, live conditions, save and reopen, and the parking destination preview. The videos also show the splash handoff. The iPad Pro simulator check covered the iPhone compatibility window and a native-width Light and Dark preview. The first release stays iPhone-only.

## TestFlight device QA

December 6, 2026 · iPhone 17 Pro running iOS 27.3 · EC Fishing 1.0 (3)

- Confirmed the internal install in App Store Connect and opened the distributed build from TestFlight on the paired iPhone.
- Passed the Dark walkthrough on the distributed build. The test filtered for piers, searched for Navarre Beach, opened the parking details, saved and reopened the spot, and opened the directions preview. The live conditions displayed an NWS advisory and hourly forecast and the named NOAA Navarre tide prediction.
- With Airplane Mode on and Wi-Fi off, the app opened The Island Pier from Saved after a cold launch and displayed its Boardwalk visitor parking preview. Xcode lost its connection during network restoration. A separate device check confirmed that Airplane Mode was off and Wi-Fi was on again.

## iPhone 1.1 preview checks

December 6, 2026 · iPhone 17 Pro · EC Fishing 1.1 (4), local device build

- Checked the statewide map, region selection, the Jacksonville parking preview, and weather and tides across five dates. Verified Look Around with and without coverage. Checked separate parking and fishing pins in the satellite view.
- Built and launched the updated splash on an iPhone 17 Pro and a Galaxy S21 FE. Reviewed rendered frames from the iOS ripple and ran the Android unit tests.

## iPhone 1.1 release checks

December 6, 2026 · EC Fishing 1.1 (4) · iPhone 17 Pro running iOS 27.3

The walkthrough and signed export use commit `11f61fd` plus the three catalog corrections below. The later workspace changes to request recovery and partial tide results need their own build and verification before they ship.

- The release walkthrough opened Explore, searched for Navarre Beach Fishing Pier, showed access details, saved the spot, changed the forecast date, displayed the NOAA tide chart, and reopened the pier from Saved. The exported clip ends at the parking preview. A separate physical-device check showed both pins at Thomas Pilcher Park and an approximate parking pin at Jacksonville Beach Fishing Pier, then opened Apple Maps. [Release walkthrough](../media/2026-12-06/ec-fishing-1.1-4/ec-fishing-1.1-walkthrough.mp4)
- With Airplane Mode on and Wi-Fi off, relaunched the app, reopened The Island Pier from Saved, and reached **Boardwalk visitor parking**. Xcode disconnected during network restoration. A separate device check confirmed Airplane Mode was off and Wi-Fi was back on.
- Upgraded a locally built 1.0 (3) to 1.1 (4) on an isolated iPad Pro 13-inch simulator running iPadOS 27.0. Dark appearance and The Island Pier bookmark carried over. Reopened the saved spot and reached its parking preview in the iPhone compatibility window. An update from the App Store build on a physical device remains pending.
- Checked the 24 new parking queries with MapKit. Twenty-one returned a result within 2 km of the fishing pin. The initial results for Fort Pickens and East Slough pointed away from the intended lots, and Adams Beach returned no result. The bundled catalog now uses coordinates for the Fort Pickens fishing pier lot, the East Slough lot, and the Adams Beach access. MapKit driving routes ended within 25 m of the checked points. The other locations had a lookup check without on-site entrance verification. [Fort Pickens lot](https://www.nps.gov/planyourvisit/event-details.htm?id=A9559DFC-C0DC-02D2-50C3F82835A58939) · [East Slough park map](https://www.floridastateparks.org/sites/default/files/media/file/stg-brochure.pdf) · [FWC ramp inventory](https://gis.myfwc.com/mapping/rest/services/Open_Data/FWC_Florida_Boat_Ramp_Inventory/MapServer/4)

## Android 1.3 device check

December 8, 2026 · Galaxy S21 FE running Android 16 · EC Fishing 1.3 (version code 3)

- Installed the existing debug APK over 1.2 (version code 2) with `adb install -r`. Confirmed that the APK’s 46-spot catalog matched the source and that a cold launch reached Explore with Access, List, and Saved visible.
- Check that saved spots and appearance carried over, then test directions and conditions on the phone.

## Android 1.4 device check

December 8, 2026 · Galaxy S21 FE running Android 16 · EC Fishing 1.4 (version code 4)

- Built the debug APK, ran 11 unit tests, and ran Android lint. Installed over the existing app with `adb install -r` and confirmed a cold launch.
- Opened Help & FAQ and expanded the license answer. Opened Nearby essentials at Venice Fishing Pier and confirmed all three search links. Spot Details showed Refresh conditions and the last check in the spot’s local time.
- Viewed the fishing deck overlay and source links at Venice Fishing Pier. Android’s geocoder put the approximate parking pin on the pier. The app offered written parking details and withheld the walking route for that pin.
- Opened the walking route from the verified parking pin at Thomas Pilcher Park and confirmed the handoff to Google Maps.
