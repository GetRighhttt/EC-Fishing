//
//  VisitPlanTiming.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Calculates the visit planner’s date bounds and arrival times in the fishing spot’s time zone.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct VisitPlanTiming {
    let calendarStart: Date
    let timeZone: TimeZone

    func arrivalWindow(from start: Date) -> ClosedRange<Date> {
        let lastDay = VisitDay.fourDaysAhead.interval(from: calendarStart, in: timeZone)
        let end = lastDay.end.addingTimeInterval(-60)
        return min(start, end)...end
    }

    func startOfMinute(containing date: Date) -> Date {
        calendar.dateInterval(of: .minute, for: date)?.start ?? date
    }

    func morning(of day: VisitDay) -> Date {
        let start = day.interval(from: calendarStart, in: timeZone).start
        return calendar.date(bySettingHour: 8, minute: 0, second: 0, of: start) ?? start
    }

    func day(containing arrival: Date) -> VisitDay? {
        VisitDay.allCases.first { day in
            let interval = day.interval(from: calendarStart, in: timeZone)
            return (interval.start..<interval.end).contains(arrival)
        }
    }

    private var calendar: Calendar {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone
        return calendar
    }
}
