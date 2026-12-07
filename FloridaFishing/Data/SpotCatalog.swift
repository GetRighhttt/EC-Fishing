import Foundation

/// Reads the local catalog so discovery works before any network request.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SpotCatalog {
    private struct Record: Decodable {
        let id: String
        let name: String
        let town: String
        let region: FishingSpot.Region?
        let access: String
        let latitude: Double
        let longitude: Double
        let parking: String
        let directionsQuery: String
        let parkingCoordinate: CoordinateRecord?
        let fees: String
        let hours: String
        let license: String
        let licenseCovered: Bool
        let accessNote: String
        let sources: [URL]
        let checkedOn: String
        let tideStation: StationRecord?
        let waterStation: WaterStationRecord?

        struct CoordinateRecord: Decodable {
            let latitude: Double
            let longitude: Double

            var coordinate: FishingSpot.Coordinate? {
                guard (-90...90).contains(latitude), (-180...180).contains(longitude) else { return nil }
                return .init(latitude: latitude, longitude: longitude)
            }
        }

        struct StationRecord: Decodable {
            let id: String
            let name: String
            let hourly: Bool
        }

        struct WaterStationRecord: Decodable {
            let id: String
            let name: String
        }

        var spot: FishingSpot? {
            guard let access = FishingSpot.Access(rawValue: access),
                  (-90...90).contains(latitude), (-180...180).contains(longitude)
            else { return nil }
            return FishingSpot(
                id: id, name: name, town: town, region: region ?? .northwestFlorida, access: access,
                coordinate: .init(latitude: latitude, longitude: longitude),
                parking: parking, directionsQuery: directionsQuery, parkingCoordinate: parkingCoordinate?.coordinate,
                fees: fees, hours: hours,
                license: license, licenseCovered: licenseCovered, accessNote: accessNote,
                sources: sources, checkedOn: checkedOn,
                tideStation: tideStation.map { .init(id: $0.id, name: $0.name, hourly: $0.hourly) },
                waterStation: waterStation.map { .init(id: $0.id, name: $0.name) }
            )
        }
    }

    func load(bundle: Bundle = .main) throws -> [FishingSpot] {
        guard let url = bundle.url(forResource: "FishingSpots", withExtension: "json")
        else { throw CocoaError(.fileNoSuchFile) }
        let records = try JSONDecoder().decode([Record].self, from: Data(contentsOf: url))
        let spots = records.compactMap(\.spot)
        guard spots.count == records.count, Set(spots.map(\.id)).count == spots.count
        else { throw CocoaError(.fileReadCorruptFile) }
        return spots
    }
}

/// Stores only IDs because the spot details travel with the app.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct SavedSpotStore {
    var defaults = UserDefaults.standard
    private let key = "savedSpotIDs"

    var ids: [String] {
        get { defaults.stringArray(forKey: key) ?? [] }
        nonmutating set { defaults.set(newValue, forKey: key) }
    }
}
