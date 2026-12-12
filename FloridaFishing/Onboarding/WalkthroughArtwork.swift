//
//  WalkthroughArtwork.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Illustrates each step. The surrounding page supplies the instructions for VoiceOver.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct WalkthroughArtwork: View {
    let page: WalkthroughPage
    let active: Bool
    let colors: AtlasColors

    private let chart = Color(red: 0.035, green: 0.19, blue: 0.25)
    private let water = Color(red: 0.48, green: 0.89, blue: 0.88)
    private let coral = Color(red: 1, green: 0.70, blue: 0.48)

    var body: some View {
        Group {
            switch page {
            case .spots: pier
            case .conditions: conditions
            case .parking: route
            }
        }
        .clipShape(RoundedRectangle(cornerRadius: 20))
        .overlay {
            RoundedRectangle(cornerRadius: 20).strokeBorder(colors.line, lineWidth: 1)
        }
        .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
    }

    private var pier: some View {
        ZStack(alignment: .bottomTrailing) {
            GeometryReader { frame in
                Image("WalkthroughPier")
                    .resizable()
                    .scaledToFill()
                    .frame(width: frame.size.width, height: frame.size.height, alignment: .leading)
                    .clipped()
            }
            LinearGradient(colors: [.clear, chart.opacity(0.55)], startPoint: .center, endPoint: .bottom)
            VStack(alignment: .trailing, spacing: 14) {
                Image(systemName: "circle.lefthalf.filled")
                    .font(.system(size: 19, weight: .medium))
                    .rotationEffect(.degrees(90))
                    .foregroundStyle(coral)
                    .padding(9)
                    .background(chart.opacity(0.86), in: Circle())
                    .overlay { Circle().strokeBorder(water.opacity(0.5), lineWidth: 1) }
                    .walkthroughBob(active: active)
                    .walkthroughEntrance(active: active, delay: 0.12)
                ViewThatFits(in: .horizontal) {
                    HStack(spacing: 6) { accessBadges }
                    VStack(alignment: .trailing, spacing: 6) { accessBadges }
                }
            }
            .padding(14)
        }
    }

    @ViewBuilder private var accessBadges: some View {
        badge("Pier", icon: "mappin", tint: water)
            .walkthroughEntrance(active: active, delay: 0.24)
        badge("Shore", icon: "water.waves", tint: water)
            .walkthroughEntrance(active: active, delay: 0.34)
        badge("Access", icon: "line.3.horizontal.decrease.circle", tint: coral)
            .walkthroughEntrance(active: active, delay: 0.44)
    }

    private var conditions: some View {
        ZStack {
            chart
            Canvas { context, size in
                var guides = Path()
                for level in [0.37, 0.53, 0.69] {
                    guides.move(to: CGPoint(x: size.width * 0.08, y: size.height * level))
                    guides.addLine(to: CGPoint(x: size.width * 0.92, y: size.height * level))
                }
                context.stroke(guides, with: .color(water.opacity(0.12)), lineWidth: 1)
            }
            TideLine(filled: true)
                .fill(.linearGradient(colors: [water.opacity(0.30), water.opacity(0.02)],
                                      startPoint: .center, endPoint: .bottom))
                .walkthroughArtworkFade(active: active)
            WalkthroughTrace(line: TideLine(), tint: water, active: active)
            tideMarkers
            VStack(alignment: .leading) {
                badge("Example tide", icon: "water.waves", tint: water)
                Spacer()
                HStack(spacing: 6) {
                    badge("Weather", icon: "cloud.sun", tint: water)
                        .walkthroughChartEntrance(.weather, active: active)
                    badge("Alerts", icon: "exclamationmark.triangle", tint: coral)
                        .walkthroughChartEntrance(.alerts, active: active)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(14)
        }
    }

    private var tideMarkers: some View {
        GeometryReader { frame in
            tideMarker("High tide", x: 0.36, y: 0.37, above: true, in: frame.size)
                .walkthroughChartEntrance(.highTide, active: active)
            tideMarker("Low tide", x: 0.64, y: 0.66, above: false, in: frame.size)
                .walkthroughChartEntrance(.lowTide, active: active)
        }
    }

    private func tideMarker(_ label: LocalizedStringKey, x: CGFloat, y: CGFloat, above: Bool, in size: CGSize) -> some View {
        ZStack {
            Circle()
                .strokeBorder(water, lineWidth: 2)
                .background(chart, in: Circle())
                .frame(width: 9, height: 9)
            Text(label)
                .font(.caption2.weight(.semibold))
                .foregroundStyle(water)
                .fixedSize()
                .offset(y: above ? -18 : 18)
        }
        .position(x: x * size.width, y: y * size.height)
    }

    private var route: some View {
        ZStack {
            routeBackground
            WalkthroughTrace(line: FishingRoute(), tint: water, active: active, dash: [5, 6])
            GeometryReader { frame in
                routeMarker("Parking", icon: "parkingsign", tint: coral)
                    .position(x: frame.size.width * 0.26, y: frame.size.height * 0.65)
                    .walkthroughChartEntrance(.parking, active: active)
                routeMarker("Fishing spot", icon: "mappin", tint: water)
                    .position(x: frame.size.width * 0.74, y: frame.size.height * 0.39)
                    .walkthroughChartEntrance(.fishingSpot, active: active)
            }
            VStack(alignment: .trailing) {
                Spacer()
                badge("Share visit plan", icon: "square.and.arrow.up", tint: water)
                    .walkthroughChartEntrance(.share, active: active)
            }
            .frame(maxWidth: .infinity, alignment: .trailing)
            .padding(14)
        }
    }

    private func routeMarker(_ label: LocalizedStringKey, icon: String, tint: Color) -> some View {
        ZStack {
            Circle()
                .strokeBorder(tint, lineWidth: 2)
                .background(chart, in: Circle())
                .frame(width: 10, height: 10)
            badge(label, icon: icon, tint: tint)
                .fixedSize()
                .offset(y: -24)
        }
    }

    private var routeBackground: some View {
        Canvas { context, size in
            let w = size.width
            let h = size.height
            var shoreline = Path()
            shoreline.move(to: CGPoint(x: w * 0.50, y: 0))
            shoreline.addCurve(to: CGPoint(x: w * 0.58, y: h),
                               control1: CGPoint(x: w * 0.70, y: h * 0.25),
                               control2: CGPoint(x: w * 0.35, y: h * 0.67))
            var land = shoreline
            land.addLine(to: CGPoint(x: 0, y: h))
            land.addLine(to: .zero)
            land.closeSubpath()
            context.fill(land, with: .color(Color(red: 0.12, green: 0.28, blue: 0.28)))
            context.stroke(shoreline, with: .color(water.opacity(0.28)), lineWidth: 2)

            var roads = Path()
            for end in [0.52, 0.65, 0.79] {
                roads.move(to: CGPoint(x: 0, y: h * (end + 0.04)))
                roads.addLine(to: CGPoint(x: w * 0.38, y: h * end))
            }
            roads.move(to: CGPoint(x: w * 0.23, y: h * 0.32))
            roads.addLine(to: CGPoint(x: w * 0.30, y: h * 0.89))
            context.stroke(roads, with: .color(water.opacity(0.20)), style: StrokeStyle(lineWidth: 2, lineCap: .round))
        }
        .background(chart)
    }

    private func badge(_ label: LocalizedStringKey, icon: String, tint: Color) -> some View {
        Label(label, systemImage: icon)
            .font(.caption.weight(.semibold))
            .foregroundStyle(tint)
            .padding(.horizontal, 9)
            .padding(.vertical, 8)
            .background(chart, in: RoundedRectangle(cornerRadius: 8))
            .overlay { RoundedRectangle(cornerRadius: 8).strokeBorder(tint.opacity(0.46), lineWidth: 1) }
    }
}

private struct TideLine: Shape {
    var filled = false

    func path(in rect: CGRect) -> Path {
        let width = rect.width
        let height = rect.height
        var line = Path()
        line.move(to: CGPoint(x: width * 0.08, y: height * 0.66))
        line.addCurve(
            to: CGPoint(x: width * 0.36, y: height * 0.37),
            control1: CGPoint(x: width * 0.18, y: height * 0.66),
            control2: CGPoint(x: width * 0.26, y: height * 0.37)
        )
        line.addCurve(
            to: CGPoint(x: width * 0.64, y: height * 0.66),
            control1: CGPoint(x: width * 0.46, y: height * 0.37),
            control2: CGPoint(x: width * 0.54, y: height * 0.66)
        )
        line.addCurve(
            to: CGPoint(x: width * 0.92, y: height * 0.44),
            control1: CGPoint(x: width * 0.74, y: height * 0.66),
            control2: CGPoint(x: width * 0.82, y: height * 0.44)
        )
        if filled {
            line.addLine(to: CGPoint(x: width * 0.92, y: height * 0.75))
            line.addLine(to: CGPoint(x: width * 0.08, y: height * 0.75))
            line.closeSubpath()
        }
        return line
    }
}

private struct FishingRoute: Shape {
    func path(in rect: CGRect) -> Path {
        let width = rect.width
        let height = rect.height
        var line = Path()
        line.move(to: CGPoint(x: width * 0.26, y: height * 0.65))
        line.addCurve(
            to: CGPoint(x: width * 0.74, y: height * 0.39),
            control1: CGPoint(x: width * 0.43, y: height * 0.65),
            control2: CGPoint(x: width * 0.46, y: height * 0.42)
        )
        return line
    }
}
