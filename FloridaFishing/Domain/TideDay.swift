//
//  TideDay.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// The hourly predictions and named high and low events for a Florida day.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct TideDay: Sendable {
    let start: Date
    let end: Date
    let timeZone: TimeZone
    let samples: [TidePoint]
    let events: [TidePoint]
    let isPartial: Bool
    let partialFailure: (any Error)?
}

struct TidePoint: Identifiable, Sendable {
    enum Kind: String, Sendable {
        case high = "H"
        case low = "L"

        var title: String { self == .high ? "High" : "Low" }
    }

    let time: Date
    let feet: Double
    let kind: Kind?

    var id: Date { time }
}
