//
//  SpotSearchIndex.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import CoreSpotlight
import Foundation
import OSLog
import UniformTypeIdentifiers

/// Adds the public fishing catalog to Spotlight and removes entries for retired spots.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
@MainActor
enum SpotSearchIndex {
    private static let domain = "public-fishing-spots"
    private static let storedIDsKey = "spotlightFishingSpotIDs"
    private static let logger = Logger(
        subsystem: Bundle.main.bundleIdentifier ?? "FloridaFishing", category: "Spotlight"
    )

    static func update(spots: [SpotUIModel]) async {
        guard CSSearchableIndex.isIndexingAvailable() else { return }

        let index = CSSearchableIndex(name: domain)
        let defaults = UserDefaults.standard
        let previousIDs = Set(defaults.stringArray(forKey: storedIDsKey) ?? [])
        let currentIDs = Set(spots.map(\.id))
        let retiredIDs = previousIDs.subtracting(currentIDs)

        // Keep track of both sets until Spotlight accepts both changes so a retry can finish the update.
        defaults.set(previousIDs.union(currentIDs).sorted(), forKey: storedIDsKey)
        do {
            if !spots.isEmpty {
                try await index.indexSearchableItems(spots.map(searchableItem))
            }
            if !retiredIDs.isEmpty {
                try await index.deleteSearchableItems(withIdentifiers: retiredIDs.sorted())
            }
            defaults.set(currentIDs.sorted(), forKey: storedIDsKey)
        } catch {
            logger.error("Couldn’t update the fishing spot index: \(error.localizedDescription)")
        }
    }

    private static func searchableItem(for spot: SpotUIModel) -> CSSearchableItem {
        let attributes = CSSearchableItemAttributeSet(contentType: .item)
        attributes.title = spot.name
        attributes.contentDescription = "\(spot.accessTitle) fishing in \(spot.town), Florida"
        attributes.keywords = ["fishing", spot.town, spot.region.title, spot.accessTitle]

        let item = CSSearchableItem(uniqueIdentifier: spot.id, domainIdentifier: domain, attributeSet: attributes)
        item.expirationDate = .distantFuture
        return item
    }
}
