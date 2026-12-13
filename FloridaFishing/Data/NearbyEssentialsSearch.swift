//
//  NearbyEssentialsSearch.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import MapKit

/// Finds relevant Apple Maps places near a catalog spot.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
@MainActor
struct NearbyEssentialsSearch {
    enum Category: CaseIterable {
        case restrooms
        case parking
        case baitShops

        fileprivate var radius: CLLocationDistance {
            self == .baitShops ? 5_000 : 1_500
        }

        fileprivate var pointOfInterest: MKPointOfInterestCategory? {
            switch self {
            case .restrooms: .restroom
            case .parking: .parking
            case .baitShops: nil
            }
        }

        fileprivate func matches(_ item: MKMapItem, name: String) -> Bool {
            if let pointOfInterest {
                return item.pointOfInterestCategory == pointOfInterest
            }
            // MapKit has no dedicated bait shop category.
            guard item.pointOfInterestCategory == .store else { return false }
            let words = name.lowercased().split { !$0.isLetter }
            guard !words.contains("charter"), !words.contains("charters") else { return false }
            return words.contains("bait") || words.contains("tackle")
                || zip(words, words.dropFirst()).contains { $0 == "fly" && $1 == "shop" }
        }
    }

    struct Match {
        let id: String
        let item: MKMapItem
        let name: String
        let distance: CLLocationDistance
    }

    func matches(for category: Category, near spot: CLLocationCoordinate2D) async throws -> [Match] {
        let search = makeSearch(for: category, near: spot)
        let cancel: @MainActor @Sendable () -> Void = { search.cancel() }
        do {
            let response = try await withTaskCancellationHandler {
                try await search.start()
            } onCancel: {
                Task { @MainActor in cancel() }
            }
            try Task.checkCancellation()
            return nearbyMatches(in: response.mapItems, for: category, near: spot)
        } catch let error as MKError where error.code == .placemarkNotFound {
            return []
        }
    }

    /// Keeps the three closest distinct places after category and distance filtering.
    private func nearbyMatches(
        in items: [MKMapItem], for category: Category, near spot: CLLocationCoordinate2D
    ) -> [Match] {
        let origin = CLLocation(latitude: spot.latitude, longitude: spot.longitude)
        let matches = items.compactMap { match(for: $0, category: category, origin: origin) }
            .sorted { $0.distance < $1.distance }
        var ids: Set<String> = []
        return Array(matches.filter { ids.insert($0.id).inserted }.prefix(3))
    }

    private func match(for item: MKMapItem, category: Category, origin: CLLocation) -> Match? {
        guard
            let name = item.name?.trimmingCharacters(in: .whitespacesAndNewlines),
            !name.isEmpty,
            category.matches(item, name: name),
            let location = location(for: item)
        else {
            return nil
        }
        let distance = location.distance(from: origin)
        guard distance <= category.radius else { return nil }
        return Match(
            id: "\(name.lowercased())-\(location.coordinate.latitude)-\(location.coordinate.longitude)",
            item: item,
            name: name,
            distance: distance
        )
    }

    private func makeSearch(for category: Category, near spot: CLLocationCoordinate2D) -> MKLocalSearch {
        if let pointOfInterest = category.pointOfInterest {
            let request = MKLocalPointsOfInterestRequest(center: spot, radius: category.radius)
            request.pointOfInterestFilter = MKPointOfInterestFilter(including: [pointOfInterest])
            return MKLocalSearch(request: request)
        }

        let request = MKLocalSearch.Request()
        request.naturalLanguageQuery = "bait and tackle"
        request.resultTypes = .pointOfInterest
        request.region = MKCoordinateRegion(
            center: spot, latitudinalMeters: category.radius * 2, longitudinalMeters: category.radius * 2
        )
        if #available(iOS 18.0, macOS 15.0, *) {
            request.regionPriority = .required
        }
        return MKLocalSearch(request: request)
    }

    private func location(for item: MKMapItem) -> CLLocation? {
        if #available(iOS 26.0, macOS 26.0, *) { return item.location }
        return item.placemark.location
    }
}
