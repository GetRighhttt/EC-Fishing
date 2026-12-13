//
//  ParkingRoutes.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import MapKit

/// Fetches a driving estimate and walking geometry from Apple Maps.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
@MainActor
struct ParkingRoutes {
    struct Walk {
        let coordinates: [CLLocationCoordinate2D]
        let expectedTravelTime: TimeInterval
        let distance: CLLocationDistance
    }

    func walkingRoute(from parking: CLLocationCoordinate2D, to fishing: CLLocationCoordinate2D) async throws -> Walk? {
        let directions = directions(from: parking, to: fishing, transport: .walking)
        let cancel: @MainActor @Sendable () -> Void = { directions.cancel() }
        let response = try await withTaskCancellationHandler {
            try await directions.calculate()
        } onCancel: {
            Task { @MainActor in cancel() }
        }
        try Task.checkCancellation()

        return response.routes.lazy.compactMap {
            walkingPreview(for: $0, from: parking, to: fishing)
        }.first
    }

    func drivingTime(from location: CLLocationCoordinate2D, to parking: CLLocationCoordinate2D) async throws -> TimeInterval? {
        let directions = directions(from: location, to: parking, transport: .automobile)
        let cancel: @MainActor @Sendable () -> Void = { directions.cancel() }
        let estimate = try await withTaskCancellationHandler {
            try await directions.calculateETA()
        } onCancel: {
            Task { @MainActor in cancel() }
        }
        try Task.checkCancellation()
        let time = estimate.expectedTravelTime
        return time.isFinite && time >= 0 ? time : nil
    }

    /// Apple Maps may stop at a nearby road, so a preview must reach both requested endpoints.
    private func walkingPreview(
        for route: MKRoute, from parking: CLLocationCoordinate2D, to fishing: CLLocationCoordinate2D
    ) -> Walk? {
        guard route.transportType == .walking else { return nil }
        let line = route.polyline
        guard
            line.pointCount >= 2,
            route.expectedTravelTime.isFinite,
            route.expectedTravelTime > 0,
            route.distance.isFinite,
            route.distance > 0
        else {
            return nil
        }
        let points = line.points()
        let parkingOffset = points[0].distance(to: MKMapPoint(parking))
        let fishingOffset = points[line.pointCount - 1].distance(to: MKMapPoint(fishing))
        guard parkingOffset <= 50, fishingOffset <= 50 else { return nil }
        return Walk(
            coordinates: (0..<line.pointCount).map { points[$0].coordinate },
            expectedTravelTime: route.expectedTravelTime,
            distance: route.distance
        )
    }

    private func directions(
        from source: CLLocationCoordinate2D, to destination: CLLocationCoordinate2D, transport: MKDirectionsTransportType
    ) -> MKDirections {
        let request = MKDirections.Request()
        request.source = mapItem(at: source)
        request.destination = mapItem(at: destination)
        request.transportType = transport
        return MKDirections(request: request)
    }

    private func mapItem(at coordinate: CLLocationCoordinate2D) -> MKMapItem {
        if #available(iOS 26.0, *) {
            return MKMapItem(
                location: CLLocation(latitude: coordinate.latitude, longitude: coordinate.longitude), address: nil
            )
        }
        return MKMapItem(placemark: MKPlacemark(coordinate: coordinate))
    }
}
