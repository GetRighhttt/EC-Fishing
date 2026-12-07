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

    private let weatherService: WeatherService
    private let tideService: TideService
    private let lookAroundService = LookAroundService()
    private var tideDays: [VisitDay: TideDay] = [:]

    init(
        spot: SpotUIModel, weatherService: WeatherService = .init(),
        tideService: TideService = .init(), calendarStart: Date = .now
    ) {
        self.spot = spot
        self.weatherService = weatherService
        self.tideService = tideService
        self.calendarStart = calendarStart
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
