//
//  ConditionsDateFormat.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Formats measurements and forecasts in the fishing spot’s time zone.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
enum ConditionsDateFormat {
    static func clock(in timeZone: TimeZone) -> Date.FormatStyle {
        local(.init(date: .omitted, time: .shortened), in: timeZone)
    }

    static func dateTime(in timeZone: TimeZone) -> Date.FormatStyle {
        local(.init(date: .abbreviated, time: .shortened), in: timeZone)
    }

    static func local(_ style: Date.FormatStyle, in timeZone: TimeZone) -> Date.FormatStyle {
        var style = style
        style.timeZone = timeZone
        return style
    }
}
