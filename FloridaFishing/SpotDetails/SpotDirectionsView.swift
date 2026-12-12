//
//  SpotDirectionsView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import MapKit
import SwiftUI

/// Shows where to park and where to fish before handing off to Apple Maps.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotDirectionsView: View {
    @State private var model: SpotDirectionsViewModel
    @State private var mapPosition: MapCameraPosition
    @State private var parkingAttempt = 0
    @State private var showsAccess = false
    @AppStorage("atlasMapStyle") private var mapStyle = AtlasMapStyle.standard
    @Environment(\.colorScheme) private var scheme
    private let accessOverlays: FishingAccessOverlays

    init(spot: SpotUIModel) {
        let model = SpotDirectionsViewModel(spot: spot)
        _model = State(initialValue: model)
        _mapPosition = State(initialValue: Self.position(fishing: spot.coordinate, parking: model.parkingPin?.coordinate))
        accessOverlays = FishingAccessOverlays(spotID: spot.id)
    }

    private var colors: AtlasColors { AtlasColors(scheme: scheme) }
    private var parkingLabel: String {
        model.parkingPin?.isApproximate == true ? "Parking area" : "Parking"
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                destination
                if let url = model.spot.directionsURL {
                    Link(destination: url) {
                        Label("Open in Apple Maps", systemImage: "location.fill")
                            .frame(minHeight: 35)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(colors.accent)
                    .foregroundStyle(colors.onAccent)
                }
                parkingAndFishingMap
                VStack(alignment: .leading, spacing: 5) {
                    Text("Fishing area").font(.headline)
                    Text(model.spot.accessNote)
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
        .task(id: parkingAttempt) { await model.loadParkingPin() }
        .onChange(of: model.parkingPin?.isApproximate) { reframeMap() }
        .onChange(of: model.walkingPreview != nil) { reframeMap() }
        .onChange(of: showsAccess) { reframeMap() }
        .onChange(of: model.location.status) { model.updateDriveLocation() }
        .onChange(of: model.location.result) { model.updateDriveLocation() }
        .onDisappear { model.cancelRouteRequests() }
    }

    private var destination: some View {
        VStack(alignment: .leading, spacing: 5) {
            Text("From").font(.headline)
            Text("Current location")
                .font(.subheadline)
                .foregroundStyle(colors.muted)
            Divider().padding(.vertical, 4)
            Text("Drive to").font(.headline)
            Text(model.spot.parking).font(.title3.bold())
            if model.parkingPin != nil { driveEstimate }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(15)
        .background(colors.soft, in: RoundedRectangle(cornerRadius: 13))
    }

    @ViewBuilder private var driveEstimate: some View {
        switch model.driveState {
        case .idle:
            estimateButton
        case .locating:
            FishingProgress("Finding your location").font(.caption)
        case .loading:
            FishingProgress("Estimating drive time").font(.caption)
        case .ready(let time):
            Label("About \(time) driving", systemImage: "car")
                .font(.subheadline)
                .accessibilityIdentifier("directionsDriveTime")
        case .locationDenied:
            routeNote("Allow location access in Settings to estimate drive time.")
            estimateButton
        case .locationUnavailable:
            routeNote("Couldn’t find your location.")
            estimateButton
        case .unavailable:
            routeNote("Drive time is unavailable for this destination.")
            estimateButton
        }
    }

    private var estimateButton: some View {
        Button(action: model.requestDriveEstimate) {
            Label("Estimate drive time", systemImage: "car")
                .frame(minHeight: 44)
                .contentShape(Rectangle())
        }
        .font(.subheadline.weight(.semibold))
        .tint(colors.accent)
        .accessibilityIdentifier("directionsEstimateDriveTime")
    }

    private var parkingAndFishingMap: some View {
        VStack(alignment: .leading, spacing: 8) {
            Map(position: $mapPosition, interactionModes: []) {
                if showsAccess { accessOverlays.mapContent }
                if let walk = model.walkingPreview {
                    MapPolyline(coordinates: walk.coordinates)
                        .stroke(.white, style: walkingStroke(width: 6))
                    MapPolyline(coordinates: walk.coordinates)
                        .stroke(.blue, style: walkingStroke(width: 3))
                }
                Marker("Fishing spot", systemImage: "water.waves", coordinate: model.spot.coordinate)
                    .tint(colors.accent)
                if let parking = model.parkingPin {
                    Marker(parkingLabel, systemImage: "parkingsign", coordinate: parking.coordinate)
                        .tint(colors.signal)
                }
            }
            .mapStyle(mapStyle.mapStyle)
            .frame(height: 210)
            .clipShape(RoundedRectangle(cornerRadius: 13))
            .accessibilityIdentifier("directionsMap")

            ViewThatFits(in: .horizontal) {
                HStack(spacing: 16) { mapKey }
                VStack(alignment: .leading, spacing: 6) { mapKey }
            }
            .font(.subheadline.weight(.semibold))

            switch model.parkingState {
            case .loading:
                FishingProgress("Finding the parking area")
                    .font(.caption)
            case .failed(let failure):
                if let guidance = failure.guidance {
                    Text(guidance)
                        .font(.caption)
                        .foregroundStyle(colors.muted)
                }
                Text("Couldn’t look up the parking pin. Use the destination above for directions.")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
                Button("Try again") { parkingAttempt += 1 }
                    .font(.subheadline)
            case .ready(let pin) where pin.isApproximate:
                Text("Approximate parking pin. Follow the parking instructions above.")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
            case .unavailable:
                Text("Parking pin unavailable. Use the destination above for directions.")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
            case .ready:
                EmptyView()
            }

            if model.parkingPin != nil { walkingRoute }
            if !accessOverlays.isEmpty { accessDisclosure }
        }
    }

    @ViewBuilder private var walkingRoute: some View {
        switch model.walkingState {
        case .idle:
            walkingButton
        case .loading:
            FishingProgress("Looking up the walk from parking").font(.caption)
        case .ready(let walk):
            Label("About \(walk.time) walking · \(walk.distance)", systemImage: "figure.walk")
                .font(.subheadline)
                .accessibilityIdentifier("directionsWalkingTime")
            Button("Hide walking route", action: model.hideWalkingRoute)
                .font(.subheadline)
                .tint(colors.accent)
        case .unavailable:
            routeNote("A mapped walk from parking to this spot is unavailable.")
            walkingButton
        }
    }

    private var walkingButton: some View {
        Button(action: model.requestWalkingRoute) {
            Label("Show walking route", systemImage: "figure.walk")
                .frame(minHeight: 44)
                .contentShape(Rectangle())
        }
        .font(.subheadline.weight(.semibold))
        .tint(colors.accent)
        .accessibilityIdentifier("directionsShowWalkingRoute")
    }

    private var accessDisclosure: some View {
        DisclosureGroup("Fishing access", isExpanded: $showsAccess) {
            accessOverlays.legend(colors: colors)
                .padding(.top, 4)
        }
        .font(.subheadline.weight(.semibold))
        .tint(colors.accent)
        .accessibilityIdentifier("directionsFishingAccess")
    }

    private func routeNote(_ text: LocalizedStringKey) -> some View {
        Text(text).font(.caption).foregroundStyle(colors.muted)
    }

    private func walkingStroke(width: CGFloat) -> StrokeStyle {
        StrokeStyle(lineWidth: width, lineCap: .round, lineJoin: .round, dash: [7, 7])
    }

    @ViewBuilder private var mapKey: some View {
        Label("Fishing spot", systemImage: "water.waves")
            .foregroundStyle(colors.accent)
            .accessibilityIdentifier("directionsFishingPin")
        if model.parkingPin != nil {
            Label(parkingLabel, systemImage: "parkingsign")
                .foregroundStyle(colors.signal)
                .accessibilityIdentifier("directionsParkingPin")
        }
    }

    private func reframeMap() {
        var additional = model.walkingPreview?.coordinates ?? []
        if showsAccess { additional += accessOverlays.coordinates }
        mapPosition = Self.position(
            fishing: model.spot.coordinate,
            parking: model.parkingPin?.coordinate,
            including: additional
        )
    }

    private static func position(
        fishing: CLLocationCoordinate2D, parking: CLLocationCoordinate2D?,
        including additional: [CLLocationCoordinate2D] = []
    ) -> MapCameraPosition {
        let region = FishingMapRegion.fitting(
            [fishing, parking ?? fishing] + additional, minimumSpan: 0.0014, padding: 2
        )
        return region.map(MapCameraPosition.region) ?? .automatic
    }
}
