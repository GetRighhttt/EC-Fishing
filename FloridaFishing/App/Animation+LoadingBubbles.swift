//
//  Animation+LoadingBubbles.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

struct FishingProgress: View {
    private let label: LocalizedStringKey

    init(_ label: LocalizedStringKey) {
        self.label = label
    }

    var body: some View {
        ProgressView("Fishing")
            .progressViewStyle(BubbleProgressStyle())
            .accessibilityLabel(Text(label))
    }
}

private struct BubbleProgressStyle: ProgressViewStyle {
    @Environment(\.colorScheme) private var scheme

    func makeBody(configuration: Configuration) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 4) {
            configuration.label
                .foregroundStyle(AtlasColors(scheme: scheme).muted)
            LoadingBubbles()
                .alignmentGuide(.firstTextBaseline) { $0[VerticalAlignment.center] + 5 }
        }
    }
}

/// Shows loading with three bubbles that rise in sequence.
private struct LoadingBubbles: View {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let tint = AtlasColors(scheme: scheme).accent
        TimelineView(.animation(minimumInterval: 1.0 / 30, paused: reduceMotion)) { context in
            HStack(spacing: 6) {
                ForEach(0..<3) { index in
                    let lift = reduceMotion ? 0 : BubbleMotion.lift(at: context.date, index: index)
                    Circle()
                        .fill(tint.opacity(0.12 + 0.20 * lift))
                        .overlay {
                            Circle().strokeBorder(tint.opacity(0.72 + 0.28 * lift), lineWidth: 1.25)
                        }
                        .frame(width: 6, height: 6)
                        .offset(y: 2 - 5 * lift)
                }
            }
            .frame(height: 15)
        }
        .accessibilityHidden(true)
    }
}

private enum BubbleMotion {
    private static let cycle = 0.78
    private static let floatDuration = 0.39
    private static let bubbleDelay = 0.13

    static func lift(at date: Date, index: Int) -> Double {
        let time = date.timeIntervalSinceReferenceDate + cycle - Double(index) * bubbleDelay
        let elapsed = time.truncatingRemainder(dividingBy: cycle)
        let progress = min(elapsed / floatDuration, 1)
        return (1 - cos(2 * .pi * progress)) / 2
    }
}
