//
//  SavedView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Opens saved details from the bundled catalog without a network request.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SavedView: View {
    let model: ExploreViewModel
    let explore: () -> Void
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let colors = AtlasColors(scheme: scheme)
        Group {
            if model.savedSpots.isEmpty {
                ContentUnavailableView {
                    Label("Nothing in your tackle box yet.", systemImage: "bookmark")
                } description: {
                    Text("Save a spot and its parking details for later.")
                } actions: {
                    Button("Explore spots", action: explore)
                }
            } else {
                List(model.savedSpots) { spot in
                    NavigationLink(value: spot) { SpotRow(spot: spot) }
                        .listRowBackground(colors.paper)
                }
                .listStyle(.plain)
                .scrollContentBackground(.hidden)
                .frame(maxWidth: 550)
            }
        }
        .foregroundStyle(colors.ink)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(colors.paper)
        .navigationTitle("Saved spots")
    }
}
