//
//  RequestFailure.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Maps service errors to recovery guidance shown by the conditions and Maps views.
enum RequestFailure {
    case connection
    case timeout
    case http(Int)
    case noTidePredictions
    case noaaRejected
    case invalidResponse
    case unavailable

    init(_ error: any Error) {
        if let http = error as? ConditionsHTTPError {
            self = .http(http.statusCode)
            return
        }
        if let noaa = error as? NOAADataAPI.ResponseError {
            self = noaa == .noTidePredictions ? .noTidePredictions : .noaaRejected
            return
        }
        if error is DecodingError {
            self = .invalidResponse
            return
        }
        switch (error as? URLError)?.code {
        case .notConnectedToInternet, .networkConnectionLost, .dataNotAllowed, .cannotFindHost, .dnsLookupFailed:
            self = .connection
        case .timedOut:
            self = .timeout
        case .cannotParseResponse, .badServerResponse:
            self = .invalidResponse
        default:
            self = .unavailable
        }
    }

    var guidance: String? {
        switch self {
        case .connection: String(localized: "No connection. Check your signal and try again.")
        case .timeout: String(localized: "The request took too long. Try again.")
        case .http(let status): httpGuidance(status)
        case .noTidePredictions: String(localized: "NOAA has no tide data for this request.")
        case .noaaRejected: String(localized: "NOAA returned an error instead of data.")
        case .invalidResponse: String(localized: "The service sent data the app couldn’t read.")
        case .unavailable: nil
        }
    }

    private func httpGuidance(_ status: Int) -> String {
        switch status {
        case 400: String(localized: "The service couldn’t use this request (HTTP \(status)).")
        case 401: String(localized: "The service requires sign-in (HTTP \(status)).")
        case 403: String(localized: "The service blocked access (HTTP \(status)).")
        case 404: String(localized: "The service couldn’t find the requested data (HTTP \(status)).")
        case 408: String(localized: "The service timed out waiting for the request (HTTP \(status)).")
        case 410: String(localized: "The service has removed this data (HTTP \(status)).")
        case 422: String(localized: "The service couldn’t process the request (HTTP \(status)).")
        case 429: String(localized: "The service is limiting requests. Give it a minute before trying again (HTTP \(status)).")
        case 500: String(localized: "The service hit an internal error (HTTP \(status)).")
        case 502: String(localized: "The service got a bad reply from its data source (HTTP \(status)).")
        case 503: String(localized: "The service is temporarily down. Check back before you wet a line (HTTP \(status)).")
        case 504: String(localized: "The service waited too long for its data source (HTTP \(status)).")
        case 500...599: String(localized: "The service ran into a server error (HTTP \(status)).")
        default: String(localized: "The service returned an unexpected response (HTTP \(status)).")
        }
    }
}
