//
//  NOAATideResponse.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Converts NOAA predictions into ordered tide points for the selected local day.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct NOAATideResponse: Decodable {
    private struct Record: Decodable {
        let t: String
        let v: String
        let type: String?
    }

    private let predictions: [Record]?
    private let error: NOAADataAPI.ErrorRecord?

    func points(in interval: Range<Date>) throws -> [TidePoint] {
        if let error {
            if error.message.localizedCaseInsensitiveContains("no predictions data") {
                throw NOAADataAPI.ResponseError.noTidePredictions
            }
            throw NOAADataAPI.ResponseError.rejected
        }
        guard let predictions else { throw URLError(.cannotParseResponse) }
        let formatter = NOAADataAPI.utcFormatter("yyyy-MM-dd HH:mm")
        return predictions.compactMap { record in
            guard
                let time = formatter.date(from: record.t),
                interval.contains(time),
                let feet = Double(record.v),
                feet.isFinite
            else {
                return nil
            }
            return TidePoint(time: time, feet: feet, kind: record.type.flatMap(TidePoint.Kind.init(rawValue:)))
        }.sorted { $0.time < $1.time }
    }
}
