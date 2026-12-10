# Changelog

## v1.25.0 (Dec 10, 2026) with Chat SDK v4.39.16

### Features

- Added the estimated agent wait notice. After a conversation is handed off to Sendbird Desk, the conversation shows how long the wait is expected to be and when an agent has been assigned. The input is blocked while the user is waiting. The notice uses the new `SBATheme.Conversation.List.Cell.AgentWait` theme.

### Improvements

- Raised the minimum `SendbirdChatSDK` version to 4.39.16.
- SendbirdAIAgentCore now gets message templates from `MessageTemplateRenderer` in sendbird-ios-distribution instead of `SendbirdUIMessageTemplate`.
  - Swift Package Manager: SendbirdAIAgentCore no longer depends on sendbird-uikit-ios-spm. If your app also uses SendbirdUIKit or SendbirdSwiftUI, update them to the versions released on the same day or later. Older sendbird-uikit-ios-spm versions also declare a `SendbirdUIMessageTemplate` product, so they can't be resolved together with this version. `import SendbirdUIMessageTemplate` keeps working.
  - CocoaPods: add both `source 'https://github.com/sendbird/sendbird-ios-distribution.git'` and `source 'https://cdn.cocoapods.org/'` to your Podfile. The `MessageTemplateRenderer` pod is published only to the sendbird-ios-distribution Specs repository, so `pod update` can't find it without it. Once a Podfile lists any source, CocoaPods no longer adds the CocoaPods CDN by itself, so keep the CDN line for your other pods. Then replace `import SendbirdUIMessageTemplate` with `import MessageTemplateRenderer`.
  - Prebuilt binaries: `SBAMessageTemplate.Action` now inherits from `TemplateSyntax.Action` in `MessageTemplateRenderer`. This changes `SBAMessageTemplate.Action`, its inherited properties (`type`, `data`, `alterData`, `internalData`), `init(action:)`, and the `templateView(...)` methods of `SBABaseMessageCell`. A prebuilt binary, such as an XCFramework, that uses these APIs must be rebuilt with this version. Apps built from source need no other change.
- Message template logs now follow the AI Agent log level (`SendbirdLogger.setLevel(_:for: .aiagent)` or `SendbirdLogger.setLevel(_:)`). In an app that also uses UIKit, setting either `.aiagent` or `.messageTemplate` turns them on. They are off by default.
  - `ProductIdentifier.messageTemplate` now comes only from SendbirdUIKit. If your app uses it without SendbirdUIKit, replace `SendbirdLogger.setLevel(_:for: .messageTemplate)` with `SendbirdLogger.setLevel(_:for: .aiagent)`.
- The admin message "The channel's custom_type was updated." after a Desk handoff is now shown in the conversation, as on Android.
- Raised the contrast of links and control borders in the default theme to meet WCAG AA.
- Buttons now respond to touches in their full 44pt touch area.
- VoiceOver focus now moves to the conversation title when the header has no menu button, and the entry announcement is read.

### Fixes

- Fixed the feedback buttons appearing on the steward card.
- Fixed the empty view laying out without end when it was outside a window.
- Fixed the screen jumping when a reply finished streaming while it was off screen.
- Fixed crashes from the header button item type passed to the delegate and from extended payload values that cannot be written as JSON. Header button events now pass a `UIBarButtonItem` whose `customView` is the pressed button.
- Fixed late responses after logout or a user switch applying the previous user's settings, and released screen state on logout.
- Fixed theme, attachment, and template state being changed off the main thread. `update(colorScheme:)` and `handle(with:)` called from a background thread now finish their updates on the main thread before returning.
- Fixed setting handlers, pending sends, and launcher images piling up, and a crash from `created_at` overflow.
- Fixed deleted conversations and streaming replies coming back.

## v1.24.4 (Nov 20, 2026) with Chat SDK v4.39.15

### Improvements

- Raised the minimum `SendbirdChatSDK` version to 4.39.15.
- Raised the minimum `SendbirdUIKit` version to 3.36.5.
- Updated `SendbirdMarkdownUI` to 1.1.2 and `SendbirdNetworkImage` to 1.0.2.
  - Markdown images now have a download size limit and are decoded at the size they are shown.
  - A Markdown document draws at most 1,000 blocks, and a Markdown table draws at most 1,000 cells.
  - Fixed slow rendering of HTML tables and of messages that reuse one attribute definition many times.
  - Kept the text of `^[text](key: value)` inline attributes in Markdown.
- Reduced main thread work and memory use in the limited-access photo picker and when converting large HEIC photos.
- Reduced memory use when opening large GIF images.
- A message now draws at most 30 citations and 20 vertical suggested replies, so a message with hundreds of them no longer freezes the screen.
- A streaming reply is now updated at most once per frame and keeps a steady speed, so long replies no longer slow down.

### Fixes

- Fixed a crash when opening the camera or photo library with no allowed media types, or when the app's Info.plist has no camera or photo library usage description. Video capture is no longer offered in the camera when the app's Info.plist has no microphone usage description.
- Fixed the conversation list requesting the next page over and over when a pinned conversation URL could not be loaded.
- Fixed `searchConversation` requesting pages without end when the server kept returning a next page token. The search now stops after 100 pages and returns the conversations found so far.
- Fixed an issue where changing a `SearchConversationParams` object while `searchConversation` was running could crash the app.
- Fixed an issue where `AIAgentMessenger.unregisterPushToken(completionHandler:)` and `AIAgentMessenger.unregisterAllPushToken(completionHandler:)` did not unregister the push token and never called the completion handler.
- Fixed an issue where a session token refresh that finished after logout or a user switch replaced the new user's token.
- Fixed a possible crash when the conversation list was closed while channel changes were being applied.
- Fixed a possible crash when the SDK was re-initialized, or the user signed in or out, while other threads read the current user or init state.
- Fixed VoiceOver not reaching the text, tasks, and stop button of a steward card, which kept VoiceOver users from canceling a pending steward request.
- Fixed VoiceOver taking a long time to read messages with many links or underscores.
- Fixed an issue where confirm alert button titles broke in the middle of a word at the largest accessibility text sizes.
- Fixed an issue where a conversation closed while it was open could still show an unread badge in the conversation list.

## v1.24.3 (Nov 18, 2026) with Chat SDK v4.39.13

### Fixes

- Fixed a crash that could occur right after the messenger connected.

## v1.24.2 (Nov 13, 2026) with Chat SDK v4.39.13

### Improvements

- Image and file downloads now reuse one URLSession instead of creating a new one per request.

### Fixes

- Fixed the conversation list stopping after the first 20 conversations on some screen sizes. The list now loads the next page when its last row is shown.
- Fixed an issue where a code block in a message showed only its first line.
- Fixed the memory consent alert cutting off button titles in languages with long labels such as German, French and Dutch.
- Fixed the interactive pop gesture beginning on the root screen after leaving the conversation screen, in apps that set their own navigation controller delegate. On iOS 17 and earlier this could freeze the next screen transition. The gesture no longer begins on the root screen or during a transition.
- Fixed a crash when `pinnedChannelURLs` contained the same channel URL more than once. Each pinned conversation is now shown once, at its first position.
- Fixed a crash, and an unrelated message being removed, when a message deletion event listed the same message more than once.
- Fixed a reused message cell briefly showing the profile image or file thumbnail of the message it showed before.
- Fixed a crash that could occur when AI Agent stats were recorded from more than one thread at the same time.
- Fixed a possible crash when AI Agent live metrics were recorded from multiple threads at the same time.
- Fixed a possible crash when a Desk ticket was fetched or refreshed while the user signed in or out, or while the app read the ticket from another thread.
- Fixed the app freezing when the color scheme was updated while the SDK was clearing its data or creating a messenger for another AI agent.
- Fixed an issue where attachments picked after a video stopped reaching the message input when iOS could not provide the video file.
- Fixed an issue where picking multiple files that included an item that is neither an image nor a GIF stopped later attachments from reaching the message input.
- Fixed an issue where an attachment that finished loading at the same moment the attachment queue started it could stop later attachments from reaching the message input.
- Fixed the markdown image viewer switching to another image when an earlier image failed to load.
- Fixed a crash when a custom conversation header, list, or input, a custom conversation list header, or a custom conversation list cell declared its own stored properties, such as `@LayoutSlot` views. Their `init(frame:)` and `init(style:reuseIdentifier:)` initializers are now public and required so that app subclasses inherit them. Rebuild the app with this version for the fix to apply. A subclass that declares any designated initializer of its own, including one that overrides only `init?(coder:)`, must now implement `init(frame:)` or `init(style:reuseIdentifier:)`; the compiler reports the missing initializer.

## v1.24.1 (Nov 10, 2026) with Chat SDK v4.39.13

### Improvements

- Raised the minimum `SendbirdChatSDK` version to 4.39.13.
- Raised the minimum `SendbirdUIKit` version to 3.36.4.
- Updated `SendbirdMarkdownUI` to fix crashes on irregular HTML tables and on deeply nested or very wide Markdown.
- Code blocks that are very large, or that have a very long line or token, are now shown without syntax highlighting instead of slowing down or crashing the screen.
- Replaced console prints with SDK logs, and stopped logs from printing the session token and custom event data as is.

### Fixes

- Fixed crashes that could occur when the conversation screen was updated from more than one thread.
- Fixed a crash in the conversation title layout.
- Fixed crashes when decoding images, resetting the image cache, and using the camera.
- Fixed a crash when an animated GIF had a frame that could not be decoded.
- Fixed a crash when an image's aspect ratio was not a finite number. The image is now shown as a square.
- Fixed crashes in the attachment list and photo library when their contents changed before the list reloaded.
- Fixed a crash when no rows were visible while the message list recovered from a large gap.
- Fixed a crash when the BUSY countdown exceeded the largest supported number.
- Fixed a crash when the cached SDK version contained a number too large to compare.
- Fixed a crash when an extended message payload value was not a JSON object or array.
- Fixed a crash in the image viewer when an image that failed to load was removed from the preview list.
- Fixed the chat input staying disabled when the agent sent an empty list of suggested replies.
- Fixed citations without a link not being shown, which left an empty Sources heading.
- Fixed CSAT rating labels being clipped on a narrow messenger, and the rating row not updating when the number of scores changed.
- Fixed the code block text color changing when highlighting was skipped.
- Fixed footnote text colors in Markdown on iOS 14.

> **Notes**
> This release does not change the CocoaPods distribution. Apps that integrate through CocoaPods are unaffected.

## v1.24.0 (Nov 03, 2026) with Chat SDK v4.39.12

### Features

- Added support for multiple CSAT follow-up questions.
  - All follow-up questions that match the selected score are now shown, and the answer to each one is submitted.

### Improvements

- Raised the minimum `SendbirdChatSDK` version to 4.39.12.
- Raised the minimum `SendbirdUIKit` version to 3.36.3.
- Fixed the duplicate `SendbirdChatWrapper` class warning shown when the app links other Sendbird SDKs.

### Fixes

- Fixed a crash when the conversation screen was closed while scrolled up and the typing indicator appeared or disappeared.
- Fixed crashes that could occur when the Chat SDK updated a channel while the conversation screen was reading it.
- Fixed Korean alert titles being cut off at smaller text sizes.
- Fixed the typing indicator staying on screen after the app returned from the background.
- Fixed carousel card buttons not responding after the app returned from the background.
- Fixed the reading position moving while a reply streamed after the user scrolled up.
- Fixed the user's message not staying pinned in fixed scroll mode when the agent sent more than one message.
- Fixed CTA buttons, markdown lines, and unsupported message text being hard to see on light agent message bubbles.
- Fixed CTA message text not being leading-aligned when the button was wider than the text.
- Fixed a bubble-colored box appearing behind text on striped rows of markdown tables.
- Fixed the title and buttons of a long consent popup being pushed off screen. The content now scrolls.

> **Notes**
> This release does not change the CocoaPods distribution. Apps that integrate through CocoaPods are unaffected.

## v1.23.2 (Sep 22, 2026) with Chat SDK v4.39.11

### Improvements

- `SendbirdMarkdownUI`, `SendbirdNetworkImage`, and `Splash` now ship as dynamic frameworks with dSYMs.

> **Notes**
> This release does not change the CocoaPods distribution. Apps that integrate through CocoaPods are unaffected.

## v1.23.1 (Sep 22, 2026) with Chat SDK v4.39.11

### Improvements

- Raised the minimum `SendbirdUIKit` version to 3.36.2.
- Added `CFBundleShortVersionString` to the `SendbirdMarkdownUI`, `SendbirdNetworkImage`, and `Splash` frameworks.

> **Notes**
> This release does not change the CocoaPods distribution. Apps that integrate through CocoaPods are unaffected.

## v1.23.0 (Sep 22, 2026) with Chat SDK v4.39.11

### Fixes

- Fixed `duplicate symbol` linker errors in apps that pass `-ObjC`, `-all_load`, or `-force_load` to the linker. `SendbirdAIAgentMessenger` shipped as a static binary framework in v1.22.0, and that archive also contained a copy of `SendbirdChatSDKWrapper`, which Swift Package Manager builds separately for the app. Those flags force every archive member to load, so both copies reached the link and collided. `SendbirdAIAgentMessenger` now ships as a source target again. The minimum supported version stays iOS 14.0 and the public API is unchanged.

> **Notes**
> Apps built with Xcode 27 are still supported. The Xcode 27 fix comes from `SendbirdAIAgentCore`, `Splash`, `SendbirdMarkdownUI`, and `SendbirdNetworkImage`, which continue to ship as prebuilt binary frameworks. Only `SendbirdAIAgentMessenger` returns to source.
>
> If your app is on v1.22.0 and passes any of those linker flags, update to v1.23.0. There is no workaround on v1.22.0.
>
> This release does not change the CocoaPods distribution. Apps that integrate through CocoaPods are unaffected.

## v1.22.0 (Sep 21, 2026) with Chat SDK v4.39.11

### Build Environment

- Fixed archive failures in apps built with Xcode 27 that integrate the SDK through Swift Package Manager. `SendbirdAIAgentMessenger`, `SendbirdMarkdownUI`, `SendbirdNetworkImage`, and `Splash` now ship as prebuilt binary frameworks. The minimum supported version stays iOS 14.0 and the public API is unchanged.

> **Notes**
> If your app declares a direct dependency on `JohnSundell/Splash`, remove it. `Splash` now ships with the SDK as a binary target of the same name, so Swift Package Manager reports a duplicate target. No source changes are needed.
>
> This release does not change the CocoaPods distribution. Apps that integrate through CocoaPods are unaffected.

## v1.21.0 (Sep 15, 2026) with Chat SDK v4.39.11

### Features

- Added an `initialUserMessage` parameter to `AIAgentMessenger.presentConversation()` and `SBAConversationViewController.InitParams` for sending a first user message when the conversation is initialized on the server.
  - Ignored when the conversation being opened already exists — always the case when the AI agent runs in single conversation mode, and typically the case when `channelURL` names an existing conversation. 
  - When `channelURL` is `nil`, the message is posted only if the current active channel has no conversation yet; create a conversation first and pass its `channelURL` to guarantee delivery.
- Added the public `SBATheme.conversation.header.title.profileSkeletonColor` property to color the conversation header's profile skeleton while the channel or profile image is loading.
- Added the `memory` live metric category. `AIAgentMessenger.LiveMetric.Category.memory` and `MemoryLiveMetric` report what the user chose on a memory dialog — `shown`, `keep`, `enable`, `disable`, or `dismiss` — together with the connected user's ID. Three dialogs emit it: `MemoryLiveMetric.Consent`, `.On` (which also carries `deleteOnOff`), and `.Off`. The metric fires on the user's choice, not after the state change succeeds.

### Fixes

- Fixed the conversation header profile icon flashing before the profile image finished loading. The header now shows the skeleton through the download instead of the fallback icon.
- Fixed custom `SBATheme` colors being overwritten by messenger settings updates and color scheme changes. Added `SBAThemeColor.resetToDefault()` and `isCustomized`.
- Fixed Desk's internal admin messages appearing in the conversation. Messages carrying the Desk admin `custom_type`, and the server notice sent when a channel's `custom_type` changes, are now dropped before they reach the display list, so they no longer affect date separators, grouping, or the new-message badge. Customer-facing admin notifications — welcome, away, auto-closed, CSAT — stay visible.

## v1.20.0 (Sep 01, 2026) with Chat SDK v4.39.10

### Features

- Added the public `SBATypingIndicatorInfo.preferredTypingUser` property to expose the typing user selected for the indicator's profile and thinking message.
- Opened SBAConversationViewModel.handle(with:) with a curated HandleEvent, so a host can drive the conversation the same way the built-in components do. Nine cases: four sends, two edits, three attachment staging.
- Added custom message template interaction APIs. SBACustomMessageTemplateView can now send a user message with sendUserMessage(_:), ask the cell to re-measure with invalidateContentSize(), key state that survives cell reuse on messageId, and hold the message width with expandsToFullWidth.

### Fixes

- Fixed the message input staying blocked after a send failed. The composer is now released as soon as the current user's latest send fails, and a stale failed message no longer clears the cooldown of a newer successful send.
- Fixed the message input reopening while a message was still on its way out. The composer now stays blocked until the send completes, so a message waiting on the network cannot overlap the next one.

## v1.19.0 (Aug 20, 2026) with Chat SDK v4.39.9

### Features

- Added suggested replies UI customization. Subclass `SBASuggestedReplyView` and register it on `SBAConversationModule.List.Cell.SuggestedReplyView` to replace the default chips. (#656, AA-17014)

## v1.18.0 (Aug 06, 2026) with Chat SDK v4.39.9

### Features

- Added support for multiple Customer Provided Authentications (CPAs) per bot (#565, AA-14290)
  - Submit authorization codes before a conversation with `AuthenticateParams.cpaAuthorizationCodes`, or during one with `AIAgentMessenger.submitCPAAuthorizationCodes(aiAgentId:codes:completionHandler:)`
  - `ExternalAuthTokenExpiredData.cpaKey` identifies which CPA's token expired
  - New interfaces: `CPAAuthorizationCode`, `CPAAuthorizationResult`, `CPAAuthorizationStatus`, `CPAAuthorizationErrorCode`, `SubmitCPAAuthorizationCodesResponse`
- Added `fail` to `SBAChallengeAction`, alongside `submit` and `cancel` (#599, AA-16154)

### Improvements

- Improved input availability when a message fails to send (#633)
- Improved typing indicator accuracy by ending the typing state as soon as the message input is cleared (#639)
- Improved VoiceOver announcements, which previously stayed silenced after the message input was cleared (#639)

### Fixes

- Fixed file names being shown as message text when sending an image-only multiple files message (#630, AA-16631)

## v1.17.3 (Jul 31, 2026) with Chat SDK v4.39.9

### Fixes

- Fixed the message input staying disabled longer than intended after sending a message (#615)
- Improved AI Agent stats stability by bounding deduplication key retention (#618)

## v1.17.2 (Jul 23, 2026) with Chat SDK v4.39.8

### Fixes

- Fixed a memory leak in the image attachment picker (#592)
- Improved image rendering performance when sending images (#592)

## v1.17.1 (Jul 22, 2026) with Chat SDK v4.39.8

### Fixes

- Fixed the typing indicator not being sent and scoped typing checks to the active channel (#595)
- Fixed `<br/>` tags appearing as literal text in UserMemory descriptions (#602)

## v1.17.0 (Jul 15, 2026) with Chat SDK v4.39.6

### Features

- Added markdown image click support: tapping a markdown image (`![alt](url)`) in a bot message opens a fullscreen QuickLook viewer with a pager for every clickable image in the message (#588, AA-15745)
  - Images wrapped in a markdown link (`[![alt](img)](link)`) keep their link behavior
  - The viewer opens as soon as the tapped image is loaded; the remaining images are prefetched progressively and in-flight downloads are cancelled when the viewer is dismissed
  - Markdown images are exposed as VoiceOver custom actions on the message bubble
  - Host apps can intercept the tap by overriding the conversation view controller, the same way as message links
  - New interfaces for this feature:
    - `SBAMarkdownImage`
    - `DelegateEvent.didTapMarkdownImage(message:images:currentIndex:)`
- Added an optional close button to the conversation list header (#587, AA-15792)
  - Enable it with `AIAgentMessenger.config.conversationList.header.isCloseButtonEnabled` (default: `false`)

### Notes

- `DelegateEvent` gained a new public case (`didTapMarkdownImage`). Host apps that exhaustively `switch` over `DelegateEvent` need to handle the new case (or add a `default` clause) when updating

## v1.16.0 (Jul 09, 2026) with Chat SDK v4.39.6

### Features

- Added Challenge AMT support for in-chat verification (#574)
  - Host apps can render custom challenge forms with `SBAChallengeView`
  - Added APIs to submit or cancel challenge actions from the conversation UI
  - Challenge action failures can be handled by custom views through `sendEvent(action:data:errorHandler:)`
  - Challenge status updates are delivered through message payload updates
  - New interfaces for this feature:
    - `SBAChallenge`
    - `SBAChallengeStatus`
    - `SBAChallengeAction`
    - `SBAChallengeView`
    - `SBAConversationModule.List.Cell.ChallengeView`
    - `AIAgentMessenger.sendChallengeAction(channelUrl:key:requestId:action:data:completionHandler:)`

### Improvements

- Updated the default host to `delight.ai` (#584)
- Improved the initial rendering of streaming AI responses (#581)

### Fixes

- Fixed the context object of an existing conversation being overwritten when it was opened from the conversation list or via an explicit channel URL (#580, AA-15064)
  - Messenger settings are now requested against the channel actually being entered, instead of the cached active channel URL
  - The carried-over context is no longer sent when opening an existing conversation, so its stored context object is preserved; new conversations still send the context so product scoping applies

## v1.15.0 (Jun 26, 2026) with Chat SDK v4.39.6

### Features

- Added launcher unread badge support (#566)
  - Shows a red-dot badge on the closed launcher when unread messages are available
  - Refreshes unread state after launcher authentication and when the app becomes active
  - Exposes unread state to VoiceOver through the launcher button accessibility value
  - New interfaces for this feature:
    - `AIAgentMessenger.config.launcher`: Added launcher behavior configuration
    - `SBAConfig.Launcher`: Added `unreadBadgeEnabled`
    - `SBALauncherOptions`: Added `unreadBadge`
    - `SBALauncherOptions.UnreadBadge`: Added unread count filter options
    - `SBATheme.Launcher`: Added `unreadBadgeColor`
- Added `deferredMarkdownElements` option to hide incomplete markdown image / link tokens during message streaming (#558, #562)
  - Prevents raw image URLs and link destinations from briefly appearing in the message bubble while `![alt](destination` or `[label](destination` is still being streamed
  - Image and link deferral can be toggled independently via a single OptionSet
  - New interfaces for this feature:
    - `SBADeferredMarkdownElement`: New `OptionSet` (`.image`, `.link`, `.all`)
    - `SBAConfig.Conversation.List.deferredMarkdownElements`: New `public var` (type: `SBADeferredMarkdownElement`, default: `[]`); set to `.all`, `[.image]`, or `[.link]` to suppress the corresponding unterminated tokens until the closing delimiter arrives

### Improvements

- Reworked the streaming message manager to support multiple concurrent streams (#564)
  - Each in-flight message tracks its own state and timer keyed by message ID, so concurrent streams no longer freeze each other
  - Added `forceFinalize()` / `forceFinalize(messageId:)` for callers that need to flush in-flight animations explicitly
- Sequential streaming illusion across multi-stream turns (#572)
  - Only the last message of a turn animates with the typewriter cursor; earlier messages flush immediately so the cursor frees up for the next slot
  - Streaming cells reconfigured during animation now keep the latest animated text instead of briefly falling back to the raw payload
- Tightened file message uploads when no caption is provided (#568)
  - `sendFileMessage` / `sendMultipleFilesMessage` now omit the `message` field when the caption is empty or whitespace-only, preventing the LLM pipeline from rejecting the request with `text content blocks must be non-empty`
- Expanded internal telemetry coverage for connection, send, streaming, and render paths (#560)
  - No public API change

### Fixes

- Fixed the user memory popup running destructive handlers when the user dismissed the alert via background tap or Escape gesture (#561)
- Reduced vertical padding on handoff admin message cells from 16pt to 4pt; horizontal padding remains at 16pt (#571)
- Fixed stale streaming message snapshot rendering and added fallback recovery for stalled streams (#575)

## v1.14.0 (May 14, 2026) with Chat SDK v4.39.4

### Features

- Added user memory indicator to the conversation header
  - Surfaces a consent dialog on first use, then lets users toggle whether the AI Agent remembers them
  - State alert reflects server-driven options for toggle availability and delete-on-off behavior
  - Accessibility label and hints reflect the current memory state, localized across 12 languages
  - New interfaces for this feature:
    - `AIAgentMessenger`: Added `clearUserMemories(aiAgentId:completionHandler:)`
    - `SBAConversationModule.Header`: Added `userMemoryButton` layout slot and `DelegateEvent.didTapUserMemoryItem` case
    - `SBAConfig.common`: Promoted to public; added `confirmAlert` with `negativeButtonBorderWidth`, `positiveButtonBorderWidth`
    - `SBATheme.Common.ConfirmAlert`: Added `negativeButtonBackgroundColor`, `negativeButtonBorderColor`, `positiveButtonBorderColor`, `markdown`
    - `SBATheme.Conversation.Header`: Added `userMemoryStatusOnColor`, `userMemoryStatusOffColor`, `userMemoryStatusBorderColor`
    - `SBALocalization.conversation.userMemory`: New localization namespace for the consent dialog, state alert buttons, and error toast strings
- AI Agent logging is now routed through the shared `SendbirdLogger` (`Logger.aiagent` / `ProductIdentifier.aiagent`) and emitted in the unified Sendbird log format
  - `Log.info(...)` / `Log.warn(...)` / `Log.error(...)` helpers used throughout AI Agent internals

### Improvements

- `SBALog.logType` is no longer independent static state; it now delegates to `SendbirdLogger.level(for: .aiagent)`
- `InitializeParams.logLevel` is now applied only when the integrator explicitly sets it. Previously, initialization unconditionally pushed AI Agent's level into Chat and Auth, overwriting any level the host app had configured via `SendbirdLogger`. Once `SendbirdLogger.setLevel(...)` has been called, `InitializeParams.logLevel` is ignored

### Deprecated

- `AIAgentMessenger.InitializeParams.logLevel` (`SBALogType`) — use `SendbirdLogger.setLevel(_:)` or `SendbirdLogger.setLevel(_:for: .aiagent)` instead. Existing usage is forwarded to a compatibility setter and continues to work; `SBALogType` maps 1:1 to `AuthLogLevel`

## v1.13.0 (Apr 24, 2026) with Chat SDK v4.39.2

### Features

- Added Accessibility support
  - Full VoiceOver support across all UI components (labels, traits, hints, focus order)
  - Dynamic Type font scaling
  - Accessibility localization for 10 languages
  - Two-finger Z escape gesture for modals and containers
  - Improved text and feedback thumb contrast to meet WCAG 2.2 AA
- Added countdown alert for delayed connection state
  - Displays a countdown alert when the server is busy, with estimated reconnect time
  - Auto-dismisses on successful reconnection
  - New interfaces for this feature:
    - `SBACountdownAlertView`: Countdown-specific alert subclass of `SBAAlertView`
    - `SBAConversationViewModel.DelegateEvent`: Added `didDelayConnection`, `didSucceedReconnection`, `didFailReconnection` cases
    - `SBAConversationListViewModel.DelegateEvent`: Same connection event cases added
    - Customers can handle connection events in their `SBAConversationViewModelDelegate` / `SBAConversationListViewModelDelegate` implementation to display a custom UI for the busy server state
- Added `AIAgentMessenger.createConversationListCollection()` factory method

### Improvements

- Refactored `SBAConversationListCollection` to inherit from `BaseGroupChannelCollection`
- Unified `ConnectionDelegate` handling via new `SBABaseViewModel`
- Changed image disk cache directory to `applicationSupportDirectory` to prevent OS eviction

### Bug Fixes

- Fixed CSAT submit button text truncation for long confirmation messages
- Fixed survey period ended wording truncation on smaller screens
- Fixed feedback thumb selection border being reset on relayout

## v1.12.0 (Apr 09, 2026) with Chat SDK v4.39.0

### Build Environment

- Rebuilt with **Xcode 26** to comply with Apple's App Store submission requirement,
  effective late April 2026, which mandates that all apps be built using Xcode 26 or later.
- No functional changes or API modifications are included in this release.

> **Note for Xcode 16 users:** This release is compiled with Xcode 26 and may not be
> compatible with Xcode 16 build environments. If you are still on Xcode 16, please
> continue using the previous version.

### New features

#### Steward support

Introduced Steward, an agentic workflow layer that handles structured customer requests within the chat widget

- The widget title now updates dynamically to reflect the current Steward state (e.g., processing, completed, cancelled)
- Users can cancel an active Steward request directly from the chat interface
- Users can demand a handoff to a human agent at any point during a Steward workflow

### Added

- Show confirmation alert when attaching a different file type than the existing attachment

## v1.11.1 (Apr 08, 2026) with Chat SDK v4.38.2

### Build Environment

- Rebuilt with **Xcode 26** to comply with Apple's App Store submission requirement,
  effective late April 2026, which mandates that all apps be built using Xcode 26 or later.
- No functional changes or API modifications are included in this release.

> **Note for Xcode 16 users:** This release is compiled with Xcode 26 and may not be
> compatible with Xcode 16 build environments. If you are still on Xcode 16, please
> continue using the previous version.

### Added

- Show confirmation alert when attaching a different file type than the existing attachment

## v1.11.0 (Apr 01, 2026) with Chat SDK v4.38.1

### Features

- Added Live Metric API for real-time tracking of handoff, conversation, message, and connection events

### Improvements

- Fixed iOS 16.0~16.1 UITextView freeze caused by TextKit2

## v1.10.0 (Mar 26, 2026) with Chat SDK v4.38.1

### Features

- Added thinking mode to the typing indicator with shimmer animation
- Blocked user input during requesting handoff

### Improvements

- Fixed AI agent profile not updating correctly

## v1.9.0 (Mar 18, 2026) with Chat SDK v4.38.0

### New Features

#### AI Agent SDK now includes Desk ticket support.

You can now access Desk ticket information directly from the AI Agent SDK for conversations handed off to Desk. This removes the need to use a separate Desk SDK for ticket lookup.
Using the linked ticket ID, developers can retrieve ticket details such as status, agent, priority, group, response time, issue date, and custom fields through the new `DeskTicket` class.

- Added `DeskTicket` class with properties: `id`, `title`, `status`, `agent`, `priority`, `group`, `firstResponseTime`, `issuedAt`, `customFields`
- Added `func refresh() async throws -> DeskTicket` to reload latest ticket data
- Added `static func getTicket(id: Int64) async throws -> DeskTicket` to fetch a ticket by ID
- Added `DeskTicket.Agent` struct with `userId`, `name`, `profileUrl` properties
- Added `DeskTicket.Priority` enum: `urgent`, `high`, `medium`, `low`
- Added `DeskTicket.Status` enum: `initialized`, `proactive`, `pending`, `active`, `closed`, `workInProgress`, `idle`

```swift
// Example: Get ticket information
let ticket = try await DeskTicket.getTicket(id: 12345)
print("Ticket status: \(ticket.status)")
print("Assigned agent: \(ticket.agent?.name ?? "none")")
print("Priority: \(ticket.priority)")

// Example: Refresh ticket data
let updatedTicket = try await ticket.refresh()
```

### Resource Customization Support

- **Added `SBATheme` public component interfaces** — All theme sub-classes and their
  color/font properties are now publicly accessible for customization:
  - `SBATheme.Conversation` — `header`, `list`, `input` and all nested properties
  - `SBATheme.ConversationList` — `header`, `list` and all nested properties
  - `SBATheme.Common` — `actionSheet`, `toast`, `alert`, `loading`, `emptyView`, `markdown`, etc.
  - `SBATheme.Launcher` — icon tint, background colors
  - `SBATheme.User` — nickname, userId, profile colors/fonts

- **Added `SBAThemeColor` public interface** — Color property wrapper now provides
  `update(with:type:)`, `update(light:dark:)`, `update(all:)`, `set(colorScheme:)`
  for per-property color overrides

- **Added `SBAThemeFont` public interface** — Font property wrapper now provides
  `resetToDefault()` and `isCustomized` for managing font customization state

- **Added `SBAIconSet` public icon properties** — All UI icons are now accessible and
  replaceable via public static properties (e.g. `iconSend`, `iconClose`, `iconCamera`, ...)

## v1.9.0 (Mar 18, 2026) with Chat SDK v4.38.0

### New Features

#### AI Agent SDK now includes Desk ticket support.

You can now access Desk ticket information directly from the AI Agent SDK for conversations handed off to Desk. This removes the need to use a separate Desk SDK for ticket lookup.
Using the linked ticket ID, developers can retrieve ticket details such as status, agent, priority, group, response time, issue date, and custom fields through the new `DeskTicket` class.

- Added `DeskTicket` class with properties: `id`, `title`, `status`, `agent`, `priority`, `group`, `firstResponseTime`, `issuedAt`, `customFields`
- Added `func refresh() async throws -> DeskTicket` to reload latest ticket data
- Added `static func getTicket(id: Int64) async throws -> DeskTicket` to fetch a ticket by ID
- Added `DeskTicket.Agent` struct with `userId`, `name`, `profileUrl` properties
- Added `DeskTicket.Priority` enum: `urgent`, `high`, `medium`, `low`
- Added `DeskTicket.Status` enum: `initialized`, `proactive`, `pending`, `active`, `closed`, `workInProgress`, `idle`

```swift
// Example: Get ticket information
let ticket = try await DeskTicket.getTicket(id: 12345)
print("Ticket status: \(ticket.status)")
print("Assigned agent: \(ticket.agent?.name ?? "none")")
print("Priority: \(ticket.priority)")

// Example: Refresh ticket data
let updatedTicket = try await ticket.refresh()
```

#### Resource customization support 

- Access Control: Change properties that external customers should not be able to modify to public private(set) or internal.
- Unused Separation: Separate unused properties in SBAIconSet/SBATheme into a +Unused.swift file.
- **Doc Comments:** Add a "///" document comment to all public theme classes and property wrappers.
- Customization Guides: Write/update three guide documents in the documents/customization/ folder.
  - ThemeCustomizationGuide.md — UI component-specific color/font customization
  - IconSetCustomizationGuide.md — Icon replacement guide
  - ColorSetCustomizationGuide.md: Color palette and font set customization

## v1.8.0 (Mar 10, 2026) with Chat SDK v4.37.2

### New Features

- **`AIAgentSessionDelegate`** — New session event callback protocol
  - `externalAuthTokenDidExpire` callback to receive token expiration events
  - Backward compatible by extending the existing `SessionDelegate`
  - Previous session delegate API is now deprecated → use `aiAgentSessionDelegate` instead
- **`updateContext` / `patchContext`** — New public APIs on `AIAgentMessenger` for updating AI Agent context

### Bug Fixes

- **Fixed anonymous user session expiration handling** — Anonymous users now properly handle session token expiration
  - Previously, no session delegate was registered for anonymous users, causing the SDK to fail silently
  - Now triggers the full expiration flow: deauthenticate → reset session → close all SDK screens
- **Fixed iOS 16 UI freeze** caused by TextKit2 rendering
  - Forces TextKit1 on iOS 16 to prevent CoreText glyph encoding performance issues during CollectionView cell layout

## v1.7.0 (Feb 20, 2026) with Chat SDK v4.37.1

### New Features

- **Multiple Files Message (MFM) support**
  - Users can now select and send multiple images at once as a `MultipleFilesMessage`
  - Documents are restricted to single-file sending only; only images support multi-selection
  - Add button is automatically disabled when a document is attached or the image limit is reached

- **`SBAMultipleFilesMessageCell`** — new cell for rendering `MultipleFilesMessage`
  - Customizable via `SBAConversationModule.List.MultipleFilesMessageCell`

- **`SBAQueryParamsSet.Conversation`** — now `public`
  - `multipleFilesMessageParamsSendBuilder`: a static builder closure to pre-configure `MultipleFilesMessageCreateParams` before sending

### Improvements

- **Conversation list last message display** — `MultipleFilesMessage` now correctly renders last message previews:
  - Shows message text if present
  - Otherwise shows photo count (e.g., "3 photos") or file count (e.g., "2 files")

- **Debounced table view reload** in `SBAConversationListViewController` to prevent excessive UI updates during multi-file uploads

- **`SBA_Conversation_Input_Placeholder_noConversation`** localization key added

### Localization

- Added new strings across 11 languages (en, ko, ja, de, es, fr, hi, it, nl, pt-PT, tr):
  - `SBA_Common_ok`
  - `SBA_Common_Alert_maxImageSelection` — shown when photo picker limit is reached
  - `SBA_Common_Alert_someFilesExcluded` — shown when files are excluded due to upload restrictions
  - `SBA_Conversation_List_AttachmentIndicator_fileAttachedFormat` / `filesAttachedFormat`
  - `SBA_ConversationList_List_lastMessageFile` / `lastMessagePhotosFormat` / `lastMessageFilesFormat`

## v1.6.0 (Feb 11, 2026) with Chat SDK v4.36.0

### New Features

- **Context-Based Conversation Search**

  Added `AIAgentMessenger.searchConversation(params:completionHandler:)` to find existing conversations that match specific context criteria. This allows you to look up conversations associated with particular attributes (e.g., order ID, page URL) without manually tracking channel URLs.
  - Searches only open conversations for the specified AI Agent
  - Context matching uses AND condition — all provided key-value pairs must match
  - Returns an array of matching channel URLs

  ```swift
  let params = AIAgentMessenger.SearchConversationParams(
      aiAgentId: "AI_AGENT_ID",
      context: ["key": "value"]
  )

  AIAgentMessenger.searchConversation(params: params) { result in
      switch result {
      case .success(let channelURLs):
          // Use channelURLs to open or manage matched conversations
      case .failure(let error):
          // Handle error
      }
  }
  ```

### Improvements
- **Offline Mode Support**: Automatically fallback to cached settings when Messenger Settings API fails

### Deprecations
- Deprecated `MessageForm.isValidVersion`, `MessageFormItem.LayoutType.keyboardType`, `MessageFormItem.LayoutType.returnKeyType`, `MessageFormItem.ResultCount.isUpdatable()`

## v1.5.1 (Feb 05, 2026) with Chat SDK v4.35.0

### Improvements

- Optimized layout update cycle in conversation message list to prevent redundant UI refresh calls

## v1.5.0 (Feb 03, 2026) with Chat SDK v4.35.0

### New Features

- Scroll Mode: Added ChatGPT-style fixed scroll mode for conversation list
  - New `SBAScrollMode` enum with `.auto` (default) and `.fixed` options
  - Configure via `AIAgentMessenger.config.conversation.list.scrollMode`
  - In `.fixed` mode, sent messages stay positioned at the top of the collection view
- New Message Indicator: Added floating indicator for new incoming messages
  - Shows count of unread messages when scrolled away from bottom
  - Tap to scroll to the latest message
  - Enable/disable via `AIAgentMessenger.config.conversation.list.isNewMessageIndicatorEnabled` (default: true)
- Custom Message Template: Added support for custom message template rendering
  - New `SBACustomMessageTemplateData` model for template data structure
  - New `SBACustomMessageTemplateView` base class for custom template UI
  - Event handling system for custom template interactions via `sendEvent(name:data:)`
  - Register custom views via `SBAModuleSet.ConversationModule.List.Cell.CustomMessageTemplateView`
- CSAT Always Visible Option: Added `always_visible` support for CSAT follow-up questions
  - Follow-up questions can now be displayed without requiring CSAT score selection
  - New `alwaysVisible` property in `SBAMessageCSATData.FollowUp`

### Public API Changes

- New enum: `SBAScrollMode`

```swift
public enum SBAScrollMode {
    case auto   // Default scroll behavior
    case fixed  // Fixed message positioning (ChatGPT-style)
}
```

- New configuration properties in `SBAConfig.Conversation.List`:
  - `isNewMessageIndicatorEnabled`: Bool - Controls new message indicator visibility
  - `scrollMode`: SBAScrollMode - Sets the conversation scroll behavior
- New localization class: `SBALocalization.Conversation.NewMessageView`
  - title: String - Customizable title for the new message indicator
- New struct: `SBACustomMessageTemplateData`

```swift
public struct SBACustomMessageTemplateData: Codable {
    public let templateId: String
    public let response: Response
    public let error: String?

    public struct Response: Codable {
        public let status: Int
        public let content: String?
    }
}
```

- New class: `SBACustomMessageTemplateView` - Base class for custom template UI rendering
- New delegate event: `SBAConversationModule.List.DelegateEvent.didReceiveCustomMessageTemplateAction(name:data:message:)`
- New property in `SBAMessageCSATData.FollowUp`:
  - `alwaysVisible`: Bool? - Controls whether follow-up is shown without CSAT score selection

### Improvements

- Renamed SBANewMessageInfo to SBANewMessageView with enhanced functionality
- Improved collection view reload handling with context-based approach

## v1.4.3 (Dec 19, 2025) with Chat SDK v4.35.0

### Changes
- Updated dependency SDK versions to the latest stable releases
- SendbirdChatSDK: v4.35.0
- SendbirdMessageTemplate: v3.33.0

### New Features
- **User Input Blocking System**: Implemented server-driven user input disabling
## v1.4.2 (Dec 03, 2025) with Chat SDK v4.34.1

### Improvements
  - Streaming Animation Performance Optimization
  - Prevented Streaming State Synchronization
  - **Renamed conversation action button label texts**
    - Standardized action button text to "Start a conversation" across conversation list footer and closed conversation view

## v1.4.1 (Nov 19, 2025) with Chat SDK v4.34.1

### Bugfixes
  - Fixed issue where the action sheet text color was not visible
  - Fix thread timing issue in detachLauncher
## v1.4.0 (Nov 18, 2025) with Chat SDK v4.34.0

### Improvements
  - Implemented file attachment rules system to support server-side control of uploadable file types
  - Improved the performance and structure of the starter kit
  - Changed SBALogType to hierarchical levels and simplified log level mapping across the SDK
## v1.3.1 (Nov 14, 2025) with ChatSDK v4.34.0

### Improvements
- Updated dependency SDK versions to latest stable releases
  - SendbirdChatSDK: v4.34.0

## v1.3.0 (Nov 05, 2025) with ChatSDK v4.33.0

### Features
- **Conversation Closure API**
  - Added public `closeConversation()` method in `SBAConversationViewModel` for programmatic conversation closure
- **Message Feedback (:+1: / :-1: + Comments)**
  - Added user feedback capability for AI-generated messages with good/bad rating and optional comments (up to 100 characters)
  - Supports editing and deleting feedback in active conversations
  - Read-only feedback display for closed conversations
  - Includes 11 language localizations and RTL support

### Improvements
  - **Support Resolution feedback as optional**
    - Support for optional CRE (Customer Resolution Evaluation) in CSAT submissions
    - Users can now submit with only score selection when CRE is configured as optional  

### Bug Fixes
- Fixed intermittent issue where theme updates would fail to apply
- Fixed an issue where the input view becomes active during Agent response

## v1.2.0 (Oct 30, 2025) with ChatSDK v4.32.0

### Features
- **Failed Message Localization**
  - Added public `SBALocalization.Conversation.List.FailedMessage` class with `retry` and `delete` properties for custom localization support

### Changes
- Updated dependency SDK versions to latest stable releases
  - SendbirdChatSDK: v4.32.0
  - SendbirdUIMessageTemplate: v3.32.3

## v1.1.1 (Oct 24, 2025) with ChatSDK v4.31.1

### Changed

- Updated dependency SDK versions to latest stable releases
  - SendbirdChatSDK: v4.31.1
  - SendbirdPackages: v0.10.8 

### Bugfix

- Fix AIAgent.GroupChannelListQuery to exclude non-filtered regular channels.

## v1.1.0 (Oct 02, 2025) with ChatSDK v4.30.0

### Interfaces
- Enhanced `SBAMessageCSATData`: Added new public properties for custom CSAT configuration
  - title, csatQuestion, csatSubmitLabel, csatSubmittedLabel
  - csatScores: [ScoreData], cre: CREData?, followUp: [FollowUpData]?

### Features
- Custom CSAT support: Dashboard-driven CSAT UI customization with follow-up questions

## v1.0.0 (Sep 25, 2025) with ChatSDK v4.30.0

## **Delight AI Agent iOS SDK - GA Release Changelog**

### Highlights

- **AI Agent Chat**: Engage in natural, context-aware conversations with an AI agent, including real-time messaging and conversation list functionality.
- **Messenger Launcher Widget**: Easily add a floating launcher button to your app's interface for quick access to AI chat.
- **Full-Screen Messenger**: Launch full-screen chat conversations with the AI agent through dedicated screens.
- **Rich Message Templates**: Support for various interactive message formats through structured templates including buttons, cards, lists, and more.
- **Easy Integration**: Initialize and launch the AI agent messenger with just a few lines of code.
- **Markdown & Code Syntax Highlighting**: Comprehensive markdown text rendering with syntax highlighting for code blocks.
- **Multi-language Support**: Built-in support for 11 languages with the ability to extend to additional languages through custom localization.
- **Complete Theme System**: Provides a foundational theme system including light/dark mode, with ongoing expansion to add richer customization options.
- **Modular Architecture**: Flexible module system allowing complete customization of UI components.

---

### Requirements
The minimum requirements for AI Agent for iOS are:

- iOS 14.0 or higher
- Swift 5.10 or higher
- Xcode 16.3 or higher
- SendbirdChatSDK 4.30.0 or higher
- SendbirdUIMessageTemplate 3.32.2 or higher

### Installation
The SDK can be installed through various package managers.

**Swift Package Manager (SPM)**
```swift
dependencies: [
    .package(url: "https://github.com/sendbird/delight-ai-agent-messenger-ios.git", from: "1.0.0")
]
```

**CocoaPods**
```ruby
source 'https://github.com/sendbird/sendbird-ios-distribution.git'
source 'https://cdn.cocoapods.org/'

platform :ios, '15.0'

target 'YourApp' do
  use_frameworks!

  pod 'SendbirdAIAgentMessenger', '~> 1.0.0'
end

# Required for XCFramework download scripts
post_install do |installer|
  project = installer.aggregate_targets[0].user_project
  project.targets.each do |target|
      target.build_configurations.each do |config|
          config.build_settings['ENABLE_USER_SCRIPT_SANDBOXING'] = 'NO'
      end
  end
  project.save
end
```

---

### Features

**Delight AI Agent Messenger SDK has been officially released!**
This SDK enables you to seamlessly integrate an enterprise-grade AI-powered chat agent into your iOS applications.

#### 1. Messenger Launcher Widget
The SDK provides MessengerLauncher functionality that can be easily attached to your application's root view programmatically.

To add the MessengerLauncher to your screen, simply call the `attachLauncher()` function specifying the AI agent ID:

```swift
AIAgentMessenger.attachLauncher(aiAgentId: "your_ai_agent_id")
```

- Configure the Launcher's behavior and appearance through `SBALauncherOptions`:
  - **`entryPoint`**: Specify which screen to open from the launcher
    - `conversation`: Navigate directly to conversation screen (default)
    - `conversationList`: Navigate to conversation list screen

  - **`layout.position`**: Determine which corner of the screen the launcher appears in
    - `leadingTop`: Top left
    - `trailingTop`: Top right
    - `leadingBottom`: Bottom left
    - `trailingBottom`: Bottom right (default)

  - **`layout.margin`**: Set margins around the launcher button
  - **`layout.useSafeArea`**: Configure safe area usage

  - **`displayStyle`**: Set messenger display mode
    - `fullscreen`: Display in full-screen mode
    - `overlay`: Display as overlay (default)

  - **`context`**: Key-value dictionary for passing conversation context information

> Attach the launcher to your activity or view to create a floating entry point for AI chat.

---

#### 2. Full-Screen Messenger
You can open full-screen conversations.

```swift
// Present conversation screen
AIAgentMessenger.presentConversation(aiAgentId: "your_ai_agent_id")

// Or present conversation list screen
AIAgentMessenger.presentConversationList(aiAgentId: "your_ai_agent_id")
```

---

#### 3. Rich Message Templates
Support for various interactive elements through structured message templates including buttons, cards, lists, and more.

---

#### 4. Easy Integration
Initialize and launch the AI agent messenger with just a few lines of code.

```swift
// Create new conversation
AIAgentMessenger.createConversation(aiAgentId: "your_ai_agent_id") { result in
    switch result {
    case .success(let channelURL):
        // Conversation creation successful
    case .failure(let error):
        // Conversation creation failed
    }
}
```

---

#### 5. Markdown & Code Syntax Highlighting
Provides advanced text rendering capabilities including markdown text rendering and code block syntax highlighting.

---

#### 6. Multi-language Support
Supports global application development through a multi-language support system.

- **Built-in 11 Language Support**: Korean, English, Japanese, German, Spanish, Italian, French, Dutch, Portuguese, Turkish, Hindi
- **Extensible Localization**: Custom localization system for additional language support
- **Dynamic Language Switching**: Real-time language changes within the app
- **Language-specific Optimization**: Automatic font and layout adjustments for each language
- **Developer-friendly**: Easy extension following standard iOS localization patterns

---

#### 7. Complete Theme System
Provides a foundational theme system including light/dark mode. Future updates will add richer customization options.

```swift
// Update color scheme
AIAgentMessenger.update(colorScheme: .dark)

// Font customization
SBAFontSet.fontFamily = "YourCustomFont"
```

- **Basic Theme Support**: Automatic light/dark mode switching
- **Font Customization**: Custom font family support through SBAFontSet
- **Ongoing Expansion**: Gradual addition of brand-specific color and style options

---

#### 8. Modular Architecture
Flexible module system allows complete customization of UI components.

- **MVVM Pattern**: Clean separation of concerns
- **Event-driven Communication**: Delegate, DataSource, HandleEvent patterns
- **Module Replacement**: Easy UI customization through simple module replacement
- **@LayoutSlot Pattern**: Declarative UI composition

---

#### 9. Session Management and Authentication
The SDK supports flexible user authentication through two session types.

**Authenticated Users (Manual Session)**
```swift
// Create session info for authenticated users
let sessionInfo = AIAgentMessenger.SessionInfo.manual(
    userId: "user123",
    sessionToken: "your_session_token",
    sessionDelegate: self // Implement SessionDelegate protocol
)

// Update session information
AIAgentMessenger.updateSessionInfo(with: sessionInfo)

// Authenticate with AI agent
AIAgentMessenger.authenticate(aiAgentId: "your_ai_agent_id") { result in
    switch result {
    case .success(let activeChannelURL):
        // Authentication successful
    case .failure(let error):
        // Authentication failed
    }
}
```

**Anonymous Users (Anonymous Session)**
```swift
// Create session info for anonymous users (app attribute settings required)
let anonymousSessionInfo = AIAgentMessenger.SessionInfo.anonymous()

// Update session information
AIAgentMessenger.updateSessionInfo(with: anonymousSessionInfo)

// Authenticate with AI agent (same method)
AIAgentMessenger.authenticate(aiAgentId: "your_ai_agent_id") { result in
    // Handle authentication
}
```

> **Note**: To use Anonymous Session, app attribute settings must be enabled in the Sendbird dashboard.

---

### Architecture

#### Modular Architecture
- **MVVM Pattern**: Clean separation of concerns
- **Event-driven Communication**: Delegate, DataSource, HandleEvent patterns
- **Module System**: Flexible customization through `SBAModuleSet`
- **@LayoutSlot Pattern**: Declarative UI composition

#### Key Components
- **AIAgentMessenger**: Main public API
- **SBAModuleSet**: Customizable module system
- **SBATheme**: Comprehensive theme management

---

### Known Issues

- Limited support for some SwiftUI features on iOS 14.0

---

### Support

- **Sample Apps**: [iOS AIAgent basic sample](https://github.com/sendbird/delight-ai-agent/tree/main/ios/sample)
- **Technical Support**: [Sendbird Support](https://sendbird.com/support)

---

*This release is the first GA (Generally Available) version of the Delight AI Agent iOS SDK. It is safe for use in production environments.*

## v0.10.9 (Sep 03, 2025) with ChatSDK v4.29.2

### Public API Changes
- **`SBAViewModelSet.ConversationViewModel` is now public** - Allows external customization of conversation view models
- **`SBAConversationViewModel` class and its delegate methods are now public** - Enables subclassing and custom implementations
- **`SBAConversationViewController.viewModel` and `channel` properties are now public** - Provides public access to conversation state

### Features
- **Added `reset()` functionality to conversation components** - Enables starting new conversations without navigation controller

### Improvements  
- **Enhanced conversation initialization** - Refactored `SBAConversationViewModel` to use builder pattern for initialization parameters
- **Improved "Start New Conversation" flow** - Fixed behavior when using ViewControllerSet without navigation controller

### Bug Fixes
- **Fixed conversation reset when starting new conversation** - Properly resets header, list, and input components
- **Fixed navigation handling for non-navigation controller scenarios** - Gracefully handles cases without `AIAgentNavigationController`

## v0.10.8 (Sep 01, 2025) with ChatSDK v4.29.2

### Improvements

- Added `InitParamsBuilder` for `SBAConversationViewController`

```swift
SBAViewControllerSet.ConversationViewController.init(
  aiAgentId: "YOUR_AI_AGENT_ID",
  paramsBuilder: { params in
    params.language = "ko"
    params.countryCode = "KR"
    params.context = [:]
  }
)
```

## v0.10.7 (Aug 31, 2025) with ChatSDK v4.29.2

### Features
- **Conversation Module Customization**
  - Made `SBAConversationModule.List.Cell` public with customizable subviews:
    - `UserNameView`
    - `StateView`
    - `DateView`
  - Added public access to message cell types:
    - `AdminMessageCell`
    - `UserMessageCell`
    - `FileMessageCell`
    - `TypingIndicatorMessageCell`
    - `UnknownMessageCell`

- **Header Configuration**
  - Added `ContentAlignment` enum in `SBAConfig.Conversation.Header` for content alignment control
    - Supports `.leading`, `.center`, `.trailing` alignment options
  - Added `contentAlignment` property (default: `.leading`)

### Improvements
- Common
  - Improved memory management with proper cleanup in deinit methods
  - Enhanced null safety with optional handling

### Bug Fixes
- **View Lifecycle**
  - Fixed potential crash in `SBAFileViewController` when dismissing
  - Added safety checks for view controller state before animations
  - Fixed infinite recursion in `setupStyles()` 

- **Layout Issues**
  - Fixed constraint activation timing issues
  - Fixed markdown view layout with proper max width handling

## v0.10.6 (Aug 25, 2025) with ChatSDK v4.29.2

### Features
- **Conversation Header Customization**
  - Made `SBAConversationModule.Header.TitleView` public for custom title view implementation

### Improvements
- Improved Japanese translation quality with more natural expressions
- Date separators now respect user's system locale settings

### Bug Fixes
- Fixed theme not applying

### Performance
- Fixed infinite `setupStyles()` recursion issue
- Optimized streaming event handling to prevent duplicates
- Improved table view reload performance with debouncing

## v0.10.5 (Aug 22, 2025) with ChatSDK v4.29.2

### Changed
- Exposed public properties in SBAConversationModule.Header:
  - `menuButton`, `closeButton`, and `handoffButton`

## v0.10.4 (Aug 18, 2025) with ChatSDK v4.29.2

### Improvements
- Profile Image Hidden Options in Conversation
  - Added `SBAConfig.Conversation.Header.shouldShowProfile` 
    - Controls profile image visibility in conversation header
  - Added `SBAConfig.Conversation.List.shouldShowSenderProfile`
    - Controls sender profile image visibility in message list 

## v0.10.3 (Aug 18, 2025) with ChatSDK v4.29.2

### Improvements
- Profile Image Hidden Options in Conversation
  - Added `SBAConfig.Conversation.Header.shouldShowProfile` 
    - Controls profile image visibility in conversation header
  - Added `SBAConfig.Conversation.List.shouldShowSenderProfile`
    - Controls sender profile image visibility in message list 

## v0.10.2 (Aug 14, 2025) with ChatSDK v4.29.2


### Improvements
- Supports minimum version to iOS 14 

## v0.10.1 (Aug 12, 2025) with ChatSDK v4.29.2

### Improvements
- iOS minor version issue supports

## v0.9.15 (Aug 08, 2025)

### Improvements
- Fixed image ratio handling.

## v0.10.0 (Aug 08, 2025)

### Features
- **New Authentication Flow**: Streamlined authentication with automatic connection
  ```swift
  AIAgentMessenger.authenticate(aiAgentId: "agent123") { result in
      // Returns activeChannelURL on success
  }
  ```
  - Added `authenticate(aiAgentId:paramsBuilder:completionHandler:)` method
  - Added `AuthenticateParamsBuilder` for configuration
  - Added `AuthenticateResultHandler` returning `activeChannelURL` on success

- **Conversation Creation**: New API for creating conversations programmatically
  ```swift
  AIAgentMessenger.createConversation(aiAgentId: "agent123") { result in
      // Returns channelURL of created conversation
  }
  ```
  - Added `createConversation(aiAgentId:paramsBuilder:completionHandler:)` method
  - Added `ConversationCreateParamsBuilder`
  - Added `ChannelURLResponseHandler` for conversation creation results

- **Enhanced Builder Pattern Support**: All major APIs now support builder pattern
  - `baseInitialize(appId:paramsBuilder:completionHandler:)` with `InitializeParamsBuilder`
  - `attachLauncher(aiAgentId:channelURL:paramsBuilder:)` with `LauncherSettingsParamsBuilder`
  - `presentConversation(aiAgentId:channelURL:paramsBuilder:)` with `ConversationSettingsParamsBuilder`
  - `presentConversationList(aiAgentId:paramsBuilder:)` with `ConversationSettingsParamsBuilder`

- **Session Factory Methods**: Simplified session creation
  ```swift
  // For authenticated users
  let session = AIAgentMessenger.SessionInfo.manual(
      userId: "user123",
      sessionToken: "token",
      sessionDelegate: delegate
  )
  
  // For anonymous users
  let session = AIAgentMessenger.SessionInfo.anonymous()
  ```

- **Enhanced Template Support**: Extended message template configuration
  - Added `Cascade` template configuration in `SBAConfig.Conversation.Template.InternalVariables`
  - New cascade spacing and padding properties: `spacing`, `paddingRight`, `paddingLeft`

### Improvements
- **Color Scheme Updates**: New method for updating color scheme
  - `update(colorScheme:)` method for dynamic color scheme changes

- **Session Delegate Enhancements**: Improved session token management
  - `SessionDelegate` protocol now properly handles token updates
  - Automatic session token refresh through delegate callbacks
  - Optional methods in `SessionDelegate` with default implementations

- **Error Handling**: New error types for better error classification
  - `SBAErrorType.authenticateFailed` for authentication failures
  - `SBAErrorType.invalidAuthentication` for invalid authentication state
  - `SBAErrorType.invalidAgentInfo` for invalid agent information

- **Push Notification**: All completion handlers now execute on service queue
  - `registerPushToken(deviceToken:unique:completionHandler:)`
  - `unregisterPushToken(completionHandler:)`
  - `unregisterAllPushToken(completionHandler:)`

### Bug Fixes
- **Localization**: Fixed duplicate locale updates
  - `SBALocalization.updateLocale(_:)` now checks for duplicate updates before applying

### Performance & Stability
- **UI Performance**: Fixed infinite recursion issues
- **Memory Management**: Better resource cleanup
- **Template Configuration**: Extended template system
- **Type Safety**: Improved type definitions

### BREAKING CHANGES
- **Session Management**: Complete overhaul of session management system
  - `UserSessionInfo` class has been replaced with new `SessionInfo` hierarchy
  - `ManualSessionInfo` for authenticated users with custom user data
  - `AnonymousSessionInfo` for anonymous users (requires app attribute settings enabled)
  - `updateSessionInfo(with:)` now accepts `SessionInfo` instead of `UserSessionInfo`
  - Session info must be reset after calling `deauthenticate()` or when authentication expires

- **Initialization Parameters**: `InitializeParams` constructor removed
  - Properties are now mutable: `logLevel`, `startHandler`, `migrationHandler`, `apiHost`, `wsHost`
  - Use builder pattern instead of constructor parameters

---

**Migration Guide for v0.10.0:**

1. **Update Session Management**:
   ```swift
   // OLD (v0.9.x)
   let sessionInfo = AIAgentMessenger.UserSessionInfo(
       userId: "user123",
       sessionToken: "token",
       sessionDelegate: delegate
   )
   
   // NEW (v0.10.0)
   let sessionInfo = AIAgentMessenger.SessionInfo.manual(
       userId: "user123",
       sessionToken: "token", 
       sessionDelegate: delegate
   )
   ```

2. **Update Initialization**:
   ```swift
   // OLD (v0.9.x)
   let params = AIAgentMessenger.InitializeParams(
       logLevel: .info,
       apiHost: "custom.host"
   )
   
   // NEW (v0.10.0)
   AIAgentMessenger.baseInitialize(appId: "app123") { params in
       params.logLevel = .info
       params.apiHost = "custom.host"
   }
   ```

3. **Use New Authentication API**:
   ```swift
   // NEW in v0.10.0
   AIAgentMessenger.authenticate(aiAgentId: "agent123") { result in
       switch result {
       case .success(let activeChannelURL):
           print("Authenticated with channel: \(activeChannelURL)")
       case .failure(let error):
           print("Authentication failed: \(error)")
       }
   }
   ```

4. **Update Builder Pattern Usage**:
   ```swift
   // NEW builder pattern support
   AIAgentMessenger.attachLauncher(aiAgentId: "agent123") { params in
       params.options.position = .bottomRight
       params.parent = viewController
   }
   ```

## v0.9.14 (Aug 07, 2025)

### Improvements

- Fixed an issue where the file attachment view was not appearing.

## v0.9.14 (Aug 07, 2025)

### Improvements

- Improved functionality to handle Desk CSAT
  - Added `desk` type in `SBAMessageCSATData.DataType`

## v0.9.13 (Jul 24, 2025)

### Improvements

- Improved functionality to handle Desk CSAT
  - Added `desk` type in `SBAMessageCSATData.DataType`

## v0.9.12 (Jul 18, 2025)

### Improvements

- Improved handling of anonymous users

## v0.9.11 (Jul 14, 2025)

### Features
- Updated file upload button visibility to ensure it's visible after handed off to human agents

## v0.9.10 (Jul 01, 2025)

### Fixed
- Updated minimum required version of the dependency SDK

## v0.9.9 (Jun 30, 2025)

### Fixed
- Updated swift-tools-version to 6.1

## v0.9.8 (Jun 30, 2025)

### Fixed
- Updated swift-tools-version to 6.1

## v0.9.7 (Jun 30, 2025)

### Fixed
- Improved framework binary compatibility across different Swift versions

## v0.9.6 (Jun 27, 2025)

### BREAKING CHANGES
- **Minimum Requirements**: Xcode 16.3+ (Swift 6.1+) now required

#### What Changed
- Updated to Swift 6.1 to resolve Apple's Swift compiler compatibility issues between versions 6.0 and 6.1
- Addresses module interface incompatibility introduced in Swift 6.1

#### Why This Change?
Apple's Swift 6.1 compiler cannot load modules built with Swift 6.0, even with `BUILD_LIBRARY_FOR_DISTRIBUTION` enabled. This affects users on macOS Sequoia (which requires Xcode 16+) and those using newer Xcode versions.

#### If You See This Error:
```
Failed to build module 'SendbirdAIAgentCore'; 
this SDK is not supported by the compiler
```
**Fix**: Update to Xcode 16.3+, then clean and rebuild your project.

## v0.9.5 (Jun 25, 2025)

### Improvements

- Fixed proper handling of markAsRead
- Updated to use cached active channel

### New interfaces

- Add `SBAMessageCSATData` struct and `DataType` enum
- Add `SBAMessageTemplate`, `SBAMessageTemplate.Action`, and `ActionType` enum
- Add `didTapMessageLink()` event in Conversation ListComponent
  - Enables custom handling of link actions in markdown view

## v0.9.4 (Jun 13, 2025)

### Improvements
- Applied hidden state to poweredByMessage using appAttribute

## v0.9.2 (May 29, 2025)
### Improvements
#### Customization supports
- Added `isConversationClosedViewEnabled` property to `SBAConfig` to toggle disabling conversation closed view
- Made `ConversationViewController` type in `SBAViewControllerSet`
- Changed access levels for some interfaces to support customizations
- Refactored and opened layout methods for subclassing in `SBAConversationListModule.Header`

## v0.9.2 (May 28, 2025)
### Improvements
- Supports Objective-C compatibility

## v0.9.1 (May 27, 2025)
### Improvements
- Added `@objc` annotations to avoid naming conflict
- Debug print statements inside the UIView extension for layout slot validation were commented out.

## v0.9.0 (May 26, 2025)
### Improvements
- **SBAConfig**
  - Added `isMessageReceiptStateEnabled` property to the `Conversation`
- **NSObject+SBA**
  - Made `sba_className` properties public
- **SBAQueryParamsSet**
  - Introduced global query parameter builder (`public static var queryParamsBuilder`) for conversation list
- **SBAConversationListModule**
  - Clarified `ConversationCell` type, removed `CustomDataCell`
- **ConversationListFetcher**
  - Related file removed (internal structure refactored)

### Privacy Info
- Added `privacyInfo.xcprivacy` file to comply with Apple’s new privacy requirements.
- Describes data usage in the app as required for App Store submission.

## v0.0.10 (May 20, 2025)

### FIX
- Removed trailing comma from function argument list to ensure compatibility with Xcode 16.2. This syntax is only supported in Swift 6.1+ (Xcode 16.3 and later).

## v0.0.9 (May 19, 2025)

### Public Beta release
- Starting from this version, the beta (snapshot) dependency package has been replaced with the public dependency package
- Intended for early access and feedback
