//
//  Animation+Explore.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Uses the game’s short difficulty transition for selection and save feedback.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
extension Animation {
    static let spotSelection = easeInOut(duration: 0.18)
    static let mapReframe = easeInOut(duration: 0.30)
}
