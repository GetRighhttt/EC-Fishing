//
//  WalkthroughViewModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation
import Observation

/// Saves first-launch completion and starts each replay at the first page.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
@Observable
final class WalkthroughViewModel {
    private static let completionKey = "atlasWalkthroughComplete"
    private let defaults: UserDefaults

    private(set) var state: WalkthroughState

    init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
        state = WalkthroughState(presentation: defaults.bool(forKey: Self.completionKey) ? .finished : .firstLaunch)
    }

    func show(_ page: WalkthroughPage) {
        state.page = page
    }

    func startReplay() {
        guard state.presentation == .finished else { return }
        state = WalkthroughState(presentation: .replay)
    }

    func endReplay() {
        guard state.presentation == .replay else { return }
        state.presentation = .finished
    }

    func goBack() {
        if let previous = WalkthroughPage(rawValue: state.page.rawValue - 1) { show(previous) }
    }

    func advance() {
        if let next = WalkthroughPage(rawValue: state.page.rawValue + 1) {
            show(next)
        } else {
            finish()
        }
    }

    func finish() {
        switch state.presentation {
        case .firstLaunch:
            defaults.set(true, forKey: Self.completionKey)
            state.presentation = .finished
        case .replay:
            endReplay()
        case .finished:
            break
        }
    }
}
