//
//  NWSResponse.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Converts NWS payloads into forecast hours and active alerts for the selected spot.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
enum NWSResponse {
    struct Envelope<Properties: Decodable>: Decodable {
        let properties: Properties
    }

    struct Point: Decodable {
        let forecastHourly: URL
    }

    struct Forecast: Decodable {
        private struct Period: Decodable {
            struct Precipitation: Decodable { let value: Int? }

            let startTime: Date
            let endTime: Date
            let temperature: Int
            let temperatureUnit: String
            let shortForecast: String
            let windSpeed: String
            let windDirection: String
            let probabilityOfPrecipitation: Precipitation?
        }

        private let generatedAt: Date
        private let periods: [Period]

        func forecast(in timeZone: TimeZone, startingAt firstDate: Date, now: Date) throws -> SpotForecast {
            guard !periods.isEmpty else { throw URLError(.cannotParseResponse) }
            let hoursByDay = Dictionary(uniqueKeysWithValues: VisitDay.allCases.map { day in
                let interval = day.interval(from: firstDate, in: timeZone)
                let hours = periods.compactMap { period -> ForecastHour? in
                    guard period.endTime > now, (interval.start..<interval.end).contains(period.startTime) else {
                        return nil
                    }
                    return ForecastHour(
                        start: period.startTime, temperature: period.temperature, unit: period.temperatureUnit,
                        summary: period.shortForecast, windSpeed: period.windSpeed, windDirection: period.windDirection,
                        rainChance: period.probabilityOfPrecipitation?.value
                    )
                }
                return (day, hours)
            })
            return SpotForecast(issued: generatedAt, timeZone: timeZone, hoursByDay: hoursByDay)
        }
    }

    struct Alerts: Decodable {
        private struct Feature: Decodable {
            let id: String
            let properties: Properties

            struct Properties: Decodable {
                let event: String
                let headline: String?
                let expires: Date
                let ends: Date?
            }
        }

        private let features: [Feature]

        func activeAlerts(at now: Date) -> [SpotWeatherAlert] {
            features.compactMap { feature in
                let alert = feature.properties
                guard alert.expires > now, (alert.ends ?? .distantFuture) > now else { return nil }
                return SpotWeatherAlert(id: feature.id, title: alert.event, headline: alert.headline, ends: alert.ends)
            }
        }
    }
}
