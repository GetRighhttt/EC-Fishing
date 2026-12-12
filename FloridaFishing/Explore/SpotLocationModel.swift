//
//  SpotLocationModel.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import CoreLocation
import Observation

/// Requests one approximate fix after a visitor asks to use their location.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
@MainActor
@Observable
final class SpotLocationModel: NSObject, @preconcurrency CLLocationManagerDelegate {
    enum Status {
        case idle, requestingPermission, finding, denied, unavailable
    }

    private(set) var status = Status.idle
    private(set) var result: CLLocation?
    @ObservationIgnored private lazy var manager: CLLocationManager = {
        let manager = CLLocationManager()
        manager.desiredAccuracy = kCLLocationAccuracyHundredMeters
        manager.delegate = self
        return manager
    }()

    func find() {
        guard status != .finding, status != .requestingPermission else { return }
        result = nil
        switch manager.authorizationStatus {
        case .notDetermined:
            status = .requestingPermission
            manager.requestWhenInUseAuthorization()
        case .authorizedWhenInUse, .authorizedAlways:
            requestFix()
        case .denied, .restricted:
            status = .denied
        @unknown default:
            status = .unavailable
        }
    }

    func clearResult() {
        result = nil
    }

    func cancel() {
        if status == .finding { manager.stopUpdatingLocation() }
        status = .idle
        clearResult()
    }

    func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        guard status == .requestingPermission else { return }
        switch manager.authorizationStatus {
        case .authorizedWhenInUse, .authorizedAlways: requestFix()
        case .denied, .restricted: status = .denied
        case .notDetermined: break
        @unknown default: status = .unavailable
        }
    }

    func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard status == .finding else { return }
        result = locations.last { $0.horizontalAccuracy >= 0 }
        status = result == nil ? .unavailable : .idle
    }

    func locationManager(_ manager: CLLocationManager, didFailWithError error: any Error) {
        guard status == .finding else { return }
        status = (error as? CLError)?.code == .denied ? .denied : .unavailable
    }

    private func requestFix() {
        status = .finding
        manager.requestLocation()
    }
}
