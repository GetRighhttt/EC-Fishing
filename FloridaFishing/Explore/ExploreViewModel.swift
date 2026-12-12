//
//  ExploreViewModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation
import Observation

/// Keeps search, map selection, and saved spots in sync across both tabs.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
@Observable
final class ExploreViewModel {
    var query = "" { didSet { updateSelection() } }
    var filter = ExploreSearch.Filter.all { didSet { updateSelection() } }
    var freeEntryOnly = false { didSet { updateSelection() } }
    var accessibleFishingOnly = false { didSet { updateSelection() } }
    var town: String? { didSet { updateSelection() } }
    private(set) var region: FishingSpot.Region? = .northwestFlorida
    var selectedID: String?
    private(set) var spots: [SpotUIModel] = []
    private(set) var savedIDs: [String]
    private(set) var catalogFailed = false

    private let store: SavedSpotStore

    init(catalog: SpotCatalog = .init(), store: SavedSpotStore = .init()) {
        self.store = store
        savedIDs = store.ids
        reloadCatalog(catalog: catalog)
    }

    private var search: ExploreSearch {
        ExploreSearch(query: query, filter: filter, freeEntryOnly: freeEntryOnly,
                      accessibleFishingOnly: accessibleFishingOnly, town: town, region: region)
    }

    var visibleSpots: [SpotUIModel] { search.matches(in: spots) }
    var towns: [String] { search.towns(in: spots) }
    var isSearching: Bool { search.isSearching }
    var regionTitle: String { search.regionTitle }
    var hasFilters: Bool { search.hasFilters }

    func clearFilters() {
        town = nil
        filter = .all
        freeEntryOnly = false
        accessibleFishingOnly = false
    }

    func selectRegion(_ region: FishingSpot.Region?) {
        self.region = region
        town = nil
        query = ""
    }

    var selectedSpot: SpotUIModel? {
        let visibleSpots = visibleSpots
        return visibleSpots.first { $0.id == selectedID } ?? visibleSpots.first
    }

    var savedSpots: [SpotUIModel] {
        savedIDs.compactMap { id in spots.first { $0.id == id } }
    }

    func isSaved(_ id: String) -> Bool {
        savedIDs.contains(id)
    }

    func reloadCatalog(catalog: SpotCatalog = .init()) {
        do {
            spots = try catalog.load().map(SpotUIModel.init)
            catalogFailed = false
            updateSelection()
        } catch {
            catalogFailed = true
        }
    }

    func toggleSaved(_ id: String) {
        if isSaved(id) {
            savedIDs.removeAll { $0 == id }
        } else {
            savedIDs.insert(id, at: 0)
        }
        store.ids = savedIDs
    }

    private func updateSelection() {
        selectedID = selectedSpot?.id
    }
}
