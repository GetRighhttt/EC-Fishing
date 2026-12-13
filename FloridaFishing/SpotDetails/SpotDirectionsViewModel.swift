//
//  SpotDirectionsViewModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import MapKit
import Observation

/// Resolves parking and requests route previews when the visitor asks for them.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
@Observable
final class SpotDirectionsViewModel {
    struct ParkingPin {
        let coordinate: CLLocationCoordinate2D
        let isApproximate: Bool
    }

    enum ParkingState {
        case loading
        case ready(ParkingPin)
        case unavailable
        case failed(RequestFailure)
    }

    struct WalkingPreview {
        let coordinates: [CLLocationCoordinate2D]
        let time: String
        let distance: String
    }

    enum WalkingState {
        case idle, loading, unavailable
        case ready(WalkingPreview)
    }

    enum DriveState {
        case idle, locating, loading, locationDenied, locationUnavailable, unavailable
        case ready(String)
    }

    let spot: SpotUIModel
    let location = SpotLocationModel()
    private(set) var parkingState: ParkingState = .loading
    private(set) var walkingState: WalkingState = .idle
    private(set) var driveState: DriveState = .idle
    @ObservationIgnored private let taskScope = ViewModelTaskScope()
    @ObservationIgnored private var walkingTask: Task<Void, Never>?
    @ObservationIgnored private var drivingTask: Task<Void, Never>?

    var parkingPin: ParkingPin? {
        guard case .ready(let pin) = parkingState else { return nil }
        return pin
    }

    var walkingPreview: WalkingPreview? {
        guard case .ready(let preview) = walkingState else { return nil }
        return preview
    }

    init(spot: SpotUIModel) {
        self.spot = spot
        if let parking = spot.parkingCoordinate {
            parkingState = .ready(ParkingPin(
                coordinate: CLLocationCoordinate2D(latitude: parking.latitude, longitude: parking.longitude),
                isApproximate: false
            ))
        }
    }

    func loadParkingPin() async {
        guard !Task.isCancelled else { return }
        switch parkingState {
        case .ready, .unavailable: return
        case .loading, .failed: parkingState = .loading
        }

        do {
            let match = try await ParkingPlaceSearch().parkingMatch(for: spot.directionsQuery, near: spot.coordinate)
            try Task.checkCancellation()
            if let match {
                parkingState = .ready(ParkingPin(coordinate: match.coordinate, isApproximate: true))
            } else {
                parkingState = .unavailable
            }
        } catch {
            guard !Task.isCancelled else { return }
            parkingState = .failed(RequestFailure(error))
        }
    }

    func requestWalkingRoute() {
        guard
            let parking = parkingPin?.coordinate,
            walkingTask == nil,
            walkingPreview == nil
        else {
            return
        }
        walkingState = .loading
        let fishing = spot.coordinate
        walkingTask = Task.scoped(
            to: taskScope,
            operation: { try await ParkingRoutes().walkingRoute(from: parking, to: fishing) },
            onSuccess: { [weak self] route in self?.finishWalkingRoute(route) },
            onFailure: { [weak self] _ in self?.finishWalkingRoute(nil) }
        )
    }

    func hideWalkingRoute() {
        walkingState = .idle
    }

    func requestDriveEstimate() {
        guard parkingPin != nil, drivingTask == nil else { return }
        if case .locating = driveState { return }
        driveState = .locating
        location.find()
        updateDriveLocation()
    }

    func updateDriveLocation() {
        guard case .locating = driveState else { return }
        switch location.status {
        case .denied:
            driveState = .locationDenied
        case .unavailable:
            driveState = .locationUnavailable
        case .requestingPermission, .finding:
            break
        case .idle:
            guard let fix = location.result, let parking = parkingPin?.coordinate else { return }
            driveState = .loading
            location.clearResult()
            drivingTask = Task.scoped(
                to: taskScope,
                operation: { try await ParkingRoutes().drivingTime(from: fix.coordinate, to: parking) },
                onSuccess: { [weak self] time in self?.finishDriveEstimate(time) },
                onFailure: { [weak self] _ in self?.finishDriveEstimate(nil) }
            )
        }
    }

    /// Cancels route work when the screen disappears; later visits can request new estimates.
    func cancelRouteRequests() {
        taskScope.cancelAll()
        location.cancel()
        if drivingTask != nil {
            drivingTask = nil
            driveState = .idle
        } else if case .locating = driveState {
            driveState = .idle
        }
        if walkingTask != nil {
            walkingTask = nil
            walkingState = .idle
        }
    }

    private func finishWalkingRoute(_ route: ParkingRoutes.Walk?) {
        walkingTask = nil
        guard let route else {
            walkingState = .unavailable
            return
        }
        walkingState = .ready(WalkingPreview(
            coordinates: route.coordinates,
            time: Self.travelTime(route.expectedTravelTime),
            distance: Measurement(value: route.distance, unit: UnitLength.meters)
                .formatted(.measurement(width: .abbreviated, usage: .road))
        ))
    }

    private func finishDriveEstimate(_ time: TimeInterval?) {
        drivingTask = nil
        driveState = time.map { .ready(Self.travelTime($0)) } ?? .unavailable
    }

    private static func travelTime(_ seconds: TimeInterval) -> String {
        Duration.seconds(max(60, ceil(seconds / 60) * 60))
            .formatted(.units(allowed: [.hours, .minutes], width: .abbreviated))
    }
}
