//
//  AIAgentStarterKit+SessionDelegate.swift
//  QuickStart
//
//  Created by Claude on 1/10/25.
//

import UIKit
import SendbirdAIAgentMessenger

// MARK: - Session Delegate

// TODO: This session handler is for example code only, and should be updated via the service's API.
extension AIAgentStarterKit: AIAgentSessionDelegate {
    /// Called when a CPA (external auth) token expires during an AI agent tool call.
    /// `data.cpaKey` identifies which CPA expired. Host apps should refresh that
    /// CPA's auth code and resubmit it via
    /// `AIAgentMessenger.submitCPAAuthorizationCodes(aiAgentId:codes:...)`.
    func externalAuthTokenDidExpire(_ data: ExternalAuthTokenExpiredData) {
        debugPrint("[SessionDelegate] externalAuthTokenDidExpire - cpaKey: \(data.cpaKey ?? "nil"), channel: \(data.channelURL)")
    }
}

extension AIAgentStarterKit {
    /// Called when a session token is required for authentication.
    /// - Returns: The new session token, or `nil` to end the session.
    func sessionTokenDidRequire() async -> String? {
        // Call the your server to refresh the session token and return the result.
        // MockServer is simulating a backend API that refreshes a session token.
        #warning("Replace this with your backend API call to refresh the session token.")
        await withCheckedContinuation { continuation in
            MockServer.refreshSessionToken(
                for: AIAgentStarterKit.sessionData.userId
            ) { result in
                switch result {
                case .success(let token):
                    // Persist the refreshed token. The SDK continues the session with it.
                    AIAgentStarterKit.sessionData.sessionToken = token
                    continuation.resume(returning: token)
                case .failure(let error):
                    debugPrint("[SessionDelegate] ❌ Token refresh failed - \(error.localizedDescription)")
                    continuation.resume(returning: nil)
                }
            }
        }
    }

    /// Called when the session has been closed.
    func sessionWasClosed() {
        // Session closed callback
    }

    /// Called when the session has been refreshed.
    func sessionWasRefreshed() {
        // Session refreshed callback
    }

    /// Handles common session errors.
    /// - Parameter error: The error encountered.
    func commonErrorHandle(_ error: Error) {
        debugPrint("[SessionDelegate] ❌ Session error - \(error.localizedDescription)")
    }

    /// Called when the session fails for a reason other than its token.
    /// - Parameter error: The error encountered.
    func sessionDidHaveError(_ error: Error) {
        self.commonErrorHandle(error)
    }
}
