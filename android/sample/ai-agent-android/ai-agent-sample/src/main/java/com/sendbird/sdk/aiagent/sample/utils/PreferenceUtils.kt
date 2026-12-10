package com.sendbird.sdk.aiagent.sample.utils

import android.content.Context
import com.sendbird.sdk.aiagent.sample.model.SampleAppInfo
import com.sendbird.sdk.aiagent.sample.model.ManualUserInfo
import com.sendbird.sdk.aiagent.sample.model.SampleContextOptions
import com.sendbird.sdk.aiagent.sample.model.SampleConversationOptions
import com.sendbird.sdk.aiagent.sample.model.SampleLauncherOptions
import com.sendbird.sdk.aiagent.sample.persists.Preference

internal object PreferenceUtils {
    private const val PREFERENCE_KEY_MANUAL_USER_INFO = "PREFERENCE_KEY_MANUAL_USER_INFO"
    private const val PREFERENCE_KEY_SAMPLE_APP_INFO = "PREFERENCE_KEY_SAMPLE_APP_INFO"
    private const val PREFERENCE_KEY_PINNED_CHANNEL_URLS = "PREFERENCE_KEY_PINNED_CHANNEL_URLS"
    private const val PREFERENCE_KEY_LAUNCHER_OPTIONS = "PREFERENCE_KEY_LAUNCHER_OPTIONS"
    private const val PREFERENCE_KEY_CONVERSATION_OPTIONS = "PREFERENCE_KEY_CONVERSATION_OPTIONS"
    private const val PREFERENCE_KEY_CONTEXT_OPTIONS = "PREFERENCE_KEY_CONTEXT_OPTIONS"

    private lateinit var pref: Preference

    fun init(context: Context) {
        pref = Preference(context, "sendbird-ai-agent-sample")
    }

    var manualUserInfo: ManualUserInfo?
        get() = pref.getString(PREFERENCE_KEY_MANUAL_USER_INFO)?.let { ManualUserInfo(it) }
        set(value) = if (value == null) pref.remove(PREFERENCE_KEY_MANUAL_USER_INFO) else pref.putString(PREFERENCE_KEY_MANUAL_USER_INFO, value.toJson().toString())

    var sampleAppInfo: SampleAppInfo?
        get() = pref.getString(PREFERENCE_KEY_SAMPLE_APP_INFO)?.let { SampleAppInfo.fromJsonOrNull(it) }
        set(value) = if (value == null) pref.remove(PREFERENCE_KEY_SAMPLE_APP_INFO) else pref.putString(PREFERENCE_KEY_SAMPLE_APP_INFO, value.toJson().toString())

    var launcherOptions: SampleLauncherOptions?
        get() = pref.getString(PREFERENCE_KEY_LAUNCHER_OPTIONS)?.let { SampleLauncherOptions.fromJsonOrNull(it) }
        set(value) = if (value == null) pref.remove(PREFERENCE_KEY_LAUNCHER_OPTIONS) else pref.putString(PREFERENCE_KEY_LAUNCHER_OPTIONS, value.toJson().toString())

    var conversationOptions: SampleConversationOptions?
        get() = pref.getString(PREFERENCE_KEY_CONVERSATION_OPTIONS)?.let { SampleConversationOptions.fromJsonOrNull(it) }
        set(value) = if (value == null) pref.remove(PREFERENCE_KEY_CONVERSATION_OPTIONS) else pref.putString(PREFERENCE_KEY_CONVERSATION_OPTIONS, value.toJson().toString())

    var contextOptions: SampleContextOptions?
        get() = pref.getString(PREFERENCE_KEY_CONTEXT_OPTIONS)?.let { SampleContextOptions.fromJsonOrNull(it) }
        set(value) = if (value == null) pref.remove(PREFERENCE_KEY_CONTEXT_OPTIONS) else pref.putString(PREFERENCE_KEY_CONTEXT_OPTIONS, value.toJson().toString())

    var pinnedChannelUrls: List<String>
        get() {
            val json = pref.getString(PREFERENCE_KEY_PINNED_CHANNEL_URLS) ?: return emptyList()
            return try {
                val jsonArray = org.json.JSONArray(json)
                (0 until jsonArray.length()).map { jsonArray.getString(it) }
            } catch (e: Exception) {
                emptyList()
            }
        }
        set(value) {
            val jsonArray = org.json.JSONArray(value)
            pref.putString(PREFERENCE_KEY_PINNED_CHANNEL_URLS, jsonArray.toString())
        }

    fun clearAll() {
        pref.clear()
    }
}
