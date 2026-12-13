//
//  AtlasRootView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import CoreSpotlight
import SwiftUI

/// Applies the saved appearance and hands off from the system launch screen.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct AtlasRootView: View {
    private enum Appearance: String, CaseIterable {
        case system = "System"
        case light = "Light"
        case dark = "Dark"

        var colorScheme: ColorScheme? {
            switch self {
            case .system: nil
            case .light: .light
            case .dark: .dark
            }
        }
    }

    private enum Tab: Hashable { case explore, saved }

    private enum ExploreSheet: String, Identifiable {
        case help, about

        var id: Self { self }
    }

    private struct SavedSpotDirections: Hashable {
        let spot: SpotUIModel
    }

    let model: ExploreViewModel

    @State private var selectedTab = Tab.explore
    @State private var explorePath: [SpotUIModel] = []
    @State private var savedPath = NavigationPath()
    @State private var walkthrough = WalkthroughViewModel()
    @State private var exploreSheet: ExploreSheet?
    @State private var showIntroHelp = false
    @AppStorage("atlasAppearance") private var appearance = Appearance.system
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var showSplash = true
    @State private var markSettled = false

    private var readySpotDestination: SpotLaunchRequest.Destination? {
        guard
            !showSplash,
            walkthrough.state.presentation != .firstLaunch,
            !model.catalogFailed
        else {
            return nil
        }
        return SpotLaunchRequest.shared.destination
    }

    var body: some View {
        Group {
            if walkthrough.state.presentation == .firstLaunch {
                WalkthroughView(model: walkthrough, isVisible: !showSplash)
            } else {
                tabs
            }
        }
        .allowsHitTesting(!showSplash)
        .accessibilityHidden(showSplash)
        .overlay {
            if showSplash {
                AtlasSplashView(settled: markSettled)
                    .transition(.opacity)
                    .allowsHitTesting(false)
                    .accessibilityHidden(true)
            }
        }
        .modifier(AtlasTint())
        .preferredColorScheme(appearance.colorScheme)
        .task(id: model.catalogFailed) {
            guard !model.catalogFailed else { return }
            await SpotSearchIndex.update(spots: model.spots)
        }
        .onContinueUserActivity(CSSearchableItemActionType) { activity in
            if let id = activity.userInfo?[CSSearchableItemActivityIdentifier] as? String {
                SpotLaunchRequest.shared.destination = .details(id)
            }
        }
        .onChange(of: readySpotDestination, initial: true) { _, destination in
            if let destination { openSpotDestination(destination) }
        }
        .task {
            guard showSplash else { return }
            if reduceMotion {
                showSplash = false
                return
            }
            withAnimation(.atlasLaunch) { markSettled = true }
            do {
                try await Task.sleep(for: .seconds(Animation.atlasLaunchDuration))
                withAnimation(.atlasHandoff) { showSplash = false }
            } catch {
                showSplash = false
            }
        }
    }

    private func openSpotDestination(_ destination: SpotLaunchRequest.Destination) {
        SpotLaunchRequest.shared.destination = nil

        switch destination {
        case .details(let id):
            guard let spot = model.spots.first(where: { $0.id == id }) else { return }
            selectedTab = .explore
            explorePath = [spot]
        case .savedDirections(let id):
            guard let spot = model.savedSpots.first(where: { $0.id == id }) else { return }
            selectedTab = .saved
            var path = NavigationPath()
            path.append(spot)
            path.append(SavedSpotDirections(spot: spot))
            savedPath = path
        }

        exploreSheet = nil
        showIntroHelp = false
        walkthrough.endReplay()
    }

    private var tabs: some View {
        TabView(selection: $selectedTab) {
            NavigationStack(path: $explorePath) {
                ExploreView(model: model) {
                    Menu {
                        Button("Help & FAQ", systemImage: "questionmark.circle") { exploreSheet = .help }
                        Picker("Appearance", selection: $appearance) {
                            ForEach(Appearance.allCases, id: \.self) { choice in
                                Text(choice.rawValue).tag(choice)
                            }
                        }
                        .pickerStyle(.menu)
                        Button("About & Privacy", systemImage: "info.circle") { exploreSheet = .about }
                        Button("Replay intro", systemImage: "arrow.counterclockwise") { showIntroHelp = true }
                    } label: {
                        Label("More", systemImage: "ellipsis.circle")
                            .labelStyle(.iconOnly)
                            .font(.title3)
                            .frame(width: 44, height: 44)
                            .contentShape(Rectangle())
                    }
                    .accessibilityLabel("More")
                }
                .alert("Replay the intro?", isPresented: $showIntroHelp) {
                    Button("Replay intro", action: walkthrough.startReplay)
                    Button("Cancel", role: .cancel) {}
                } message: {
                    Text("See how to find fishing spots, check conditions, and plan a visit.")
                }
                .navigationDestination(for: SpotUIModel.self) { spot in
                    SpotDetailView(spot: spot, explore: model)
                }
            }
            .tabItem { Label("Explore", systemImage: "map") }
            .tag(Tab.explore)

            NavigationStack(path: $savedPath) {
                SavedView(model: model) { selectedTab = .explore }
                    .navigationDestination(for: SpotUIModel.self) { spot in
                        SpotDetailView(spot: spot, explore: model)
                    }
                    .navigationDestination(for: SavedSpotDirections.self) { destination in
                        SpotDirectionsView(spot: destination.spot)
                    }
            }
            .tabItem { Label("Saved", systemImage: "bookmark") }
            .tag(Tab.saved)
        }
        .sheet(item: $exploreSheet) { sheet in
            NavigationStack {
                Group {
                    switch sheet {
                    case .help: HelpView()
                    case .about: AboutView()
                    }
                }
                .toolbar {
                    ToolbarItem(placement: .confirmationAction) {
                        Button("Done") { exploreSheet = nil }
                    }
                }
            }
        }
        .fullScreenCover(isPresented: Binding(
            get: { walkthrough.state.presentation == .replay },
            set: { if !$0 { walkthrough.endReplay() } }
        )) {
            WalkthroughView(model: walkthrough, isVisible: true)
        }
    }
}

private struct AtlasTint: ViewModifier {
    @Environment(\.colorScheme) private var scheme

    func body(content: Content) -> some View {
        content.tint(AtlasColors(scheme: scheme).accent)
    }
}

private struct AtlasSplashView: View {
    @Environment(\.colorScheme) private var scheme
    let settled: Bool

    var body: some View {
        let colors = AtlasColors(scheme: scheme)
        ZStack {
            colors.launch.ignoresSafeArea()
            VStack(spacing: 14) {
                AtlasLaunchWave(progress: settled ? 1 : 0)
                    .stroke(colors.launchInk, style: StrokeStyle(lineWidth: 4.1, lineCap: .round, lineJoin: .round))
                    .frame(width: 65, height: 62)
                    .scaleEffect(settled ? 1 : 1.06)
                Text("EC Fishing")
                    .font(.system(size: 34, weight: .bold))
                    .foregroundStyle(colors.launchInk)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .ignoresSafeArea()
    }
}
