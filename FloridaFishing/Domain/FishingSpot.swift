//
//  FishingSpot.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// The access details needed to choose a place and get there.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct FishingSpot: Identifiable, Sendable {
    enum Region: String, CaseIterable, Decodable, Identifiable, Sendable {
        case northwestFlorida, bigBend, tampaBay, southwestFlorida, floridaKeys, southeastFlorida
        case spaceAndTreasureCoasts, northeastFlorida

        var id: Self { self }

        var title: String {
            switch self {
            case .northwestFlorida: "Northwest Florida"
            case .bigBend: "Big Bend & Nature Coast"
            case .tampaBay: "Tampa Bay"
            case .southwestFlorida: "Southwest Florida"
            case .floridaKeys: "Florida Keys"
            case .southeastFlorida: "Southeast Florida"
            case .spaceAndTreasureCoasts: "Space & Treasure Coasts"
            case .northeastFlorida: "Northeast Florida"
            }
        }

        var timeZone: TimeZone {
            let identifier = self == .northwestFlorida ? "America/Chicago" : "America/New_York"
            return TimeZone(identifier: identifier) ?? .gmt
        }
    }

    struct Coordinate: Sendable {
        let latitude: Double
        let longitude: Double
    }

    enum Access: String, Sendable {
        case pier, shore

        var title: String {
            switch self {
            case .pier: "Pier"
            case .shore: "Shore"
            }
        }
    }

    struct TideStation: Sendable {
        let id: String
        let name: String
        let hourly: Bool
    }

    let id: String
    let name: String
    let town: String
    let region: Region
    let access: Access
    let coordinate: Coordinate
    let parking: String
    let directionsQuery: String
    let parkingCoordinate: Coordinate?
    let fees: String
    let hasFreeEntry: Bool
    let hasAccessibleFishingArea: Bool
    let hours: String
    let license: String
    let licenseCovered: Bool
    let accessNote: String
    let sources: [URL]
    let checkedOn: String
    let tideStation: TideStation?
    let waterStation: WaterObservationStation?
}
