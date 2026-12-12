//
//  ConditionsHTTPError.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Keeps HTTP status codes available for actionable request failure messages.
struct ConditionsHTTPError: Error {
    let statusCode: Int

    static func validateResponse(_ response: URLResponse) throws {
        guard let response = response as? HTTPURLResponse else {
            throw URLError(.badServerResponse)
        }
        guard (200..<300).contains(response.statusCode) else {
            throw Self(statusCode: response.statusCode)
        }
    }
}
