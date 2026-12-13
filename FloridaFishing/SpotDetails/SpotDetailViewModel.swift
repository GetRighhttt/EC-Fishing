//
//  SpotDetailViewModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation
import MapKit
import Observation

/// Loads each conditions section independently so a failed service leaves the visit details usable.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
@Observable
final class SpotDetailViewModel {
    enum LoadState<Value> {
        case loading
        case ready(Value)
        case failed(RequestFailure)

        var isLoading: Bool {
            if case .loading = self { return true }
            return false
        }
    }

    let spot: SpotUIModel
    private(set) var calendarStart: Date
    var timeZone: TimeZone { spot.region.timeZone }
    var visitDay = VisitDay.today {
        didSet {
            if visitDay != oldValue {
                tides = tideDays[visitDay].map(LoadState.ready) ?? .loading
            }
        }
    }
    private var forecast = LoadState<SpotForecast>.loading
    private(set) var alerts = LoadState<[SpotWeatherAlert]>.loading
    private(set) var tides = LoadState<TideDay>.loading
    private(set) var lookAround = LoadState<LookAroundService.Preview?>.loading
    private(set) var water = LoadState<WaterNowUIModel>.loading
    private(set) var planArrival: Date
    private(set) var conditionsRefresh = 0
    private(set) var lastConditionsCheck: Date?
    private(set) var checkedTooRecently = false

    var isLoadingConditions: Bool {
        forecast.isLoading || alerts.isLoading
            || (spot.tideStation != nil && tides.isLoading)
            || (spot.waterStation != nil && water.isLoading)
    }

    private let weatherService: WeatherService
    private let tideService: TideService
    private let waterService: WaterObservationService
    private let lookAroundService = LookAroundService()
    private var tideDays: [VisitDay: TideDay] = [:]
    private var planStart: Date
    private var lastAlertRequest: Date?
    private var completedConditionsRefresh: Int?

    private var visitPlanTiming: VisitPlanTiming {
        VisitPlanTiming(calendarStart: calendarStart, timeZone: timeZone)
    }

    init(
        spot: SpotUIModel, weatherService: WeatherService = .init(),
        tideService: TideService = .init(), waterService: WaterObservationService = .init(),
        calendarStart: Date = .now
    ) {
        self.spot = spot
        self.weatherService = weatherService
        self.tideService = tideService
        self.waterService = waterService
        self.calendarStart = calendarStart
        planArrival = calendarStart
        planStart = calendarStart
    }

    var nwsURL: URL? {
        var url = URLComponents()
        url.scheme = "https"
        url.host = "forecast.weather.gov"
        url.path = "/MapClick.php"
        url.queryItems = [
            .init(name: "lat", value: String(spot.latitude)),
            .init(name: "lon", value: String(spot.longitude))
        ]
        return url.url
    }

    var tideURL: URL? {
        guard let station = spot.tideStation else { return nil }
        return URL(string: "https://tidesandcurrents.noaa.gov/noaatidepredictions.html?id=\(station.id)")
    }

    var planWindow: ClosedRange<Date> {
        visitPlanTiming.arrivalWindow(from: planStart)
    }

    var hourlyForecast: LoadState<HourlyForecastUIModel> {
        switch forecast {
        case .loading: .loading
        case .failed(let failure): .failed(failure)
        case .ready(let forecast): .ready(HourlyForecastUIModel(forecast: forecast, day: visitDay))
        }
    }

    var visitPlan: VisitPlanUIModel {
        let local = planArrival.formatted(ConditionsDateFormat.dateTime(in: timeZone))
        let zone = timeZone.abbreviation(for: planArrival) ?? timeZone.identifier
        return VisitPlanUIModel(
            spotName: spot.name,
            arrival: "\(local) \(zone)",
            forecast: plannedForecast,
            nextTide: plannedTide,
            parking: spot.parking,
            parkingURL: spot.directionsURL,
            access: spot.accessNote,
            hours: spot.hours,
            fees: spot.fees,
            license: spot.license
        )
    }

    func startVisitPlan(now: Date = .now) {
        planStart = visitPlanTiming.startOfMinute(containing: now)
        setPlanArrival(visitPlanTiming.morning(of: visitDay))
    }

    func setPlanArrival(_ arrival: Date) {
        let window = planWindow
        planArrival = min(max(arrival, window.lowerBound), window.upperBound)
        if let day = visitPlanTiming.day(containing: planArrival), day != visitDay {
            visitDay = day
        }
    }

    private var plannedForecast: VisitPlanUIModel.Condition {
        switch forecast {
        case .loading:
            return .loading
        case .failed:
            return .unavailable(String(localized: "Forecast unavailable."))
        case .ready(let value):
            guard
                let hour = value.hours(for: visitDay).last(where: {
                    $0.start <= planArrival && planArrival < $0.start.addingTimeInterval(3600)
                })
            else {
                return .unavailable(String(localized: "No hourly forecast for this time."))
            }
            return .available(String(localized: "\(hour.temperature)°\(hour.unit) · \(hour.summary) · Wind \(hour.windDirection) \(hour.windSpeed)"))
        }
    }

    private var plannedTide: VisitPlanUIModel.Condition {
        guard let station = spot.tideStation else {
            return .unavailable(String(localized: "No tide predictions for this spot."))
        }
        switch tides {
        case .loading:
            return .loading
        case .failed:
            return .unavailable(String(localized: "Tide predictions unavailable."))
        case .ready(let day):
            guard let event = day.events.first(where: { $0.time >= planArrival }) else {
                return .unavailable(String(localized: "No later high or low tide available for this date."))
            }
            let kind = event.kind?.title ?? String(localized: "Tide")
            let time = event.time.formatted(ConditionsDateFormat.clock(in: day.timeZone))
            let level = event.feet.formatted(.number.precision(.fractionLength(1)))
            return .available(String(localized: "\(kind) · \(time) · \(level) ft MLLW · \(station.name)"))
        }
    }

    private var point: FishingSpot.Coordinate {
        .init(latitude: spot.latitude, longitude: spot.longitude)
    }

    func refreshConditions(now: Date = .now) {
        guard !isLoadingConditions else { return }
        if let lastAlertRequest, now.timeIntervalSince(lastAlertRequest) < 30 {
            checkedTooRecently = true
            return
        }

        checkedTooRecently = false
        let selectedDate = visitDay.interval(from: calendarStart, in: timeZone).start
        calendarStart = now
        tideDays.removeAll()
        visitDay = visitPlanTiming.day(containing: selectedDate) ?? .today
        forecast = .loading
        alerts = .loading
        tides = .loading
        water = .loading
        conditionsRefresh += 1
    }

    private func recordConditionsCheckIfFinished(refresh: Int) {
        guard
            !Task.isCancelled,
            refresh == conditionsRefresh,
            completedConditionsRefresh != refresh,
            !isLoadingConditions
        else {
            return
        }
        completedConditionsRefresh = refresh
        lastConditionsCheck = .now
    }

    func loadWeather(refresh: Int) async {
        guard !Task.isCancelled, refresh == conditionsRefresh else { return }
        defer { recordConditionsCheckIfFinished(refresh: refresh) }
        forecast = .loading
        do {
            let value = try await weatherService.forecast(for: point, in: timeZone, startingAt: calendarStart)
            try Task.checkCancellation()
            guard refresh == conditionsRefresh else { return }
            forecast = .ready(value)
        } catch {
            if !Task.isCancelled, refresh == conditionsRefresh { forecast = .failed(RequestFailure(error)) }
        }
    }

    func loadAlerts(refresh: Int) async {
        guard !Task.isCancelled, refresh == conditionsRefresh else { return }
        defer { recordConditionsCheckIfFinished(refresh: refresh) }
        lastAlertRequest = .now
        alerts = .loading
        do {
            let value = try await weatherService.activeAlerts(at: point)
            try Task.checkCancellation()
            guard refresh == conditionsRefresh else { return }
            alerts = .ready(value)
        } catch {
            if !Task.isCancelled, refresh == conditionsRefresh { alerts = .failed(RequestFailure(error)) }
        }
    }

    func loadTides(day requestedDay: VisitDay, refresh: Int) async {
        guard
            !Task.isCancelled,
            refresh == conditionsRefresh,
            visitDay == requestedDay,
            let station = spot.tideStation
        else {
            return
        }
        defer { recordConditionsCheckIfFinished(refresh: refresh) }
        if let cached = tideDays[requestedDay] {
            tides = .ready(cached)
            return
        }
        tides = .loading
        do {
            let day = try await tideService.predictions(
                station: station, day: requestedDay, in: timeZone, now: calendarStart
            )
            try Task.checkCancellation()
            guard refresh == conditionsRefresh, visitDay == requestedDay else { return }
            if !day.isPartial { tideDays[requestedDay] = day }
            tides = .ready(day)
        } catch {
            if
                !Task.isCancelled,
                refresh == conditionsRefresh,
                visitDay == requestedDay
            {
                tides = .failed(RequestFailure(error))
            }
        }
    }

    func loadWater(refresh: Int) async {
        guard
            !Task.isCancelled,
            refresh == conditionsRefresh,
            let station = spot.waterStation
        else {
            return
        }
        defer { recordConditionsCheckIfFinished(refresh: refresh) }
        water = .loading
        do {
            let observation = try await waterService.latest(at: station)
            try Task.checkCancellation()
            guard refresh == conditionsRefresh else { return }
            water = .ready(WaterNowUIModel(observation: observation, timeZone: timeZone))
        } catch {
            if !Task.isCancelled, refresh == conditionsRefresh { water = .failed(RequestFailure(error)) }
        }
    }

    func loadLookAround() async {
        guard !Task.isCancelled else { return }
        if case .ready = lookAround { return }
        lookAround = .loading
        let parking = spot.parkingCoordinate.map {
            CLLocationCoordinate2D(latitude: $0.latitude, longitude: $0.longitude)
        }
        do {
            let preview = try await lookAroundService.preview(
                for: spot.coordinate, parkingCoordinate: parking, parkingQuery: spot.directionsQuery
            )
            try Task.checkCancellation()
            lookAround = .ready(preview)
        } catch {
            if !Task.isCancelled { lookAround = .failed(RequestFailure(error)) }
        }
    }
}
