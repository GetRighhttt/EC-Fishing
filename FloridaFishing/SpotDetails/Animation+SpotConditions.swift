//
//  Animation+SpotConditions.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Keeps the date selection quick and shortens the game’s playbook trace for a single tide-chart reveal.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
extension Animation {
    static let conditionsDaySelection = easeOut(duration: 0.18)
    static let conditionsWaterRipple = easeOut(duration: 0.55)
    static let tideTrace = easeOut(duration: 0.48)
}

/// Sends a pair of soft ripples through the selected day once.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct ConditionsWaterRipple: View {
    let tint: Color
    @State private var swept = false

    var body: some View {
        GeometryReader { proxy in
            RippleLines()
                .stroke(tint, lineWidth: 1.5)
                .offset(y: proxy.size.height * (swept ? -0.35 : 0.42))
                .opacity(swept ? 0 : 0.45)
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
        .onAppear {
            withAnimation(.conditionsWaterRipple) { swept = true }
        }
    }
}

private struct RippleLines: Shape {
    func path(in rect: CGRect) -> Path {
        let width = rect.width
        let height = rect.height
        var path = Path()
        for level in [0.5, 0.66] {
            path.move(to: CGPoint(x: -width * 0.1, y: height * level))
            path.addCurve(
                to: CGPoint(x: width * 1.1, y: height * (level - 0.06)),
                control1: CGPoint(x: width * 0.24, y: height * (level - 0.28)),
                control2: CGPoint(x: width * 0.72, y: height * (level + 0.21))
            )
        }
        return path
    }
}

extension View {
    func tideTrace(visible: Bool) -> some View {
        mask(alignment: .leading) {
            GeometryReader { proxy in
                Rectangle().frame(width: visible ? proxy.size.width : 0)
            }
        }
    }
}
