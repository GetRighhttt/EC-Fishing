//
//  FishingAccessArea.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import Foundation

/// Describes a fishing rule along a mapped stretch of shoreline or pier.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
struct FishingAccessArea: Sendable {
    struct Segment: Identifiable, Sendable {
        enum Rule: String, Decodable, Sendable {
            case fishing, noFishing
        }

        let id: String
        let label: String
        let rule: Rule
        let coordinates: [FishingSpot.Coordinate]
    }

    let rulesURL: URL
    let mapURL: URL
    let segments: [Segment]
}
