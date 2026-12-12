//
//  WaterNowView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Shows measurements and their source beside the forecast and tide predictions.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WaterNowView: View {
    let state: SpotDetailViewModel.LoadState<WaterNowUIModel>
    let station: WaterObservationStation
    let refresh: () -> Void
    @Environment(\.colorScheme) private var scheme

    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
        VStack(alignment: .leading, spacing: 9) {
            Label("Water now", systemImage: "water.waves")
                .font(.headline)
                .accessibilityAddTraits(.isHeader)
            Text("\(station.name) · NOAA station")
                .font(.caption)
                .foregroundStyle(colors.muted)

            switch state {
            case .loading:
                FishingProgress("Getting the latest water observations")
                    .font(.subheadline)
            case .ready(let water):
                if water.readings.isEmpty {
                    Text("No recent water readings at this station.")
                        .font(.subheadline)
                }
                ForEach(water.readings) { reading in
                    VStack(alignment: .leading, spacing: 3) {
                        Text(reading.title).font(.subheadline.weight(.semibold))
                        Text(reading.value).font(.title3.bold()).monospacedDigit()
                        Text("Measured \(reading.measuredAt) local")
                            .font(.caption)
                            .foregroundStyle(colors.muted)
                    }
                    .accessibilityElement(children: .combine)
                }
            case .failed(let failure):
                if let guidance = failure.guidance {
                    Text(guidance).font(.caption).foregroundStyle(colors.muted)
                }
                Text("Couldn’t load water readings.").font(.subheadline)
            }

            ViewThatFits(in: .horizontal) {
                HStack(spacing: 15) { actions }
                VStack(alignment: .leading, spacing: 8) { actions }
            }
            .font(.subheadline)
        }
        .tint(colors.accent)
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(13)
        .background(colors.soft, in: RoundedRectangle(cornerRadius: 12))
    }

    @ViewBuilder private var actions: some View {
        if let url = URL(string: "https://tidesandcurrents.noaa.gov/stationhome.html?id=\(station.id)") {
            Link("View NOAA station", destination: url)
        }
        switch state {
        case .loading: EmptyView()
        case .ready: Button("Refresh", action: refresh).accessibilityLabel("Refresh water readings")
        case .failed: Button("Try again", action: refresh).accessibilityLabel("Retry water readings")
        }
    }
}
