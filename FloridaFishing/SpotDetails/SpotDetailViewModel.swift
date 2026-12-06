import Foundation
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
        case failed
    }

    let spot: SpotUIModel
    private(set) var forecast = LoadState<SpotForecast>.loading
    private(set) var alerts = LoadState<[SpotWeatherAlert]>.loading
    private(set) var tides = LoadState<TideDay>.loading

    private let weatherService: WeatherService
    private let tideService: TideService

    init(spot: SpotUIModel, weatherService: WeatherService = .init(), tideService: TideService = .init()) {
        self.spot = spot
        self.weatherService = weatherService
        self.tideService = tideService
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
            let value = try await weatherService.forecast(for: point)
            try Task.checkCancellation()
            forecast = .ready(value)
        } catch {
            if !Task.isCancelled { forecast = .failed }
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
            if !Task.isCancelled { alerts = .failed }
        }
    }

    func loadTides() async {
        guard !Task.isCancelled, let station = spot.tideStation else { return }
        tides = .loading
        do {
            let day = try await tideService.predictions(station: station)
            try Task.checkCancellation()
            tides = .ready(day)
        } catch {
            if !Task.isCancelled { tides = .failed }
        }
    }
}
