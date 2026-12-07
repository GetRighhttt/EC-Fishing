import Foundation

/// Downloads NOAA predictions in UTC so the chart can use Florida local time.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct TideService: Sendable {
    let session: URLSession

    init(session: URLSession = .shared) {
        self.session = session
    }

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
            throw URLError(.cannotParseResponse)
        }
        let isPartial = events.isEmpty || (station.hourly && samples.count < 2)
        return TideDay(start: start, end: end, timeZone: timeZone, samples: samples, events: events, isPartial: isPartial)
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
        return payload.points(in: start..<end)
    }
}
