import SwiftUI

/// Adapts the game’s kickoff settle to a shorter launch handoff.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
extension Animation {
    static let atlasLaunch = timingCurve(0.4, 0, 0.2, 1, duration: 0.42)
    static let atlasHandoff = easeOut(duration: 0.16)
}
