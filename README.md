# EC Fishing

A native app for finding public pier and shore fishing in Florida. Pick a spot, check access rules and local conditions, and get directions to its parking entrance. EC Fishing 1.0 is live for iPhone with ten Northwest Florida spots from Navarre to South Walton. [View on the U.S. App Store](https://apps.apple.com/us/app/ec-fishing/id6843752918)

I built and tested the SwiftUI app first, then used it as the reference for the native Jetpack Compose app. The iPhone 1.1 preview expands the catalog to 34 spots along Florida’s coast. The Android development app covers five Fort Walton Beach-area spots.

## Screenshots and demos

### iPhone 1.1

| Explore Florida’s coast | Parking and fishing pins | Five-day conditions |
| :---: | :---: | :---: |
| <img src="media/2026-12-06/ec-fishing-1.1-4/light/02-florida-coast.png" width="220" alt="Explore map showing all 34 fishing spots along Florida’s coast"> | <img src="media/2026-12-06/ec-fishing-1.1-4/light/08-parking-and-fishing-pins.png" width="220" alt="Satellite directions to Thomas Pilcher Park with separate pins for parking and fishing"> | <img src="media/2026-12-06/ec-fishing-1.1-4/dark/11-five-day-conditions.png" width="220" alt="Five-day conditions calendar and hourly weather on iPhone"> |

| Look Around | Tide predictions | Saved spots |
| :---: | :---: | :---: |
| <img src="media/2026-12-06/ec-fishing-1.1-4/light/10-look-around.png" width="220" alt="Look Around preview near parking for The Island Pier"> | <img src="media/2026-12-06/ec-fishing-1.1-4/dark/13-tide-chart.png" width="220" alt="NOAA tide predictions for Navarre Beach with a chart and high and low tide times"> | <img src="media/2026-12-06/ec-fishing-1.1-4/light/14-saved-spots.png" width="220" alt="Saved spots list with The Island Pier and Navarre Beach Fishing Pier"> |

[Full iPhone 1.1 gallery and App Store screenshot picks](media/2026-12-06/ec-fishing-1.1-4/README.md)

### Earlier captures and demos

- Watch the [iPhone 1.0 walkthrough](media/2026-12-06/ec-fishing-1.0-3/ec-fishing-northwest-walkthrough.mov) to see search, weather, tides, Saved, and the parking preview at Navarre Beach Fishing Pier.
- See the [Android Explore map](media/2026-12-06/android/01-explore-map.png), [spot search](media/2026-12-06/android/02-spot-search.png), [tide predictions](media/2026-12-06/android/03-tide-predictions.png), and [saved details offline](media/2026-12-06/android/04-saved-details-offline.png).
- Browse the [iPhone 1.0 screenshots](media/2026-12-06/ec-fishing-1.0-3/README.md) for both appearances or the [early device captures](media/2026-12-06/README.md) for the iPad compatibility check.

## Features

- Explore public fishing spots on a map or in a list. Search by town or spot name and filter for **Pier**, **Shore**, or **License covered**. Location access is optional.
- Check parking, hours, fees, license coverage, and access restrictions before leaving. Each spot links to the park or pier operator.
- See today’s hourly weather and active alerts from the National Weather Service. Check NOAA tide predictions where a suitable station is available. Conditions use the spot’s local time.
- Save spots and reopen their visit details offline. The directions preview separates the parking destination from the fishing area.
- Follow the system appearance or choose Light or Dark in the app.

## Architecture and technology

Both apps use MVVM with platform-specific views and ViewModels. The ViewModels own search, bookmarks, and requests for spot conditions. Views own navigation, focus, the map camera, and animation. The bundled catalog supplies visit details while weather, alerts, and tides load independently. Android cancels active conditions requests when Spot Details closes and replaces an existing request when the visitor retries.

| Area | iPhone | Android |
| --- | --- | --- |
| UI | SwiftUI and Observation | Jetpack Compose, Material 3, ViewModel, and StateFlow |
| Maps and location | MapKit and Core Location. Directions open Apple Maps. | MapLibre Native with OpenFreeMap, Android location services, and a Google Maps directions link. |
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

I checked both apps on physical devices, an iPhone 17 Pro and a Galaxy S21 FE. Android’s unit tests cover cancelling a forecast on retry and cancelling all three conditions requests on departure from Spot Details. [Engineering and device verification](docs/ENGINEERING.md)

## Documentation and releases

- [Changelog](CHANGELOG.md) records what shipped in 1.0 and what’s in the 1.1 preview.
- [Release guide](docs/RELEASES.md) covers version numbers, TestFlight, App Store updates, and GitHub releases.
- [Project docs](docs/README.md) link to product decisions, App Store materials, support, and privacy.

Spot details cite the public park and pier operators. Live data comes from the [National Weather Service](https://www.weather.gov/documentation/services-web-api), [NOAA CO-OPS](https://tidesandcurrents.noaa.gov/web_services_info.html), and [OpenFreeMap](https://openfreemap.org/) on Android.

Questions and feedback: stefanbusiness95@gmail.com
