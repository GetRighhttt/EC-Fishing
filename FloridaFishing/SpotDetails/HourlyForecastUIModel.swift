//
//  HourlyForecastUIModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Groups the forecast into the visible hours and the two expandable sections.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct HourlyForecastUIModel {
    struct Hour: Identifiable {
        let id: Date
        let time: String
        let temperature: String
        let conditions: String
        let rainChance: String?

        init(forecast: ForecastHour, clock: Date.FormatStyle) {
            id = forecast.start
            time = forecast.start.formatted(clock)
            temperature = String(localized: "\(forecast.temperature)°\(forecast.unit)")
            conditions = String(localized: "\(forecast.summary) · Wind \(forecast.windDirection) \(forecast.windSpeed)")
            rainChance = forecast.rainChance.map { String(localized: "\($0)% chance of rain") }
        }
    }

    let overnight: [Hour]
    let preview: [Hour]
    let later: [Hour]
    let issued: String

    var isEmpty: Bool { overnight.isEmpty && preview.isEmpty }

    init(forecast: SpotForecast, day: VisitDay) {
        let overnight = forecast.overnightHours(for: day)
        let daytime = forecast.hours(for: day).dropFirst(overnight.count)
        let clock = ConditionsDateFormat.clock(in: forecast.timeZone)
        self.overnight = overnight.map { Hour(forecast: $0, clock: clock) }
        preview = daytime.prefix(6).map { Hour(forecast: $0, clock: clock) }
        later = daytime.dropFirst(6).map { Hour(forecast: $0, clock: clock) }
        issued = forecast.issued.formatted(ConditionsDateFormat.dateTime(in: forecast.timeZone))
    }
}
