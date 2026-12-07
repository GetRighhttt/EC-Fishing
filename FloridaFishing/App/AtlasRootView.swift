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

    let model: ExploreViewModel

    @State private var selectedTab = Tab.explore
    @State private var walkthrough = WalkthroughViewModel()
    @State private var showAbout = false
    @State private var showIntroHelp = false
    @AppStorage("atlasAppearance") private var appearance = Appearance.system
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var showSplash = true
    @State private var markSettled = false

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

    private var tabs: some View {
        TabView(selection: $selectedTab) {
            NavigationStack {
                ExploreView(model: model, onHelp: { showIntroHelp = true }) {
                    Menu("Appearance", systemImage: "circle.lefthalf.filled") {
                        Picker("Appearance", selection: $appearance) {
                            ForEach(Appearance.allCases, id: \.self) { choice in
                                Text(choice.rawValue).tag(choice)
                            }
                        }
                        Button {
                            showAbout = true
                        } label: {
                            Label("About and privacy", systemImage: "info.circle")
                        }
                    }
                    .labelStyle(.iconOnly)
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

            NavigationStack {
                SavedView(model: model) { selectedTab = .explore }
                    .navigationDestination(for: SpotUIModel.self) { spot in
                        SpotDetailView(spot: spot, explore: model)
                    }
            }
            .tabItem { Label("Saved", systemImage: "bookmark") }
            .tag(Tab.saved)
        }
        .sheet(isPresented: $showAbout) {
            NavigationStack {
                AboutView()
                    .toolbar {
                        ToolbarItem(placement: .confirmationAction) {
                            Button("Done") { showAbout = false }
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
