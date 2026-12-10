package com.sendbird.sdk.aiagent.sample.model

import com.sendbird.sdk.aiagent.messenger.consts.DeferredMarkdownElement
import com.sendbird.sdk.aiagent.messenger.consts.ScrollMode
import com.sendbird.sdk.aiagent.messenger.model.config.ConversationConfig
import com.sendbird.sdk.aiagent.sample.consts.KeySet
import org.json.JSONArray
import org.json.JSONObject

// Defaults mirror ConversationConfig so an untouched panel leaves the SDK as is.
internal data class SampleConversationOptions(
    val showHeaderProfile: Boolean = true,
    val enableMessageReceiptState: Boolean = false,
    val showSenderProfile: Boolean = true,
    val showMessageFooterView: Boolean = true,
    val enableNewMessageIndicator: Boolean = true,
    val scrollMode: ScrollMode = ScrollMode.AUTO,
    val deferredMarkdownElements: Set<DeferredMarkdownElement> = emptySet(),
    val enableCameraPhoto: Boolean = true,
    val enableGalleryPhoto: Boolean = true,
    val enableFile: Boolean = true,
) {
    fun applyTo(config: ConversationConfig) {
        config.header.shouldShowProfile = showHeaderProfile
        with(config.list) {
            enableMessageReceiptState = this@SampleConversationOptions.enableMessageReceiptState
            shouldShowSenderProfile = showSenderProfile
            scrollMode = this@SampleConversationOptions.scrollMode
            shouldShowMessageFooterView = showMessageFooterView
            enableNewMessageIndicator = this@SampleConversationOptions.enableNewMessageIndicator
            deferredMarkdownElements = this@SampleConversationOptions.deferredMarkdownElements
        }
        with(config.input) {
            camera.enablePhoto = enableCameraPhoto
            gallery.enablePhoto = enableGalleryPhoto
            enableFile = this@SampleConversationOptions.enableFile
        }
    }

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put(KeySet.showHeaderProfile, showHeaderProfile)
            put(KeySet.enableMessageReceiptState, enableMessageReceiptState)
            put(KeySet.showSenderProfile, showSenderProfile)
            put(KeySet.showMessageFooterView, showMessageFooterView)
            put(KeySet.enableNewMessageIndicator, enableNewMessageIndicator)
            put(KeySet.scrollMode, scrollMode.name)
            put(KeySet.deferredMarkdownElements, JSONArray(deferredMarkdownElements.map { it.name }))
            put(KeySet.enableCameraPhoto, enableCameraPhoto)
            put(KeySet.enableGalleryPhoto, enableGalleryPhoto)
            put(KeySet.enableFile, enableFile)
        }
    }

    companion object {
        fun fromJsonOrNull(jsonString: String): SampleConversationOptions? {
            val json = runCatching { JSONObject(jsonString) }.getOrNull() ?: return null
            val defaults = SampleConversationOptions()
            val deferred = json.optJSONArray(KeySet.deferredMarkdownElements)?.let { array ->
                (0 until array.length()).mapNotNull { index ->
                    DeferredMarkdownElement.entries.firstOrNull { it.name == array.optString(index) }
                }.toSet()
            } ?: defaults.deferredMarkdownElements
            return SampleConversationOptions(
                showHeaderProfile = json.optBoolean(KeySet.showHeaderProfile, defaults.showHeaderProfile),
                enableMessageReceiptState = json.optBoolean(KeySet.enableMessageReceiptState, defaults.enableMessageReceiptState),
                showSenderProfile = json.optBoolean(KeySet.showSenderProfile, defaults.showSenderProfile),
                showMessageFooterView = json.optBoolean(KeySet.showMessageFooterView, defaults.showMessageFooterView),
                enableNewMessageIndicator = json.optBoolean(KeySet.enableNewMessageIndicator, defaults.enableNewMessageIndicator),
                scrollMode = ScrollMode.entries.firstOrNull { it.name == json.optString(KeySet.scrollMode) } ?: defaults.scrollMode,
                deferredMarkdownElements = deferred,
                enableCameraPhoto = json.optBoolean(KeySet.enableCameraPhoto, defaults.enableCameraPhoto),
                enableGalleryPhoto = json.optBoolean(KeySet.enableGalleryPhoto, defaults.enableGalleryPhoto),
                enableFile = json.optBoolean(KeySet.enableFile, defaults.enableFile),
            )
        }
    }
}
