import Foundation

/// Keeps the forecast's issue time and local time zone with the hours it describes.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotForecast: Sendable {
    let issued: Date
    let timeZone: TimeZone
    let hours: [ForecastHour]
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
    let ends: Date
}
