//
//  VisitPlanView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Lets anglers choose an arrival time and share the details needed to meet at the right place.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct VisitPlanView: View {
    let model: SpotDetailViewModel
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var scheme

    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
        let plan = model.visitPlan
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Text(plan.spotName)
                        .font(.title3.bold())
                        .accessibilityAddTraits(.isHeader)
                    DatePicker(
                        "Arrival",
                        selection: Binding(get: { model.planArrival }, set: model.setPlanArrival),
                        in: model.planWindow
                    )
                    Text("Times are local to the fishing spot.")
                        .font(.caption)
                        .foregroundStyle(colors.muted)
                    conditions(plan)
                    parking(plan)
                }
                .padding(16)
                .frame(maxWidth: 550, alignment: .leading)
                .frame(maxWidth: .infinity)
            }
            .background(colors.paper)
            .foregroundStyle(colors.ink)
            .tint(colors.accent)
            .navigationTitle("Plan a visit")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } }
            }
            .safeAreaInset(edge: .bottom) {
                ShareLink(item: plan.shareText) {
                    Label("Share visit plan", systemImage: "square.and.arrow.up")
                        .font(.body.weight(.semibold))
                        .frame(maxWidth: .infinity, minHeight: 44)
                }
                .buttonStyle(.borderedProminent)
                .foregroundStyle(colors.onAccent)
                .frame(maxWidth: 550)
                .padding(.horizontal, 16)
                .padding(.vertical, 8)
                .frame(maxWidth: .infinity)
                .background(colors.paper)
            }
        }
        .environment(\.timeZone, model.timeZone)
    }

    private func conditions(_ plan: VisitPlanUIModel) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            condition("Weather forecast", progress: "Getting the visit forecast", value: plan.forecast)
            condition("Next tide that day", progress: "Getting the visit tide prediction", value: plan.nextTide)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(13)
        .background(colors.soft, in: RoundedRectangle(cornerRadius: 12))
    }

    private func condition(
        _ title: LocalizedStringKey, progress: LocalizedStringKey, value: VisitPlanUIModel.Condition
    ) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title).font(.subheadline.weight(.semibold))
            switch value {
            case .loading:
                FishingProgress(progress)
            case .available(let detail):
                Text(detail)
            case .unavailable(let detail):
                Text(detail).foregroundStyle(colors.muted)
            }
        }
        .font(.subheadline)
    }

    private func parking(_ plan: VisitPlanUIModel) -> some View {
        VStack(alignment: .leading, spacing: 7) {
            Text("Parking and access").font(.headline).accessibilityAddTraits(.isHeader)
            Text(plan.parking).fontWeight(.semibold)
            if let url = plan.parkingURL {
                Link("Open parking in Apple Maps", destination: url).frame(minHeight: 44)
            }
            Text(plan.access).foregroundStyle(colors.muted)
            Text("Hours: \(plan.hours)").foregroundStyle(colors.muted)
            Text("Fees: \(plan.fees)").foregroundStyle(colors.muted)
            Text("Fishing license: \(plan.license)").foregroundStyle(colors.muted)
        }
        .font(.subheadline)
    }
}
