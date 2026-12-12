//
//  FishingAccessOverlays.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import MapKit
import SwiftUI

/// Draws charted fishing access in Directions when the visitor shows it.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
@MainActor
struct FishingAccessOverlays {
    private struct Line: Identifiable {
        let segment: FishingAccessArea.Segment
        let coordinates: [CLLocationCoordinate2D]

        var id: String { segment.id }
    }

    private let area: FishingAccessArea?
    private let lines: [Line]

    init(spotID: String) {
        let area = FishingAccessCatalog.area(for: spotID)
        self.area = area
        lines = (area?.segments ?? []).map { segment in
            Line(segment: segment, coordinates: segment.coordinates.map {
                CLLocationCoordinate2D(latitude: $0.latitude, longitude: $0.longitude)
            })
        }
    }

    var isEmpty: Bool { lines.isEmpty }
    var coordinates: [CLLocationCoordinate2D] { lines.flatMap(\.coordinates) }

    @MapContentBuilder var mapContent: some MapContent {
        ForEach(lines) { line in
            MapPolyline(coordinates: line.coordinates)
                .stroke(.black.opacity(0.65), style: line.segment.rule.stroke(width: 7))
            MapPolyline(coordinates: line.coordinates)
                .stroke(line.segment.rule.tint, style: line.segment.rule.stroke(width: 4))
        }
    }

    @ViewBuilder func legend(colors: AtlasColors) -> some View {
        if let area {
            VStack(alignment: .leading, spacing: 6) {
                ForEach(area.segments) { segment in
                    Label {
                        Text(segment.label)
                            .foregroundStyle(colors.ink)
                    } icon: {
                        Image(systemName: segment.rule.symbol)
                            .foregroundStyle(segment.rule.tint)
                    }
                    .font(.subheadline)
                }
                Text("Charted lines are approximate. Follow posted signs and fishing rules.")
                    .foregroundStyle(colors.muted)
                ViewThatFits(in: .horizontal) {
                    HStack(spacing: 16) { sourceLinks(area) }
                    VStack(alignment: .leading) { sourceLinks(area) }
                }
                .tint(colors.accent)
            }
            .font(.caption)
            .accessibilityIdentifier("directionsFishingAccessLegend")
        }
    }

    @ViewBuilder private func sourceLinks(_ area: FishingAccessArea) -> some View {
        Link("Fishing rules", destination: area.rulesURL)
        Link("NOAA chart data", destination: area.mapURL)
    }
}

private extension FishingAccessArea.Segment.Rule {
    var tint: Color {
        switch self {
        case .fishing: .mint
        case .noFishing: .red
        }
    }

    var symbol: String {
        switch self {
        case .fishing: "checkmark.circle"
        case .noFishing: "nosign"
        }
    }

    func stroke(width: CGFloat) -> StrokeStyle {
        StrokeStyle(lineWidth: width, lineCap: .round, lineJoin: .round, dash: self == .fishing ? [] : [6, 5])
    }
}
