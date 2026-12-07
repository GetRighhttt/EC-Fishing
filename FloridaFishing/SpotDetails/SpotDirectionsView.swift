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
    @AppStorage("atlasMapStyle") private var mapStyle = AtlasMapStyle.standard
    @Environment(\.colorScheme) private var scheme

    init(spot: SpotUIModel) {
        let model = SpotDirectionsViewModel(spot: spot)
        _model = State(initialValue: model)
        _mapPosition = State(initialValue: Self.position(fishing: spot.coordinate, parking: model.parkingPin?.coordinate))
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
        .onChange(of: model.parkingPin?.isApproximate) {
            mapPosition = Self.position(fishing: model.spot.coordinate, parking: model.parkingPin?.coordinate)
        }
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
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(15)
        .background(colors.soft, in: RoundedRectangle(cornerRadius: 13))
    }

    private var parkingAndFishingMap: some View {
        VStack(alignment: .leading, spacing: 8) {
            Map(position: $mapPosition, interactionModes: []) {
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
                Text("Couldn’t look up the parking pin. Use the destination above for directions.")
                    .font(.caption)
                    .foregroundStyle(colors.muted)
                if let guidance = failure.guidance {
                    Text(guidance)
                        .font(.caption)
                        .foregroundStyle(colors.muted)
                }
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
        }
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

    private static func position(
        fishing: CLLocationCoordinate2D, parking: CLLocationCoordinate2D?
    ) -> MapCameraPosition {
        let parking = parking ?? fishing
        let center = CLLocationCoordinate2D(
            latitude: (fishing.latitude + parking.latitude) / 2,
            longitude: (fishing.longitude + parking.longitude) / 2
        )
        let span = MKCoordinateSpan(
            latitudeDelta: max(0.0014, abs(fishing.latitude - parking.latitude) * 2),
            longitudeDelta: max(0.0014, abs(fishing.longitude - parking.longitude) * 2)
        )
        return .region(MKCoordinateRegion(center: center, span: span))
    }
}
