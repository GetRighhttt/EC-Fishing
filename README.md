# Florida Fishing

A native iPhone and Android app for finding public pier and shore fishing around Fort Walton Beach and Okaloosa Island. Pick a spot, check access rules and local conditions, and get directions to the right parking entrance.

I built Florida Fishing around a question a visitor can answer in a minute: where can I fish, and what do I need before I go? I built and tested the SwiftUI app first, then used it as the reference for the native Jetpack Compose app. Both apps use the same five-spot catalog.

## Screenshots and demos

| Android | iPhone |
| :---: | :---: |
| <img src="media/2026-12-06/android/01-explore-map.png" width="260" alt="Florida Fishing on Android showing Fort Walton Beach and the selected Island Pier on the map"> | <img src="media/2026-12-06/iphone-light/01-explore-map.png" width="260" alt="Florida Fishing on iPhone showing Fort Walton Beach and the selected Island Pier on the map"> |

- Watch the [iPhone Dark walkthrough](media/2026-12-06/videos/florida-fishing-iphone-dark.mov) to see search, weather, tides, Saved, and the parking destination at Liza Jackson Park.
- Watch the [iPhone Light walkthrough](media/2026-12-06/videos/florida-fishing-iphone-light.mov) for The Island Pier’s access and license details.
- See the [Android spot search](media/2026-12-06/android/02-spot-search.png), [tide predictions](media/2026-12-06/android/03-tide-predictions.png), and [saved details offline](media/2026-12-06/android/04-saved-details-offline.png).
- Browse the [iPhone and iPad captures](media/2026-12-06/README.md) for both appearances and the iPad compatibility check.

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
git clone https://github.com/GetRighhttt/FloridaFishing.git
cd FloridaFishing
```

- **iPhone:** Open `FloridaFishing.xcodeproj`, select the `FloridaFishing` scheme, and run on iOS 17 or later. Select a development team when running on a physical iPhone.
- **Android:** Open `Android/` in Android Studio with JDK 21 and Android SDK 37. Run the `app` configuration on Android 8.0 or later. See the [Android setup](Android/README.md).

The bundled spot catalog works offline. Live maps, conditions, and directions need an internet connection.

## Verification and engineering notes

```sh
cd Android
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

I checked both apps on physical devices, an iPhone 17 Pro and a Galaxy S21 FE. Android’s unit tests cover cancelling a forecast on retry and cancelling all three conditions requests on departure from Spot Details. The five-spot build is in development. [Product and design](docs/PRODUCT.md) · [Engineering and iPhone verification](docs/ENGINEERING.md)

Spot details cite the public park and pier operators. Live data comes from the [National Weather Service](https://www.weather.gov/documentation/services-web-api), [NOAA CO-OPS](https://tidesandcurrents.noaa.gov/web_services_info.html), and [OpenFreeMap](https://openfreemap.org/) on Android.

Questions and feedback: stefanbusiness95@gmail.com
