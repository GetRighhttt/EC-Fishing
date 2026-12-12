//
//  Animation+Walkthrough.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Defines the intro’s page and illustration motion, including the settled state for reduced motion.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
extension Animation {
    static let walkthroughPage = easeInOut(duration: 0.26)
    fileprivate static let walkthroughItem = spring(response: 0.46, dampingFraction: 0.75)
    fileprivate static let walkthroughChartItem = walkthroughItem.speed(0.65)
    fileprivate static let walkthroughTrace = easeOut(duration: 1.15).delay(0.16)
    fileprivate static let walkthroughFill = easeOut(duration: 0.65).delay(0.53)
}

/// Staggers the chart badges while the line draws across the page.
enum WalkthroughChartBadge {
    case weather, alerts, highTide, lowTide, parking, fishingSpot, share

    fileprivate var delay: Double {
        switch self {
        case .weather: 0.24
        case .alerts: 0.44
        case .highTide: 0.50
        case .lowTide: 0.79
        case .parking: 0.12
        case .fishingSpot: 1.18
        case .share: 1.30
        }
    }
}

extension View {
    func walkthroughEntrance(active: Bool, delay: Double = 0) -> some View {
        modifier(WalkthroughEntrance(active: active, animation: .walkthroughItem.delay(delay)))
    }

    func walkthroughChartEntrance(_ badge: WalkthroughChartBadge, active: Bool) -> some View {
        modifier(WalkthroughEntrance(active: active, animation: .walkthroughChartItem.delay(badge.delay)))
    }

    func walkthroughBob(active: Bool) -> some View {
        modifier(WalkthroughBob(active: active))
    }

    func walkthroughArtworkFade(active: Bool) -> some View {
        modifier(WalkthroughEntrance(active: active, animation: .walkthroughFill, moves: false))
    }
}

private struct WalkthroughEntrance: ViewModifier {
    let active: Bool
    let animation: Animation
    var moves = true
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var revealed = false

    func body(content: Content) -> some View {
        let animates = active && !reduceMotion
        let visible = !animates || revealed
        content
            .opacity(visible ? 1 : 0)
            .offset(y: visible || !moves ? 0 : 15)
            .rotationEffect(.degrees(visible || !moves ? 0 : -4))
            .task(id: animates) {
                revealed = false
                if animates {
                    withAnimation(animation) { revealed = true }
                }
            }
    }
}

private struct WalkthroughBob: ViewModifier {
    let active: Bool
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.scenePhase) private var scenePhase

    func body(content: Content) -> some View {
        let moves = active && !reduceMotion && scenePhase == .active
        TimelineView(.animation(minimumInterval: 1.0 / 30, paused: !moves)) { frame in
            let phase = frame.date.timeIntervalSinceReferenceDate / 2.8
            content.offset(y: moves ? 2.5 * sin(2 * .pi * phase) : 0)
        }
    }
}

/// Draws a chart line when its page is active and uses the final shape with Reduce Motion.
struct WalkthroughTrace<Line: Shape>: View {
    let line: Line
    let tint: Color
    let active: Bool
    var dash: [CGFloat] = []
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var revealed = false

    var body: some View {
        let animates = active && !reduceMotion
        line
            .trim(from: 0, to: !animates || revealed ? 1 : 0)
            .stroke(tint, style: StrokeStyle(lineWidth: 2.5, lineCap: .round, dash: dash))
            .task(id: animates) {
                revealed = false
                if animates {
                    withAnimation(.walkthroughTrace) { revealed = true }
                }
            }
    }
}
