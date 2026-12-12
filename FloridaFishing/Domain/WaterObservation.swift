//
//  WaterObservation.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Keeps the measurement time for each reading because the sensors can update independently.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WaterObservation: Sendable {
    struct Reading: Sendable {
        let value: Double
        let measuredAt: Date
    }

    let levelInFeet: Reading?
    let temperatureInFahrenheit: Reading?
    let salinity: Reading?
}
