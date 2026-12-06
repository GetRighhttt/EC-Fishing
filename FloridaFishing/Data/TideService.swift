import Foundation

/// Downloads NOAA predictions in UTC so the chart can use Florida local time.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct TideService: Sendable {
    private struct Response: Decodable {
        let predictions: [Record]
    }

    private struct Record: Decodable {
        let t: String
        let v: String
        let type: String?
    }

    let session: URLSession

    init(session: URLSession = .shared) {
        self.session = session
    }

    func predictions(station: FishingSpot.TideStation, now: Date = .now) async throws -> TideDay {
        var florida = Calendar(identifier: .gregorian)
        florida.timeZone = TideDay.timeZone
        let start = florida.startOfDay(for: now)
        let end = florida.date(byAdding: .day, value: 1, to: start) ?? start.addingTimeInterval(86_400)

        async let hourly = hourlySamples(station: station, start: start, end: end)
        async let highLow = fetch(station: station.id, interval: "hilo", start: start, end: end)
        let (samples, events) = try await (hourly, highLow)
        guard !samples.isEmpty || !events.isEmpty else { throw URLError(.cannotParseResponse) }
        return TideDay(start: start, end: end, samples: samples, events: events)
    }

    private func hourlySamples(station: FishingSpot.TideStation, start: Date, end: Date) async throws -> [TidePoint] {
        guard station.hourly else { return [] }
        do {
            return try await fetch(station: station.id, interval: "h", start: start, end: end)
        } catch {
            try Task.checkCancellation()
            return []
        }
    }

    private func fetch(station: String, interval: String, start: Date, end: Date) async throws -> [TidePoint] {
        let formatter = DateFormatter()
        formatter.calendar = Calendar(identifier: .gregorian)
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.timeZone = .gmt
        formatter.dateFormat = "yyyyMMdd"

        var endpoint = URLComponents()
        endpoint.scheme = "https"
        endpoint.host = "api.tidesandcurrents.noaa.gov"
        endpoint.path = "/api/prod/datagetter"
        endpoint.queryItems = [
            .init(name: "begin_date", value: formatter.string(from: start)),
            .init(name: "end_date", value: formatter.string(from: end)),
            .init(name: "station", value: station),
            .init(name: "product", value: "predictions"),
            .init(name: "datum", value: "MLLW"),
            .init(name: "time_zone", value: "gmt"),
            .init(name: "units", value: "english"),
            .init(name: "interval", value: interval),
            .init(name: "application", value: "FloridaFishing"),
            .init(name: "format", value: "json")
        ]
        guard let url = endpoint.url else { throw URLError(.badURL) }
        let request = URLRequest(url: url, timeoutInterval: 15)
        let (data, response) = try await session.data(for: request)
        guard let response = response as? HTTPURLResponse, (200..<300).contains(response.statusCode)
        else { throw URLError(.badServerResponse) }

        formatter.dateFormat = "yyyy-MM-dd HH:mm"
        let records = try JSONDecoder().decode(Response.self, from: data).predictions
        return records.compactMap { record in
            guard let time = formatter.date(from: record.t), (start..<end).contains(time),
                  let feet = Double(record.v), feet.isFinite else { return nil }
            return TidePoint(time: time, feet: feet, kind: record.type.flatMap(TidePoint.Kind.init(rawValue:)))
        }.sorted { $0.time < $1.time }
    }
}
