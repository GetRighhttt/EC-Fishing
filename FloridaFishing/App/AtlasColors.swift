//
//  AtlasColors.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Supplies light and dark colors for the map, cards, and launch artwork.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct AtlasColors {
    let paper: Color
    let ink: Color
    let muted: Color
    let accent: Color
    let onAccent: Color
    let soft: Color
    let line: Color
    let signal: Color
    let launch: Color
    let launchInk: Color

    static let light = AtlasColors(
        paper: .init(rgb: 0xF5FAFF), ink: .init(rgb: 0x142F49), muted: .init(rgb: 0x465F79),
        accent: .init(rgb: 0x185A94), onAccent: .init(rgb: 0xF8FCFF), soft: .init(rgb: 0xE5EFF9),
        line: .init(rgb: 0xCADBE9), signal: .init(rgb: 0x944228),
        launch: .init(rgb: 0x174E84), launchInk: .init(rgb: 0xF4FAFF)
    )

    static let dark = AtlasColors(
        paper: .init(rgb: 0x101F33), ink: .init(rgb: 0xECF5FF), muted: .init(rgb: 0xAEC7DF),
        accent: .init(rgb: 0x8ACAFF), onAccent: .init(rgb: 0x10243A), soft: .init(rgb: 0x1B3450),
        line: .init(rgb: 0x344E6A), signal: .init(rgb: 0xFFC08F),
        launch: .init(rgb: 0x0D2340), launchInk: .init(rgb: 0xA9D7FF)
    )

    init(scheme: ColorScheme) {
        self = scheme == .dark ? .dark : .light
    }

    private init(paper: Color, ink: Color, muted: Color, accent: Color, onAccent: Color, soft: Color,
                 line: Color, signal: Color, launch: Color, launchInk: Color) {
        self.paper = paper
        self.ink = ink
        self.muted = muted
        self.accent = accent
        self.onAccent = onAccent
        self.soft = soft
        self.line = line
        self.signal = signal
        self.launch = launch
        self.launchInk = launchInk
    }
}

private extension Color {
    init(rgb: UInt32) {
        self.init(
            red: Double((rgb >> 16) & 255) / 255,
            green: Double((rgb >> 8) & 255) / 255,
            blue: Double(rgb & 255) / 255
        )
    }
}
