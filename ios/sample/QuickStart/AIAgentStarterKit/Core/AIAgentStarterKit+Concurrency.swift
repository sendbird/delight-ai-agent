//
//  AIAgentTask.swift
//  QuickStart
//
//  Created by Tez Park on 6/23/25.
//

import UIKit
import SendbirdAIAgentMessenger

extension AIAgentStarterKit {
    /// Initializes the AIAgentMessenger.
    ///
    /// - Throws: An error if initialization fails.
    static func initialize(applicationId: String) async throws {
        try AIAgentMessenger.initialize(
            appId: applicationId,
            paramsBuilder: { params in
                params.logLevel = SampleConfiguration.logLevel
                #if INTERNAL_TEST
                // The region picked in the settings screen.
                params.apiHost = InternalTestManager.apiHost(appId: applicationId)
                #endif
            }
        )
    }
    
    /// Updates the session information for the AIAgentMessenger.
    ///
    /// - Throws: An error if required session data is missing or invalid.
    static func updateManualSessionInfo() async throws {
        guard
            let userId = Self.sessionData.userId,
            let sessionToken = Self.sessionData.sessionToken,
            let sessionHandler = Self.sessionData.sessionHandler
        else {
            throw AIAgentError.Code.invalidParameter.asError
        }
        
        AIAgentMessenger.updateSessionInfo(
            with: .manual(
                userId: userId,
                sessionToken: sessionToken,
                aiAgentSessionDelegate: sessionHandler
            )
        )
    }
    
    static func updateAnonymousSessionInfo() async throws {
        AIAgentMessenger.updateSessionInfo(
            with: .anonymous()
        )
    }

    /// Connects the AIAgentMessenger.
    ///
    /// This function is currently not needed as connection is handled internally.
    static func connect() async throws {
        // There is no need to use this function because connect is handled internally when necessary.
        _ = try await AIAgentMessenger.authenticate(
            aiAgentId: SampleConfiguration.aiAgentId,
            paramsBuilder: { params in
                params.context = self.contextObjects.context
                params.countryCode = self.contextObjects.countryCode
                params.language = self.contextObjects.language
            }
        )
    }
    
    /// Disconnects the AIAgentMessenger.
    ///
    /// Unregisters this device's push token first: unregistering needs the signed-in session, and
    /// signing out forgets the token the SDK held.
    ///
    /// - Throws: An error if disconnection fails.
    static func disconnect() async throws {
        await self.unregisterPush()
        try await AIAgentMessenger.deauthenticate()
    }
}
