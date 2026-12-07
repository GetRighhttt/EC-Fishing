# EC Fishing 1.1 iPhone QA screenshots

December 6, 2026 · iPhone 17 Pro · iOS 27.3 · EC Fishing 1.1 (4)

The 17 full-resolution PNGs came from an isolated device build of commit `5973664` with the local fishing catalog corrections.

| Screen | Light | Dark |
| --- | --- | --- |
| Intro · Find a place to fish | [Light](light/18-intro-find-a-spot.png) | [Dark](dark/18-intro-find-a-spot.png) |
| Intro · Check the conditions | [Light](light/19-intro-conditions.png) | [Dark](dark/19-intro-conditions.png) |
| Intro · Plan your visit | [Light](light/20-intro-plan-your-visit.png) | [Dark](dark/20-intro-plan-your-visit.png) |
| Help replay prompt | [Light](light/21-replay-intro.png) | [Dark](dark/21-replay-intro.png) |
| Pensacola Beach list with corrected Fort Pickens parking | [Light](light/05-town-filtered-list.png) | [Dark](dark/05-town-filtered-list.png) |
| Look Around at The Island Pier | | [Dark](dark/10-look-around.png) |
| Navarre Beach tide predictions | [Light](light/13-tide-chart.png) | |
| Tampa Bay map | | [Dark](dark/15-tampa-bay.png) |
| Tampa Bay Shore filter with no matches | | [Dark](dark/16-shore-fishing-filter.png) |
| Official spot and parking sources | | [Dark](dark/17-official-sources.png) |
| Conditions loading | | [Dark](dark/22-conditions-loading.png) |
| Alert failure and retry | | [Dark](dark/23-alerts-retry.png) |

## QA results

- Finished the intro in Dark and verified it stayed dismissed after relaunch. Help replay returned to the same search, and Back and Close worked.
- Verified Skip, swipe navigation, and finishing a replay in Light.
- Verified the Tampa Bay map, recovery from the empty Shore filter, the corrected Fort Pickens parking description in both appearances, and Look Around at The Island Pier.
- Selected tomorrow’s conditions at Navarre Beach Fishing Pier, saw the NOAA tide chart, and opened Directions from Saved. Verified the fishing pin and Apple Maps link.
- Verified the official information and Florida fishing license links in Dark.
- The test build delayed conditions and simulated a connection error on the first alert request. Verified the loading bubbles, the unavailable message, the official NWS link, and recovery after tapping Try again.
- Five tests passed in the first run before iOS stopped authorizing UI actions. The three interrupted tests and a fresh Dark Fort Pickens capture passed in the follow-up run.
