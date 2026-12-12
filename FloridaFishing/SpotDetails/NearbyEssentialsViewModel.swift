//
//  NearbyEssentialsViewModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import MapKit
import Observation

/// Runs a nearby search only after the visitor picks a category.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
@MainActor
@Observable
final class NearbyEssentialsViewModel {
    typealias Category = NearbyEssentialsSearch.Category

    struct Place: Identifiable {
        let id: String
        let name: String
        let distance: String
        let mapItem: MKMapItem
    }

    struct Request: Equatable {
        let category: Category
        private let id = UUID()
    }

    enum State {
        case idle
        case loading
        case ready([Place])
        case failed(RequestFailure)
    }

    private let coordinate: CLLocationCoordinate2D
    private(set) var category: Category?
    private(set) var request: Request?
    private(set) var state: State = .idle

    init(coordinate: CLLocationCoordinate2D) {
        self.coordinate = coordinate
    }

    func select(_ category: Category) {
        self.category = category
        state = .loading
        request = Request(category: category)
    }

    func clear() {
        request = nil
        category = nil
        state = .idle
    }

    func load(_ request: Request) async {
        guard self.request == request, !Task.isCancelled else { return }
        do {
            let matches = try await NearbyEssentialsSearch().matches(for: request.category, near: coordinate)
            guard self.request == request, !Task.isCancelled else { return }
            state = .ready(matches.map { match in
                let distance = Measurement(value: match.distance, unit: UnitLength.meters)
                return Place(
                    id: match.id, name: match.name,
                    distance: distance.formatted(.measurement(width: .abbreviated, usage: .road)),
                    mapItem: match.item
                )
            })
        } catch {
            guard self.request == request, !Task.isCancelled else { return }
            state = .failed(RequestFailure(error))
        }
        self.request = nil
    }
}
