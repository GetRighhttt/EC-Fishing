import MapKit
import SwiftUI

/// Keeps the selected spot readable while the visitor looks around the map.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct ExploreView<AppearanceButton: View>: View {
    @Bindable var model: ExploreViewModel
    let onHelp: () -> Void
    @ViewBuilder let appearanceButton: () -> AppearanceButton

    @Environment(\.colorScheme) private var scheme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @AppStorage("atlasMapStyle") private var mapStyle = AtlasMapStyle.standard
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
                    if model.hasFilters {
                        Button("Clear filters") { model.clearFilters() }
                    }
                }
            } else if showList {
                ScrollView {
                    LazyVStack(spacing: 0) {
                        ForEach(model.visibleSpots) { spot in
                            NavigationLink(value: spot) { SpotRow(spot: spot, showsVisitInfo: true) }
                                .buttonStyle(.plain)
                            Divider()
                        }
                    }
                    .padding(.horizontal, 16)
                }
                .scrollDismissesKeyboard(.interactively)
            } else {
                ZStack(alignment: .topTrailing) {
                    coastMap
                    mapActions
                }
                selectionShelf
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(colors.paper)
        .foregroundStyle(colors.ink)
        .toolbar(.hidden, for: .navigationBar)
        .onChange(of: model.query) { _, _ in reframeSearch() }
        .onChange(of: model.filter) { _, _ in reframeSearch() }
        .onChange(of: model.freeEntryOnly) { _, _ in reframeSearch() }
        .onChange(of: model.accessibleFishingOnly) { _, _ in reframeSearch() }
        .onChange(of: model.town) { _, _ in reframeSearch() }
        .onChange(of: model.region) { _, _ in reframeSearch() }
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
            regionMenu
            HStack(spacing: 0) {
                Button(action: onHelp) {
                    Image(systemName: "questionmark.circle")
                        .font(.title3)
                        .foregroundStyle(colors.accent)
                        .frame(width: 44, height: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Help")
                appearanceButton()
                    .frame(minWidth: 44, minHeight: 44)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 5)
    }

    private var regionMenu: some View {
        Menu {
            regionOption(nil, title: "All regions")
            ForEach(FishingSpot.Region.allCases) { region in
                regionOption(region, title: region.title)
            }
        } label: {
            HStack(spacing: 4) {
                Text(model.regionTitle)
                    .multilineTextAlignment(.trailing)
                Image(systemName: "chevron.down").accessibilityHidden(true)
            }
            .font(.caption.weight(.semibold))
            .foregroundStyle(colors.accent)
            .frame(minHeight: 44)
            .contentShape(Rectangle())
        }
        .accessibilityLabel("Fishing region")
        .accessibilityValue(model.regionTitle)
    }

    private func regionOption(_ region: FishingSpot.Region?, title: String) -> some View {
        Button {
            searchFocused = false
            model.selectRegion(region)
        } label: {
            if region == model.region, !model.isSearching {
                Label(title, systemImage: "checkmark")
            } else {
                Text(title)
            }
        }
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
                HStack(spacing: 12) {
                    townMenu.fixedSize(horizontal: true, vertical: false)
                    accessMenu.fixedSize(horizontal: true, vertical: false)
                    Spacer(minLength: 0)
                    mapListButton.fixedSize(horizontal: true, vertical: false)
                }

                VStack(alignment: .leading, spacing: 0) {
                    townMenu
                    HStack(spacing: 8) {
                        accessMenu
                        Spacer(minLength: 0)
                        mapListButton
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)

            ViewThatFits(in: .horizontal) {
                filterBar
                ScrollView(.horizontal) { filterBar }.scrollIndicators(.hidden)
            }
        }
        .padding(.horizontal, 14)
        .padding(.bottom, 8)
    }

    private var townMenu: some View {
        Menu {
            Picker("Town", selection: $model.town) {
                Text("All towns").tag(nil as String?)
                ForEach(model.towns, id: \.self) { town in
                    Text(town).tag(Optional(town))
                }
            }
        } label: {
            HStack(spacing: 5) {
                Text(model.town ?? "All towns")
                Image(systemName: "chevron.down").accessibilityHidden(true)
            }
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(colors.accent)
            .frame(minHeight: 44)
            .contentShape(Rectangle())
        }
        .accessibilityLabel("Town filter")
        .accessibilityValue(model.town ?? "All towns")
    }

    private var accessMenu: some View {
        let active = model.freeEntryOnly || model.accessibleFishingOnly
        return Menu {
            Toggle("Free entry", isOn: $model.freeEntryOnly)
            Toggle("Accessible fishing", isOn: $model.accessibleFishingOnly)
        } label: {
            HStack(spacing: 5) {
                if active {
                    Image(systemName: "checkmark.circle.fill").accessibilityHidden(true)
                }
                Text("Access")
                Image(systemName: "chevron.down").accessibilityHidden(true)
            }
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(colors.accent)
            .frame(minHeight: 44)
            .contentShape(Rectangle())
        }
        .accessibilityLabel("Fishing access filters")
        .accessibilityValue(accessFilterSummary)
    }

    private var accessFilterSummary: String {
        switch (model.freeEntryOnly, model.accessibleFishingOnly) {
        case (true, true): "Free entry and accessible fishing"
        case (true, false): "Free entry"
        case (false, true): "Accessible fishing"
        case (false, false): "Any"
        }
    }

    private var mapListButton: some View {
        Button(showList ? "Map" : "List") {
            showList.toggle()
            searchFocused = false
        }
        .buttonStyle(.plain)
        .font(.subheadline.weight(.semibold))
        .frame(minWidth: 44, minHeight: 44)
        .foregroundStyle(colors.accent)
    }

    private var filterBar: some View {
        HStack(spacing: 5) {
            ForEach(ExploreSearch.Filter.allCases) { filter in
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
        .mapStyle(mapStyle.mapStyle)
        .accessibilityIdentifier("fishingMap")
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
    }

    private var mapActions: some View {
        VStack(alignment: .trailing, spacing: 8) {
            if let spot = model.selectedSpot {
                NavigationLink {
                    SpotDirectionsView(spot: spot)
                } label: {
                    Label("Directions", systemImage: "location.fill")
                        .font(.subheadline.weight(.semibold))
                        .padding(.horizontal, 12)
                        .frame(minHeight: 44)
                        .background(colors.paper, in: Capsule())
                        .contentShape(Capsule())
                }
                .accessibilityLabel("Directions to \(spot.name)")
                .accessibilityIdentifier("mapDirections")
            }
            HStack(spacing: 8) {
                mapStyleMenu
                Button {
                    location.find()
                } label: {
                    Group {
                        if location.status == .finding {
                            FishingProgress("Finding your location")
                                .font(.caption.weight(.semibold))
                                .padding(.horizontal, 10)
                        } else {
                            Image(systemName: "scope").font(.title3)
                        }
                    }
                    .frame(minWidth: 44, minHeight: 44)
                    .background(colors.paper, in: Capsule())
                    .contentShape(Capsule())
                }
                .accessibilityLabel("Center map on my location")
                .accessibilityValue(location.status == .finding ? Text("Finding your location") : Text(""))
            }
        }
        .buttonStyle(.plain)
        .foregroundStyle(colors.accent)
        .padding(12)
    }

    private var mapStyleMenu: some View {
        Menu {
            Picker("Map style", selection: $mapStyle) {
                ForEach(AtlasMapStyle.allCases) { style in
                    Text(style.title).tag(style)
                }
            }
            .pickerStyle(.inline)
        } label: {
            Image(systemName: "square.3.layers.3d")
                .font(.title3)
                .frame(width: 44, height: 44)
                .background(colors.paper, in: Circle())
                .contentShape(Circle())
        }
        .accessibilityLabel("Map style")
        .accessibilityValue(mapStyle.title)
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
                NavigationLink(value: spot) { SpotRow(spot: spot, showsVisitInfo: true) }
                    .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 16)
        .background(colors.paper)
    }

    private func reframeSearch() {
        guard !showList else { return }
        let spots = model.visibleSpots
        let region: MKCoordinateRegion
        if spots.count == 1, let spot = spots.first {
            region = MKCoordinateRegion(center: spot.coordinate, latitudinalMeters: 1_800, longitudinalMeters: 1_800)
        } else if let bounds = FishingMapRegion.fitting(spots.map(\.coordinate), minimumSpan: 0.02, padding: 1.25) {
            region = bounds
        } else {
            return
        }
        withAnimation(reduceMotion ? nil : .mapReframe) { mapPosition = .region(region) }
    }
}
