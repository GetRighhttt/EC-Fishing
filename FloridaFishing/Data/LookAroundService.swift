//
//  LookAroundService.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import MapKit

/// Looks for street-level imagery near parking before trying the fishing pin.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
struct LookAroundService {
    struct Preview {
        enum Area {
            case parking
            case fishingSpot
        }

        let scene: MKLookAroundScene
        let area: Area
    }

    func preview(
        for coordinate: CLLocationCoordinate2D,
        parkingCoordinate: CLLocationCoordinate2D?,
        parkingQuery: String
    ) async throws -> Preview? {
        var parkingError: (any Error)?
        do {
            let parking = try await parkingRequest(
                coordinate: parkingCoordinate, query: parkingQuery, near: coordinate
            )
            if let parking, let scene = try await loadScene(parking) {
                return Preview(scene: scene, area: .parking)
            }
        } catch {
            try Task.checkCancellation()
            parkingError = error
        }

        try Task.checkCancellation()
        if let scene = try await loadScene(MKLookAroundSceneRequest(coordinate: coordinate)) {
            return Preview(scene: scene, area: .fishingSpot)
        }
        if let parkingError { throw parkingError }
        return nil
    }

    private func parkingRequest(
        coordinate: CLLocationCoordinate2D?, query: String, near fishingPin: CLLocationCoordinate2D
    ) async throws -> MKLookAroundSceneRequest? {
        if let coordinate { return MKLookAroundSceneRequest(coordinate: coordinate) }
        let nearby = try await ParkingPlaceSearch().nearbyMatches(for: query, near: fishingPin)
        return nearby.first.map { MKLookAroundSceneRequest(mapItem: $0.item) }
    }

    private func loadScene(_ request: MKLookAroundSceneRequest) async throws -> MKLookAroundScene? {
        let cancel: @MainActor @Sendable () -> Void = { request.cancel() }
        do {
            let scene = try await withTaskCancellationHandler {
                try await request.scene
            } onCancel: {
                Task { @MainActor in cancel() }
            }
            try Task.checkCancellation()
            return scene
        } catch let error as MKError where error.code == .placemarkNotFound {
            return nil
        }
    }
}
