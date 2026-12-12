//
//  WaterObservationStation.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

/// Identifies a NOAA gauge that measures conditions near a catalog spot.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WaterObservationStation: Sendable {
    let id: String
    let name: String
    let reportsSalinity: Bool
}
