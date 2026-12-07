import MapKit
import SwiftUI

/// Shows the visit rules and parking before optional conditions from the network.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotDetailView: View {
    let explore: ExploreViewModel
    @State private var model: SpotDetailViewModel
    @State private var weatherAttempt = 0
    @State private var alertAttempt = 0
    @State private var tideAttempt = 0
    @State private var lookAroundAttempt = 0
    @State private var waterAttempt = 0
    @State private var showLookAround = false
    @State private var showVisitPlan = false
    @Environment(\.colorScheme) private var scheme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    init(spot: SpotUIModel, explore: ExploreViewModel) {
        self.explore = explore
        _model = State(initialValue: SpotDetailViewModel(spot: spot))
    }

    private var spot: SpotUIModel { model.spot }
    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
        @Bindable var model = model
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                VStack(alignment: .leading, spacing: 4) {
                    Text(spot.name)
                        .font(.largeTitle.bold())
                        .accessibilityAddTraits(.isHeader)
                    Text("\(spot.town) · \(spot.accessTitle)")
                        .foregroundStyle(colors.muted)
                }
                actions
                visitFacts
                lookAround
                beforeYouGo
                ConditionsCalendar(selection: $model.visitDay, startingAt: model.calendarStart, timeZone: model.timeZone)
                Button {
                    model.startVisitPlan()
                    showVisitPlan = true
                } label: {
                    Label("Plan a visit", systemImage: "calendar")
                        .font(.subheadline.weight(.semibold))
                        .frame(minHeight: 36)
                }
                .buttonStyle(.bordered)
                .tint(colors.accent)
                weather
                if let station = spot.waterStation {
                    WaterNowView(state: model.water, station: station) { waterAttempt += 1 }
                        .task(id: waterAttempt) { await model.loadWater() }
                }
                tide
                sources
            }
            .frame(maxWidth: 550, alignment: .leading)
            .padding(16)
            .frame(maxWidth: .infinity)
        }
        .background(colors.paper)
        .foregroundStyle(colors.ink)
        .navigationTitle("Spot details")
        .navigationBarTitleDisplayMode(.inline)
        .sheet(isPresented: $showVisitPlan) { VisitPlanView(model: model) }
        .task(id: weatherAttempt) { await model.loadWeather() }
        .task(id: alertAttempt) { await model.loadAlerts() }
        .task(id: TideRequest(day: model.visitDay, attempt: tideAttempt)) { await model.loadTides() }
        .task(id: lookAroundAttempt) { await model.loadLookAround() }
    }

    private struct TideRequest: Equatable {
        let day: VisitDay
        let attempt: Int
    }

    private var actions: some View {
        let saved = explore.isSaved(spot.id)
        return HStack {
            NavigationLink {
                SpotDirectionsView(spot: spot)
            } label: {
                Label("Directions", systemImage: "location.fill")
                    .frame(minHeight: 35)
            }
            .buttonStyle(.borderedProminent)
            .tint(colors.accent)
            .foregroundStyle(colors.onAccent)
            Button {
                withAnimation(reduceMotion ? nil : .spotSelection) { explore.toggleSaved(spot.id) }
                AccessibilityNotification.Announcement(saved ? "Removed from saved spots" : "Spot saved").post()
            } label: {
                Label(saved ? "Saved" : "Save", systemImage: saved ? "bookmark.fill" : "bookmark")
                    .frame(minHeight: 35)
            }
            .buttonStyle(.bordered)
            .accessibilityLabel(saved ? "Remove from saved spots" : "Save spot")
        }
        .font(.subheadline.weight(.semibold))
    }

    private var visitFacts: some View {
        VStack(alignment: .leading, spacing: 10) {
            fact("Parking", spot.parking)
            fact("Hours", spot.hours)
            fact("Fees", spot.fees)
            fact("Fishing license", spot.license)
        }
        .padding(.vertical, 9)
        .overlay(alignment: .top) { Rectangle().fill(colors.line).frame(height: 1) }
        .overlay(alignment: .bottom) { Rectangle().fill(colors.line).frame(height: 1) }
    }

    private func fact(_ title: String, _ value: String) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 9) {
            Text(title)
                .foregroundStyle(colors.muted)
            Spacer(minLength: 6)
            Text(value)
                .fontWeight(.semibold)
                .multilineTextAlignment(.trailing)
        }
        .font(.subheadline)
        .accessibilityElement(children: .combine)
    }

    private var lookAround: some View {
        VStack(alignment: .leading, spacing: 8) {
            switch model.lookAround {
            case .loading:
                FishingProgress("Checking for street-level imagery")
                    .font(.subheadline)
            case .failed(let failure):
                Text("Couldn’t check for street-level imagery.").font(.subheadline)
                requestGuidance(failure)
                Button("Try again") { lookAroundAttempt += 1 }
                    .font(.subheadline)
            case .ready(nil):
                Text("Street-level imagery is unavailable here.")
                    .font(.subheadline)
                    .foregroundStyle(colors.muted)
            case .ready(let preview?):
                DisclosureGroup(isExpanded: $showLookAround) {
                    if showLookAround {
                        VStack(alignment: .leading, spacing: 8) {
                            Text(preview.area == .parking ? "Near the parking destination" : "Near the fishing spot")
                                .font(.caption)
                                .foregroundStyle(colors.muted)
                            LookAroundPreview(initialScene: preview.scene)
                                .frame(height: 180)
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                                .accessibilityIdentifier("spotLookAroundPreview")
                        }
                        .padding(.top, 8)
                    }
                } label: {
                    Label("Look Around", systemImage: "binoculars")
                        .font(.subheadline.weight(.semibold))
                        .frame(minHeight: 44)
                }
            }
        }
        .tint(colors.accent)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var beforeYouGo: some View {
        VStack(alignment: .leading, spacing: 8) {
            heading("Before you go")
            Text(spot.accessNote)
                .font(.subheadline)
            switch model.alerts {
            case .loading:
                FishingProgress("Checking weather alerts")
                    .font(.caption)
            case .failed(let failure):
                Text("Weather alert status unavailable.")
                    .font(.caption.weight(.semibold))
                requestGuidance(failure)
                HStack {
                    Button("Try again") { alertAttempt += 1 }
                    officialLink("View NWS alerts", url: model.nwsURL)
                }
                .font(.caption)
            case .ready(let alerts):
                ForEach(alerts) { alert in
                    VStack(alignment: .leading, spacing: 4) {
                        Label(alert.title, systemImage: "exclamationmark.triangle")
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(colors.signal)
                        if let headline = alert.headline, headline != alert.title {
                            Text(headline).font(.caption)
                        }
                        if let ends = alert.ends {
                            Text("Until \(ends.formatted(TideDay.localDateTime(in: model.timeZone))) local")
                                .font(.caption)
                                .foregroundStyle(colors.muted)
                        }
                        officialLink("View NWS alert information", url: model.nwsURL)
                            .font(.caption)
                    }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(13)
        .background(colors.soft, in: RoundedRectangle(cornerRadius: 12))
    }

    private var weather: some View {
        VStack(alignment: .leading, spacing: 8) {
            heading("Hourly weather")
            switch model.forecast {
            case .loading:
                FishingProgress("Getting the local forecast")
            case .failed(let failure):
                Text("Couldn’t load the hourly forecast.")
                    .font(.subheadline)
                requestGuidance(failure)
                Button("Try again") { weatherAttempt += 1 }
                    .font(.subheadline)
            case .ready(let value):
                let hours = value.hours(for: model.visitDay)
                if hours.isEmpty {
                    Text(model.visitDay == .today ? "No more forecast hours for today." : "No forecast hours for this date.")
                        .font(.subheadline)
                } else {
                    let overnight = value.overnightHours(for: model.visitDay)
                    let preview = hours.dropFirst(overnight.count)
                    if !overnight.isEmpty {
                        DisclosureGroup("Overnight forecast") {
                            ForEach(overnight) { hour in
                                forecastRow(hour, timeZone: value.timeZone)
                            }
                        }
                        .font(.subheadline)
                        .tint(colors.accent)
                    }
                    ForEach(preview.prefix(6)) { hour in
                        forecastRow(hour, timeZone: value.timeZone)
                    }
                    if preview.count > 6 {
                        DisclosureGroup("More forecast hours") {
                            ForEach(preview.dropFirst(6)) { hour in
                                forecastRow(hour, timeZone: value.timeZone)
                            }
                        }
                        .font(.subheadline)
                        .tint(colors.accent)
                    }
                }
                Text("NWS forecast · Issued \(value.issued.formatted(TideDay.localDateTime(in: value.timeZone))) local")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
            }
            officialLink("View NWS forecast", url: model.nwsURL).font(.subheadline)
        }
        .id(model.visitDay)
    }

    @ViewBuilder private func forecastRow(_ hour: ForecastHour, timeZone: TimeZone) -> some View {
        VStack(alignment: .leading, spacing: 3) {
            HStack {
                Text(hour.start.formatted(TideDay.clock(in: timeZone)))
                Spacer()
                Text("\(hour.temperature)°\(hour.unit)")
            }
            .font(.subheadline.weight(.semibold))
            Text("\(hour.summary) · Wind \(hour.windDirection) \(hour.windSpeed)")
                .font(.caption)
            if let rain = hour.rainChance {
                Text("\(rain)% chance of rain")
                    .font(.caption)
            }
        }
        .accessibilityElement(children: .combine)
        Divider()
    }

    private var tide: some View {
        VStack(alignment: .leading, spacing: 7) {
            heading("Tide predictions")
            if let station = spot.tideStation {
                Text("\(station.name) · Local time · MLLW")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
                switch model.tides {
                case .loading:
                    FishingProgress("Getting tide predictions")
                case .failed(let failure):
                    Text("Couldn’t load tide predictions.")
                        .font(.subheadline)
                    requestGuidance(failure)
                    Button("Try again") { tideAttempt += 1 }.font(.subheadline)
                case .ready(let day):
                    TideChart(day: day, tint: colors.accent)
                        .id(day.start)
                    if day.isPartial {
                        Text(day.events.isEmpty ? "High and low tide times are unavailable." : "The hourly tide chart is unavailable.")
                            .font(.caption)
                            .foregroundStyle(colors.muted)
                        Button("Try again") { tideAttempt += 1 }.font(.subheadline)
                    }
                }
                officialLink("View NOAA tides", url: model.tideURL).font(.subheadline)
            } else {
                Text("No tide predictions for this spot.").font(.subheadline)
            }
        }
    }

    @ViewBuilder private func requestGuidance(_ failure: RequestFailure) -> some View {
        if let guidance = failure.guidance {
            Text(guidance)
                .font(.caption)
                .foregroundStyle(colors.muted)
        }
    }

    private var sources: some View {
        VStack(alignment: .leading, spacing: 7) {
            heading("Official information")
            Text("Spot details checked \(spot.checkedOn)")
                .font(.caption)
                .foregroundStyle(colors.muted)
            ForEach(Array(spot.sources.enumerated()), id: \.offset) { index, url in
                officialLink(index == 0 ? "Official spot information" : "Official parking or access information", url: url)
                    .font(.subheadline)
            }
            Link("Florida visitor fishing licenses", destination: URL(string: "https://myfwc.com/license/recreational/visitors/")!)
                .font(.subheadline)
        }
    }

    private func heading(_ title: String) -> some View {
        Text(title).font(.headline).accessibilityAddTraits(.isHeader)
    }

    @ViewBuilder private func officialLink(_ label: String, url: URL?) -> some View {
        if let url {
            Link(label, destination: url)
        }
    }
}
