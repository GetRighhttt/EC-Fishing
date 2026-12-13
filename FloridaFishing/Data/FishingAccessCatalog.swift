//
//  FishingAccessCatalog.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import Foundation

/// Reads fishing access geometry separately from the spot and parking catalog.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
enum FishingAccessCatalog {
    private struct Record: Decodable {
        let rulesURL: URL
        let mapURL: URL
        let segments: [SegmentRecord]

        var area: FishingAccessArea? {
            guard rulesURL.scheme == "https", mapURL.scheme == "https" else { return nil }
            let mappedSegments = segments.compactMap(\.segment)
            guard !mappedSegments.isEmpty else { return nil }
            return FishingAccessArea(rulesURL: rulesURL, mapURL: mapURL, segments: mappedSegments)
        }
    }

    private struct SegmentRecord: Decodable {
        let id: String
        let label: String
        let rule: FishingAccessArea.Segment.Rule
        let coordinates: [CoordinateRecord]

        var segment: FishingAccessArea.Segment? {
            guard
                coordinates.count > 1,
                coordinates.allSatisfy({ (-90...90).contains($0.latitude) && (-180...180).contains($0.longitude) })
            else {
                return nil
            }
            return FishingAccessArea.Segment(
                id: id, label: label, rule: rule,
                coordinates: coordinates.map { .init(latitude: $0.latitude, longitude: $0.longitude) }
            )
        }
    }

    private struct CoordinateRecord: Decodable {
        let latitude: Double
        let longitude: Double
    }

    private static let bundled: [String: FishingAccessArea] = {
        guard
            let url = Bundle.main.url(forResource: "FishingAccess", withExtension: "json"),
            let data = try? Data(contentsOf: url),
            let records = try? JSONDecoder().decode([String: Record].self, from: data)
        else {
            return [:]
        }
        return records.compactMapValues(\.area)
    }()

    static func area(for spotID: String) -> FishingAccessArea? {
        bundled[spotID]
    }
}
