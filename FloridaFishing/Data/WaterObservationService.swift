//
//  WaterObservationService.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Reads the newest NOAA measurements for a catalog gauge. Each sensor can report on its own.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WaterObservationService: Sendable {
    private let session: URLSession

    init(session: URLSession = .shared) {
        self.session = session
    }

    /// Returns available sensor readings and throws when no reading succeeds and a request failed.
    func latest(at station: WaterObservationStation, now: Date = .now) async throws -> WaterObservation {
        async let level = result(for: .level, station: station.id, now: now)
        async let temperature = result(for: .temperature, station: station.id, now: now)
        async let salinity = result(for: .salinity, station: station.id, now: now, enabled: station.reportsSalinity)
        let (levelResult, temperatureResult, salinityResult) = try await (level, temperature, salinity)
        let levelReading = try? levelResult.get()
        let temperatureReading = try? temperatureResult.get()
        let salinityReading = try? salinityResult.get()
        if levelReading == nil && temperatureReading == nil && salinityReading == nil {
            _ = try levelResult.get()
            _ = try temperatureResult.get()
            _ = try salinityResult.get()
        }
        return WaterObservation(
            levelInFeet: levelReading, temperatureInFahrenheit: temperatureReading, salinity: salinityReading
        )
    }

    private func result(
        for product: NOAAWaterResponse.Product, station: String, now: Date, enabled: Bool = true
    ) async throws -> Result<WaterObservation.Reading?, any Error> {
        guard enabled else { return .success(nil) }
        do {
            return .success(try await fetch(product, station: station, now: now))
        } catch {
            try Task.checkCancellation()
            return .failure(error)
        }
    }

    private func fetch(
        _ product: NOAAWaterResponse.Product, station: String, now: Date
    ) async throws -> WaterObservation.Reading? {
        var parameters: [URLQueryItem] = [.init(name: "date", value: "latest")]
        if product == .level { parameters.append(.init(name: "datum", value: "MLLW")) }
        let request = try NOAADataAPI.request(
            stationID: station, product: product.rawValue, parameters: parameters,
            cachePolicy: .reloadIgnoringLocalCacheData
        )
        let (data, response) = try await session.data(for: request)
        try ConditionsHTTPError.validateResponse(response)
        let payload = try JSONDecoder().decode(NOAAWaterResponse.self, from: data)
        return try payload.latestReading(for: product, stationID: station, now: now)
    }
}
