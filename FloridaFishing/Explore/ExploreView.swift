import MapKit
import SwiftUI

/// Keeps the selected spot readable while the visitor looks around the map.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct ExploreView<AppearanceButton: View>: View {
    @Bindable var model: ExploreViewModel
    @ViewBuilder let appearanceButton: () -> AppearanceButton

    @Environment(\.colorScheme) private var scheme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @FocusState private var searchFocused: Bool
    @State private var mapPosition = MapCameraPosition.automatic
    @State private var showList = false
    @State private var location = SpotLocationModel()

    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
        VStack(spacing: 0) {
            header
            searchControls
            if model.catalogFailed {
                ContentUnavailableView {
                    Label("Couldn’t load the fishing spots.", systemImage: "exclamationmark.circle")
                } description: {
                    Text("Give it another try.")
                } actions: {
                    Button("Try again") { model.reloadCatalog() }
                }
            } else if model.visibleSpots.isEmpty {
                ContentUnavailableView {
                    Label("No bites on this search.", systemImage: "magnifyingglass")
                } description: {
                    Text("Try another town or clear your filters.")
                } actions: {
                    if model.filter != .all {
                        Button("Clear filters") { model.filter = .all }
                    }
                }
            } else if showList {
                ScrollView {
                    LazyVStack(spacing: 0) {
                        ForEach(model.visibleSpots) { spot in
                            NavigationLink(value: spot) { SpotRow(spot: spot) }
                                .buttonStyle(.plain)
                            Divider()
                        }
                    }
                    .padding(.horizontal, 16)
                }
                .scrollDismissesKeyboard(.interactively)
            } else {
                coastMap
                selectionShelf
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(colors.paper)
        .foregroundStyle(colors.ink)
        .toolbar(.hidden, for: .navigationBar)
        .onChange(of: model.query) { _, _ in reframeSearch() }
        .onChange(of: model.filter) { _, _ in reframeSearch() }
        .onChange(of: showList) { _, _ in reframeSearch() }
        .onChange(of: location.result) { _, fix in
            guard let fix else { return }
            let region = MKCoordinateRegion(center: fix.coordinate, latitudinalMeters: 4_000, longitudinalMeters: 4_000)
            withAnimation(reduceMotion ? nil : .mapReframe) { mapPosition = .region(region) }
            location.clearResult()
        }
    }

    private var header: some View {
        HStack(spacing: 10) {
            Image(systemName: "water.waves")
                .font(.headline.weight(.semibold))
                .foregroundStyle(colors.onAccent)
                .frame(width: 35, height: 35)
                .background(colors.accent, in: RoundedRectangle(cornerRadius: 11))
                .accessibilityHidden(true)
            Text("EC Fishing")
                .font(.headline.weight(.heavy))
                .accessibilityAddTraits(.isHeader)
            Spacer(minLength: 6)
            Text("Northwest Florida")
                .font(.caption2)
                .foregroundStyle(colors.muted)
                .multilineTextAlignment(.trailing)
            appearanceButton()
                .frame(minWidth: 44, minHeight: 44)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 5)
    }

    private var searchControls: some View {
        VStack(spacing: 7) {
            HStack(spacing: 9) {
                Image(systemName: "magnifyingglass")
                    .accessibilityHidden(true)
                TextField("Search town or spot", text: $model.query,
                          prompt: Text("Search town or spot").foregroundStyle(colors.muted))
                    .focused($searchFocused)
                    .submitLabel(.search)
                    .onSubmit { searchFocused = false }
                    .autocorrectionDisabled()
                if !model.query.isEmpty {
                    Button("Clear search", systemImage: "xmark.circle.fill") { model.query = "" }
                        .labelStyle(.iconOnly)
                        .frame(minWidth: 44, minHeight: 44)
                }
            }
            .padding(.horizontal, 12)
            .frame(minHeight: 44)
            .foregroundStyle(colors.ink)
            .background(colors.soft, in: RoundedRectangle(cornerRadius: 12))

            ViewThatFits(in: .horizontal) {
                filterBar
                ScrollView(.horizontal) { filterBar }.scrollIndicators(.hidden)
            }
        }
        .padding(.horizontal, 14)
        .padding(.bottom, 8)
    }

    private var filterBar: some View {
        HStack(spacing: 5) {
            ForEach(ExploreViewModel.Filter.allCases) { filter in
                let active = model.filter == filter
                Button(filter.rawValue) { model.filter = filter }
                    .font(.caption.weight(.medium))
                    .fixedSize(horizontal: true, vertical: false)
                    .padding(.horizontal, 9)
                    .frame(minWidth: 44, minHeight: 44)
                    .foregroundStyle(active ? colors.onAccent : colors.ink)
                    .background(active ? colors.accent : .clear, in: Capsule())
                    .overlay { Capsule().strokeBorder(active ? .clear : colors.line) }
                    .accessibilityAddTraits(active ? .isSelected : [])
            }
            Button(showList ? "Map" : "List") {
                showList.toggle()
                searchFocused = false
            }
            .font(.caption.weight(.semibold))
            .frame(minWidth: 44, minHeight: 44)
            .foregroundStyle(colors.accent)
        }
        .buttonStyle(.plain)
        .fixedSize(horizontal: true, vertical: false)
    }

    private var coastMap: some View {
        Map(position: $mapPosition) {
            ForEach(model.visibleSpots) { spot in
                Annotation(spot.name, coordinate: spot.coordinate, anchor: .bottom) {
                    let selected = model.selectedID == spot.id
                    Button {
                        searchFocused = false
                        withAnimation(reduceMotion ? nil : .spotSelection) { model.selectedID = spot.id }
                    } label: {
                        Image(systemName: spot.access == .pier ? "water.waves" : "figure.walk")
                            .font(.caption.weight(.heavy))
                            .frame(width: 30, height: 30)
                            .foregroundStyle(colors.onAccent)
                            .background(colors.accent, in: Circle())
                            .overlay { Circle().strokeBorder(colors.paper, lineWidth: 2) }
                            .padding(3)
                            .overlay {
                                if selected { Circle().strokeBorder(colors.accent, lineWidth: 2) }
                            }
                            .frame(width: 44, height: 44)
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(spot.name)
                    .accessibilityAddTraits(selected ? .isSelected : [])
                }
                .annotationTitles(.hidden)
            }
        }
        .mapStyle(.standard(elevation: .flat, pointsOfInterest: .excludingAll))
        .overlay(alignment: .topTrailing) {
            Button {
                location.find()
            } label: {
                if location.status == .finding {
                    ProgressView().frame(width: 44, height: 44)
                } else {
                    Image(systemName: "location")
                        .font(.title3)
                        .frame(width: 44, height: 44)
                }
            }
            .buttonStyle(.plain)
            .foregroundStyle(colors.accent)
            .background(colors.paper, in: Circle())
            .padding(12)
            .accessibilityLabel("Center map on my location")
        }
        .overlay(alignment: .bottom) {
            if location.status == .denied || location.status == .unavailable {
                Button {
                    searchFocused = true
                } label: {
                    VStack(alignment: .leading, spacing: 3) {
                        Text(location.status == .denied ? "Location access is off." : "Couldn’t get a fix on your location.")
                            .font(.subheadline.weight(.semibold))
                        Text("Search for the town you’re fishing near.")
                            .font(.caption)
                    }
                    .padding(10)
                    .background(colors.paper, in: RoundedRectangle(cornerRadius: 10))
                }
                .buttonStyle(.plain)
                .padding(.bottom, 27)
            }
        }
        .frame(minHeight: 150, maxHeight: .infinity)
        .accessibilityIdentifier("fishingMap")
    }

    private var selectionShelf: some View {
        VStack(alignment: .leading, spacing: 1) {
            HStack {
                Text("Selected spot").font(.caption.weight(.semibold))
                Spacer()
                Text(model.visibleSpots.count == 1 ? "1 spot" : "\(model.visibleSpots.count) spots")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
            }
            .padding(.top, 10)
            if let spot = model.selectedSpot {
                NavigationLink(value: spot) { SpotRow(spot: spot) }
                    .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 16)
        .background(colors.paper)
    }

    private func reframeSearch() {
        let spots = model.visibleSpots
        guard !showList, let first = spots.first else { return }

        let region: MKCoordinateRegion
        if spots.count == 1 {
            region = MKCoordinateRegion(center: first.coordinate, latitudinalMeters: 1_800, longitudinalMeters: 1_800)
        } else {
            let latitudes = spots.map(\.latitude)
            let longitudes = spots.map(\.longitude)
            let south = latitudes.min() ?? first.latitude
            let north = latitudes.max() ?? first.latitude
            let west = longitudes.min() ?? first.longitude
            let east = longitudes.max() ?? first.longitude
            region = MKCoordinateRegion(
                center: .init(latitude: (south + north) / 2, longitude: (west + east) / 2),
                span: .init(latitudeDelta: max(0.02, (north - south) * 1.25),
                            longitudeDelta: max(0.02, (east - west) * 1.25))
            )
        }
        withAnimation(reduceMotion ? nil : .mapReframe) { mapPosition = .region(region) }
    }
}

/// Displays the same name and access type in Explore and Saved.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotRow: View {
    let spot: SpotUIModel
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
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.caption.weight(.semibold))
                .foregroundStyle(colors.muted)
                .accessibilityHidden(true)
        }
        .padding(.vertical, 9)
        .frame(minHeight: 51)
        .contentShape(Rectangle())
    }
}
