import Foundation

enum RequestFailure {
    case connection
    case timeout
    case rateLimited
    case unavailable

    init(_ error: any Error) {
        if (error as? ConditionsHTTPError)?.statusCode == 429 {
            self = .rateLimited
            return
        }
        switch (error as? URLError)?.code {
        case .notConnectedToInternet, .networkConnectionLost, .dataNotAllowed:
            self = .connection
        case .timedOut:
            self = .timeout
        default:
            self = .unavailable
        }
    }

    var guidance: String? {
        switch self {
        case .connection: String(localized: "Check your internet connection and try again.")
        case .timeout: String(localized: "The request took too long. Try again.")
        case .rateLimited: String(localized: "The service is limiting requests. Wait a moment before trying again.")
        case .unavailable: nil
        }
    }
}
