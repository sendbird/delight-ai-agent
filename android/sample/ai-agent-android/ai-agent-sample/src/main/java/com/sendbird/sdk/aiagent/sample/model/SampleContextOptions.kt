package com.sendbird.sdk.aiagent.sample.model

import com.sendbird.sdk.aiagent.messenger.model.ConversationSettingsParams
import com.sendbird.sdk.aiagent.messenger.model.LauncherLayoutParams
import com.sendbird.sdk.aiagent.messenger.model.LauncherSettingsParams
import com.sendbird.sdk.aiagent.sample.consts.KeySet
import org.json.JSONObject

// Blank language and country mean the SDK default: the device locale and no country.
internal data class SampleContextOptions(
    val language: String = "",
    val country: String = "",
    val context: Map<String, String> = emptyMap(),
) {
    private val resolvedLanguage: String
        get() = language.ifBlank { sdkDefaultLanguage }

    private val resolvedCountry: String?
        get() = country.ifBlank { null }

    fun toLauncherSettingsParams(layoutParams: LauncherLayoutParams) = LauncherSettingsParams(
        language = resolvedLanguage,
        country = resolvedCountry,
        context = context,
        layoutParams = layoutParams,
    )

    fun toConversationSettingsParams() = ConversationSettingsParams(
        language = resolvedLanguage,
        country = resolvedCountry,
        context = context,
    )

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put(KeySet.language, language)
            put(KeySet.country, country)
            put(KeySet.context, JSONObject(context))
        }
    }

    companion object {
        val sdkDefaultLanguage: String
            get() = ConversationSettingsParams().language

        fun fromJsonOrNull(jsonString: String): SampleContextOptions? {
            val json = runCatching { JSONObject(jsonString) }.getOrNull() ?: return null
            val context = json.optJSONObject(KeySet.context)?.let { contextJson ->
                contextJson.keys().asSequence().associateWith { contextJson.optString(it) }
            }.orEmpty()
            return SampleContextOptions(
                language = json.optString(KeySet.language),
                country = json.optString(KeySet.country),
                context = context,
            )
        }

        fun parseContext(text: CharSequence): Map<String, String> {
            return text.lines().mapNotNull { line ->
                val key = line.substringBefore('=', missingDelimiterValue = "").trim()
                if (key.isEmpty()) null else key to line.substringAfter('=').trim()
            }.toMap()
        }

        fun formatContext(context: Map<String, String>): String =
            context.entries.joinToString("\n") { "${it.key}=${it.value}" }
    }
}
