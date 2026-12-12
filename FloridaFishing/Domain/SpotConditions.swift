//
//  SpotConditions.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Selects a calendar day at the fishing spot, including days with a clock change.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
enum VisitDay: Int, CaseIterable, Identifiable, Sendable {
    case today, tomorrow, twoDaysAhead, threeDaysAhead, fourDaysAhead

    var id: Self { self }

    func interval(from date: Date, in timeZone: TimeZone) -> DateInterval {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone
        let today = calendar.startOfDay(for: date)
        let day = calendar.date(byAdding: .day, value: rawValue, to: today) ?? today
        return calendar.dateInterval(of: .day, for: day)
            ?? DateInterval(start: day, duration: 86_400)
    }
}

/// Keeps the forecast's issue time and local time zone with the hours it describes.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotForecast: Sendable {
    let issued: Date
    let timeZone: TimeZone
    let hoursByDay: [VisitDay: [ForecastHour]]

    func hours(for day: VisitDay) -> [ForecastHour] {
        hoursByDay[day, default: []]
    }

    /// Excludes today because its early hours may already have passed.
    func overnightHours(for day: VisitDay) -> ArraySlice<ForecastHour> {
        guard day != .today else { return [] }
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone
        return hours(for: day).prefix { calendar.component(.hour, from: $0.start) < 6 }
    }
}

struct ForecastHour: Identifiable, Sendable {
    let start: Date
    let temperature: Int
    let unit: String
    let summary: String
    let windSpeed: String
    let windDirection: String
    let rainChance: Int?

    var id: Date { start }
}

struct SpotWeatherAlert: Identifiable, Sendable {
    let id: String
    let title: String
    let headline: String?
    let ends: Date?
}
