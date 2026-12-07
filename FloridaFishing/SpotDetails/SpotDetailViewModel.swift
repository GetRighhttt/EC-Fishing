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
    }

    let spot: SpotUIModel
    let calendarStart: Date
    var timeZone: TimeZone { spot.region.timeZone }
    var visitDay = VisitDay.today {
        didSet {
            if visitDay != oldValue {
                tides = tideDays[visitDay].map(LoadState.ready) ?? .loading
            }
        }
    }
    private(set) var forecast = LoadState<SpotForecast>.loading
    private(set) var alerts = LoadState<[SpotWeatherAlert]>.loading
    private(set) var tides = LoadState<TideDay>.loading
    private(set) var lookAround = LoadState<LookAroundService.Preview?>.loading
    private(set) var water = LoadState<WaterNowUIModel>.loading
    private(set) var planArrival: Date

    private let weatherService: WeatherService
    private let tideService: TideService
    private let waterService: WaterObservationService
    private let lookAroundService = LookAroundService()
    private var tideDays: [VisitDay: TideDay] = [:]
    private var planStart: Date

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
        let end = VisitDay.fourDaysAhead.interval(from: calendarStart, in: timeZone).end.addingTimeInterval(-60)
        return min(planStart, end)...end
    }

    var visitPlan: VisitPlanUIModel {
        let local = planArrival.formatted(TideDay.localDateTime(in: timeZone))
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
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone
        planStart = calendar.dateInterval(of: .minute, for: now)?.start ?? now
        let selectedDay = visitDay.interval(from: calendarStart, in: timeZone)
        let morning = calendar.date(bySettingHour: 8, minute: 0, second: 0, of: selectedDay.start) ?? selectedDay.start
        setPlanArrival(morning)
    }

    func setPlanArrival(_ arrival: Date) {
        let window = planWindow
        planArrival = min(max(arrival, window.lowerBound), window.upperBound)
        if let day = VisitDay.allCases.first(where: {
            let interval = $0.interval(from: calendarStart, in: timeZone)
            return (interval.start..<interval.end).contains(planArrival)
        }), day != visitDay {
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
            guard let hour = value.hours(for: visitDay).last(where: {
                $0.start <= planArrival && planArrival < $0.start.addingTimeInterval(3600)
            }) else {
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
            let time = event.time.formatted(TideDay.clock(in: day.timeZone))
            let level = event.feet.formatted(.number.precision(.fractionLength(1)))
            return .available(String(localized: "\(kind) · \(time) · \(level) ft MLLW · \(station.name)"))
        }
    }

    private var point: FishingSpot.Coordinate {
        .init(latitude: spot.latitude, longitude: spot.longitude)
    }

    func loadWeather() async {
        guard !Task.isCancelled else { return }
        forecast = .loading
        do {
            let value = try await weatherService.forecast(for: point, in: timeZone, startingAt: calendarStart)
            try Task.checkCancellation()
            forecast = .ready(value)
        } catch {
            if !Task.isCancelled { forecast = .failed(RequestFailure(error)) }
        }
    }

    func loadAlerts() async {
        guard !Task.isCancelled else { return }
        alerts = .loading
        do {
            let value = try await weatherService.activeAlerts(at: point)
            try Task.checkCancellation()
            alerts = .ready(value)
        } catch {
            if !Task.isCancelled { alerts = .failed(RequestFailure(error)) }
        }
    }

    func loadTides() async {
        guard !Task.isCancelled, let station = spot.tideStation else { return }
        let requestedDay = visitDay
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
            guard visitDay == requestedDay else { return }
            if !day.isPartial { tideDays[requestedDay] = day }
            tides = .ready(day)
        } catch {
            if !Task.isCancelled, visitDay == requestedDay { tides = .failed(RequestFailure(error)) }
        }
    }

    func loadWater() async {
        guard let station = spot.waterStation, !Task.isCancelled else { return }
        water = .loading
        do {
            let observation = try await waterService.latest(at: station)
            try Task.checkCancellation()
            water = .ready(WaterNowUIModel(observation: observation, timeZone: timeZone))
        } catch {
            if !Task.isCancelled { water = .failed(RequestFailure(error)) }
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
