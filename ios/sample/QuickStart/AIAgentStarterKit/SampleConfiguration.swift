//
//  SampleConfiguration.swift
//  QuickStart
//
//  Created by Tez Park on 6/18/25.
//

import Foundation
import SendbirdAIAgentMessenger

/// Provides sample configuration data for testing Delight AI Agent SDK.
/// This configuration is designed for QuickStart sample apps and can be customized as needed.
struct SampleConfiguration {

    // MARK: - Types

    /// Session authentication type for the AI Agent SDK.
    enum SessionInfoType {
        case manual
        case anonymous
    }

    // MARK: - Session Configuration

    /// The session authentication type to use.
    /// - `.manual`: Requires userId and sessionToken
    /// - `.anonymous`: Automatic anonymous user creation
    static var sessionInfoType: SessionInfoType = .manual

    // MARK: - Sendbird Server Configuration

    /// Optional production server URL for Sendbird services.
    /// Set to `nil` to use the default Sendbird server.
    static var productionServer: String? = nil

    // MARK: - Application Configuration

    /// Your Sendbird application ID.
    /// Get this from your Sendbird Dashboard: https://dashboard.sendbird.com
    static var appId = "YOUR_APP_ID"

    /// The AI agent ID to use for AI-driven conversations.
    /// Create and manage AI agents in your Sendbird Dashboard.
    static var aiAgentId = "YOUR_AI_AGENT_ID"

    // MARK: - User Authentication

    /// The user ID for manual session mode.
    /// This should be obtained from your service server API.
    static var userId = "YOUR_USER_ID"

    /// The session token paired with the user ID.
    /// This should be obtained from your service server API when using manual session mode.
    static var sessionToken = "YOUR_SESSION_TOKEN"
    
    /// The log level of the AI Agent SDK used by the quickstart app.
    /// `.debug` follows a flow and shows each HTTP request. `.verbose` adds per-event view logs.
    #if INTERNAL_TEST
    static var logLevel: LogType = .debug
    #else
    static var logLevel: LogType = .error
    #endif
}
