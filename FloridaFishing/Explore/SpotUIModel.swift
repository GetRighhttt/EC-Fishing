//
//  SpotUIModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import MapKit

/// Keeps the map coordinate and driving destination separate in the UI.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotUIModel: Identifiable, Hashable {
    let id: String
    let name: String
    let town: String
    let region: FishingSpot.Region
    let access: FishingSpot.Access
    let accessTitle: String
    let latitude: Double
    let longitude: Double
    let parking: String
    let directionsQuery: String
    let parkingCoordinate: FishingSpot.Coordinate?
    let fees: String
    let hasFreeEntry: Bool
    let hasAccessibleFishingArea: Bool
    let hours: String
    let license: String
    let licenseCovered: Bool
    let accessNote: String
    let sources: [URL]
    let checkedOn: String
    let tideStation: FishingSpot.TideStation?
    let waterStation: WaterObservationStation?

    init(spot: FishingSpot) {
        id = spot.id
        name = spot.name
        town = spot.town
        region = spot.region
        access = spot.access
        accessTitle = spot.access.title
        latitude = spot.coordinate.latitude
        longitude = spot.coordinate.longitude
        parking = spot.parking
        directionsQuery = spot.directionsQuery
        parkingCoordinate = spot.parkingCoordinate
        fees = spot.fees
        hasFreeEntry = spot.hasFreeEntry
        hasAccessibleFishingArea = spot.hasAccessibleFishingArea
        hours = spot.hours
        license = spot.license
        licenseCovered = spot.licenseCovered
        accessNote = spot.accessNote
        sources = spot.sources
        checkedOn = spot.checkedOn
        tideStation = spot.tideStation
        waterStation = spot.waterStation
    }

    var coordinate: CLLocationCoordinate2D {
        .init(latitude: latitude, longitude: longitude)
    }

    var directionsURL: URL? {
        var url = URLComponents()
        url.scheme = "https"
        url.host = "maps.apple.com"
        url.path = "/"
        let destination = parkingCoordinate.map { "\($0.latitude),\($0.longitude)" } ?? directionsQuery
        url.queryItems = [.init(name: "daddr", value: destination), .init(name: "dirflg", value: "d")]
        return url.url
    }

    static func == (lhs: Self, rhs: Self) -> Bool { lhs.id == rhs.id }
    func hash(into hasher: inout Hasher) { hasher.combine(id) }
}
