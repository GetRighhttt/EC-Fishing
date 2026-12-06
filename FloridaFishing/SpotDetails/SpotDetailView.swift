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
    @Environment(\.colorScheme) private var scheme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    init(spot: SpotUIModel, explore: ExploreViewModel) {
        self.explore = explore
        _model = State(initialValue: SpotDetailViewModel(spot: spot))
    }

    private var spot: SpotUIModel { model.spot }
    private var colors: AtlasColors { AtlasColors(scheme: scheme) }

    var body: some View {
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
                beforeYouGo
                weather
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
        .task(id: weatherAttempt) { await model.loadWeather() }
        .task(id: alertAttempt) { await model.loadAlerts() }
        .task(id: tideAttempt) { await model.loadTides() }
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

    private var beforeYouGo: some View {
        VStack(alignment: .leading, spacing: 8) {
            heading("Before you go")
            Text(spot.accessNote)
                .font(.subheadline)
            switch model.alerts {
            case .loading:
                ProgressView("Checking weather alerts")
                    .font(.caption)
            case .failed:
                Text("Weather alert status unavailable.")
                    .font(.caption.weight(.semibold))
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
                        Text("Until \(alert.ends.formatted(TideDay.timeStyle)) local")
                            .font(.caption)
                            .foregroundStyle(colors.muted)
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
            heading("Today’s weather")
            switch model.forecast {
            case .loading:
                ProgressView("Getting the local forecast")
            case .failed:
                Text("The weather report didn’t come through. Spot and parking details are still here.")
                    .font(.subheadline)
                Button("Try again") { weatherAttempt += 1 }
                    .font(.subheadline)
            case .ready(let value):
                if value.hours.isEmpty {
                    Text("No more forecast hours for today.")
                        .font(.subheadline)
                } else {
                    ForEach(value.hours) { hour in
                        VStack(alignment: .leading, spacing: 3) {
                            HStack {
                                Text(hour.start.formatted(TideDay.clock(in: value.timeZone)))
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
                }
                Text("NWS forecast · Issued \(value.issued.formatted(TideDay.clock(in: value.timeZone))) local")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
            }
            officialLink("View NWS forecast", url: model.nwsURL).font(.subheadline)
        }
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
                    ProgressView("Getting tide predictions")
                case .failed:
                    Text("Couldn’t get the tide chart. Check the station’s predictions before you head out.")
                        .font(.subheadline)
                    Button("Try again") { tideAttempt += 1 }.font(.subheadline)
                case .ready(let day):
                    TideChart(day: day, tint: colors.accent, line: colors.line)
                }
                officialLink("View NOAA tides", url: model.tideURL).font(.subheadline)
            } else {
                Text("No tide predictions for this spot.").font(.subheadline)
            }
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

/// Keeps the driving destination distinct from the place to cast a line.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
private struct SpotDirectionsView: View {
    let spot: SpotUIModel
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let colors = AtlasColors(scheme: scheme)
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                VStack(alignment: .leading, spacing: 5) {
                    Text("Drive to").font(.headline)
                    Text(spot.parking).font(.title3.bold())
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(15)
                .background(colors.soft, in: RoundedRectangle(cornerRadius: 13))
                VStack(alignment: .leading, spacing: 5) {
                    Text("Fishing area").font(.headline)
                    Text(spot.accessNote)
                }
                if let url = spot.directionsURL {
                    Link(destination: url) {
                        Label("Open in Apple Maps", systemImage: "location.fill")
                            .frame(minHeight: 35)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(colors.accent)
                    .foregroundStyle(colors.onAccent)
                }
            }
            .frame(maxWidth: 550, alignment: .leading)
            .padding(16)
            .frame(maxWidth: .infinity)
        }
        .background(colors.paper)
        .foregroundStyle(colors.ink)
        .navigationTitle("Directions")
        .navigationBarTitleDisplayMode(.inline)
    }
}
