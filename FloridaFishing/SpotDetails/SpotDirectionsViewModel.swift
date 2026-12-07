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

    let spot: SpotUIModel
    private(set) var parkingPin: ParkingPin?
    private(set) var isLookingUpParking: Bool
    private(set) var parkingFailure: RequestFailure?

    init(spot: SpotUIModel) {
        self.spot = spot
        isLookingUpParking = spot.parkingCoordinate == nil
        if let parking = spot.parkingCoordinate {
            parkingPin = ParkingPin(
                coordinate: CLLocationCoordinate2D(latitude: parking.latitude, longitude: parking.longitude),
                isApproximate: false
            )
        }
    }

    func loadParkingPin() async {
        guard !Task.isCancelled, isLookingUpParking || parkingFailure != nil else { return }
        isLookingUpParking = true
        parkingFailure = nil
        do {
            let matches = try await ParkingPlaceSearch().nearbyMatches(for: spot.directionsQuery, near: spot.coordinate)
            try Task.checkCancellation()
            if let match = matches.first(where: { $0.distance >= 25 && $0.matches(destination: spot.directionsQuery) }) {
                parkingPin = ParkingPin(coordinate: match.coordinate, isApproximate: true)
            }
        } catch {
            guard !Task.isCancelled else { return }
            parkingFailure = RequestFailure(error)
        }
        isLookingUpParking = false
    }
}
