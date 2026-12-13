# EC Fishing product and design

Stefan Bayne · December 6, 2026

## 1.4 planning notes

Use iPhone 1.3 (6), built from `5054efe`, as the reference for walking routes from parking, drive estimates, mapped fishing access, Nearby Essentials, and Help & FAQ. Android 1.4 shows the same catalog fishing-access lines in Directions and adds Help & FAQ and Refresh conditions. Google Maps handles driving time, the walk from verified parking, and Nearby essentials searches. Use Gradle and `adb` from the terminal and test on the connected Galaxy S21 FE. [Android device checks](ENGINEERING.md#android-14-device-check)

## 1.3 statewide update

The catalog grew from the first ten Northwest Florida spots to 34 across eight coastal regions in iPhone 1.2. Explore already has region and town browsing, statewide search, a list, and parking previews. Spot Details already has visit planning, forecasts, and NOAA water readings where stations report them.

This update adds ten public shore and pier spots in seven regions. Explore has an Access menu for free entry and accessible fishing. Both filters can be used together. Include a spot in these filters when the operator confirms the corresponding access.

On iPhone, a public spot can open from Spotlight. Saved Spot Directions in Shortcuts opens the parking preview for a spot in Saved.

Keep adding spots where the catalog is thin. Check the fishing area, public access, parking entrance, fees, license notes, and local tide station before adding a location. Keep catalog IDs stable on both platforms so existing bookmarks still open. [Changelog](../CHANGELOG.md)

## Who it is for

A visitor with a rod and a few hours should be able to choose a public place to fish without needing a boat or knowing the area. The first release covers public shore and pier access on Northwest Florida’s Gulf coast from Navarre to South Walton, including Fort Walton Beach, Okaloosa Island, Destin, and Niceville. Expand along Florida’s coastline as more areas are checked. Start with the iPhone and use the verified iOS flow as the reference if Android follows.

## First spots

| Spot | What to verify for the first build |
| --- | --- |
| The Island Pier | Gulf pier. The operator says the daily fishing pass includes a license. Resolve the Boardwalk parking destination separately from the pier marker. [Pier operator](https://theislandpier.com/) · [Okaloosa County](https://myokaloosa.com/parks/pier) |
| Ross Marler Park | Bay-side pier with an accessible fishing platform. Confirm directions use the visitor lot rather than trailer parking. [Okaloosa County](https://www.myokaloosa.com/parks/ross-marler) |
| John Beasley Park | Beach access with fishing listed by the county. Confirm the fishing area, posted restrictions, and parking entrance. [Okaloosa County](https://www.myokaloosa.com/parks/john-beasley) |
| Okaloosa Day Use Area | Bay shoreline with designated parking. The National Park Service lists an entrance fee and a separate shoreline fishing license requirement. [National Park Service](https://www.nps.gov/guis/planyourvisit/okaloosa-day-use-area.htm) |
| Fort Walton Beach Landing | New west-end fishing pier and expanded east-side visitor parking. [City reopening notice](https://www.fwb.org/m/newsflash/home/detail/760) |
| Navarre Beach Fishing Pier | Gulf pier with paid fishing admission, license included, and NOAA predictions for Navarre Beach. [Santa Rosa County](https://www.santarosa.fl.gov/249/Pier-Admission) · [NOAA prediction stations](https://tidesandcurrents.noaa.gov/stations.html?sort=1&type=Tide+Predictions) |
| Navarre Park | Public pier on Santa Rosa Sound. The county lists free admission, parking, and sunrise-to-sunset hours. [Santa Rosa County](https://www.santarosa.fl.gov/facilities/facility/details/Navarre-Park-15) · [Navarre Beach tourism office](https://visitnavarrebeach.com/fishing-in-navarre-beach/) |
| Henderson Beach State Park | Gulf shoreline fishing with a required day-use reservation. [Florida State Parks](https://www.floridastateparks.org/parks-and-trails/henderson-beach-state-park) |
| Fred Gannon Rocky Bayou State Park | Saltwater fishing along the Rocky Bayou shoreline. Use the day-use area and keep the boat ramp clear. [Florida State Parks](https://www.floridastateparks.org/parks-and-trails/fred-gannon-rocky-bayou-state-park) · [Park map and fishing guidance](https://www.floridastateparks.org/sites/default/files/media/file/fgr-brochure.pdf#page=2) |
| Thomas Pilcher Park | Free Choctawhatchee Bay fishing pier and platforms, with parking below the US 331 bridge. [Walton County](https://www.mywaltonfl.gov/facilities/facility/details/Thomas-Pilcher-Park-81) |

The expanded catalog has ten spots. Hold Liza Jackson Park until fishing pier access and visitor routing are confirmed during the city’s west-side closure. Keep its existing spot ID when it returns. [City renovation notice](https://www.fwb.org/m/NewsFlash/home/detail/858)

## Emerald Coast expansion

1. Start with Fort Walton Beach and Okaloosa Island. Make Fort Walton Beach the default map view and check the entire flow from search through arrival.
2. Add Destin next, along with bay-side spots in Shalimar or Niceville when their fishing access and parking are documented.
3. Continue along the Northwest Florida coastline from the launch catalog, then add the rest of Florida in regions. Check public access, parking, license notes, and tide station fit before adding each area. Keep the app listing tied to the areas actually published.

## Gulf Atlas

Use the approved coastal-blue direction. Light mode uses a pale blue surface, powder-blue water, and a deep blue accent. Dark mode uses navy surfaces, muted blue land, and brighter pins. Follow the system appearance by default and offer System, Light, and Dark in the app. MapKit sets the native basemap colors. Use the Gulf Atlas palette for the surrounding controls, annotations, spot cards, and launch art.

Keep the map as the first screen. Use a clear selected pin and a short spot card that users can open without leaving the map to inspect every candidate. Use native type styles with Dynamic Type. Pair color with a symbol, label, or selection outline for pin state, notices, and tide events.

## Screens and motion

| Screen | What it shows | What moves |
| --- | --- | --- |
| Launch | Wave mark and app name on the matching blue background | In the 1.1 preview, the system launch screen hands off to a single ripple across the three lines. The in-app sequence takes 1.5 seconds including the fade. Reduce Motion skips the ripple. |
| Explore | Map, town or spot search, Pier, Shore, and License covered filters, plus a list view | Use a 180 ms selection change for the pin and spot card. Keep the camera steady on pin selection. Reframe when the visitor selects a search result or taps the location control. |
| Spot details | Fishing area, parking, hours, fees, license coverage, notices, today’s weather, optional tides, and official sources | Use the native navigation transition. Once tide data arrives, a small marker can trace the curve once, inspired by the game’s playbook. Keep the times and heights readable during the animation. |
| Directions | The parking destination alongside the fishing area it serves | Use a short native transition. Open Apple Maps after the visitor confirms the parking destination. |
| Saved | Bookmarked spots and their visit details | Confirm a save with the same short timing as map selection. Keep list order stable. |

Reuse the game’s curves and pacing in SwiftUI. Reuse Crumbtrail’s location-on-request pattern, native map behavior, and Apple Maps handoff. The fishing map uses multiple fixed spots and a separate parking destination per spot. Apply Reduce Motion at the view boundary so information and actions appear immediately. [Crumbtrail iOS map](https://github.com/GetRighhttt/RecipeCompose/blob/master/iosApp/iosApp/NearbyView.swift) · [Ospreys vs Boars animation reference](/Users/stefanbayne/StudioProjects/Neon_Kotlin/shared/src/commonMain/kotlin/com/stefan/floridaclassic/ui/kickoff/KickoffAnimationExtensions.kt)

## First release behavior

- Search works by town or spot name. Location is optional and requested only after the visitor taps the location control. The map opens on Fort Walton Beach and Okaloosa Island by default.
- A spot lists where fishing is allowed, where to park, hours and fees when confirmed, whether a pier license covers the visitor, restrictions, and the date and source of the last check. Show unknown information as unknown. Confirm license coverage with the operator before using the filter.
- Saved spot details remain available offline. The native basemap, weather, tides, and external links rely on connectivity. Leave the spot usable when live data is unavailable.
- Add **Today’s weather** above tides on Spot Details. Show a short hourly forecast with sky conditions, temperature, wind direction and speed, and chance of rain. Use the spot’s local time and show when NWS issued the forecast. Put relevant active alerts in **Before you go** and link to the official alert. Keep forecasts, alerts, tides, and operator notices distinct. An empty alerts list cannot confirm safe conditions or an open pier. [National Weather Service API](https://www.weather.gov/documentation/services-web-api)
- Show tides only where a suitable NOAA station can be named. Display the station, date, local time zone, and prediction units. Keep the official source available beside the predictions. [NOAA Tides and Currents](https://tidesandcurrents.noaa.gov/web_services_info.html)
- Before publishing a spot, verify the specific fishing area and test the Apple Maps destination. Use a parking point or named lot. Use the operator’s directions link when a parking destination is still ambiguous.
- Put support, privacy, sources, and Florida license guidance within reach from the app. Use FWC links for current license and harvest rules. [FWC visitor licenses](https://myfwc.com/license/recreational/visitors/) · [FWC saltwater regulations](https://myfwc.com/fishing/saltwater/recreational/)

## Error and empty states

Write like a local angler giving someone directions. Use fishing language sparingly and tell the visitor what they can try. Keep warnings, closures, fishing restrictions, and the status of an alert check literal.

| State | Copy | Action |
| --- | --- | --- |
| No spots match the search | **No bites on this search.** Try another town or clear your filters. | Clear filters, when a filter is applied |
| Spot catalog failed | **Couldn’t load the fishing spots.** Give it another try. | Try again |
| Map failed but the catalog loaded | **The map didn’t load.** You can still pick a fishing spot from the list. | Show list |
| Couldn’t get location | **Couldn’t get a fix on your location.** Search for the town you’re fishing near. | Search by town |
| Forecast request failed | **The weather report didn’t come through.** Spot and parking details are still here. | Try again · View NWS forecast |
| Tide request failed | **Couldn’t get the tide chart.** Check the station’s predictions before you head out. | Try again · View NOAA tides |
| No suitable tide station | **No tide predictions for this spot.** | View official spot information |
| Alert request failed or expired | **Weather alert status unavailable.** Check the National Weather Service for current alerts. | View NWS alerts |
| No bookmarks yet | **Nothing in your tackle box yet.** Save a spot and its parking details for later. | Explore spots |

Defer accounts, community catches, private pins, boat and kayak launches, species predictions, and Android. The release test is a visitor choosing a spot, checking its access rules, and reaching the right parking destination in under a minute.
