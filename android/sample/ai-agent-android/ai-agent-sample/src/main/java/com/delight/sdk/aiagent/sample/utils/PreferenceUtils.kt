package com.delight.sdk.aiagent.sample.utils

import android.content.Context
import com.delight.sdk.aiagent.sample.model.SampleAppInfo
import com.delight.sdk.aiagent.sample.model.ManualUserInfo
import com.delight.sdk.aiagent.sample.model.SampleContextOptions
import com.delight.sdk.aiagent.sample.model.SampleConversationOptions
import com.delight.sdk.aiagent.sample.model.SampleLauncherOptions
import com.delight.sdk.aiagent.sample.persists.Preference

internal object PreferenceUtils {
    private const val PREFERENCE_KEY_MANUAL_USER_INFO = "PREFERENCE_KEY_MANUAL_USER_INFO"
    private const val PREFERENCE_KEY_SAMPLE_APP_INFO = "PREFERENCE_KEY_SAMPLE_APP_INFO"
    private const val PREFERENCE_KEY_LAUNCHER_OPTIONS = "PREFERENCE_KEY_LAUNCHER_OPTIONS"
    private const val PREFERENCE_KEY_CONVERSATION_OPTIONS = "PREFERENCE_KEY_CONVERSATION_OPTIONS"
    private const val PREFERENCE_KEY_CONTEXT_OPTIONS = "PREFERENCE_KEY_CONTEXT_OPTIONS"

    private lateinit var pref: Preference

    fun init(context: Context) {
        val fileName = "delight-ai-agent-sample"
        val legacy = context.getSharedPreferences("sendbird-ai-agent-sample", Context.MODE_PRIVATE)
        val entries = legacy.all.filterValues { it is String }
        if (entries.isNotEmpty()) {
            val current = context.getSharedPreferences(fileName, Context.MODE_PRIVATE)
            val editor = current.edit()
            entries.forEach { (key, value) ->
                if (!current.contains(key)) editor.putString(key, value as String)
            }
            if (editor.commit()) {
                val cleanup = legacy.edit()
                entries.keys.forEach { cleanup.remove(it) }
                cleanup.apply()
            }
        }
        pref = Preference(context, fileName)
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

    fun clearAll() {
        pref.clear()
    }
}
