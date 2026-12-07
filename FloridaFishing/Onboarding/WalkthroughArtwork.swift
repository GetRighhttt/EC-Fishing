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
                HStack(spacing: 6) {
                    badge("Pier", icon: "mappin", tint: water)
                        .walkthroughEntrance(active: active, delay: 0.24)
                    badge("Shore", icon: "water.waves", tint: water)
                        .walkthroughEntrance(active: active, delay: 0.34)
                }
            }
            .padding(14)
        }
    }

    private var conditions: some View {
        ZStack(alignment: .topLeading) {
            chartBackground
            WalkthroughTrace(line: TideLine(), tint: water, active: active)
            HStack(spacing: 6) {
                badge("Weather", icon: "cloud.sun", tint: water)
                    .walkthroughChartEntrance(.weather, active: active)
                badge("Alerts", icon: "exclamationmark.triangle", tint: coral)
                    .walkthroughChartEntrance(.alerts, active: active)
            }
            .padding(14)
            badge("Tide predictions", icon: "water.waves", tint: water)
                .walkthroughChartEntrance(.tides, active: active)
                .padding(14)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
        }
    }

    private var route: some View {
        ZStack {
            chartBackground
            WalkthroughTrace(line: FishingRoute(), tint: water, active: active, dash: [5, 6])
            VStack {
                badge("Parking", icon: "parkingsign", tint: coral)
                    .walkthroughChartEntrance(.parking, active: active)
                    .frame(maxWidth: .infinity, alignment: .topTrailing)
                Spacer()
                badge("Save spot", icon: "bookmark", tint: water)
                    .walkthroughChartEntrance(.saved, active: active)
                    .frame(maxWidth: .infinity, alignment: .bottomLeading)
            }
            .padding(14)
        }
    }

    private var chartBackground: some View {
        Canvas { context, size in
            var grid = Path()
            for column in 1..<10 {
                let x = size.width * Double(column) / 10
                grid.move(to: CGPoint(x: x, y: 0))
                grid.addLine(to: CGPoint(x: x, y: size.height))
            }
            for row in 1..<8 {
                let y = size.height * Double(row) / 8
                grid.move(to: CGPoint(x: 0, y: y))
                grid.addLine(to: CGPoint(x: size.width, y: y))
            }
            context.stroke(grid, with: .color(water.opacity(0.18)), lineWidth: 1)
        }
        .background {
            LinearGradient(colors: [chart, chart.opacity(0.90)], startPoint: .topLeading, endPoint: .bottomTrailing)
        }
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
    func path(in rect: CGRect) -> Path {
        let width = rect.width
        let height = rect.height
        var line = Path()
        line.move(to: CGPoint(x: width * 0.08, y: height * 0.66))
        line.addCurve(
            to: CGPoint(x: width * 0.36, y: height * 0.44),
            control1: CGPoint(x: width * 0.18, y: height * 0.66),
            control2: CGPoint(x: width * 0.26, y: height * 0.44)
        )
        line.addCurve(
            to: CGPoint(x: width * 0.64, y: height * 0.66),
            control1: CGPoint(x: width * 0.46, y: height * 0.44),
            control2: CGPoint(x: width * 0.54, y: height * 0.66)
        )
        line.addCurve(
            to: CGPoint(x: width * 0.92, y: height * 0.44),
            control1: CGPoint(x: width * 0.74, y: height * 0.66),
            control2: CGPoint(x: width * 0.82, y: height * 0.44)
        )
        return line
    }
}

private struct FishingRoute: Shape {
    func path(in rect: CGRect) -> Path {
        let width = rect.width
        let height = rect.height
        var line = Path()
        line.move(to: CGPoint(x: width * 0.83, y: height * 0.18))
        line.addCurve(
            to: CGPoint(x: width * 0.16, y: height * 0.83),
            control1: CGPoint(x: width * 0.83, y: height * 0.48),
            control2: CGPoint(x: width * 0.16, y: height * 0.52)
        )
        return line
    }
}
