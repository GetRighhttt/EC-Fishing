//
//  ParkingDestination.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

/// Compares a mapped place with a catalog destination using its name or street address.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct ParkingDestination {
    private static let streetSpellings = [
        "first": "1st", "second": "2nd", "third": "3rd",
        "street": "st", "avenue": "ave", "boulevard": "blvd",
        "road": "rd", "drive": "dr", "parkway": "pkwy", "highway": "hwy",
        "north": "n", "south": "s", "east": "e", "west": "w"
    ]

    private let name: String
    private let addressKeys: [[String]]

    init(query: String) {
        let parts = query.split(separator: ",").map { $0.trimmingCharacters(in: .whitespaces) }
        name = parts.first ?? query
        addressKeys = parts.compactMap(Self.streetKey)
    }

    func matches(placeName: String, isParking: Bool) -> Bool {
        let comparison: String.CompareOptions = [.caseInsensitive, .diacriticInsensitive]
        if placeName.compare(name, options: comparison) == .orderedSame { return true }
        if let key = Self.streetKey(placeName), addressKeys.contains(key) { return true }
        return isParking && name.range(of: placeName, options: comparison) != nil
    }

    private static func streetKey(_ text: String) -> [String]? {
        let words = text.lowercased().split { !$0.isLetter && !$0.isNumber }
        guard
            words.count > 1,
            let number = words.first,
            number.allSatisfy(\.isNumber)
        else {
            return nil
        }
        return words.map { streetSpellings[String($0)] ?? String($0) }
    }
}
