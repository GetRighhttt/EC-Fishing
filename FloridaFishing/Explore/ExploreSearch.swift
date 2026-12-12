//
//  ExploreSearch.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Matches the words and filters visitors use to find spots on the map and list.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct ExploreSearch {
    enum Filter: String, CaseIterable, Identifiable {
        case all = "All"
        case pier = "Pier"
        case shore = "Shore"
        case covered = "License covered"

        var id: Self { self }
    }

    let query: String
    let filter: Filter
    let freeEntryOnly: Bool
    let accessibleFishingOnly: Bool
    let town: String?
    let region: FishingSpot.Region?

    var isSearching: Bool { query.contains { !$0.isWhitespace } }
    var hasFilters: Bool { town != nil || filter != .all || freeEntryOnly || accessibleFishingOnly }
    var regionTitle: String { isSearching ? "All regions" : region?.title ?? "All regions" }

    func matches(in spots: [SpotUIModel]) -> [SpotUIModel] {
        let words = query.split(whereSeparator: \.isWhitespace)
        return spotsInScope(spots).filter { spot in
            let searchable = [spot.name, spot.town, spot.region.title, spot.directionsQuery, spot.accessTitle]
                .joined(separator: " ")
            return (town == nil || spot.town == town)
                && matchesFilter(spot)
                && (!freeEntryOnly || spot.hasFreeEntry)
                && (!accessibleFishingOnly || spot.hasAccessibleFishingArea)
                && words.allSatisfy { searchable.localizedStandardContains($0) }
        }
    }

    func towns(in spots: [SpotUIModel]) -> [String] {
        Set(spotsInScope(spots).map(\.town)).sorted {
            $0.localizedStandardCompare($1) == .orderedAscending
        }
    }

    private func spotsInScope(_ spots: [SpotUIModel]) -> [SpotUIModel] {
        guard !isSearching, let region else { return spots }
        return spots.filter { $0.region == region }
    }

    private func matchesFilter(_ spot: SpotUIModel) -> Bool {
        switch filter {
        case .all: true
        case .pier: spot.access == .pier
        case .shore: spot.access == .shore
        case .covered: spot.licenseCovered
        }
    }
}
