//
//  ConditionsCalendar.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Selects one of the next five dates using the fishing spot’s local calendar.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct ConditionsCalendar: View {
    @Binding var selection: VisitDay
    let startingAt: Date
    let timeZone: TimeZone

    @Environment(\.colorScheme) private var scheme
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize
    @Environment(\.layoutDirection) private var layoutDirection
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var rippleDay: VisitDay?

    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            ViewThatFits(in: .horizontal) {
                HStack(alignment: .firstTextBaseline) {
                    title
                    Spacer(minLength: 8)
                    selectedDate
                }
                VStack(alignment: .leading, spacing: 3) {
                    title
                    selectedDate
                }
            }
            if dynamicTypeSize.isAccessibilitySize {
                ScrollView(.horizontal) {
                    HStack(spacing: 6) {
                        ForEach(VisitDay.allCases) { day in
                            tile(day)
                                .fixedSize(horizontal: true, vertical: false)
                        }
                    }
                }
            } else {
                HStack(spacing: 6) {
                    ForEach(VisitDay.allCases) { day in
                        tile(day)
                    }
                }
                .simultaneousGesture(DragGesture(minimumDistance: 22).onEnded(swipe))
            }
        }
    }

    private var title: some View {
        Text("Conditions")
            .font(.headline)
            .accessibilityAddTraits(.isHeader)
    }

    private var selectedDate: some View {
        let date = date(for: selection).formatted(localStyle(.dateTime.weekday(.wide).month(.abbreviated).day()))
        return Text(date)
            .font(.subheadline)
            .foregroundStyle(colors.muted)
    }

    private func tile(_ day: VisitDay) -> some View {
        let date = date(for: day)
        let weekday = date.formatted(localStyle(.dateTime.weekday(.abbreviated)))
        let fullDate = date.formatted(localStyle(.dateTime.weekday(.wide).month(.wide).day()))
        let active = day == selection

        return Button {
            select(day)
        } label: {
            VStack(spacing: 2) {
                Text(day == .today ? "Today" : weekday)
                    .font(.caption.weight(.medium))
                Text(date.formatted(localStyle(.dateTime.day())))
                    .font(.title3.weight(active ? .bold : .semibold))
            }
            .padding(.horizontal, 5)
            .padding(.vertical, 8)
            .frame(minWidth: 44, maxWidth: .infinity, minHeight: 58)
            .foregroundStyle(active ? colors.onAccent : colors.ink)
            .background {
                let outline = RoundedRectangle(cornerRadius: 11)
                outline
                    .fill(active ? colors.accent : colors.soft)
                    .animation(reduceMotion ? nil : .conditionsDaySelection, value: active)
                    .overlay {
                        if
                            active,
                            rippleDay == day,
                            !reduceMotion
                        {
                            ConditionsWaterRipple(tint: colors.onAccent)
                                .clipShape(outline)
                        }
                    }
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(accessibilityLabel(for: day, date: fullDate))
        .accessibilityAddTraits(active ? .isSelected : [])
        .accessibilityIdentifier("conditions-day-\(day.rawValue)")
    }

    private func accessibilityLabel(for day: VisitDay, date: String) -> String {
        switch day {
        case .today: "Today, \(date)"
        case .tomorrow: "Tomorrow, \(date)"
        default: date
        }
    }

    private func date(for day: VisitDay) -> Date {
        day.interval(from: startingAt, in: timeZone).start
    }

    private func localStyle(_ format: Date.FormatStyle) -> Date.FormatStyle {
        ConditionsDateFormat.local(format, in: timeZone)
    }

    private func select(_ day: VisitDay) {
        guard day != selection else { return }
        rippleDay = reduceMotion ? nil : day
        selection = day
    }

    private func swipe(_ value: DragGesture.Value) {
        let movement = value.translation
        guard abs(movement.width) > max(26, abs(movement.height) * 1.5) else { return }
        let advances = (movement.width < 0) == (layoutDirection == .leftToRight)
        if let day = VisitDay(rawValue: selection.rawValue + (advances ? 1 : -1)) {
            select(day)
        }
    }
}
