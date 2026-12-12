//
//  ParkingPlaceSearch.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import MapKit

/// Limits Apple Maps destination lookup to places near the catalog's fishing pin.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
struct ParkingPlaceSearch {
    struct Match {
        let item: MKMapItem
        let coordinate: CLLocationCoordinate2D
        let distance: CLLocationDistance
    }

    func parkingMatch(for query: String, near fishingPin: CLLocationCoordinate2D) async throws -> Match? {
        let matches = try await nearbyMatches(for: query, near: fishingPin)
        let destination = ParkingDestination(query: query)
        return matches.first { match in
            guard match.distance >= 25, let name = match.item.name else { return false }
            return destination.matches(placeName: name, isParking: match.item.pointOfInterestCategory == .parking)
        }
    }

    func nearbyMatches(for query: String, near fishingPin: CLLocationCoordinate2D) async throws -> [Match] {
        let request = MKLocalSearch.Request()
        request.naturalLanguageQuery = query
        request.region = MKCoordinateRegion(center: fishingPin, latitudinalMeters: 3_000, longitudinalMeters: 3_000)
        if #available(iOS 18.0, macOS 15.0, *) {
            request.regionPriority = .required
        }
        let search = MKLocalSearch(request: request)
        let cancel: @MainActor @Sendable () -> Void = { search.cancel() }
        do {
            let response = try await withTaskCancellationHandler {
                try await search.start()
            } onCancel: {
                Task { @MainActor in cancel() }
            }
            try Task.checkCancellation()
            let origin = CLLocation(latitude: fishingPin.latitude, longitude: fishingPin.longitude)
            return response.mapItems.compactMap { item in
                guard let location = location(for: item) else { return nil }
                let distance = location.distance(from: origin)
                guard distance <= 1_500 else { return nil }
                return Match(item: item, coordinate: location.coordinate, distance: distance)
            }
        } catch let error as MKError where error.code == .placemarkNotFound {
            return []
        }
    }

    private func location(for item: MKMapItem) -> CLLocation? {
        if #available(iOS 26.0, macOS 26.0, *) { return item.location }
        return item.placemark.location
    }
}
