//
//  NearbyEssentialsView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/7/26.
//

import SwiftUI

/// Shows optional Apple Maps results beneath the catalog's visit information.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-07
struct NearbyEssentialsView: View {
    @State private var model: NearbyEssentialsViewModel
    @State private var isExpanded = false
    @Environment(\.colorScheme) private var scheme

    init(spot: SpotUIModel) {
        _model = State(initialValue: NearbyEssentialsViewModel(coordinate: spot.coordinate))
    }

    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
        DisclosureGroup(isExpanded: $isExpanded) {
            if isExpanded {
                VStack(alignment: .leading, spacing: 8) {
                    categoryMenu
                    results
                }
                .padding(.top, 6)
                .task(id: model.request) { [request = model.request] in
                    if let request { await model.load(request) }
                }
            }
        } label: {
            Label("Nearby essentials", systemImage: "mappin.and.ellipse")
                .font(.subheadline.weight(.semibold))
                .frame(minHeight: 44)
        }
        .onChange(of: isExpanded) {
            if !isExpanded { model.clear() }
        }
        .tint(colors.accent)
    }

    private var categoryMenu: some View {
        Menu {
            ForEach(NearbyEssentialsViewModel.Category.allCases, id: \.self) { category in
                Button(category.title) { model.select(category) }
            }
        } label: {
            Label(model.category?.title ?? "Choose a category", systemImage: "line.3.horizontal.decrease.circle")
                .frame(minHeight: 44)
        }
        .font(.subheadline.weight(.semibold))
    }

    @ViewBuilder private var results: some View {
        switch model.state {
        case .idle:
            EmptyView()
        case .loading:
            FishingProgress("Looking up nearby places")
                .font(.caption)
        case .ready(let places) where places.isEmpty:
            Text("Apple Maps found no matching places nearby.")
                .font(.caption)
                .foregroundStyle(colors.muted)
        case .ready(let places):
            Text("Apple Maps · Straight-line distance from the fishing spot")
                .font(.caption)
                .foregroundStyle(colors.muted)
            ForEach(places) { place in
                Button {
                    place.mapItem.openInMaps()
                } label: {
                    HStack(spacing: 8) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(place.name).font(.subheadline.weight(.semibold))
                            Text(place.distance).font(.caption).foregroundStyle(colors.muted)
                        }
                        Spacer(minLength: 0)
                        Image(systemName: "arrow.up.right").font(.caption)
                            .accessibilityHidden(true)
                    }
                    .frame(minHeight: 44)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityHint("Opens in Apple Maps")
            }
        case .failed(let failure):
            if let guidance = failure.guidance {
                Text(guidance).font(.caption).foregroundStyle(colors.muted)
            }
            Text("Couldn’t load nearby places.").font(.subheadline)
            if let category = model.category {
                Button("Try again") { model.select(category) }
                    .font(.subheadline)
                    .frame(minHeight: 44)
            }
        }
    }
}

private extension NearbyEssentialsViewModel.Category {
    var title: LocalizedStringKey {
        switch self {
        case .restrooms: "Restrooms"
        case .parking: "Parking options"
        case .baitShops: "Bait shops"
        }
    }
}
