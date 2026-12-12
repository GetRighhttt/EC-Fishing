//
//  TideChart.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Charts
import SwiftUI

/// Plots NOAA's hourly samples and labels the Florida local time.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct TideChart: View {
    let day: TideDay
    let tint: Color

    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @ScaledMetric(relativeTo: .caption) private var chartHeight = 112.0
    @State private var revealed = false

    var body: some View {
        VStack(alignment: .leading, spacing: 7) {
            if day.samples.count > 1 {
                Chart(day.samples) { sample in
                    LineMark(
                        x: .value("Local time", sample.time),
                        y: .value("Height in feet", sample.feet)
                    )
                    .foregroundStyle(tint)
                    .lineStyle(StrokeStyle(lineWidth: 2.5, lineCap: .round, lineJoin: .round))
                }
                .chartXScale(domain: day.start...day.end)
                .chartXAxis {
                    AxisMarks(preset: .aligned, values: timeTicks) { _ in
                        AxisGridLine()
                        AxisValueLabel(format: ConditionsDateFormat.clock(in: day.timeZone))
                    }
                }
                .chartPlotStyle { plot in
                    plot.tideTrace(visible: revealed || reduceMotion)
                }
                .environment(\.timeZone, day.timeZone)
                .frame(height: chartHeight)
                .task {
                    guard !reduceMotion else { return }
                    withAnimation(.tideTrace) { revealed = true }
                }
            }
            ForEach(day.events) { event in
                HStack {
                    Text(event.kind?.title ?? "Tide")
                    Text(event.time.formatted(ConditionsDateFormat.clock(in: day.timeZone)))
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

    private var timeTicks: [Date] {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = day.timeZone
        return [6, 12, 18].compactMap {
            calendar.date(bySettingHour: $0, minute: 0, second: 0, of: day.start)
        }
    }
}
