import SwiftUI

/// Defines the intro’s page and illustration motion, including the settled state for reduced motion.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
extension Animation {
    static let walkthroughPage = easeInOut(duration: 0.26)
    fileprivate static let walkthroughItem = spring(response: 0.46, dampingFraction: 0.75)
    fileprivate static let walkthroughTrace = easeOut(duration: 0.64).delay(0.12)
}

extension View {
    func walkthroughEntrance(active: Bool, delay: Double = 0) -> some View {
        modifier(WalkthroughEntrance(active: active, delay: delay))
    }

    func walkthroughBob(active: Bool) -> some View {
        modifier(WalkthroughBob(active: active))
    }
}

private struct WalkthroughEntrance: ViewModifier {
    let active: Bool
    let delay: Double
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var revealed = false

    func body(content: Content) -> some View {
        let animates = active && !reduceMotion
        let visible = !animates || revealed
        content
            .opacity(visible ? 1 : 0)
            .offset(y: visible ? 0 : 15)
            .rotationEffect(.degrees(visible ? 0 : -4))
            .task(id: animates) {
                revealed = false
                if animates {
                    withAnimation(.walkthroughItem.delay(delay)) { revealed = true }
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
