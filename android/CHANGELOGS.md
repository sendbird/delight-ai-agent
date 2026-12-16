# Changelog

## v1.21.1 (Dec 16, 2026) with Chat SDK `v4.37.0`

### Improvements

- Added support for post-quantum cryptography (PQC) on connections to Sendbird, using hybrid key exchange (`X25519MLKEM768`), by updating Sendbird Chat SDK to `v4.37.0`. It's applied automatically when the device and the Sendbird server support it. Otherwise, the SDK connects as before.
    - Android 17 (API 37) and later: no setup is needed.
    - Android 16 (API 36) and earlier: add `org.conscrypt:conscrypt-android` 2.6.0 or later to your app.
        - If your app's `minSdk` is 23 or lower, use 2.6.0 to 2.9.0. 2.10.0 doesn't load on Android 6.0 (API 23) and earlier, and the SDK fails to initialize.
        - With Conscrypt 2.7.0 or later, your app's other connections may also use PQC, because the SDK sets Conscrypt as the app's default security provider.

## v1.21.0 (Dec 10, 2026) with Chat SDK `v4.36.7`

### Features

- Added the estimated agent wait notice to conversations handed off to a human agent through Desk.
    - While the user waits, a card at the bottom of the message list shows the wait text set in the Desk dashboard with the remaining time, such as "about 5 minutes", and the message input is blocked.
    - Once an agent is assigned, the card shows the assigned text until the agent's first message arrives, and the message input opens.
    - Added `MessageType.VIEW_TYPE_AGENT_WAIT_NOTICE`, `AgentWaitNoticeStyle`, `LightTheme.AgentWaitNoticeStyleImpl`, and `DarkTheme.AgentWaitNoticeStyleImpl`.
    - Added `MessageStyles.agentWaitNoticeStyle`.
- Added answers to a Desk agent's question whether the issue is resolved. "Yes, it's resolved" and "No, I still need help" are shown under the question, and a tap sends the answer to Desk.

### Improvements

- With the default click handlers, links in CTA buttons, markdown, citations, template Web actions, and memory consent messages now keep their URI scheme, so app deep links and `tel:`/`mailto:` links open the app that handles them.
    - A web address without a scheme that has a port and a host starting with a letter, such as `example.com:8080`, is now read as a URI with a scheme. Include `https://` in such links.
- `MessengerActivity` and `PhotoViewActivity` now follow the orientation of the screen they are opened over instead of being locked to portrait.
- `MessengerLauncher` now stays open when its host activity is recreated, for example on rotation.
- Message list scrolling, the conversation list slide, and loading spinners now follow the system "Remove animations" setting.
- Raised the contrast of the special notice link and several control borders in the default `LightTheme` and `DarkTheme` to meet WCAG 2.2 AA. Themes that set these properties themselves are not affected.

### Bug Fixes

- Fixed crashes when a theme or a configurable UI property set a resource ID that does not exist.
- Fixed the app's upload size limit not being applied to attachments after a handoff to a human agent.
- Fixed `SuggestedRepliesView.onItemClickListener` reporting a wrong position when two replies have the same label.
- Fixed the steward message's stop button covering the divider.
- Fixed the conversation list moving to its end on rotation while scrolled to the top.
- Fixed CSAT follow-up questions not showing a required error, blocking a valid submit, or losing the text input focus in some cases.
- Fixed layout issues on a landscape phone: option sheets showing only their first item, the message input switching to the keyboard's full-screen editor, and the message list moving away from its newest message.

### Breaking Changes

- If your app redeclares `MessengerActivity` or `PhotoViewActivity` in its manifest with `android:screenOrientation` or `android:configChanges`, the manifest merge now fails. Add those attributes to `tools:replace`, for example `tools:replace="android:screenOrientation,android:configChanges"`.
- `MessageStyles.agentWaitNoticeStyle` has no default, so a class that implements `MessageStyles` itself must now provide it.

## v1.20.1 (Nov 12, 2026) with Chat SDK `v4.36.6`

### Improvements

- `AIAgentMessenger.initialize()` now succeeds when the Chat SDK fails to open its local cache and keeps running without it, matching iOS and JS.
- When the user picks multiple images and some cannot be read, the readable images are now attached and a notice says that some files were excluded, instead of dropping the whole selection.

### Bug Fixes

- Fixed `MessengerInitParams.initResultHandler`'s `onInitFailure()` not being called when `AIAgentMessenger.initialize()` failed.
- Fixed crashes when screens were restored by the system before `AIAgentMessenger.initialize()` was called. Those screens now stay empty, and `MessengerLauncher.attach()`, `openConversation()`, `openConversationList()`, and `openMessenger()` are ignored until the messenger is initialized.
- Fixed `ConversationRepository.awaitGetContextObject()`, `awaitUpdateContext()`, and `awaitPatchContext()` failing when the server sends `language` as null or omits it. `ContextObject.language` is now an empty string in that case.
- Fixed `AIAgentMessenger.awaitSetUserMemoryState(SetUserMemoryStateParams)` throwing a non-`SendbirdException` error when the response could not be decoded; it now throws `SendbirdException`.
- Fixed a crash when a CSAT survey has a score count other than five. Such a CSAT message is now hidden, since the score row has exactly five buttons and could otherwise submit scores the survey does not define.
- Fixed `CSATRadioGroup.setSelectPosition(Int)` crashing on an out-of-range position; such a position is now ignored and the current selection is kept.
- Fixed a crash (`UninitializedPropertyAccessException` in `PermissionFragment`) when returning from the app settings screen after the conversation screen was recreated while the user was away, for example after the system killed the app process.
- Fixed crashes caused by:
    - Cached messenger settings, message templates, or anonymous user data that could no longer be decoded.
    - Out-of-range server data, such as invalid image ratios, empty color strings, and blank dialog titles.
    - Host themes that do not extend AppCompat, and devices without a file picker, camera app, or browser.
    - Oversized markdown images.

## v1.20.0 (Nov 3, 2026) with Chat SDK `v4.36.6`

### Features

- Added support for multiple CSAT follow-up questions.
    - All follow-up questions that match the selected score are now shown, and each answer is submitted.
    - Added `CSATSubmitData.followUp` and `CSATSubmitData.isRequiredFollowUpMissing`.
    - Added `CSATSubmitData.toCSATSubmitParams()`. Use it to submit CSAT from your own `onCSATSubmitListener` so the follow-up answers are included.

### Bug Fixes

- Fixed a crash when rendering a table in a streaming message.
- Fixed UI issues in the conversation screen and the launcher.

## v1.19.2 (Oct 13, 2026) with Chat SDK `v4.36.5`

### Improvements

- Reduced memory usage when rendering markdown images.

### Bug Fixes

- Fixed crashes when rendering markdown images, including images inside tables.
- Fixed `AIAgentMessenger.createConversation()` succeeding with cached settings when the request failed; it now returns the error.
- Fixed app crashes caused by external launches of the `TemplatePlaygroundActivity`.

## v1.19.1 (Sep 22, 2026) with Chat SDK `v4.36.5`

### Improvements

- Improved typing indicator animator cleanup so the conversation screen is released once it closes.

## v1.19.0 (Sep 15, 2026) with Chat SDK `v4.36.5`

### Features

- Added an `initialUserMessage` parameter to `ConversationFragment.withArguments()` and `MessengerActivity.newIntentForConversation()` for sending a first user message when the conversation is initialized on the server.

## v1.18.1 (Sep 8, 2026) with Chat SDK `v4.36.4`

### Improvements

- Held the message input for as long as the user's message is actually pending, instead of for a fixed window.
    - `ConversationViewModel.messageSending` now stays `true` while a user message is sending or uploading — including an automatic resend — with no time-based upper bound, and resets once the message resolves or fails. A 30-second timeout previously reopened the input mid-upload, letting the user send a second message that the server drops while the agent is generating its reply.
    - `ConversationViewModel.botSending` now stays `true` while the agent is typing, while the latest message is streaming, or for up to 30 seconds after the user's message is delivered and a reply may still be inbound. A stale user message shown on screen re-entry no longer re-locks the input.
    - `ConversationViewModel.messageSending`, `ConversationViewModel.botSending`, and `ConversationViewModel.userInputDisabledBy` are now all cleared when the conversation is handed off or when the channel no longer belongs to an AI agent, so the input is no longer left blocked while messaging a human agent.
- Reinstalled the conversation list cell's accessibility role and hint on every bind. `RecyclerView` replaces a cell's accessibility delegate when its holder enters the recycled pool, so a row recycled while no screen reader was running previously lost its button role and "open conversation" hint.

### Bug Fixes

- Fixed the attachment upload size limit exceeding the conversation's own cap. The effective limit is now the smaller of the per-MIME-type limit and the messenger's default upload size limit, falling back to the application-level limit when the server sends no upload restriction. A per-type limit larger than the cap previously let an oversized file be picked and then rejected on upload.
- Fixed a streaming message losing text it had already shown. The server can deliver stream updates out of order, so a shorter payload could land after the final one and take characters back off an answer the user had already read. Such an update is now dropped, and the finalized body is restored on a message view that had not rendered it yet (for example a recycled bubble). Whether an update went backwards is judged on the server's own body rather than on what it renders to, so markdown that collapses when it closes (`**bold` becoming bold) is still applied instead of leaving the syntax on screen.
- Fixed a crash when a conversation list cell was bound while `RecyclerView` had it flagged hidden from accessibility during an item animation. Applying accessibility semantics to a hidden view now logs a warning instead of throwing.
- Fixed the message input staying locked after a multiple-files message failed before its upload started, and after a send flow was cancelled before completing.

## v1.18.0 (Aug 11, 2026) with Chat SDK `v4.36.4`

### Features

#### Customer-provided authentication (CPA) OAuth2 authorization codes

- Added support for submitting CPA OAuth2 authorization codes so the AI agent can call third-party APIs on the end user's behalf. Codes are exchanged and cached per user and shared across every channel that user has with the bot, so no channel is required. Per-item failures do not fail their peers; inspect each result's status.
  - Added `suspend fun awaitSubmitCustomerProvidedAuthCodes(String, List<CpaAuthorizationCode>)` in `AIAgentMessenger`. Usable any time after `authenticate()`, both pre- and mid-conversation.
  - Added `CpaAuthorizationCode` model describing a single authorization code to submit
      - `key: String`, `code: String`, `redirectUri: String?`
  - Added `CpaAuthorizationResult` model carrying the per-item outcome, returned in request order
      - `key: String`, `status: CpaAuthorizationStatus`, `errorCode: CpaAuthorizationErrorCode?`, `errorMessage: String?`
  - Added `CpaAuthorizationStatus` enum with `OK` and `ERROR`
  - Added `CpaAuthorizationErrorCode` enum with `UNKNOWN_CPA_KEY`, `CPA_NOT_OAUTH2`, `INVALID_GRANT`, `PROVIDER_ERROR`, `PROVIDER_UNREACHABLE`, `EXCHANGE_FAILED`, `INTERNAL_ERROR`, and `UNKNOWN`
  - Added `cpaAuthorizationCodes: List<CpaAuthorizationCode>?` property in `MessengerParams` (defaults to `null`) and in `ConversationSettingsParams`, so codes can be submitted during authentication before a conversation starts
  - Added `cpaKey: String` property in `ExternalAuthTokenExpiredData`, identifying which CPA's token expired. Echo it back as `CpaAuthorizationCode.key` when submitting a fresh code.
- Added `FAIL` value to `ChallengeAction`, to report that a challenge could not be completed (for example after the user exhausts the allowed verification attempts). `SendChallengeActionParams.data` may be omitted for this action.
- Added `profileSkeletonColor: ColorRef` property in `ConversationHeaderTheme`. The conversation header avatar is now filled with this color while the profile image loads, and switches to the loaded image or the fallback icon once the request resolves.
```kotlin
// Customize the header profile skeleton color for the light theme
AIAgentThemeProviders.light = ThemeProvider {
    object : MessengerTheme by LightTheme() {
        override val conversation: ConversationTheme = LightTheme.ConversationThemeImpl(
            header = LightTheme.ConversationHeaderThemeImpl(
                profileSkeletonColor = ColorRef(Color.WHITE),
            ),
        )
    }
}
```

### Improvements

- Stopped rendering server-filled file names as a message caption for multiple-file messages. When such a message is sent without a caption the server fills its text with the file name(s); that text is now hidden in the message list, in the conversation list preview, and in the accessibility label, while a real caption sent with the files is still shown.
- Reduced message list flicker when the typing indicator is replaced by the incoming agent message: the transient "typing removed, message not yet arrived" frame is now withheld briefly so the list moves straight from the typing indicator to the message. Streaming updates are never withheld, and a genuine typing stop is delayed by at most one debounce window.
- Emitted real JVM default methods for messenger interface members that carry a default implementation (such as `MessengerParams.knownChannelUrl` and `MessengerParams.cpaAuthorizationCodes`), so an application implementing these interfaces against an earlier release no longer hits `AbstractMethodError` when a newly added member is read. Consumers compiled against earlier releases stay binary compatible.
- Deprecated `ConversationHeaderTheme.profileIconTint`. The header profile icon tint is now derived from the profile background color, so setting it has no effect.

### Bug Fixes

- Fixed a crash and an immediate screen close when the messenger was restored after process death with launch parameters missing from the restored fragment arguments.
    - `MessengerActivity` now back-fills the dropped launch parameters from its intent extras for every restored messenger fragment, so a `conversation list → conversation` back stack is repaired end to end.
    - `ConversationFragment.validateArguments()` and `ConversationListFragment.validateArguments()` now read the AI-Agent id from the argument `Bundle` instead of the throwing property, so an invalid restore returns `false` instead of crashing.
    - `BaseModuleFragment` now stops creating the view model and module when argument validation fails, and guards the remaining lifecycle callbacks against the uninitialized instances.

## v1.17.1 (Jul 15, 2026) with Chat SDK `v4.36.3`

### Features

- Added support for clickable markdown images inside text messages. Tapping an image rendered from markdown image syntax (`![alt](url)`) now opens it in the built-in photo viewer by default, with paging across every markdown image in the message.
    - Added `MARKDOWN_IMAGE` value to `MessageClickTarget`
    - Added `MarkdownImage` model representing an image rendered from markdown image syntax
        - `url: String`, `altText: String`
    - Added `MarkdownImageClickData` model delivered when a markdown image is clicked
        - `message: BaseMessage`, `images: List<MarkdownImage>`, `currentIndex: Int`
    - Added `onMarkdownImageClickListener: OnMessageClickListener?` in `MessageEventListener` so the application can override the default photo-viewer behavior
```kotlin
// Override the default markdown image click behavior
messageListComponent.messageEventListener.onMarkdownImageClickListener =
    OnMessageClickListener { _, data, type ->
        if (type == MessageClickTarget.MARKDOWN_IMAGE) {
            val clicked = data.images[data.currentIndex]
            // handle clicked.url / clicked.altText
        }
    }
```

### Improvements

- Rendered markdown tables in agent messages, including horizontal navigation for tables wider than the message bubble.
- Rendered soft line breaks so single newlines in markdown are preserved in the message text.
- Kept markdown images that appear in list items and other indented blocks within the message bubble instead of overflowing it.
- Enforced the markdown reference-link blocklist so reference-style links (`[text][ref]`, `[ref][]`, `[ref]`, `[ref]: url`) render as literal text, while inline links (`[text](url)`) — including links inside tables and links whose label contains brackets — stay clickable.

## v1.17.0 (Jul 9, 2026) with Chat SDK `v4.36.3`

### Features

- Added an optional `LauncherSettingsParams` argument to `MessengerLauncher.openConversation()`, so callers can pass context, country, and language when opening a specific conversation.
    - `fun openConversation(String?, LauncherSettingsParams?)`
```kotlin
// Open a specific conversation with explicit params
messengerLauncher.openConversation(
    channelUrl = channelUrl,
    params = LauncherSettingsParams(context = mapOf("key" to "value")),
)
```

### Improvements

- Isolated the `MessengerLauncher` back stack and system back handling inside the launcher's own child `FragmentManager` and `OnBackPressedCallback`, so launcher navigation no longer interferes with the host activity's primary navigation.
- Added `knownChannelUrl` to `MessengerParams` (and its implementations `ConversationCreateParams`, `ConversationListViewParams`, `ConversationSettingsParams`, `LauncherSettingsParams`) to keep a specific conversation's context from overwriting the cached active channel context.
- Updated the host to `delight.ai`

### Bug Fixes

- Fixed context object cross-contamination in messenger settings, where the launcher's global context could leak into a specific opened conversation.
- Fixed `openConversation()` reusing a stale conversation screen when explicit params targeted a different channel; the requested channel's screen is now rebuilt.
- Fixed the launcher being unable to close while its open animation was still running.
- Fixed a launcher open request being processed after the host activity state was already saved.
- Fixed the handoff confirmation dialog not being restored in the conversation screen.
- Fixed markdown inline images being forced to a fixed size; they now render at their intended size.

---

## v1.16.0 (Jun 23, 2026) with Chat SDK `v4.36.3`

### Features

#### In-chat challenge (AMT) support

Added support for in-chat challenges, which let the AI agent ask the end user to complete a secure in-chat form (for example, identity verification) without leaving the conversation. The SDK does not render any default challenge UI; the application owns the form View and submits the result back to the server.

- Added `Challenge` model representing a challenge attached to a message
    - `key: String`, `requestId: String`, `status: ChallengeStatus`
- Added `ChallengeStatus` enum with `PENDING`, `SUCCEEDED`, `FAILED`, `CANCELED`, and `UNKNOWN`
- Added `ChallengeViewHandler` interface for the application to create the challenge form View
    - `fun onCreateChallengeView(Context, BaseMessage, Challenge, ChallengeViewCallback)`
- Added `ChallengeViewCallback` interface to deliver the created View back to the SDK
    - `fun onViewReady(View)`
- Added `challengeViewHandler: ChallengeViewHandler?` property in `ConversationMessageListUIParams` (defaults to `null`, in which case the challenge slot renders nothing)
- Added `suspend fun awaitSendChallengeAction(SendChallengeActionParams)` in `AIAgentMessenger`
- Added `SendChallengeActionParams` to submit or cancel a challenge result
    - `channelUrl: String`, `key: String`, `requestId: String`, `action: ChallengeAction`, `data: Map<String, Any>?`
- Added `ChallengeAction` enum with `SUBMIT` and `CANCEL`
```kotlin
// 1. Provide a custom View for incoming challenges
params.challengeViewHandler = object : ChallengeViewHandler {
    override fun onCreateChallengeView(
        context: Context,
        message: BaseMessage,
        challenge: Challenge,
        callback: ChallengeViewCallback,
    ) {
        val formView = buildFormView(context, challenge)
        callback.onViewReady(formView)
    }
}

// 2. Submit the form result back to the server
AIAgentMessenger.awaitSendChallengeAction(
    SendChallengeActionParams(
        channelUrl = channelUrl,
        key = challenge.key,
        requestId = challenge.requestId,
        action = ChallengeAction.SUBMIT,
        data = mapOf("code" to "123456"),
    ),
)
```

### Bug Fixes

- Fixed a potential crash where async connection and permission callbacks could access the fragment's `viewLifecycleOwner` after the view had been destroyed.

---

## v1.15.0 (Jun 16, 2026) with Chat SDK `v4.36.2`

### Features

#### Launcher unread badge

Added an optional unread red-dot badge on the messenger launcher that appears while the launcher is closed and there are unread messages.

- Added `MessengerLauncherConfig` with `unreadBadgeEnabled: Boolean` (defaults to `false`)
- Added `launcher: MessengerLauncherConfig` property in `AIAgentConfig`
- Added `UnreadMessageCountParams` to customize how the badge's unread count is fetched
    - `aiAgentChannelFilter: AIAgentChannelFilter`
    - `aiAgentIds: List<String>`
    - `aiAgentConversationStatusFilter: List<ConversationStatus>?`
    - `deskChannelFilter: DeskChannelFilter`
    - `pinnedChannelUrls: List<String>`
- Added `unreadMessageCountParams: UnreadMessageCountParams` property in `LauncherSettingsParams`
```kotlin
// Enable the unread badge before attaching the launcher
AIAgentMessenger.config.launcher.unreadBadgeEnabled = true

// Optionally customize how the unread count is fetched
val params = LauncherSettingsParams(
    unreadMessageCountParams = UnreadMessageCountParams(
        aiAgentChannelFilter = AIAgentChannelFilter.INCLUDE,
        aiAgentConversationStatusFilter = listOf(ConversationStatus.OPEN, ConversationStatus.CLOSED),
    ),
)
```

#### Markdown deferred-element render mode

Added a render mode that hides incomplete markdown tokens during bot message streaming until the token fully closes, so half-written markdown is not briefly exposed.

- Added `DeferredMarkdownElement` enum with `IMAGE` and `LINK` options
- Added `deferredMarkdownElements: Set<DeferredMarkdownElement>` property in `ConversationConfig.List` (defaults to an empty set, rendering all elements as-is immediately)
```kotlin
// Defer incomplete image and link tokens while streaming
AIAgentMessenger.config.conversation.list.deferredMarkdownElements =
    setOf(DeferredMarkdownElement.IMAGE, DeferredMarkdownElement.LINK)
```

---

## v1.14.0 (May 14, 2026) with Chat SDK `v4.36.2`

### Features

#### User memory support

Introduced user memory, which lets the AI agent retain conversation context across sessions. The conversation header exposes a memory indicator with a consent flow that gates sending until the end user accepts.

- Added `memory: MemoryInfo?` property in `MessengerSettings`
- Added `suspend fun awaitClearUserMemories(ClearUserMemoriesParams)` in `AIAgentMessenger`
- Added `suspend fun awaitSetUserMemoryState(SetUserMemoryStateParams)` in `ConversationViewModel`
- Added `messengerSettingsUpdated: Flow<MessengerSettings>` in `ConversationViewModel`
- Added `setOnUserMemoryButtonClickListener(View.OnClickListener)` in `ConversationHeaderComponent`
- Added `setOnUserMemoryButtonClickListener(View.OnClickListener)` and `setUserMemoryButton(MemoryInfo)` in `ConversationHeaderView`

#### Theming additions

- Added user memory theming in `ConversationHeaderTheme`
    - `userMemoryIconBackground: Int`
    - `userMemoryIconTintStateList: ColorStateList`
    - `userMemoryDotBackground: Int`
    - `userMemoryDotColorStateList: ColorStateList`
    - `userMemoryDialogStyle: ConfirmationDialogStyle`
- Added negative button background customization in `ConfirmationDialogStyle`
    - `negativeButtonBackground: Int`
    - `negativeButtonBackgroundTint: ColorRef`
- Added `background: Int` property to message styles for customization
    - `AdminMessageStyle`, `AttributionHeaderMessageStyle`, `TemplateMessageStyle`, `TimelineMessageStyle`
    - `MyUserMessageStyle`, `MyFileMessageStyle`, `MyImageMessageStyle`, `MyUnknownMessageStyle`
    - `OtherUserMessageStyle`, `OtherFileMessageStyle`, `OtherImageMessageStyle`, `OtherUnknownMessageStyle`

---

## v1.13.0 (Apr 24, 2026) with Chat SDK `v4.36.1`

### Features

- Added `DialogTheme` interface for grouping dialog-related theming
    - Added `connectionDelayedDialogStyle` property in `DialogTheme`
- Added `dialog` property in `MessengerTheme`
- Added `fun showConnectionDelayedDialog(Long)` in `BaseModuleFragment`
- Added `fun dismissConnectionDelayedDialog()` in `BaseModuleFragment`

### Improvements

- Updated Chat SDK version to 4.36.1
- Improved TalkBack accessibility across the conversation and conversation list screens.
- Improved color contrast and text emphasis across the messenger UI (low/medium emphasis text, feedback rating buttons, conversation-ended footer) to meet WCAG 2.2 AA compliance

### Bug Fixes

- Fixed an issue where channel information could fail to load when entering the Conversation screen, even after authentication had completed.

---

## v1.12.0 (Apr 8, 2026) with Chat SDK `v4.36.0`

### Features

#### Steward support
Introduced Steward, an agentic workflow layer that handles structured customer requests within the chat widget
  - The widget title now updates dynamically to reflect the current Steward state (e.g., processing, completed, cancelled)
  - Users can cancel an active Steward request directly from the chat interface
  - Users can demand a handoff to a human agent at any point during a Steward workflow

#### Added
- Added `ConfirmationDialogStyle` interface for customizable confirmation dialog theming
  - Added `confirmationDialogStyle` property in `InputBoxTheme`
  - Added `handoffConfirmDialogStyle` property in `ConversationHeaderTheme`
- Added `traceName` and `eventDetail` properties in `ConversationListContext`

### Improvements

- Updated Chat SDK version to 4.36.0
- Improved confirmation dialog for replacing attachments of different media types in the message input

---

## v1.11.0 (Apr 2, 2026) with Chat SDK `v4.35.0`

### Features

- Added Live Metric tracking system for monitoring SDK events in real-time
    - Added `fun removeLiveMetricHandler(String)` in `AIAgentMessenger`
    - Added `fun removeLiveMetricHandlers()` in `AIAgentMessenger`
    - Added `LiveMetric` abstract class with `category` and `metricKey` properties

### Bug Fixes

- Fixed a concurrency issue in `MessageDiffCallback` by tracking the last submitted item to prevent race conditions during rapid list updates

---

## v1.10.0 (Mar 26, 2026) with Chat SDK `v4.35.0`

### Features

- Added suspend function alternatives for `AIAgentMessenger` static methods
    - Added `suspend fun awaitCreateConversation(ConversationCreateParams): String`
    - Added `suspend fun awaitSearchConversation(SearchConversationParams): List<String>`
    - Added `suspend fun awaitUpdateContext(String, String, Map<String, String>)`
    - Added `suspend fun awaitPatchContext(String, String, Map<String, String>)`

- Added Flow-based message sending methods in `ConversationViewModel`
    - Added `fun sendUserMessageFlow(UserMessageCreateParams): Flow<MessageResult<UserMessage>>`
    - Added `fun sendFileMessageFlow(FileMessageCreateParams): Flow<MessageResult<FileMessage>>`
    - Added `fun sendMultipleFilesMessageFlow(MultipleFilesMessageCreateParams): Flow<MultipleFilesMessageResult>`
    - Added `fun resendUserMessageFlow(UserMessage): Flow<MessageResult<UserMessage>>`
    - Added `fun resendFileMessageFlow(FileMessage): Flow<MessageResult<FileMessage>>`
    - Added `fun resendMultipleFilesMessageFlow(MultipleFilesMessage): Flow<MultipleFilesMessageResult>`

- Added suspend function alternatives in `ConversationViewModel`
    - Added `suspend fun awaitCloseConversation()`
    - Added `suspend fun awaitCreateMessageFeedback(AIAgentMessageFeedbackCreateParams): String`
    - Added `suspend fun awaitUpdateMessageFeedback(AIAgentMessageFeedbackUpdateParams): String`
    - Added `suspend fun awaitDeleteMessageFeedback(AIAgentMessageFeedbackDeleteParams)`
    - Added `suspend fun awaitSubmitCSAT(CSATSubmitParams): Conversation`
    - Added `suspend fun awaitMarkConversationAsHandover(): Conversation`
    - Added `suspend fun awaitGetContextObject(): ContextObject`
    - Added `suspend fun awaitUpdateContext(Map<String, String>): ContextObject`
    - Added `suspend fun awaitPatchContext(Map<String, String>): ContextObject`
    - Added `suspend fun awaitRemoveFailedMessage(BaseMessage): List<String>`

- Added suspend function alternatives in `ConversationRepository`
    - Added `suspend fun awaitRefreshChannel()`
    - Added `suspend fun awaitRemoveFailedMessage(BaseMessage): List<String>`
    - Added Flow-based message sending/resending methods matching `ConversationViewModel`

### Deprecations

- Deprecated callback-based methods in `ConversationViewModel` in favor of Flow and suspend alternatives
    - `sendUserMessage(UserMessageCreateParams, UserMessageHandler?)` → Use `sendUserMessageFlow(UserMessageCreateParams)`
    - `sendFileMessage(FileMessageCreateParams, FileMessageHandler?)` → Use `sendFileMessageFlow(FileMessageCreateParams)`
    - `sendMultipleFilesMessage(MultipleFilesMessageCreateParams, FileUploadHandler?, MultipleFilesMessageHandler?)` → Use `sendMultipleFilesMessageFlow(MultipleFilesMessageCreateParams)`
    - `resendUserMessage(UserMessage, UserMessageHandler?)` → Use `resendUserMessageFlow(UserMessage)`
    - `resendFileMessage(FileMessage, FileMessageHandler?)` → Use `resendFileMessageFlow(FileMessage)`
    - `resendMultipleFilesMessage(MultipleFilesMessage, FileUploadHandler?, MultipleFilesMessageHandler?)` → Use `resendMultipleFilesMessageFlow(MultipleFilesMessage)`
    - `deleteMessage(BaseMessage, RemoveFailedMessagesHandler?)` → Use `awaitRemoveFailedMessage(BaseMessage)`
    - `submitCSAT(CSATSubmitParams, SubmitCSATHandler?)` → Use `awaitSubmitCSAT(CSATSubmitParams)`
    - `markConversationAsHandover(MarkConversationAsHandoffHandler?)` → Use `awaitMarkConversationAsHandover()`
    - `getContextObject(ContextObjectResultHandler?)` → Use `awaitGetContextObject()`
    - `updateContext(Map<String, String>, ContextObjectResultHandler?)` → Use `awaitUpdateContext(Map<String, String>)`
    - `patchContext(Map<String, String>, ContextObjectResultHandler?)` → Use `awaitPatchContext(Map<String, String>)`
    - `createMessageFeedback(AIAgentMessageFeedbackCreateParams, AIAgentMessageFeedbackCreateHandler?)` → Use `awaitCreateMessageFeedback(AIAgentMessageFeedbackCreateParams)`
    - `updateMessageFeedback(AIAgentMessageFeedbackUpdateParams, AIAgentMessageFeedbackUpdateHandler?)` → Use `awaitUpdateMessageFeedback(AIAgentMessageFeedbackUpdateParams)`
    - `deleteMessageFeedback(AIAgentMessageFeedbackDeleteParams, AIAgentMessageFeedbackDeleteHandler?)` → Use `awaitDeleteMessageFeedback(AIAgentMessageFeedbackDeleteParams)`
    - `closeConversation(CompletionHandler?)` → Use `awaitCloseConversation()`

- Deprecated callback-based methods in `AIAgentMessenger` in favor of suspend alternatives
    - `createConversation(ConversationCreateParams, ConversationCreateHandler?)` → Use `awaitCreateConversation(ConversationCreateParams)`
    - `searchConversation(SearchConversationParams, ChannelUrlsHandler?)` → Use `awaitSearchConversation(SearchConversationParams)`
    - `updateContext(String, String, Map<String, String>, AIAgentContextHandler?)` → Use `awaitUpdateContext(String, String, Map<String, String>)`
    - `patchContext(String, String, Map<String, String>, AIAgentContextHandler?)` → Use `awaitPatchContext(String, String, Map<String, String>)`

- Deprecated `refreshChannel(CompletionHandler?)` in `ConversationRepository` → Use `awaitRefreshChannel()`

---

## v1.9.0 (Mar 18, 2026) with Chat SDK `v4.34.1`

### Features

AI Agent SDK now includes Desk ticket support
You can now access Desk ticket information directly from the AI Agent SDK for conversations handed off to Desk. This removes the need to use a separate Desk SDK for ticket lookup.
Using the linked ticket ID, developers can retrieve ticket details such as status, agent, priority, group, response time, issue date, and custom fields through the new DeskTicket class.

- Added `DeskTicket` class for accessing Sendbird Desk ticket information
    - Added `DeskTicket` class with properties: `id`, `title`, `status`, `agent`, `priority`, `group`, `firstResponseTime`, `issuedAt`, `customFields`
    - Added `suspend fun refresh(): DeskTicket` to reload latest ticket data
    - Added `suspend fun getTicket(Long): DeskTicket` companion function to fetch a ticket by ID
    - Added `DeskTicket.Agent` data class with `userId`, `name`, `profileUrl` properties
    - Added `DeskTicket.Priority` enum: `URGENT`, `HIGH`, `MEDIUM`, `LOW`
    - Added `DeskTicket.Status` enum: `INITIALIZED`, `PROACTIVE`, `PENDING`, `ACTIVE`, `CLOSED`, `WORK_IN_PROGRESS`, `IDLE`
```kotlin
// Example: Get ticket information
val ticket = DeskTicket.getTicket(ticketId = 12345L)
println("Ticket status: ${ticket.status}")
println("Assigned agent: ${ticket.agent?.name}")
println("Priority: ${ticket.priority}")

// Example: Refresh ticket data
val updatedTicket = ticket.refresh()
```

- Added context management methods in `AIAgentMessenger` for updating AI agent context in a channel
    - Added `fun updateContext(String, String, Map<String, String>, AIAgentContextHandler?)` - Replaces the entire context with provided key-value pairs
    - Added `fun patchContext(String, String, Map<String, String>, AIAgentContextHandler?)` - Merges provided key-value pairs with the existing context

- Added external authentication token expiration handling in `AIAgentSessionHandler`
    - Added `fun onExternalAuthTokenExpired(ExternalAuthTokenExpiredData)` callback method
    - Added `ExternalAuthTokenExpiredData` data class with `aiAgentId`, `channelUrl`, `channelType`, and `conversationId` properties

```kotlin
// Example: Handle external auth token expiration
val sessionHandler = object : AIAgentSessionHandler() {
    override fun onSessionTokenRequired(handler: SessionTokenRequester) {
        // Provide new session token
    }

    override fun onExternalAuthTokenExpired(data: ExternalAuthTokenExpiredData) {
        // Refresh external token and update context
        AIAgentMessenger.patchContext(
            aiAgentId = data.aiAgentId,
            channelUrl = data.channelUrl,
            context = mapOf("token_key" to "new_refreshed_token")
        ) { _, _ -> }
    }
}
```

- Added `language` and `country` properties in `MessengerSettings`
    - Added `language: String?` property for the language code of the messenger settings
    - Added `country: String?` property for the country code of the messenger settings

### Improvements

- Improved initialization logic to skip redundant initialization when called with identical parameters

---

## v1.8.0 (Feb 20, 2026) with Chat SDK `v4.33.1`

### Features

- Added support for sending and displaying multiple image files in a single message
    - Added `VIEW_TYPE_MULTIPLE_IMAGES_ME(12)` in `MessageType` enum for multiple images sent by the user
    - Added `VIEW_TYPE_MULTIPLE_IMAGES_OTHER(13)` in `MessageType` enum for multiple images received from others
    - Added `fun sendMultipleFilesMessage(MultipleFilesMessageCreateParams, FileUploadHandler?, MultipleFilesMessageHandler?)` in `ConversationViewModel`
    - Added `fun resendMultipleFilesMessage(MultipleFilesMessage, FileUploadHandler?, MultipleFilesMessageHandler?)` in `ConversationViewModel`
    - Added `fun sendMultipleFilesMessage(MultipleFilesMessageCreateParams, FileUploadHandler?, MultipleFilesMessageHandler?)` in `ConversationRepository`
    - Added `fun resendMultipleFilesMessage(MultipleFilesMessage, FileUploadHandler?, MultipleFilesMessageHandler?): MultipleFilesMessage?` in `ConversationRepository`
    - Added `fun toMultipleFilesParams(List<FileInfo>): MultipleFilesMessageCreateParams` companion function in `FileInfo`
    - Added `attachments: List<FileInfo>` property in `MessageInputComponent` to support multiple file attachments

### Deprecations

- Deprecated `attachment: FileInfo?` property in `MessageInputComponent`
    - Use `attachments: List<FileInfo>` instead to support multiple file attachments
    - Migration example:
```kotlin
// Before (deprecated)
val singleAttachment = messageInputComponent.attachment

// After (recommended)
val allAttachments = messageInputComponent.attachments
val firstAttachment = messageInputComponent.attachments.firstOrNull()
```

---

## v1.7.0 (Feb 11, 2026) with Chat SDK `v4.33.0`

### Features

- Added conversation search functionality
    - Added `fun searchConversation(SearchConversationParams, ChannelUrlsHandler?)` in `AIAgentMessenger`
    - Added `SearchConversationParams` data class with `aiAgentId` and `context` properties
    - Added `ChannelUrlsHandler` interface for handling search results
    - Searches for conversations by exact context match (case-sensitive)
```kotlin
// Example: Search conversations by context
val params = SearchConversationParams(
    aiAgentId = "YOUR_AI_AGENT_ID",
    context = mapOf(
        "userId" to "user123",
        "department" to "support"
    )
)

AIAgentMessenger.searchConversation(params) { channelUrls, error ->
    if (error != null) {
        // Handle error
    } else {
        // Use matching channel URLs
        channelUrls?.forEach { url ->
            // Process each matching conversation
        }
    }
}
```

- Added conversation initialization control
    - Added `suspend fun awaitInitConversation(InitConversationParams)` in `ConversationRepository`

- Added channel refresh capability
    - Added `fun refreshChannel(CompletionHandler?)` in `ConversationRepository`
    - Allows manual refresh of channel data without full screen reload

### Deprecations

- Deprecated `fun refresh()` in `ConversationRepository`
    - Use `refreshChannel(CompletionHandler?)` instead for better async handling and error reporting
    - Migration example:
```kotlin
// Before (deprecated)
repository.refresh()

// After (recommended)
repository.refreshChannel { error ->
    if (error != null) {
        // Handle error
    } else {
        // Channel refreshed successfully
    }
}
```

---

## v1.6.0 (Feb 3, 2026) with Chat SDK `v4.32.0`

### Features

- Added support for custom message templates
    - Added `CustomMessageTemplateViewHandler` interface for creating custom template views
    - Added `CustomMessageTemplateViewCallback` interface for delivering created views to the SDK
    - Added `CustomMessageTemplateData` data class for representing custom template data
        - Contains `id`, `response` (with `status` and `content`), and `error` properties
    - Added `customMessageTemplateViewHandler` property in `ConversationMessageListUIParams`
    - Added `drawCustomMessageTemplate(ViewGroup, BaseMessage, ConversationMessageListUIParams)` method in `OtherMessageContainer`
```kotlin
// Example: Set custom message template handler
class MyCustomTemplateHandler : CustomMessageTemplateViewHandler {
    override fun onCreateCustomMessageTemplateView(
        context: Context,
        message: BaseMessage,
        data: List<CustomMessageTemplateData>,
        callback: CustomMessageTemplateViewCallback
    ) {
        val view = when (data.firstOrNull()?.id) {
            "product_card" -> createProductCard(context, data.first())
            else -> createFallbackView(context)
        }
        callback.onViewReady(view)
    }

    private fun createProductCard(context: Context, data: CustomMessageTemplateData): View {
        val content = data.response.content ?: return createFallbackView(context)
        return LayoutInflater.from(context).inflate(R.layout.custom_product_card, null).apply {
            // Populate view with data from JSON content
        }
    }

    private fun createFallbackView(context: Context): View {
        return TextView(context).apply {
            text = "Template not available"
            setPadding(16, 16, 16, 16)
        }
    }
}

// Register handler
AIAgentAdapterProviders.conversation =
    ConversationAdapterProvider { channel, uiParams, containerGenerator ->
        uiParams.customMessageTemplateViewHandler = MyCustomTemplateHandler()
        ConversationMessageListAdapter(
            channel,
            uiParams,
            containerGenerator
        )
    }
```

- Added new configuration options for conversation list settings
    - Added `shouldShowMessageFooterView` property in `ConversationConfig.List` - Controls visibility of "Start new conversation" view when conversation ends (default: `true`)
    - Added `enableNewMessageIndicator` property in `ConversationConfig.List` - Controls visibility of new message indicator (default: `true`)
    - Added `enableNewMessageIndicator` property in `MessageListComponent.Params`
```kotlin
// Example: Configure message footer and new message indicator
AIAgentMessenger.config.conversation.list.shouldShowMessageFooterView = false
AIAgentMessenger.config.conversation.list.enableNewMessageIndicator = false
```

- Added option selection required state for suggested replies
    - Added `fun notifyOptionSelectionRequired(Boolean)` in `MessageInputComponent`
    - Added `val optionSelectionRequired: Flow<Boolean>` in `ConversationViewModel`
    - Input is disabled when suggested replies require user selection before continuing

- Added always visible option for CSAT follow-up questions
    - Added `alwaysVisible` property in `FollowUp` data class - Controls whether follow-up question is always shown regardless of score (default: `false`)

### Improvements

- Improved image rendering in markdown messages
    - Implemented `MarkwonGlideImagePlugin` for better image loading and caching
    - Reduced image flickering when loading markdown content multiple times
    - Added LruCache for drawable caching in markdown image rendering

- Improved custom message template drawing logic
    - Enhanced view recycling to prevent unnecessary redraws
    - Added message ID tracking to optimize template view updates
    - Improved exception handling when creating custom template views

- Improved URI handling for file messages using `toUri()` extension function for better compatibility

### Bug Fixes

- Fixed permission dialog button color
    - Changed positive button text color from secondary to primary color

- Fixed enum values for `DisableState` to ensure proper state handling
    - Updated state flags: `MESSAGE_SENDING(0)`, `OPTION_SELECTION_REQUIRED(1)`, `BOT_SENDING(2)`, `CONVERSATION_CLOSED(3)`

---

## v1.5.1 (Dec 5, 2025) with Chat SDK `v4.32.0`
- Fixed an issue where events in Markdown syntax were not working properly.

---

## v1.5.0 (Dec 3, 2025) with Chat SDK `v4.32.0`

### Features

- Added scroll mode configuration for message list. The priority of values set in `MessageListComponent.Params` is higher than the priority of values set in `ConversationConfig.List`. If the two are configured differently, the values from `MessageListComponent.Params` will take precedence and be used.
    - Added `ScrollMode` enum with `AUTO` (default) and `FIX` options
        - `AUTO`: Normal scroll behavior without position adjustment (default)
        - `FIX`: Keeps the user message fixed at the top while the bot is responding
    - Added `scrollMode` property in `ConversationConfig.List`
    - Added `scrollMode` property in `MessageListComponent.Params`
```kotlin
// Example: Configure scroll mode
AIAgentMessenger.config.conversation.list.scrollMode = ScrollMode.FIX
```

- Added new message indicator UI
    - Added `NewMessageIndicatorStyle` interface for theme customization

### Improvements

- Updated string resource "Talk to agent" to "Start a conversation" for improved clarity

---

## v1.4.0 (Nov 18, 2025) with Chat SDK `v4.32.0`

### Features

- Added file attachment upload restrictions
    - Added `AttachmentRules` for controlling file upload limitations and handling
    - Added `MimeTypes` object for managing supported file types
    - Added input configuration to `ConversationConfig` for attachment settings
```kotlin
// Example: Configure attachment settings
AIAgentMessenger.config.conversation.input.camera.enablePhoto = true
AIAgentMessenger.config.conversation.input.enableFile = true
AIAgentMessenger.config.conversation.input.gallery.enablePhoto = true
```

### Improvements

- Improved attachment handling in message input component

- Updated Maven repository path
    - The Maven repository path in `settings.gradle` has been updated to reflect the new repository location.
    - **Note:** This update is optional. The previous Maven URL remains supported and fully compatible.
#### As-is
```groovy
dependencyResolutionManagement {
    repositories {
        maven { setUrl("https://repo.sendbird.com/public/maven") }
    }
}
```
#### To-be
```groovy
dependencyResolutionManagement {
    repositories {
        maven { setUrl("https://repo.delight.ai/public/maven") }
    }
}
```
---

## v1.3.0 (Nov 6, 2025) with Chat SDK `v4.32.0`

### Features

- Added the ability to send feedback on AI agent messages
    - Added `fun createMessageFeedback(params: AIAgentMessageFeedbackCreateParams, handler: AIAgentMessageFeedbackCreateHandler?)` in `ConversationViewModel`
    - Added `fun updateMessageFeedback(params: AIAgentMessageFeedbackUpdateParams, handler: AIAgentMessageFeedbackUpdateHandler?)` in `ConversationViewModel`
    - Added `fun deleteMessageFeedback(params: AIAgentMessageFeedbackDeleteParams, handler: AIAgentMessageFeedbackDeleteHandler?)` in `ConversationViewModel`
    - Added `suspend fun awaitCreateMessageFeedback(params: AIAgentMessageFeedbackCreateParams)` in `ConversationRepository`
    - Added `suspend fun awaitUpdateMessageFeedback(params: AIAgentMessageFeedbackUpdateParams)` in `ConversationRepository`
    - Added `suspend fun awaitDeleteMessageFeedback(params: AIAgentMessageFeedbackDeleteParams)` in `ConversationRepository`
    - Added `OnMessageFeedbackClickListener` interface for handling feedback clicks
    - Added `MessageFeedbackView` widget for displaying message feedback UI
    - Added `MessageFeedbackStyle` and `MessageFeedbackDialogStyle` for theme customization

### Improvements

- Improved CSAT to support optional Custom Response Elements (CRE)
    - Added `creOptionalLabelTextAppearance` property in theme styles
    - Added `csatOptionalLabelTextAppearance` property in theme styles

- Updated Sendbird Chat SDK to 4.32.0

---

## v1.2.2 (Nov 3, 2025) with Chat SDK `v4.31.1`

### Improvements

- Updated Sendbird Chat SDK to 4.31.1
    - Fixed a possible binary compatibility issue when using Chat SDK in multiple products

---

## v1.2.1 (Oct 30, 2025) with Chat SDK `v4.31.0`

### Improvements

- Enforced AppCompat theme for consistent UI across different app themes
    - Applied fixed `Theme.AppCompat.DayNight.NoActionBar` theme to `MessengerLauncher` using `ContextThemeWrapper`
    - Added explicit theme declarations in `AndroidManifest.xml` for `MessengerActivity` and `PhotoViewActivity`
    - Ensures consistent UI rendering regardless of host app's theme (Material3, Material2, or AppCompat)

- Updated CSAT string resources

- Optimized CSAT message update logic in `MessageDiffCallback`

---

## v1.2.0 (Oct 29, 2025) with Chat SDK `v4.31.0`

### Features

- Implemented failed message retry with better UX and disabled retry during AI response
    - Added `fun resendUserMessage(message: UserMessage, handler: UserMessageHandler?)` and `fun resendFileMessage(message: FileMessage, handler: FileMessageHandler?)` in `ConversationViewModel`
    - Added `fun resendUserMessage(message: UserMessage, handler: UserMessageHandler?)` and `fun resendFileMessage(message: FileMessage, handler: FileMessageHandler?)` in `ConversationRepository`

- Implemented support for closing conversation manually
    - Added `fun closeConversation(handler: CompletionHandler?)` in `ConversationViewModel`
    - Added `suspend fun awaitCloseConversation()` in `ConversationRepository`

- An interface has been added to `ConversationHeaderView` that allows you to add and remove a custom view
    - Added `fun addToRightSlot(view: View)`
    - Added `fun addToLeftSlot(view: View)`
    - Added `fun addToCenterSlot(view: View)`
    - Added `fun removeFromRightSlot(view: View)`
    - Added `fun removeFromLeftSlot(view: View)`
    - Added `fun removeFromCenterSlot(view: View)`
---

## v1.1.0 (Oct 2, 2025) with Chat SDK `v4.29.0`

### Features

- Custom CSAT support: Dashboard-driven CSAT UI customization with follow-up questions

---

## v1.0.0 (Sep 25, 2025) with Chat SDK `v4.29.0`

### Highlights

- **AI Agent Chat**: Engage in natural, context-aware conversations with an AI agent, including real-time messaging and conversation list.
- **Messenger Launcher Widget**: Easily add a floating launcher button to your app’s interface.
- **Full-Screen Messenger**: Instantly launch a full-screen chat with the AI agent via a dedicated activity.
- **Easy Integration**: Initialize and launch the AI agent messenger with just a few lines of code.
- **Customizable UI**: Configure launcher position, margin, and other appearance options.
- **Handoff & CSAT Support**: Future support for agent handoff and customer satisfaction surveys.

---

### Requirements
The minimum requirements for AI Agent for Android are the following.

- Android 5.0 (API level 21) or higher
- Java 11 or higher
- Android Gradle plugin 8.0.0 or higher
- Android ViewBinding enabled
- Sendbird Chat SDK 4.23.1 or higher
- Sendbird UIKit 3.22.1 or higher

---

### Features

**Delight AI Agent Messenger SDK has been officially released!**
This SDK enables you to seamlessly integrate an enterprise-grade AI-powered chat agent into your Android applications.

#### 1. Attaching the MessengerLauncher into the Screen
The SDK provides the MessengerLauncher view, which can be easily attached to your application’s root view programmatically without directly adding it to XML layouts.

> Since the SDK utilizes Fragments, make sure the context you pass to the MessengerLauncher is an instance of FragmentActivity. If you’re using standard Android components such as AppCompatActivity, there’s no need to worry, as it already inherits from FragmentActivity.
However, if you’re using a custom or legacy activity, verify that it inherits from FragmentActivity to avoid runtime issues.

To add the MessengerLauncher to your screen, simply call the `attach()` function of `MessengerLauncher`, specifying the AI agent ID and configuration parameters:

```kotlin
MessengerLauncher(context, "your_ai_agent_id").attach()
```

- `LauncherLayoutParams` allows you to configure the MessengerLauncher’s behavior and appearance:
    - **`launchMode`**:
        - `EXPANDED`: Opens the messenger in full-screen mode with predefined margins.
        - `ANCHORED`: Opens the messenger anchored near the launcher button, with adjustable positioning.

    - **`margin`**: Defines the margin around the launcher button itself (does not affect the messenger window).

    - **`location`**: Determines which corner of the screen the launcher will appear in. Available options are:
        - `TOP_START`
        - `TOP_END`
        - `BOTTOM_START`
        - `BOTTOM_END`

> Attach the launcher in your activity or view to create a floating entry point for AI chat.

---

#### 2. Launching the Full-Screen Messenger
You can open a full-screen conversation by starting an `Activity`.

```kotlin
startActivity(MessengerActivity.newIntentForConversation(context, "your_ai_agent_id"))
or
startActivity(MessengerActivity.newIntentForConversationList(context, "your_ai_agent_id"))
```
---
