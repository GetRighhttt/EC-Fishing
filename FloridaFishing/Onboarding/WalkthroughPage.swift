//
//  WalkthroughPage.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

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
        case .spots: "Find public piers and shore spots. Use Access to filter for free entry or accessible fishing."
        case .conditions: "Check weather and alerts before you go. At supported spots, see predicted tides and recent water readings."
        case .parking: "See where to park, pick an arrival time, and share your visit plan. Save spots for your next trip."
        }
    }
}
