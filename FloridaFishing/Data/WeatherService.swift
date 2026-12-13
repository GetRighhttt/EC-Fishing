//
//  WeatherService.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Uses a public fishing spot for NWS requests, so the forecast works without location permission.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WeatherService: Sendable {
    private let session: URLSession

    init(session: URLSession = .shared) {
        self.session = session
    }

    func forecast(
        for coordinate: FishingSpot.Coordinate, in timeZone: TimeZone,
        startingAt firstDate: Date, now: Date = .now
    ) async throws -> SpotForecast {
        guard
            let lookup = URL(string: "https://api.weather.gov/points/\(point(for: coordinate))")
        else {
            throw URLError(.badURL)
        }
        let point = try await read(NWSResponse.Envelope<NWSResponse.Point>.self, at: lookup).properties
        guard
            point.forecastHourly.scheme == "https",
            point.forecastHourly.host == "api.weather.gov"
        else {
            throw URLError(.badURL)
        }

        let payload = try await read(NWSResponse.Envelope<NWSResponse.Forecast>.self, at: point.forecastHourly)
        return try payload.properties.forecast(in: timeZone, startingAt: firstDate, now: now)
    }

    func activeAlerts(at coordinate: FishingSpot.Coordinate, now: Date = .now) async throws -> [SpotWeatherAlert] {
        var url = URLComponents()
        url.scheme = "https"
        url.host = "api.weather.gov"
        url.path = "/alerts/active"
        url.queryItems = [.init(name: "point", value: point(for: coordinate))]
        guard let address = url.url else { throw URLError(.badURL) }
        let payload = try await read(NWSResponse.Alerts.self, at: address, cachePolicy: .reloadIgnoringLocalCacheData)
        return payload.activeAlerts(at: now)
    }

    private func read<T: Decodable>(
        _ type: T.Type, at url: URL, cachePolicy: URLRequest.CachePolicy = .useProtocolCachePolicy
    ) async throws -> T {
        var request = URLRequest(url: url, cachePolicy: cachePolicy, timeoutInterval: 15)
        request.setValue("application/geo+json", forHTTPHeaderField: "Accept")
        let contact = Bundle.main.object(forInfoDictionaryKey: "WeatherSupportContact") as? String
        let version = Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "1.2"
        let app = "FloridaFishing/\(version)"
        let userAgent = contact.flatMap { $0.isEmpty ? nil : "\(app) (\($0))" } ?? app
        request.setValue(userAgent, forHTTPHeaderField: "User-Agent")
        let (data, response) = try await session.data(for: request)
        try ConditionsHTTPError.validateResponse(response)
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        return try decoder.decode(type, from: data)
    }

    private func point(for coordinate: FishingSpot.Coordinate) -> String {
        let locale = Locale(identifier: "en_US_POSIX")
        return String(format: "%.4f,%.4f", locale: locale, coordinate.latitude, coordinate.longitude)
    }
}
