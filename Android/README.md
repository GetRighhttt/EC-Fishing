# EC Fishing for Android

EC Fishing 1.3 (version code 3) covers 46 public pier and shore fishing spots across eight regions of Florida. Explore starts on the map. Browse by region, choose a town, or search for a spot. Use Access to filter for free entry and verified accessible fishing. Saved access and parking details are available offline.

Choose from five dates to see the hourly forecast. Spots with a listed tide station also show predictions for the selected date. **Plan a visit** shows conditions for an arrival time and lets you share the plan. **Water now** shows recent NOAA measurements at supported spots.

## Run locally

Open the `Android` directory in Android Studio. Use JDK 21 and install Android SDK 37. Run the `app` configuration on Android 8.0 or later. To build from this directory with the Android SDK and Java available, run:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

MapLibre displays OpenFreeMap street maps and imagery from the USGS National Map. The directions screen uses the catalog parking pin when available and asks Android’s geocoder to look up other parking destinations. Google Maps handles driving directions and Street View. EC Fishing asks for approximate location when you tap the location control. [OpenFreeMap](https://openfreemap.org/) · [USGS National Map](https://www.usgs.gov/programs/national-geospatial-program/national-map)

## Source layout

`data/spot` reads the bundled catalog and device preferences. `data/conditions` handles NWS and NOAA requests. Each feature maps domain models to screen state in its ViewModel. Compose owns the map camera, navigation, focus, and motion.

Android reads `app/src/main/assets/FishingSpots.json`. The iOS copy is `FloridaFishing/Resources/FishingSpots.json` at the repository root. Update both copies together and keep existing spot IDs stable so saved spots reopen after an upgrade. [Release history](../CHANGELOG.md)

For app support, email [stefanbusiness95@gmail.com](mailto:stefanbusiness95@gmail.com).
