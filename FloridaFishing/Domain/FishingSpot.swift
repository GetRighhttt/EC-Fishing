import Foundation

/// The access details needed to choose a place and get there.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct FishingSpot: Identifiable, Sendable {
    struct Coordinate: Sendable {
        let latitude: Double
        let longitude: Double
    }

    enum Access: String, Sendable {
        case pier, shore

        var title: String {
            switch self {
            case .pier: "Pier"
            case .shore: "Shore"
            }
        }
    }

    struct TideStation: Sendable {
        let id: String
        let name: String
        let hourly: Bool
    }

    let id: String
    let name: String
    let town: String
    let access: Access
    let coordinate: Coordinate
    let parking: String
    let directionsQuery: String
    let parkingCoordinate: Coordinate?
    let fees: String
    let hours: String
    let license: String
    let licenseCovered: Bool
    let accessNote: String
    let sources: [URL]
    let checkedOn: String
    let tideStation: TideStation?
}
