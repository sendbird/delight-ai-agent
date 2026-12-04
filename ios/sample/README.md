# Delight AI agent iOS Sample (QuickStart)

This sample shows how to integrate the Delight AI agent iOS SDK v2 into an iOS app.

## Requirements

- iOS 15.0 or later
- Xcode 26 or later
- `SendbirdAIAgentMessenger` 2.0.0-beta.1 or later, added with Swift Package Manager from `https://github.com/sendbird/delight-ai-agent-messenger-ios`

The project already references the package. Open `QuickStart.xcodeproj`, and Xcode resolves it.

v2 does not depend on Sendbird Chat SDK. The sample does not use it.

## Run the sample

1. Open `QuickStart/AIAgentStarterKit/SampleConfiguration.swift`.
2. Replace the placeholder values with your own.
   - `appId`: your application ID from the Delight AI dashboard
   - `aiAgentId`: your AI agent ID
   - `userId` and `sessionToken`: a user and a session token issued by your server
3. To try the SDK without a user account, set `sessionInfoType` to `.anonymous`. `userId` and `sessionToken` are not used then.
4. Select your development team in **Signing & Capabilities**, then build and run the `QuickStart` scheme.

## Development approach options

There are two ways to integrate AI Agent functionality into your iOS app.

### 1. Direct use of SendbirdAIAgentMessenger
- Call the `SendbirdAIAgentMessenger` SDK directly.
- Gives you full control and access to every SDK feature.

### 2. Using AIAgentStarterKit
- A helper in this sample that wraps `SendbirdAIAgentMessenger`.
- Has common usage patterns ready, which suits prototyping.

**💡 Recommendation**: Read the AIAgentStarterKit code to see how `SendbirdAIAgentMessenger` is called, then choose the approach that fits your project.

## Project structure

```
sample/
├── QuickStart/
│   ├── AIAgentStarterKit/
│   │   ├── Core/                    # Initialization, session, connection, launcher
│   │   ├── Customization/           # Theme, module set, and custom template samples
│   │   ├── Features/                # Context objects, push notifications, theme
│   │   ├── Development/             # MockServer that simulates your token server
│   │   ├── Utilities/
│   │   └── SampleConfiguration.swift  # App ID, AI agent ID, user, and session token
│   ├── AppDelegate.swift            # SDK initialization and push token registration
│   ├── SceneDelegate.swift
│   ├── MainViews/                   # Main screen
│   ├── Extension/, Extensions/
│   └── Resources/
└── NotificationService/             # Notification service extension
```

## Quick start

Each example shows the AIAgentStarterKit call first, then the `SendbirdAIAgentMessenger` call it makes.

### 1. Initialize the SDK

#### Using AIAgentStarterKit
```swift
// AppDelegate.swift
AIAgentStarterKit.initialize(applicationId: SampleConfiguration.appId) { error in
    if let error {
        debugPrint("SDK initialization failed: \(error)")
    }
}
```

#### Direct use of SendbirdAIAgentMessenger
```swift
// Reference implementation in AIAgentStarterKit+Concurrency.swift
do {
    try AIAgentMessenger.initialize(
        appId: "YOUR_APP_ID",
        paramsBuilder: { params in
            params.logLevel = .error
        }
    )
} catch {
    print("SDK initialization failed: \(error)")
}
```

### 2. Set the user session

#### Using AIAgentStarterKit
```swift
// Manual session for a signed-in user
AIAgentStarterKit.updateSessionInfo(
    userId: "user_id",
    sessionToken: "session_token",
    sessionHandler: AIAgentStarterKit.shared
)

// Anonymous session for a guest
AIAgentStarterKit.updateAnonymousSessionInfo()
```

#### Direct use of SendbirdAIAgentMessenger
```swift
// Reference implementation in AIAgentStarterKit+Concurrency.swift
AIAgentMessenger.updateSessionInfo(
    with: .manual(
        userId: "user_id",
        sessionToken: "session_token",
        aiAgentSessionDelegate: self // The SDK holds it weakly.
    )
)

// Or, for a guest
AIAgentMessenger.updateSessionInfo(with: .anonymous())

// Reference implementation in AIAgentStarterKit+SessionDelegate.swift
extension YourClass: AIAgentSessionDelegate {
    func sessionTokenDidRequire() async throws -> String? {
        // Get a new token from your server. Return nil to end the session.
        try await yourServer.refreshSessionToken()
    }

    func sessionWasClosed() {
        // Guide the user to sign in again.
    }

    func sessionWasRefreshed() {
        // Optional. Called when the SDK renewed the session.
    }
}
```

You don't need to connect by yourself. The SDK connects when a screen needs it.

### 3. Show the conversation screen

#### Method 1: Full screen

**Using AIAgentStarterKit:**
```swift
AIAgentStarterKit.present(parent: self)
```

**Direct use of SendbirdAIAgentMessenger:**
```swift
// Reference implementation in AIAgentStarterKit.swift
AIAgentMessenger.presentConversation(
    aiAgentId: "YOUR_AI_AGENT_ID"
) { params in
    params.language = "en"
    params.countryCode = "US"
    params.parent = self
}
```

#### Method 2: Launcher button

**Using AIAgentStarterKit:**
```swift
// Add the launcher button
AIAgentStarterKit.attachLauncher(view: self.view)

// Remove the launcher button
AIAgentStarterKit.detachLauncher()
```

**Direct use of SendbirdAIAgentMessenger:**
```swift
// Reference implementation in AIAgentStarterKit.swift
AIAgentMessenger.attachLauncher(
    aiAgentId: "YOUR_AI_AGENT_ID"
) { params in
    params.language = "en"
    params.countryCode = "US"
    params.options = LauncherOptions(parentView: self.view)
}

AIAgentMessenger.detachLauncher(aiAgentId: "YOUR_AI_AGENT_ID")
```

### 4. Sign out

**Using AIAgentStarterKit:**
```swift
AIAgentStarterKit.disconnect { error in
    if let error {
        debugPrint("Sign-out failed: \(error)")
    }
}
```

**Direct use of SendbirdAIAgentMessenger:**
```swift
// Reference implementation in AIAgentStarterKit+Concurrency.swift
Task {
    // Unregister this device's push token first. Signing out forgets the token the SDK held.
    try? await AIAgentMessenger.unregisterPushToken(deviceToken)
    try await AIAgentMessenger.deauthenticate()
}
```

## Customization

### Theme
```swift
AIAgentStarterKit.updateAIAgentTheme(.light)
AIAgentStarterKit.updateAIAgentTheme(.dark)

// Same as
AIAgentMessenger.update(colorScheme: .dark)
```

### Customization builders
```swift
// Global configuration
AIAgentStarterKit.globalConfigCustomizationBuilder = {
    // Global configuration code
}

// Module set
AIAgentStarterKit.moduleSetCustomizationBuilder = {
    // Module configuration code
}

// Context objects
AIAgentStarterKit.contextObjectsBuilder = {
    // Context configuration code
}
```

## Push notifications

### 1. Register the device token
```swift
func application(_ application: UIApplication,
                 didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
    AIAgentStarterKit.registerPush(deviceToken: deviceToken)
}
```

`registerPush(deviceToken:)` keeps the token and calls `AIAgentMessenger.registerPushToken(_:unique:)`. The SDK does not register the token again when the user changes, so the starter kit registers the kept token again after each session update.

### 2. Handle a notification tap
```swift
func userNotificationCenter(_ center: UNUserNotificationCenter,
                            didReceive response: UNNotificationResponse,
                            withCompletionHandler completionHandler: @escaping () -> Void) {
    let userInfo = response.notification.request.content.userInfo

    // Check if it's a Delight AI push notification
    guard AIAgentStarterKit.isValidSendbirdPush(userInfo: userInfo) else {
        completionHandler()
        return
    }

    // Show the AI agent conversation screen
    AIAgentStarterKit.presentFromNotification(
        userInfo: userInfo,
        topViewController: nil
    )
    completionHandler()
}
```

## Key AIAgentStarterKit members

- `initialize(applicationId:startHandler:completion:)` - SDK initialization
- `updateSessionInfo(userId:sessionToken:sessionHandler:)` - Manual session
- `updateAnonymousSessionInfo()` - Anonymous session
- `disconnect(completion:)` - Unregister the push token and sign out
- `present(parent:)` - Show the conversation in full screen
- `attachLauncher(view:)` / `detachLauncher()` - Add or remove the launcher button
- `registerPush(deviceToken:)` / `unregisterPush()` - Push token registration
- `status` - `.uninitialized`, `.initialized`, or `.readyToUse`

## Debugging

Change `SampleConfiguration.logLevel` to see more logs. `.debug` follows the SDK flow and shows each HTTP request. `.verbose` adds view logs.

---

This sample helps you integrate Delight AI agent into your iOS app quickly. If you have questions or need help, contact the Delight AI support team.
