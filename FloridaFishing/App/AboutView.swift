//
//  AboutView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

/// Lists the data sources and privacy choices inside the app.
///
/// - Author: Stefan Bayne
/// - Since: 2026-12-06
struct AboutView: View {
    var body: some View {
        List {
            Section("Privacy") {
                Text("Saved spots and appearance preferences stay on this device. Location access is optional.")
                Text("When you ask to center the map or estimate driving time, EC Fishing uses your current location. For a drive estimate, Apple Maps receives your location and the parking destination.")
                Text("Weather and tide requests use the public spot’s coordinates or its NOAA station. They do not include your GPS location or saved spots.")
                Link("EC Fishing privacy policy", destination: URL(string: "https://ec-fishing-help.neongrant3.chatgpt.site/privacy/")!)
                Link("Apple Maps privacy", destination: URL(string: "https://www.apple.com/legal/privacy/data/en/apple-maps/")!)
                Link("National Weather Service privacy", destination: URL(string: "https://www.weather.gov/privacy")!)
                Link("NOAA Tides & Currents privacy", destination: URL(string: "https://tidesandcurrents.noaa.gov/privacy.html")!)
            }
            Section("Sources") {
                Text("Spot details link to the park or pier operator. Check those pages for changes before visiting.")
                Link("Florida visitor fishing licenses", destination: URL(string: "https://myfwc.com/license/recreational/visitors/")!)
                Link("National Weather Service", destination: URL(string: "https://www.weather.gov/")!)
                Link("NOAA Tides & Currents", destination: URL(string: "https://tidesandcurrents.noaa.gov/")!)
            }
        }
        .navigationTitle("About & Privacy")
        .navigationBarTitleDisplayMode(.inline)
    }
}
