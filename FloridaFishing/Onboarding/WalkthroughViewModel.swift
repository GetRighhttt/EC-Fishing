import Foundation
import Observation
import SwiftUI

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

@MainActor
@Observable
final class WalkthroughViewModel {
    private static let completionKey = "atlasWalkthroughComplete"
    private let defaults: UserDefaults

    private(set) var page = WalkthroughPage.spots
    private(set) var isComplete: Bool

    init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
        isComplete = defaults.bool(forKey: Self.completionKey)
    }

    func show(_ page: WalkthroughPage) {
        self.page = page
    }

    func goBack() {
        if let previous = WalkthroughPage(rawValue: page.rawValue - 1) { show(previous) }
    }

    func advance() {
        if let next = WalkthroughPage(rawValue: page.rawValue + 1) {
            show(next)
        } else {
            finish()
        }
    }

    func finish() {
        defaults.set(true, forKey: Self.completionKey)
        isComplete = true
    }
}
