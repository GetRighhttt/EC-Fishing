# EC Fishing

![Angler looking across a Florida fishing pier at sunrise](media/2026-12-06/ec-fishing-1.2-5/ec-fishing-angler-header-5244x2950.png)

Find a public pier or shoreline to fish from along Florida's Gulf and Atlantic coasts, including the Keys. Check where to park, what access rules apply, and what the weather and tides look like before you leave.

- **iPhone and iPad:** Version 1.3.2 (9) is Ready for Distribution in App Store Connect and includes the map-pin fix. Browse 46 spots across eight coastal regions. On iPad, wide windows put the map beside the spot list. [App Store listing](https://apps.apple.com/us/app/ec-fishing/id6843752918) · [Release guide](docs/RELEASES.md)
- **Mac:** Version 1.0 (1) is live, and 1.0.1 (2) is the map-pin fix candidate. The Mac Catalyst app supports macOS 14 or later and puts the map and spot list side by side.
- **Android:** The local build is 1.4 (4). Build the native Jetpack Compose app from source. See [Android setup](Android/README.md).

## Screenshots and demos

### iPhone 1.2 screenshots

| Explore Florida’s coast | Plan a visit | Parking and fishing pins |
| :---: | :---: | :---: |
| <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/01-florida-coast.png" width="220" alt="Explore map showing all 34 fishing spots along Florida’s coast"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/02-plan-a-visit.png" width="220" alt="Visit plan for M.B. Miller County Pier with an arrival time, weather, tides, and parking details"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/03-parking-and-fishing-pins.png" width="220" alt="Satellite directions to Thomas Pilcher Park with separate pins for parking and fishing"> |

| Five-day conditions | Tide predictions | Saved spots |
| :---: | :---: | :---: |
| <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/04-five-day-conditions.png" width="220" alt="Five-day conditions calendar and hourly weather on iPhone"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/06-tide-predictions.png" width="220" alt="NOAA tide predictions for Navarre Beach with a chart and high and low tide times"> | <img src="media/2026-12-06/ec-fishing-1.2-5/app-store/10-saved-spots.png" width="220" alt="Saved spots list with The Island Pier and Navarre Beach Fishing Pier"> |

[Full iPhone 1.2 App Store screenshot set](media/2026-12-06/ec-fishing-1.2-5/README.md)

### Mac 1.0 preview

| Explore | Spot details | Parking and walk |
| :---: | :---: | :---: |
| <img src="media/2026-12-09/ec-fishing-mac-1.0-1/01-explore.png" width="300" alt="EC Fishing for Mac with the map and spot list side by side"> | <img src="media/2026-12-09/ec-fishing-mac-1.0-1/02-spot-details.png" width="300" alt="Fishing spot access and visit details on Mac"> | <img src="media/2026-12-09/ec-fishing-mac-1.0-1/03-parking-and-walk.png" width="300" alt="Parking and walking preview on Mac"> |

### Earlier captures and demos

- Watch the [iPhone 1.0 walkthrough](media/2026-12-06/ec-fishing-1.0-3/ec-fishing-northwest-walkthrough.mov) to see search, weather, tides, Saved, and the parking preview at Navarre Beach Fishing Pier.
- See the [Android Explore map](media/2026-12-06/android/01-explore-map.png), [spot search](media/2026-12-06/android/02-spot-search.png), [tide predictions](media/2026-12-06/android/03-tide-predictions.png), and [saved details offline](media/2026-12-06/android/04-saved-details-offline.png).
- Browse the [iPhone 1.0 screenshots](media/2026-12-06/ec-fishing-1.0-3/README.md) for both appearances or the [early device captures](media/2026-12-06/README.md) for the iPad compatibility check.

## What you can do

- Browse the map or list by region or town, or search by spot name. Filter for piers, shore access, free entry, verified accessible fishing, or piers with confirmed license coverage. Location access is optional.
- Check hours, fees, parking, and access restrictions. Spot details link to the park or pier operator. Some spots show mapped fishing areas and restrictions.
- Preview the walk from verified parking. Find nearby restrooms, parking, or bait shops. Open Apple Maps or Google Maps for directions.
- Pick an arrival time and share a visit plan. Check up to five days of hourly weather and tides where data is available, plus recent NOAA water readings at supported stations. Refresh conditions from Spot Details and see when the app last checked.
- Save spots and reopen their visit details offline. On iPhone, find spots in Spotlight or open parking for a saved spot from Shortcuts. Open Help & FAQ from Explore for visit guidance or to replay the intro.

## Architecture and technology

ViewModel-owned asynchronous actions use the GetRight `Task.scoped` pattern. A `ViewModelTaskScope` tracks tasks and cancels outstanding work during explicit cleanup or when released. Result callbacks run on the main actor, keep weak ViewModel captures visible, and skip cancellation. SwiftUI tasks continue to own work driven by the view lifecycle.

I built and tested the SwiftUI app first, then used it as the reference for the Jetpack Compose app. Both apps use MVVM with platform-specific views and ViewModels. The ViewModels own search, bookmarks, and requests for spot conditions. Views own navigation, focus, the map camera, and animation. The bundled catalogs supply visit details while weather, alerts, and tides load independently. Android cancels active conditions requests when Spot Details closes and replaces an existing request when the visitor retries.

| Area | iPhone, iPad, and Mac | Android |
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

- **iPhone and iPad:** Open `FloridaFishing.xcodeproj`, select the `FloridaFishing` scheme, and run on iOS or iPadOS 17 or later. Select a development team when running on a physical device.
- **Mac:** Open `FloridaFishing.xcodeproj`, select the `FloridaFishing` scheme and **My Mac (Mac Catalyst)**, and run on macOS 14 or later.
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

- [Changelog](CHANGELOG.md) separates App Store releases from preview and local builds.
- [Release guide](docs/RELEASES.md) covers version numbers, TestFlight, App Store updates, and GitHub releases.
- [Project docs](docs/README.md) link to product decisions, App Store materials, support, and privacy.

Spot details cite the public park and pier operators. Live data comes from the [National Weather Service](https://www.weather.gov/documentation/services-web-api), [NOAA CO-OPS](https://tidesandcurrents.noaa.gov/web_services_info.html), and [OpenFreeMap](https://openfreemap.org/) on Android.

For questions or feedback, see the [support page](https://ec-fishing-help.neongrant3.chatgpt.site/) or email [stefanbusiness95@gmail.com](mailto:stefanbusiness95@gmail.com).
