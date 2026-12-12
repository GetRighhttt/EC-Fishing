//
//  AtlasMapStyle.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import MapKit
import SwiftUI

/// Uses the same map layer wherever the app shows fishing and parking pins.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
enum AtlasMapStyle: String, CaseIterable, Identifiable {
    case standard, satellite

    var id: Self { self }

    var title: String {
        switch self {
        case .standard: "Standard"
        case .satellite: "Satellite"
        }
    }

    var mapStyle: MapStyle {
        switch self {
        case .standard: .standard(elevation: .flat, pointsOfInterest: .excludingAll)
        case .satellite: .hybrid(elevation: .flat, pointsOfInterest: .excludingAll)
        }
    }
}
