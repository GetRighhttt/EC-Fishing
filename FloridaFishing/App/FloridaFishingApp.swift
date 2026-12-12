//
//  FloridaFishingApp.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import AppIntents
import SwiftUI

/// Shares the on-device catalog and saved spots between app tabs.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@main
struct FloridaFishingApp: App {
    @State private var model = ExploreViewModel()

    init() {
        FishingAppShortcuts.updateAppShortcutParameters()
    }

    var body: some Scene {
        WindowGroup {
            AtlasRootView(model: model)
        }
    }
}
