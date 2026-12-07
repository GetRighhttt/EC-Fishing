import Foundation

/// Reads the newest NOAA measurements for a catalog gauge and keeps either sensor usable on its own.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WaterObservationService: Sendable {
    private enum Product: String {
        case level = "water_level"
        case temperature = "water_temperature"
    }

    private struct Response: Decodable {
        struct Metadata: Decodable { let id: String }
        struct Record: Decodable {
            let t: String
            let v: String
        }
        struct APIError: Decodable { let message: String }

        let metadata: Metadata?
        let data: [Record]?
        let error: APIError?
    }

    let session: URLSession

    init(session: URLSession = .shared) {
        self.session = session
    }

    func latest(at station: WaterObservationStation, now: Date = .now) async throws -> WaterObservation {
        async let level = result(for: .level, station: station.id, now: now)
        async let temperature = result(for: .temperature, station: station.id, now: now)
        let (levelResult, temperatureResult) = try await (level, temperature)
        let levelReading = try? levelResult.get()
        let temperatureReading = try? temperatureResult.get()
        if levelReading == nil && temperatureReading == nil {
            _ = try levelResult.get()
            _ = try temperatureResult.get()
        }
        return WaterObservation(levelInFeet: levelReading, temperatureInFahrenheit: temperatureReading)
    }

    private func result(
        for product: Product, station: String, now: Date
    ) async throws -> Result<WaterObservation.Reading?, any Error> {
        do {
            return .success(try await fetch(product, station: station, now: now))
        } catch {
            try Task.checkCancellation()
            return .failure(error)
        }
    }

    private func fetch(_ product: Product, station: String, now: Date) async throws -> WaterObservation.Reading? {
        var endpoint = URLComponents()
        endpoint.scheme = "https"
        endpoint.host = "api.tidesandcurrents.noaa.gov"
        endpoint.path = "/api/prod/datagetter"
        var query: [URLQueryItem] = [
            .init(name: "date", value: "latest"),
            .init(name: "station", value: station),
            .init(name: "product", value: product.rawValue),
            .init(name: "time_zone", value: "gmt"),
            .init(name: "units", value: "english"),
            .init(name: "application", value: "FloridaFishing"),
            .init(name: "format", value: "json")
        ]
        if product == .level { query.append(.init(name: "datum", value: "MLLW")) }
        endpoint.queryItems = query
        guard let url = endpoint.url else { throw URLError(.badURL) }
        let request = URLRequest(url: url, cachePolicy: .reloadIgnoringLocalCacheData, timeoutInterval: 15)
        let (data, response) = try await session.data(for: request)
        try ConditionsHTTPError.validateResponse(response)
        let payload = try JSONDecoder().decode(Response.self, from: data)
        if payload.error?.message.localizedCaseInsensitiveContains("no data") == true { return nil }
        guard let records = payload.data else { throw URLError(.cannotParseResponse) }
        if records.isEmpty { return nil }
        guard payload.metadata?.id == station else { throw URLError(.cannotParseResponse) }

        let formatter = DateFormatter()
        formatter.calendar = Calendar(identifier: .gregorian)
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.timeZone = .gmt
        formatter.dateFormat = "yyyy-MM-dd HH:mm"
        return records.compactMap { record -> WaterObservation.Reading? in
            guard let timestamp = formatter.date(from: record.t), let value = Double(record.v), value.isFinite,
                  (-5 * 60...30 * 60).contains(now.timeIntervalSince(timestamp)) else { return nil }
            return .init(value: value, measuredAt: timestamp)
        }.max { $0.measuredAt < $1.measuredAt }
    }
}
