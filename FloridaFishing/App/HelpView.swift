//
//  HelpView.swift
//  FloridaFishing
//
//  Created by Stefan Bayne on 12/6/26.
//

import SwiftUI

struct HelpView: View {
    var body: some View {
        List {
            Section("Before you go") {
                FAQRow("Do I need a fishing license?", answer: "Check the license information on the spot page and ask the operator where its license coverage applies. See Florida’s visitor fishing license guidance below.")
                FAQRow("Is there a fee?", answer: "Check the spot page for admission and parking details. Use the operator’s website to confirm current fees before you leave.")
                FAQRow("How do I check closures and where fishing is allowed?", answer: "Check the access notes and the operator’s website for current closures. Where available, open Directions and expand Fishing access to see the mapped fishing areas and restrictions.")
            }
            Section("Getting there") {
                FAQRow("Where should I park, and can I walk from there?", answer: "Open Directions for parking instructions and a map pin when available. Tap Show walking route to check for a mapped walk. Follow the written instructions and posted signs if the pin is approximate.")
                FAQRow("How do I find restrooms, parking, or bait?", answer: "On a spot page, open Nearby essentials and choose a category. Results are near the fishing spot.")
            }
            Section("Using the app") {
                FAQRow("Do I have to share my location?", answer: "You can browse and search without location access. The app asks for location when you center the map or request a drive estimate. For a drive estimate, Apple Maps receives your location and the parking destination.")
                FAQRow("What works offline?", answer: "You can browse the included spot details and reopen saved spots offline. Map imagery, routes, nearby searches, and live conditions need an internet connection.")
                FAQRow("What if the forecast or tides won’t load?", answer: "Check your connection and tap Try again in the affected section. Tide predictions depend on coverage from the NOAA station shown on the spot page.")
            }
            Section("Support") {
                Link("Report a spot correction", destination: URL(string: "mailto:stefanbusiness95@gmail.com?subject=EC%20Fishing%20spot%20correction")!)
                Link("EC Fishing support", destination: URL(string: "https://ec-fishing-help.neongrant3.chatgpt.site/")!)
            }
            Section("Sources") {
                Link("Florida visitor fishing licenses", destination: URL(string: "https://myfwc.com/license/recreational/visitors/")!)
            }
        }
        .navigationTitle("Help & FAQ")
        .navigationBarTitleDisplayMode(.inline)
    }
}

private struct FAQRow: View {
    let question: LocalizedStringKey
    let answer: LocalizedStringKey

    init(_ question: LocalizedStringKey, answer: LocalizedStringKey) {
        self.question = question
        self.answer = answer
    }

    var body: some View {
        DisclosureGroup {
            Text(answer)
                .foregroundStyle(.secondary)
                .padding(.top, 4)
        } label: {
            Text(question)
        }
    }
}
