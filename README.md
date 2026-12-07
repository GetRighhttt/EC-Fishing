# EC Fishing

A native app for finding public pier and shore fishing in Florida. Pick a spot, check access rules and local conditions, and get directions to its parking area.

- iPhone 1.0 is live and covers ten Northwest Florida spots from Navarre to South Walton. [View on the U.S. App Store](https://apps.apple.com/us/app/ec-fishing/id6843752918)
- iPhone 1.2 (5) is the release candidate in TestFlight and App Store Connect. It expands the catalog to 34 spots along the Gulf coast, through the Keys, and up the Atlantic coast to Jacksonville. [Release status](docs/RELEASES.md)
- Android 1.2 (version code 2) uses the same 34-spot catalog as iPhone 1.2. The local build includes the five-day conditions calendar, visit planning, and NOAA water readings. [Android setup](Android/README.md)

## Screenshots and demos

### iPhone 1.2 screenshots

| Explore Florida’s coast | Plan a visit | Parking and fishing pins |
| :---: | :---: | :---: |
| <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/01-florida-coast.png" width="220" alt="Explore map showing all 34 fishing spots along Florida’s coast"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/02-plan-a-visit.png" width="220" alt="Visit plan for M.B. Miller County Pier with an arrival time, weather, tides, and parking details"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/03-parking-and-fishing-pins.png" width="220" alt="Satellite directions to Thomas Pilcher Park with separate pins for parking and fishing"> |

| Five-day conditions | Tide predictions | Saved spots |
| :---: | :---: | :---: |
| <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/04-five-day-conditions.png" width="220" alt="Five-day conditions calendar and hourly weather on iPhone"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/06-tide-predictions.png" width="220" alt="NOAA tide predictions for Navarre Beach with a chart and high and low tide times"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/10-saved-spots.png" width="220" alt="Saved spots list with The Island Pier and Navarre Beach Fishing Pier"> |

[Full iPhone 1.2 App Store screenshot set](media/2026-12-06/ec-fishing-1.2-5/README.md)

### Earlier captures and demos

- Watch the [iPhone 1.0 walkthrough](media/2026-12-06/ec-fishing-1.0-3/ec-fishing-northwest-walkthrough.mov) to see search, weather, tides, Saved, and the parking preview at Navarre Beach Fishing Pier.
- See the [Android Explore map](media/2026-12-06/android/01-explore-map.png), [spot search](media/2026-12-06/android/02-spot-search.png), [tide predictions](media/2026-12-06/android/03-tide-predictions.png), and [saved details offline](media/2026-12-06/android/04-saved-details-offline.png).
- Browse the [iPhone 1.0 screenshots](media/2026-12-06/ec-fishing-1.0-3/README.md) for both appearances or the [early device captures](media/2026-12-06/README.md) for the iPad compatibility check.

## What you can do

- Explore public fishing spots on a map or in a list. Search by town or spot name and filter for **Pier**, **Shore**, or **License covered**. Location access is optional.
- Check parking, hours, fees, license coverage, and access restrictions before leaving. Each spot links to the park or pier operator.
- See today’s hourly weather and active alerts from the National Weather Service. Check NOAA tide predictions where a suitable station is available. Conditions use the spot’s local time.
- Save spots and reopen their visit details offline. Open parking directions in Apple Maps on iPhone or Google Maps on Android.
- Follow the system appearance or choose Light or Dark in the app.

### What’s new in 1.2

- Browse by region or narrow Explore to a town.
- Pick a date to check up to five days of hourly weather and tide predictions where data is available.
- Switch between the standard map and imagery. The directions preview shows separate fishing and parking pins where parking can be located. iPhone supports Look Around at some spots. Android can open Street View in Google Maps where Google has imagery.
- Choose an arrival time and share a visit plan with available weather, tides, parking, and access details.
- Check recent NOAA water level, temperature, and salinity readings where stations report them.
- Take the intro on first launch or replay it from Help in Explore.

## Architecture and technology

I built and tested the SwiftUI app first, then used it as the reference for the Jetpack Compose app. Both apps use MVVM with platform-specific views and ViewModels. The ViewModels own search, bookmarks, and requests for spot conditions. Views own navigation, focus, the map camera, and animation. The bundled catalogs supply visit details while weather, alerts, and tides load independently. Android cancels active conditions requests when Spot Details closes and replaces an existing request when the visitor retries.

| Area | iPhone | Android |
| --- | --- | --- |
| UI | SwiftUI and Observation | Jetpack Compose, Material 3, ViewModel, and StateFlow |
| Maps and location | MapKit and Core Location. Directions open Apple Maps. | MapLibre Native with OpenFreeMap and USGS imagery. Android looks up parking addresses. Directions and Street View open in Google Maps. |
| Networking | URLSession | OkHttp and Kotlin coroutines |
| On-device data | Bundled catalog and UserDefaults | Bundled catalog and SharedPreferences |

```text
FloridaFishing/           Swift source, resources, and bundled catalog
FloridaFishing.xcodeproj  Xcode project and shared scheme
Android/                  Kotlin and Compose app with its Gradle wrapper
docs/                     Product, engineering, and release notes
media/                    Screenshots and walkthroughs
```

## Run locally

```sh
git clone https://github.com/GetRighhttt/EC-Fishing.git
cd EC-Fishing
```

- **iPhone:** Open `FloridaFishing.xcodeproj`, select the `FloridaFishing` scheme, and run on iOS 17 or later. Select a development team when running on a physical iPhone.
- **Android:** Open `Android/` in Android Studio with JDK 21 and Android SDK 37. Run the `app` configuration on Android 8.0 or later. See the [Android setup](Android/README.md).

The bundled spot catalog works offline. Live maps, conditions, and directions need an internet connection.

## Verification and engineering notes

```sh
cd Android
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

On an iPhone 17 Pro, I verified that a saved spot and Dark appearance carried over from App Store 1.0 (3) to TestFlight 1.2 (5). The 1.2 device tests also covered planning a visit, reading NOAA measurements, checking tides, and opening the directions preview. [iPhone release checks](docs/APP_STORE.md#iphone-12-update)

The original Android build ran on a Galaxy S21 FE. Android’s conditions tests cover request cancellation, local dates during a clock change, and the freshness of NOAA measurements. [Engineering and device verification](docs/ENGINEERING.md)

## Documentation and releases

- [Changelog](CHANGELOG.md) records what shipped in 1.0 and what’s in the 1.2 release candidate.
- [Release guide](docs/RELEASES.md) covers version numbers, TestFlight, App Store updates, and GitHub releases.
- [Project docs](docs/README.md) link to product decisions, App Store materials, support, and privacy.

Spot details cite the public park and pier operators. Live data comes from the [National Weather Service](https://www.weather.gov/documentation/services-web-api), [NOAA CO-OPS](https://tidesandcurrents.noaa.gov/web_services_info.html), and [OpenFreeMap](https://openfreemap.org/) on Android.

For questions or feedback, see the [support page](https://ec-fishing-help.neongrant3.chatgpt.site/) or email [stefanbusiness95@gmail.com](mailto:stefanbusiness95@gmail.com).
