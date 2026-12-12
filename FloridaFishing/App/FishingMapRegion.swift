//
//  FishingMapRegion.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import MapKit

/// Fits fishing and parking pins with padding for the screen that shows them.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
enum FishingMapRegion {
    static func fitting(
        _ coordinates: [CLLocationCoordinate2D], minimumSpan: Double, padding: Double
    ) -> MKCoordinateRegion? {
        guard let first = coordinates.first else { return nil }
        var south = first.latitude
        var north = first.latitude
        var west = first.longitude
        var east = first.longitude

        for coordinate in coordinates.dropFirst() {
            south = min(south, coordinate.latitude)
            north = max(north, coordinate.latitude)
            west = min(west, coordinate.longitude)
            east = max(east, coordinate.longitude)
        }

        return MKCoordinateRegion(
            center: .init(latitude: (south + north) / 2, longitude: (west + east) / 2),
            span: .init(
                latitudeDelta: max(minimumSpan, (north - south) * padding),
                longitudeDelta: max(minimumSpan, (east - west) * padding)
            )
        )
    }
}
