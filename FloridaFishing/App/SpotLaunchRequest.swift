//
//  SpotLaunchRequest.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import Observation

/// Keeps an incoming search or shortcut destination until the app can show it.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
@MainActor
@Observable
final class SpotLaunchRequest {
    enum Destination: Equatable {
        case details(String)
        case savedDirections(String)
    }

    static let shared = SpotLaunchRequest()

    var destination: Destination?
}
