//
//  NOAAWaterResponse.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Decodes readings from a single NOAA product and discards samples outside the live window.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct NOAAWaterResponse: Decodable {
    enum Product: String {
        case level = "water_level"
        case temperature = "water_temperature"
        case salinity
    }

    private struct Metadata: Decodable {
        let id: String
    }

    private struct Record: Decodable {
        let time: String
        let value: String?
        let salinity: String?

        enum CodingKeys: String, CodingKey {
            case time = "t"
            case value = "v"
            case salinity = "s"
        }
    }

    private let metadata: Metadata?
    private let data: [Record]?
    private let error: NOAADataAPI.ErrorRecord?

    func latestReading(
        for product: Product, stationID: String, now: Date
    ) throws -> WaterObservation.Reading? {
        if let error {
            if error.message.localizedCaseInsensitiveContains("no data") { return nil }
            throw NOAADataAPI.ResponseError.rejected
        }
        guard let data else { throw URLError(.cannotParseResponse) }
        if data.isEmpty { return nil }
        guard metadata?.id == stationID else { throw URLError(.cannotParseResponse) }

        let formatter = NOAADataAPI.utcFormatter("yyyy-MM-dd HH:mm")

        return data.compactMap { record -> WaterObservation.Reading? in
            guard
                let rawValue = product == .salinity ? record.salinity : record.value,
                let value = Double(rawValue),
                value.isFinite,
                product != .salinity || value >= 0,
                let timestamp = formatter.date(from: record.time),
                (-5 * 60...30 * 60).contains(now.timeIntervalSince(timestamp))
            else {
                return nil
            }
            return .init(value: value, measuredAt: timestamp)
        }.max { $0.measuredAt < $1.measuredAt }
    }
}
