# EC Fishing for Android

The local EC Fishing 1.4 build (version code 4) covers 46 public pier and shore fishing spots across eight regions of Florida. Explore starts on the map. Browse by region, choose a town, or search for a spot. Use Access to filter for free entry and verified accessible fishing. Saved access and parking details are available offline.

Choose from five dates to see the hourly forecast. Spots with a listed tide station also show predictions for the selected date. **Plan a visit** shows conditions for an arrival time and lets you share the plan. **Water now** shows recent NOAA measurements at supported spots. Refresh conditions from Spot Details and see the last check time. A 30-second interval between alert requests limits repeated refreshes.

## Run locally

Open the `Android` directory in Android Studio. Use JDK 21 and install Android SDK 37. Run the `app` configuration on Android 8.0 or later. To build from this directory with the Android SDK and Java available, run:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

MapLibre displays OpenFreeMap street maps and imagery from the USGS National Map. The directions screen uses the catalog parking pin when available and asks Android’s geocoder to look up other parking destinations. Directions shows mapped fishing access at supported spots. Google Maps handles driving times, the walk from verified parking, Nearby essentials searches, and Street View. EC Fishing asks for approximate location when you tap the location control. [OpenFreeMap](https://openfreemap.org/) · [USGS National Map](https://www.usgs.gov/programs/national-geospatial-program/national-map)

Open **Help & FAQ** from Explore for license, access, directions, offline, and conditions guidance. You can also replay the intro or report a spot correction there.

## Source layout

`data/spot` reads the bundled catalog and device preferences. `data/conditions` handles NWS and NOAA requests. Each feature maps domain models to screen state in its ViewModel. Compose owns the map camera, navigation, focus, and motion.

Android reads `FishingSpots.json` and `FishingAccess.json` from `app/src/main/assets`. The iOS copies are in `FloridaFishing/Resources` at the repository root. Update the matching files together and keep existing spot IDs stable so saved spots reopen after an upgrade. [Release history](../CHANGELOG.md)

For app support, email [stefanbusiness95@gmail.com](mailto:stefanbusiness95@gmail.com).
