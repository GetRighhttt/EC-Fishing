import SwiftUI

/// Plots NOAA's hourly samples and labels the Florida local time.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct TideChart: View {
    let day: TideDay
    let tint: Color
    let line: Color

    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var revealed = false

    var body: some View {
        VStack(alignment: .leading, spacing: 7) {
            if day.samples.count > 1 {
                GeometryReader { proxy in
                    let points = chartPoints(size: proxy.size)
                    let path = Path { path in
                        path.addLines(points)
                    }
                    path.stroke(line, style: StrokeStyle(lineWidth: 1, lineCap: .round))
                    path.trimmedPath(from: 0, to: revealed || reduceMotion ? 1 : 0)
                        .stroke(tint, style: StrokeStyle(lineWidth: 2.5, lineCap: .round, lineJoin: .round))
                }
                .frame(height: 65)
                .accessibilityHidden(true)
                .task {
                    guard !reduceMotion else { return }
                    withAnimation(.tideTrace) { revealed = true }
                }
            }
            ForEach(day.events) { event in
                HStack {
                    Text(event.kind?.title ?? "Tide")
                    Text(event.time.formatted(TideDay.timeStyle))
                        .foregroundStyle(.secondary)
                    Spacer()
                    Text("\(event.feet.formatted(.number.precision(.fractionLength(1)))) ft")
                        .monospacedDigit()
                }
                .font(.caption)
                .accessibilityElement(children: .combine)
            }
        }
    }

    private func chartPoints(size: CGSize) -> [CGPoint] {
        let heights = day.samples.map(\.feet)
        let minHeight = heights.min() ?? 0
        let range = max((heights.max() ?? 0) - minHeight, 0.1)
        let duration = day.end.timeIntervalSince(day.start)
        return day.samples.map { sample in
            CGPoint(x: size.width * sample.time.timeIntervalSince(day.start) / duration,
                    y: 4 + (size.height - 8) * (1 - (sample.feet - minHeight) / range))
        }
    }
}

/// Formats the time at the fishing spot even when the visitor is planning from another time zone.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
extension TideDay {
    static var timeStyle: Date.FormatStyle { clock(in: timeZone) }

    static func clock(in timeZone: TimeZone) -> Date.FormatStyle {
        var style = Date.FormatStyle(date: .omitted, time: .shortened)
        style.timeZone = timeZone
        return style
    }
}
