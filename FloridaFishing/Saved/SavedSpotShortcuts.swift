//
//  SavedSpotShortcuts.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import AppIntents
import Foundation

/// Resolves Shortcuts selections against the saved IDs and the current fishing catalog.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
struct SavedFishingSpotEntity: AppEntity {
    static let typeDisplayRepresentation = TypeDisplayRepresentation(name: "Saved fishing spot")
    static let defaultQuery = SavedFishingSpotQuery()

    let id: String
    let name: String
    let town: String

    var displayRepresentation: DisplayRepresentation {
        DisplayRepresentation(title: "\(name)", subtitle: "\(town)")
    }

    init(spot: FishingSpot) {
        id = spot.id
        name = spot.name
        town = spot.town
    }
}

struct SavedFishingSpotQuery: EntityStringQuery {
    func entities(for identifiers: [String]) async throws -> [SavedFishingSpotEntity] {
        let spotsByID = Dictionary(uniqueKeysWithValues: try savedSpots().map { ($0.id, $0) })
        return identifiers.compactMap { spotsByID[$0] }
    }

    func suggestedEntities() async throws -> [SavedFishingSpotEntity] {
        try savedSpots()
    }

    func entities(matching string: String) async throws -> [SavedFishingSpotEntity] {
        try savedSpots().filter {
            $0.name.localizedStandardContains(string) || $0.town.localizedStandardContains(string)
        }
    }

    private func savedSpots() throws -> [SavedFishingSpotEntity] {
        let savedIDs = SavedSpotStore().ids
        guard !savedIDs.isEmpty else { return [] }

        let catalog = try SpotCatalog().load()
        let spotsByID = Dictionary(uniqueKeysWithValues: catalog.map { ($0.id, $0) })
        return savedIDs.compactMap { spotsByID[$0].map(SavedFishingSpotEntity.init) }
    }
}

struct OpenSavedSpotDirectionsIntent: AppIntent {
    static let title: LocalizedStringResource = "Directions to a Saved Fishing Spot"
    static let description = IntentDescription("See where to park at a fishing spot saved in EC Fishing.")
    static let openAppWhenRun = true

    @Parameter(title: "Saved fishing spot", requestValueDialog: "Which saved fishing spot?")
    var spot: SavedFishingSpotEntity

    static var parameterSummary: some ParameterSummary {
        Summary("Open directions to \(\.$spot)")
    }

    @MainActor
    func perform() async throws -> some IntentResult {
        let savedSpots = try await SavedFishingSpotQuery().entities(for: [spot.id])
        guard !savedSpots.isEmpty else {
            throw $spot.needsValueError("That fishing spot is no longer saved. Choose another saved spot.")
        }
        SpotLaunchRequest.shared.destination = .savedDirections(spot.id)
        return .result()
    }
}

struct FishingAppShortcuts: AppShortcutsProvider {
    static var appShortcuts: [AppShortcut] {
        AppShortcut(
            intent: OpenSavedSpotDirectionsIntent(),
            phrases: ["Get directions to a saved fishing spot with \(.applicationName)"],
            shortTitle: "Saved Spot Directions",
            systemImageName: "parkingsign"
        )
    }
}
