# Florida Fishing for Android

Florida Fishing is a native Kotlin and Jetpack Compose companion to the SwiftUI app. It uses the same Gulf Atlas design and the same five-spot Fort Walton Beach catalog. Explore starts on the map. Search and filters also work in the list, and saved visit details are available offline.

## Run locally

Open the `Android` directory in Android Studio. Use JDK 21 and install Android SDK 37. Run the `app` configuration on Android 8.0 or later. To build from this directory with the Android SDK and Java available, run:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The app uses MapLibre Native with [OpenFreeMap tiles](https://openfreemap.org/quick_start/). Directions send the catalog’s parking destination to Google Maps. The National Weather Service and NOAA requests use the selected public fishing spot and its listed tide station. Location permission is requested when the visitor taps the location control.

## Source layout

`data/spot` reads the bundled catalog and device preferences. `data/conditions` handles NWS and NOAA requests. Each feature maps domain models to screen state in its ViewModel. Compose owns the map camera, navigation, focus, and motion.

The JSON in `app/src/main/assets/FishingSpots.json` mirrors `FloridaFishing/Resources/FishingSpots.json`. Update both copies together when spot details change.

For app support, email [stefanbusiness95@gmail.com](mailto:stefanbusiness95@gmail.com).
