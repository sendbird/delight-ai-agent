//
//  AIAgentStarterKit.swift
//  QuickStart
//
//  Created by Tez Park on 5/12/25.
//

import UIKit
import SendbirdAIAgentMessenger

// MARK: - AIAgentStarterKit

/// A simplified starter kit for integrating Delight AI Agent SDK into your iOS application.
///
/// `AIAgentStarterKit` provides a convenient wrapper around the Delight AI Agent SDK,
/// handling initialization, session management, connection, and UI presentation.
/// It's designed for QuickStart samples and can be customized for production use.
///
/// # Key Features
/// - Easy SDK initialization with minimal configuration
/// - Session management (manual and anonymous modes)
/// - Automatic token refresh handling
/// - UI presentation helpers (full-screen and launcher button)
/// - Extended SDK integration (UIKit, DeskSDK)
/// - Theme, context, and push notification support
///
/// # Usage
/// See individual method documentation for detailed usage examples.
/// Configuration properties are defined in `AIAgentStarterKit+Configuration.swift`.
///
class AIAgentStarterKit: NSObject { }

// MARK: - Initialize
extension AIAgentStarterKit {
    /// Initializes the AI Agent SDK with the given application ID.
    /// - Parameters:
    ///   - appId: The application ID to initialize the SDK.
    ///   - completion: Optional completion handler called with an error if initialization fails.
    static func initialize(
        applicationId: String,
        startHandler: VoidHandler? = nil,
        completion: ErrorHandler? = nil
    ) {
        Self.sessionData.appId = applicationId
        
        Task {
            do {
                // Call the start handler before initialization
                startHandler?()

                try await self.initialize(applicationId: applicationId)

                AIAgentStarterKit.status = .initialized
                AIAgentStarterKit.setupLiveMetricHandler()

                #if INTERNAL_TEST
                // 실행 인자로 켠 assertion 장애 연출 스위치를 SDK 에 반영한다.
                // 앱 정보 설정 화면을 지나는 경로는 그 화면이 반영하지만(`AppInfoSettingViewController`),
                // 저장된 앱 정보로 바로 시작하는 이 경로에는 반영할 자리가 여기뿐이다.
                InternalTestManager.applyStatOverridesIfNeeded()
                #endif

                Thread.executeOnMain {
                    completion?(nil)
                }
            } catch {
                debugPrint("[Initialize] ❌ Failed - \(error.localizedDescription)")
                Thread.executeOnMain {
                    completion?(error)
                }
            }
        }
    }
}

// MARK: - Live Metric
extension AIAgentStarterKit {
    static func setupLiveMetricHandler() {
        // NOTE: To check live metrics, uncomment the task below.
        // Task {
        //     for await metric in AIAgentMessenger.liveMetrics() {
        //         debugPrint("[LiveMetric] [\(metric.category.rawValue)] \(metric.metricKey) — \(metric.data)")
        //     }
        // }
    }
}

// MARK: - Session Management
extension AIAgentStarterKit {
    /// Updates the current session information with user ID, session token, and session handler.
    /// - Parameters:
    ///   - userId: The user ID for the session.
    ///   - sessionToken: The session token for authentication.
    ///   - sessionHandler: The delegate to handle session events.
    static func updateSessionInfo(
        userId: String,
        sessionToken: String?,
        sessionHandler: AIAgentSessionDelegate?
    ) {
        // Set the session data.
        AIAgentStarterKit.sessionData.userId = userId
        AIAgentStarterKit.sessionData.sessionToken = sessionToken
        AIAgentStarterKit.sessionData.sessionHandler = sessionHandler
        
        Task {
            do {
                try await self.updateManualSessionInfo()
                await self.registerStoredPushToken()

                AIAgentStarterKit.status = .readyToUse
            } catch {
                debugPrint("[Session] ❌ Update failed - \(error.localizedDescription)")
            }
        }
    }
    
    static func updateAnonymousSessionInfo(
    ) {
        Task {
            do {
                try await self.updateAnonymousSessionInfo()
                await self.registerStoredPushToken()

                AIAgentStarterKit.status = .readyToUse
            } catch {
                debugPrint("[Session] ❌ Anonymous session update failed - \(error.localizedDescription)")
            }
        }
    }
}

// MARK: - Connect/Disconnect
extension AIAgentStarterKit {
    /// Connects to the AI Agent service.
    /// - Parameter completion: Optional completion handler called with an error if connection fails.
    static func connect(completion: ErrorHandler? = nil) {
        Task {
            do {
                self.isConnected = true

                // Note: There is no need to use this function because connect is handled internally when necessary.
                try await self.connect()

                Thread.executeOnMain {
                    completion?(nil)
                }
            } catch {
                debugPrint("[Connect] ❌ Failed - \(error.localizedDescription)")
                Thread.executeOnMain {
                    completion?(error)
                }
            }
        }
    }
    
    /// Disconnects from the AI Agent service.
    /// - Parameter completion: Optional completion handler called with an error if disconnection fails.
    static func disconnect(completion: ErrorHandler? = nil) {
        Task {
            do {
                self.isConnected = false

                try await self.disconnect()

                Thread.executeOnMain {
                    completion?(nil)
                }
            } catch {
                debugPrint("[Disconnect] ❌ Failed - \(error.localizedDescription)")
                Thread.executeOnMain {
                    completion?(error)
                }
            }
        }
    }
}

// MARK: - Present Conversation & Attach Launcher
extension AIAgentStarterKit {
    /// Use this when you want to display in full screen.
    /// - Parameter parent: The ViewController to parent and integrate with.
    static func present(parent: UIViewController) {
        AIAgentStarterKit.applyCustomizations()

        if Self.searchesConversationByContext {
            Self.presentConversationSearchingByContext(parent: parent)
            return
        }

        AIAgentMessenger.presentConversation(
            aiAgentId: SampleConfiguration.aiAgentId
        ) { params in
            params.language = self.contextObjects.language
            params.countryCode = self.contextObjects.countryCode
            params.context = self.contextObjects.context
            params.parent = parent
        }

        // - NOTE: Use this logic if you want to present it as a conversation list.
//        AIAgentMessenger.presentConversationList(
//            aiAgentId: SampleConfiguration.aiAgentId
//        ) { params in
//            params.language = self.contextObjects.language
//            params.countryCode = self.contextObjects.countryCode
//            params.context = self.contextObjects.context
//            params.parent = parent
//        }
}
    
    /// When `true`, `present(parent:)` first searches for an open conversation with the same context
    /// and reopens it; it creates a new conversation only when none matches. Set from the app info settings.
    static var searchesConversationByContext = false

    /// Searches by `contextObjects.context` and reopens the first match, otherwise creates a conversation
    /// with that context. An empty context never matches, so it always creates a new conversation.
    private static func presentConversationSearchingByContext(parent: UIViewController) {
        let aiAgentId = SampleConfiguration.aiAgentId
        let contextObjects = self.contextObjects
        let open: (String) -> Void = { channelURL in
            AIAgentMessenger.presentConversation(aiAgentId: aiAgentId, channelURL: channelURL) { params in
                params.language = contextObjects.language
                params.countryCode = contextObjects.countryCode
                params.context = contextObjects.context
                params.parent = parent
            }
        }

        let searchParams = AIAgentMessenger.SearchConversationParams(aiAgentId: aiAgentId, context: contextObjects.context)
        Task { @MainActor in
            do {
                if let channelURL = try await AIAgentMessenger.searchConversation(params: searchParams).first {
                    open(channelURL)
                    return
                }
            } catch {
                print("[AIAgentStarterKit] searchConversation failed: \(error)")
            }

            do {
                let channelURL = try await AIAgentMessenger.createConversation(aiAgentId: aiAgentId) { params in
                    params.language = contextObjects.language
                    params.countryCode = contextObjects.countryCode
                    params.context = contextObjects.context
                }
                open(channelURL)
            } catch {
                print("[AIAgentStarterKit] createConversation failed: \(error)")
            }
        }
    }

    /// Use this when you want to show and use the launcher button from the Delight AI Dashboard.
    /// - Parameter view: The view to parent.
    static func attachLauncher(view: UIView? = nil) {
        AIAgentStarterKit.applyCustomizations()

        let options = AIAgentStarterKit.defaultLauncherOptions
        
        // INFO: Sample
//      options = LauncherOptions(
//            parentView: nil, // the view that will be the launcher's parent view, if not, attach to window.
//            entryPoint: .conversationList,
//
//            // options to set the layout of the laucnher button
//            layout: .init(
//                position: .trailingTop,
//                margin: .default,
//                useSafeArea: true
//            ),
//
//            // Options to set how the conversation screen is displayed
//            displayStyle: .fullscreen(
//                .init(
//                    presentationStyle: .fullScreen,
//                    parentController: nil
//                )
//            )
//        )
        
        // The point at which the context object is assigned is when the launcher is exposed.
        let startLauncher: (() -> Void) = {
            AIAgentMessenger.attachLauncher(
                aiAgentId: SampleConfiguration.aiAgentId
            ) { params in
                params.language = self.contextObjects.language
                params.countryCode = self.contextObjects.countryCode
                params.context = self.contextObjects.context
                params.options = options
            }
        }

        AIAgentStarterKit.onReadyToUse = startLauncher

        startLauncher()
    }

    /// Call this if you attach a launcher to the window.
    static func detachLauncher() {
        AIAgentMessenger.detachLauncher(
            aiAgentId: SampleConfiguration.aiAgentId
        )
    }
}
