import MapKit

/// Keeps the map coordinate and driving destination separate in the UI.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotUIModel: Identifiable, Hashable {
    let id: String
    let name: String
    let town: String
    let access: FishingSpot.Access
    let accessTitle: String
    let latitude: Double
    let longitude: Double
    let parking: String
    let directionsQuery: String
    let fees: String
    let hours: String
    let license: String
    let licenseCovered: Bool
    let accessNote: String
    let sources: [URL]
    let checkedOn: String
    let tideStation: FishingSpot.TideStation?

    init(spot: FishingSpot) {
        id = spot.id
        name = spot.name
        town = spot.town
        access = spot.access
        accessTitle = spot.access.title
        latitude = spot.coordinate.latitude
        longitude = spot.coordinate.longitude
        parking = spot.parking
        directionsQuery = spot.directionsQuery
        fees = spot.fees
        hours = spot.hours
        license = spot.license
        licenseCovered = spot.licenseCovered
        accessNote = spot.accessNote
        sources = spot.sources
        checkedOn = spot.checkedOn
        tideStation = spot.tideStation
    }

    var coordinate: CLLocationCoordinate2D {
        .init(latitude: latitude, longitude: longitude)
    }

    var directionsURL: URL? {
        var url = URLComponents()
        url.scheme = "https"
        url.host = "maps.apple.com"
        url.path = "/"
        url.queryItems = [.init(name: "daddr", value: directionsQuery), .init(name: "dirflg", value: "d")]
        return url.url
    }

    static func == (lhs: Self, rhs: Self) -> Bool { lhs.id == rhs.id }
    func hash(into hasher: inout Hasher) { hasher.combine(id) }
}
