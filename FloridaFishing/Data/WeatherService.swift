import Foundation

/// Uses a public fishing spot for NWS requests, so the forecast works without location permission.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WeatherService: Sendable {
    private struct Envelope<Properties: Decodable>: Decodable {
        let properties: Properties
    }

    private struct Point: Decodable {
        let forecastHourly: URL
    }

    private struct Forecast: Decodable {
        let generatedAt: Date
        let periods: [Period]

        struct Period: Decodable {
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
    }

    private struct Alerts: Decodable {
        struct Feature: Decodable {
            let id: String
            let properties: Properties

            struct Properties: Decodable {
                let event: String
                let headline: String?
                let expires: Date
                let ends: Date?
            }
        }

        let features: [Feature]
    }

    let session: URLSession

    init(session: URLSession = .shared) {
        self.session = session
    }

    func forecast(
        for coordinate: FishingSpot.Coordinate, in timeZone: TimeZone,
        startingAt firstDate: Date, now: Date = .now
    ) async throws -> SpotForecast {
        guard let lookup = URL(string: "https://api.weather.gov/points/\(point(for: coordinate))")
        else { throw URLError(.badURL) }
        let point = try await read(Envelope<Point>.self, at: lookup).properties
        guard point.forecastHourly.scheme == "https", point.forecastHourly.host == "api.weather.gov"
        else { throw URLError(.badURL) }

        let payload = try await read(Envelope<Forecast>.self, at: point.forecastHourly).properties
        guard !payload.periods.isEmpty else { throw URLError(.cannotParseResponse) }
        func hours(for day: VisitDay) -> [ForecastHour] {
            let interval = day.interval(from: firstDate, in: timeZone)
            return payload.periods.filter { period in
                period.endTime > now && (interval.start..<interval.end).contains(period.startTime)
            }.map { period in
                ForecastHour(
                    start: period.startTime, temperature: period.temperature, unit: period.temperatureUnit,
                    summary: period.shortForecast, windSpeed: period.windSpeed, windDirection: period.windDirection,
                    rainChance: period.probabilityOfPrecipitation?.value
                )
            }
        }
        let hoursByDay = Dictionary(uniqueKeysWithValues: VisitDay.allCases.map { ($0, hours(for: $0)) })
        return SpotForecast(issued: payload.generatedAt, timeZone: timeZone, hoursByDay: hoursByDay)
    }

    func activeAlerts(at coordinate: FishingSpot.Coordinate, now: Date = .now) async throws -> [SpotWeatherAlert] {
        var url = URLComponents()
        url.scheme = "https"
        url.host = "api.weather.gov"
        url.path = "/alerts/active"
        url.queryItems = [.init(name: "point", value: point(for: coordinate))]
        guard let address = url.url else { throw URLError(.badURL) }
        let payload = try await read(Alerts.self, at: address, cachePolicy: .reloadIgnoringLocalCacheData)
        return payload.features.compactMap { feature in
            let alert = feature.properties
            guard alert.expires > now, (alert.ends ?? .distantFuture) > now else { return nil }
            return SpotWeatherAlert(id: feature.id, title: alert.event, headline: alert.headline, ends: alert.ends)
        }
    }

    private func read<T: Decodable>(
        _ type: T.Type, at url: URL, cachePolicy: URLRequest.CachePolicy = .useProtocolCachePolicy
    ) async throws -> T {
        var request = URLRequest(url: url, cachePolicy: cachePolicy, timeoutInterval: 15)
        request.setValue("application/geo+json", forHTTPHeaderField: "Accept")
        let contact = Bundle.main.object(forInfoDictionaryKey: "WeatherSupportContact") as? String
        let version = Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "1.1"
        let app = "FloridaFishing/\(version)"
        let userAgent = contact.flatMap { $0.isEmpty ? nil : "\(app) (\($0))" } ?? app
        request.setValue(userAgent, forHTTPHeaderField: "User-Agent")
        let (data, response) = try await session.data(for: request)
        guard let response = response as? HTTPURLResponse else { throw URLError(.badServerResponse) }
        guard (200..<300).contains(response.statusCode) else {
            throw ConditionsHTTPError(statusCode: response.statusCode)
        }
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        return try decoder.decode(type, from: data)
    }

    private func point(for coordinate: FishingSpot.Coordinate) -> String {
        let locale = Locale(identifier: "en_US_POSIX")
        return String(format: "%.4f,%.4f", locale: locale, coordinate.latitude, coordinate.longitude)
    }
}
