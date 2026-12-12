//
//  VisitPlanUIModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Supplies the trip summary and the text sent through the system share sheet.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct VisitPlanUIModel {
    enum Condition {
        case loading
        case available(String)
        case unavailable(String)

        var summary: String {
            switch self {
            case .loading: String(localized: "Still loading")
            case .available(let text), .unavailable(let text): text
            }
        }
    }

    let spotName: String
    let arrival: String
    let forecast: Condition
    let nextTide: Condition
    let parking: String
    let parkingURL: URL?
    let access: String
    let hours: String
    let fees: String
    let license: String

    var shareText: String {
        var lines = [
            spotName,
            String(localized: "Arrival: \(arrival)"),
            "",
            String(localized: "Parking: \(parking)")
        ]
        if let parkingURL { lines.append(parkingURL.absoluteString) }
        lines += [
            String(localized: "Access: \(access)"),
            String(localized: "Hours: \(hours)"),
            String(localized: "Fees: \(fees)"),
            String(localized: "Fishing license: \(license)"),
            "",
            String(localized: "Weather forecast: \(forecast.summary)"),
            String(localized: "Next tide that day: \(nextTide.summary)")
        ]
        return lines.joined(separator: "\n")
    }
}
