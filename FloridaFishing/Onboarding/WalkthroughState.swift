//
//  WalkthroughState.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Keeps paging and presentation together so Help can replay the intro over Explore.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WalkthroughState {
    enum Presentation {
        case firstLaunch, finished, replay
    }

    var page = WalkthroughPage.spots
    var presentation: Presentation

    var dismissTitle: LocalizedStringKey {
        presentation == .replay ? "Close" : "Skip"
    }

    var advanceTitle: LocalizedStringKey {
        if page != .parking { return "Continue" }
        return presentation == .replay ? "Done" : "Start exploring"
    }
}
