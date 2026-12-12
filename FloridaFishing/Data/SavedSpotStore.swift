//
//  SavedSpotStore.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import Foundation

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
