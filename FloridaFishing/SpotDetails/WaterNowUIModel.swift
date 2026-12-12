//
//  WaterNowUIModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Formats NOAA measurements in the fishing spot’s local time.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WaterNowUIModel {
    struct Reading: Identifiable {
        let title: String
        let value: String
        let measuredAt: String

        var id: String { title }
    }

    let readings: [Reading]

    init(observation: WaterObservation, timeZone: TimeZone) {
        let dateStyle = ConditionsDateFormat.dateTime(in: timeZone)
        var readings: [Reading] = []
        if let temperature = observation.temperatureInFahrenheit {
            let value = temperature.value.formatted(.number.precision(.fractionLength(0...1)))
            readings.append(Reading(
                title: String(localized: "Water temperature"),
                value: String(localized: "\(value)°F"),
                measuredAt: temperature.measuredAt.formatted(dateStyle)
            ))
        }
        if let level = observation.levelInFeet {
            let value = level.value.formatted(.number.precision(.fractionLength(1...2)))
            readings.append(Reading(
                title: String(localized: "Water level"),
                value: String(localized: "\(value) ft MLLW"),
                measuredAt: level.measuredAt.formatted(dateStyle)
            ))
        }
        if let salinity = observation.salinity {
            let value = salinity.value.formatted(.number.precision(.fractionLength(0...1)))
            readings.append(Reading(
                title: String(localized: "Salinity"),
                value: String(localized: "\(value) PSU"),
                measuredAt: salinity.measuredAt.formatted(dateStyle)
            ))
        }
        self.readings = readings
    }
}
