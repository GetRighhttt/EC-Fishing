//
//  TideService.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Downloads NOAA predictions in UTC so the chart can use Florida local time.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct TideService: Sendable {
    private let session: URLSession

    init(session: URLSession = .shared) {
        self.session = session
    }

    /// Returns usable predictions when either NOAA request succeeds, with any partial failure attached.
    func predictions(
        station: FishingSpot.TideStation, day: VisitDay, in timeZone: TimeZone, now: Date = .now
    ) async throws -> TideDay {
        let interval = day.interval(from: now, in: timeZone)
        let start = interval.start
        let end = interval.end

        async let hourly = station.hourly
            ? predictionResult(station: station.id, interval: "h", start: start, end: end)
            : .success([])
        async let highLow = predictionResult(station: station.id, interval: "hilo", start: start, end: end)
        let (hourlyResult, eventResult) = try await (hourly, highLow)
        let samples = (try? hourlyResult.get()) ?? []
        let events = (try? eventResult.get()) ?? []
        guard samples.count > 1 || !events.isEmpty else {
            _ = try eventResult.get()
            _ = try hourlyResult.get()
            throw NOAADataAPI.ResponseError.noTidePredictions
        }
        let isPartial = events.isEmpty || (station.hourly && samples.count < 2)
        let partialFailure = events.isEmpty ? eventResult.failure : (samples.count < 2 ? hourlyResult.failure : nil)
        return TideDay(
            start: start, end: end, timeZone: timeZone, samples: samples, events: events,
            isPartial: isPartial, partialFailure: partialFailure
        )
    }

    private func predictionResult(
        station: String, interval: String, start: Date, end: Date
    ) async throws -> Result<[TidePoint], any Error> {
        do {
            return .success(try await fetch(station: station, interval: interval, start: start, end: end))
        } catch {
            try Task.checkCancellation()
            return .failure(error)
        }
    }

    private func fetch(station: String, interval: String, start: Date, end: Date) async throws -> [TidePoint] {
        let formatter = NOAADataAPI.utcFormatter("yyyyMMdd")
        let request = try NOAADataAPI.request(
            stationID: station, product: "predictions", parameters: [
                .init(name: "begin_date", value: formatter.string(from: start)),
                .init(name: "end_date", value: formatter.string(from: end)),
                .init(name: "datum", value: "MLLW"),
                .init(name: "interval", value: interval)
            ]
        )
        let (data, response) = try await session.data(for: request)
        try ConditionsHTTPError.validateResponse(response)
        let payload = try JSONDecoder().decode(NOAATideResponse.self, from: data)
        return try payload.points(in: start..<end)
    }
}

private extension Result {
    var failure: Failure? {
        if case .failure(let error) = self { return error }
        return nil
    }
}
