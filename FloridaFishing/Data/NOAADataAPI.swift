//
//  NOAADataAPI.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Shares the NOAA Data API endpoint, units, and UTC date format across conditions requests.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
enum NOAADataAPI {
    enum ResponseError: Error {
        case noTidePredictions
        case rejected
    }

    struct ErrorRecord: Decodable {
        let message: String
    }

    static func request(
        stationID: String, product: String, parameters: [URLQueryItem],
        cachePolicy: URLRequest.CachePolicy = .useProtocolCachePolicy
    ) throws -> URLRequest {
        var endpoint = URLComponents()
        endpoint.scheme = "https"
        endpoint.host = "api.tidesandcurrents.noaa.gov"
        endpoint.path = "/api/prod/datagetter"
        endpoint.queryItems = [
            .init(name: "station", value: stationID),
            .init(name: "product", value: product),
            .init(name: "time_zone", value: "gmt"),
            .init(name: "units", value: "english"),
            .init(name: "application", value: "FloridaFishing"),
            .init(name: "format", value: "json")
        ] + parameters
        guard let url = endpoint.url else { throw URLError(.badURL) }
        return URLRequest(url: url, cachePolicy: cachePolicy, timeoutInterval: 15)
    }

    static func utcFormatter(_ format: String) -> DateFormatter {
        let formatter = DateFormatter()
        formatter.calendar = Calendar(identifier: .gregorian)
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.timeZone = .gmt
        formatter.dateFormat = format
        return formatter
    }
}
