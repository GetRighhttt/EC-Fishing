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

        func matches(destination query: String) -> Bool {
            guard let name = item.name else { return false }
            let parts = query.split(separator: ",").map { $0.trimmingCharacters(in: .whitespaces) }
            let destination = parts.first ?? query
            let comparison: String.CompareOptions = [.caseInsensitive, .diacriticInsensitive]
            if name.compare(destination, options: comparison) == .orderedSame {
                return true
            }

            if let nameKey = Self.streetKey(name), parts.compactMap(Self.streetKey).contains(nameKey) {
                return true
            }

            return item.pointOfInterestCategory == .parking
                && destination.range(of: name, options: comparison) != nil
        }

        private static func streetKey(_ text: String) -> [String]? {
            let words = text.lowercased().split { !$0.isLetter && !$0.isNumber }
            guard words.count > 1, let number = words.first, number.allSatisfy(\.isNumber) else { return nil }

            let spellings = [
                "first": "1st", "second": "2nd", "third": "3rd",
                "street": "st", "avenue": "ave", "boulevard": "blvd",
                "road": "rd", "drive": "dr", "parkway": "pkwy", "highway": "hwy",
                "north": "n", "south": "s", "east": "e", "west": "w"
            ]
            return words.map { spellings[String($0)] ?? String($0) }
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
