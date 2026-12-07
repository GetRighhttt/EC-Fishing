import Foundation
import Observation

/// Keeps search, map selection, and saved spots in sync across both tabs.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
@Observable
final class ExploreViewModel {
    enum Filter: String, CaseIterable, Identifiable {
        case all = "All"
        case pier = "Pier"
        case shore = "Shore"
        case covered = "License covered"

        var id: Self { self }
    }

    var query = "" { didSet { updateSelection() } }
    var filter = Filter.all { didSet { updateSelection() } }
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

    var visibleSpots: [SpotUIModel] {
        let words = query.split(whereSeparator: \.isWhitespace)
        return spotsInScope.filter { spot in
            let searchable = [spot.name, spot.town, spot.region.title, spot.directionsQuery, spot.accessTitle]
                .joined(separator: " ")
            return (town == nil || spot.town == town)
                && matchesFilter(spot)
                && words.allSatisfy { searchable.localizedStandardContains($0) }
        }
    }

    var towns: [String] {
        Set(spotsInScope.map(\.town)).sorted { $0.localizedStandardCompare($1) == .orderedAscending }
    }

    var isSearching: Bool { query.contains { !$0.isWhitespace } }
    var regionTitle: String { isSearching ? "All regions" : region?.title ?? "All regions" }

    private var spotsInScope: [SpotUIModel] {
        guard !isSearching, let region else { return spots }
        return spots.filter { $0.region == region }
    }

    var hasFilters: Bool { town != nil || filter != .all }

    func clearFilters() {
        town = nil
        filter = .all
    }

    func selectRegion(_ region: FishingSpot.Region?) {
        self.region = region
        town = nil
        query = ""
    }

    var selectedSpot: SpotUIModel? {
        visibleSpots.first { $0.id == selectedID } ?? visibleSpots.first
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

    private func matchesFilter(_ spot: SpotUIModel) -> Bool {
        switch filter {
        case .all: true
        case .pier: spot.access == .pier
        case .shore: spot.access == .shore
        case .covered: spot.licenseCovered
        }
    }

    private func updateSelection() {
        selectedID = selectedSpot?.id
    }
}
