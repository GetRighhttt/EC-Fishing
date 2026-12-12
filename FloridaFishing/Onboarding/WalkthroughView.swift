//
//  WalkthroughView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Shares the intro pager between first launch and the replay opened from Explore.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WalkthroughView: View {
    let model: WalkthroughViewModel
    let isVisible: Bool

    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.colorScheme) private var scheme

    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
        VStack(spacing: 0) {
            header
            TabView(selection: Binding(get: { model.state.page }, set: model.show)) {
                ForEach(WalkthroughPage.allCases, id: \.self) { page in
                    ContentPage(page: page, active: isVisible && model.state.page == page, colors: colors)
                        .tag(page)
                }
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            footer
        }
        .frame(maxWidth: 520)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .foregroundStyle(colors.ink)
        .background(colors.paper.ignoresSafeArea())
    }

    private var header: some View {
        HStack(spacing: 9) {
            AtlasLaunchWave(progress: 1)
                .stroke(colors.accent, style: StrokeStyle(lineWidth: 1.8, lineCap: .round))
                .frame(width: 28, height: 28)
                .accessibilityHidden(true)
            Text("EC Fishing")
                .font(.headline)
            Spacer()
            Button(model.state.dismissTitle, action: model.finish)
                .font(.subheadline.weight(.semibold))
                .foregroundStyle(colors.accent)
                .frame(minWidth: 44, minHeight: 44)
                .accessibilityIdentifier("walkthroughSkip")
        }
        .padding(.horizontal, 22)
        .padding(.bottom, 7)
    }

    private var footer: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 5) {
                ForEach(WalkthroughPage.allCases, id: \.self) { page in
                    Capsule()
                        .fill(page.rawValue <= model.state.page.rawValue ? colors.accent : colors.line)
                        .frame(width: 22, height: 3)
                }
                Spacer()
                Text("Step \(model.state.page.rawValue + 1) of \(WalkthroughPage.allCases.count)")
                    .font(.caption.weight(.medium))
                    .foregroundStyle(colors.muted)
                    .accessibilityIdentifier("walkthroughStep")
            }
            HStack(spacing: 10) {
                if model.state.page != .spots {
                    Button {
                        withAnimation(reduceMotion ? nil : .walkthroughPage) { model.goBack() }
                    } label: {
                        Image(systemName: "chevron.left")
                            .font(.body.weight(.semibold))
                            .frame(width: 48, height: 50)
                            .background(colors.soft, in: RoundedRectangle(cornerRadius: 12))
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Back")
                    .accessibilityIdentifier("walkthroughBack")
                }
                Button {
                    withAnimation(reduceMotion ? nil : .walkthroughPage) { model.advance() }
                } label: {
                    HStack(spacing: 8) {
                        Text(model.state.advanceTitle)
                        Image(systemName: "arrow.right").accessibilityHidden(true)
                    }
                    .font(.body.weight(.semibold))
                    .padding(.horizontal, 12)
                    .padding(.vertical, 12)
                    .frame(maxWidth: .infinity, minHeight: 50)
                    .foregroundStyle(colors.onAccent)
                    .background(colors.accent, in: RoundedRectangle(cornerRadius: 12))
                }
                .buttonStyle(.plain)
                .accessibilityIdentifier("walkthroughContinue")
            }
        }
        .padding(.horizontal, 22)
        .padding(.top, 10)
        .padding(.bottom, 8)
        .background(alignment: .top) { colors.line.frame(height: 1) }
    }

    private struct ContentPage: View {
        let page: WalkthroughPage
        let active: Bool
        let colors: AtlasColors
        @Environment(\.dynamicTypeSize) private var typeSize

        var body: some View {
            GeometryReader { viewport in
                let width = max(0, viewport.size.width - 44)
                let height = typeSize.isAccessibilitySize ? width / 1.45
                    : min(width * 1.2, max(width / 1.13, viewport.size.height * 0.72))
                ScrollView {
                    VStack(alignment: .leading, spacing: 12) {
                        WalkthroughArtwork(page: page, active: active, colors: colors)
                            .frame(height: height)
                            .accessibilityHidden(true)
                        Text(page.title)
                            .font(.title2.bold())
                            .accessibilityAddTraits(.isHeader)
                        Text(page.detail)
                            .font(.body)
                            .foregroundStyle(colors.muted)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, 22)
                    .padding(.bottom, 18)
                }
                .scrollBounceBehavior(.basedOnSize)
            }
        }
    }
}
