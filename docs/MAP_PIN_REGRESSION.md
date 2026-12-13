# EC Fishing map pin regression

Recorded December 13, 2026. [ExploreView.swift](../FloridaFishing/Explore/ExploreView.swift)

## Observed behavior

On the physical iPhone, tapping a Pensacola pin updated `selectedSpotDetails`, but the pin did not acquire the selected accessibility trait. The recorded camera X value also stayed unchanged. Updating the detail shelf alone does not verify map selection.

Release source `0afd919` is iOS version 1.3.1, build 8. Its map-pin action called `selectMapSpot`, which updated `selectedID` without explicitly recentering the camera. The selected ring and accessibility trait read a Boolean calculated inside the annotation closure.

The later broad cleanup changed only conditional whitespace in this part of Explore (`a6d3976`). That diff does not establish the cleanup as the cause of this behavior.

## Current fix and verification

The fix moves the pin into a `SpotPin` child with a binding to `selectedID`. The child reads selection for its ring and selected trait. `selectMapSpot` now also recenters the camera on the spot using an 8 km region. Map pins and the wide-layout result list share that action. Reduce Motion still controls animation.

A repeat-tap check found that the search for Navarre returned two spots, but the tight camera framing clipped Navarre Park's pin at the map edge. The map now adds more room around multiple search results. The wider region after a tap also leaves room for nearby pins.

On an iPhone 17 Pro running iOS 27.3, the signed `1.3.2 (9)` Release build passed the UI test that searched Navarre and switched from Navarre Park to Navarre Beach Fishing Pier and back without relaunching. The spot card and selected trait moved to each pin, and the previous pin lost its selected trait. Separate taps on Pensacola Beach Gulf Pier and M.B. Miller County Pier also verified that their pins centered and Directions opened.

On an M4 MacBook Air running macOS 27.2.1, the signed Mac Catalyst `1.0.1 (2)` archive passed the same two-spot Navarre search. Both pins and both sidebar rows were clicked without relaunching, then a pin was clicked again after using the sidebar. Screenshots and accessibility state confirmed that the map centered and the ring, sidebar highlight, and spot card followed the new selection.

## Reusable regression checks

1. Follow the normal user flow on the physical iPhone: open Explore, choose a region or search a town, and tap a visible pin. Check the shelf's spot name, the new pin's visible ring and selected accessibility trait, and the camera's center.
2. Tap several distinct pins without relaunching. Confirm each new pin gains the ring and selected trait, the previous pin loses both, the shelf changes, and the camera recenters each time.
3. Pan the map, select another pin, search another town, clear the search, and repeat selection. Check that the visible pin, shelf, and camera still agree.
4. Open spot details and directions, return to Explore, and select another pin. Repeat with Reduce Motion enabled. On a wide layout, check that list selection produces the same map selection and camera result.
5. Before rolling a refactor across repositories, run each affected app's normal user flow on the phone. A successful build, launch, or detail-shelf assertion alone is insufficient for interactive map behavior.
