//
//  Animation+AtlasLaunch.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Adapts the game’s kickoff settle to a shorter launch handoff.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
extension Animation {
    private static let atlasHandoffDuration = 0.16
    static let atlasLaunchDuration = 1.5 - atlasHandoffDuration

    static let atlasLaunch = timingCurve(0.4, 0, 0.2, 1, duration: atlasLaunchDuration)
    static let atlasHandoff = easeOut(duration: atlasHandoffDuration)
}

struct AtlasLaunchWave: Shape {
    var progress: Double

    var animatableData: Double {
        get { progress }
        set { progress = newValue }
    }

    func path(in rect: CGRect) -> Path {
        // Draw the launch artwork in its original 120-point coordinate space.
        let unit = min(rect.width, rect.height) / 120
        let phase = 2 * Double.pi * progress
        let stagger = 0.35 * sin(Double.pi * progress)
        var path = Path()

        for line in 0..<3 {
            for x in stride(from: 12, through: 108, by: 2) {
                let angle = 2 * Double.pi * Double(x - 24) / 48 - phase + Double(line) * stagger
                let y = 43 + Double(line) * 17 - 6.5 * cos(angle)
                let point = CGPoint(x: rect.midX + Double(x - 60) * unit, y: rect.midY + (y - 60) * unit)
                if x == 12 {
                    path.move(to: point)
                } else {
                    path.addLine(to: point)
                }
            }
        }
        return path
    }
}
