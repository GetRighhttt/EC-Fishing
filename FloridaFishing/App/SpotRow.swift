//
//  SpotRow.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Displays the same name and access type in Explore and Saved.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotRow: View {
    let spot: SpotUIModel
    var showsVisitInfo = false
    var showsDisclosure = true
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let colors = AtlasColors(scheme: scheme)
        HStack(spacing: 11) {
            Image(systemName: spot.access == .pier ? "water.waves" : "figure.walk")
                .font(.caption.weight(.semibold))
                .foregroundStyle(colors.accent)
                .frame(width: 35, height: 35)
                .background(colors.soft, in: RoundedRectangle(cornerRadius: 9))
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 3) {
                Text(spot.name).font(.subheadline.weight(.semibold))
                Text("\(spot.town) · \(spot.accessTitle)")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
                if showsVisitInfo {
                    Text("Parking: \(spot.parking)")
                        .font(.caption)
                        .foregroundStyle(colors.muted)
                    if spot.licenseCovered {
                        Label("License covered", systemImage: "checkmark.circle")
                            .font(.caption.weight(.medium))
                            .foregroundStyle(colors.accent)
                    } else {
                        Text(spot.license)
                            .font(.caption)
                            .foregroundStyle(colors.muted)
                    }
                }
            }
            Spacer()
            if showsDisclosure {
                Image(systemName: "chevron.right")
                    .font(.caption.weight(.semibold))
                    .foregroundStyle(colors.muted)
                    .accessibilityHidden(true)
            }
        }
        .padding(.vertical, 9)
        .frame(minHeight: 51)
        .contentShape(Rectangle())
    }
}
