import SwiftUI

/// Pairs each step in the intro with its instructional copy.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
enum WalkthroughPage: Int, CaseIterable {
    case spots, conditions, parking

    var title: LocalizedStringKey {
        switch self {
        case .spots: "Find a place to fish"
        case .conditions: "Check the conditions"
        case .parking: "Plan your visit"
        }
    }

    var detail: LocalizedStringKey {
        switch self {
        case .spots: "Explore public piers and shore spots on the map or list. Search by town or spot name."
        case .conditions: "Open a spot to check weather and alerts. See tide predictions where available."
        case .parking: "See where to park, open directions, and save spots for your next trip."
        }
    }
}
