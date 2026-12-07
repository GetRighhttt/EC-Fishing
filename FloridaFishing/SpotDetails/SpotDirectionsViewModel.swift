import MapKit
import Observation

/// Resolves a parking pin for the Directions map without changing the saved driving destination.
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

    let spot: SpotUIModel
    private(set) var parkingState: ParkingState = .loading

    var parkingPin: ParkingPin? {
        guard case .ready(let pin) = parkingState else { return nil }
        return pin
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
            let matches = try await ParkingPlaceSearch().nearbyMatches(for: spot.directionsQuery, near: spot.coordinate)
            try Task.checkCancellation()
            if let match = matches.first(where: { $0.distance >= 25 && $0.matches(destination: spot.directionsQuery) }) {
                parkingState = .ready(ParkingPin(coordinate: match.coordinate, isApproximate: true))
            } else {
                parkingState = .unavailable
            }
        } catch {
            guard !Task.isCancelled else { return }
            parkingState = .failed(RequestFailure(error))
        }
    }
}
