package com.sendbird.sdk.aiagent.sample.model

import com.sendbird.sdk.aiagent.messenger.consts.LaunchMode
import com.sendbird.sdk.aiagent.messenger.model.LauncherLayoutParams
import com.sendbird.sdk.aiagent.messenger.model.LauncherLocation
import com.sendbird.sdk.aiagent.messenger.model.LauncherMargin
import com.sendbird.sdk.aiagent.sample.consts.KeySet
import org.json.JSONObject

internal data class SampleLauncherOptions(
    val location: LauncherLocation = LauncherLocation.BOTTOM_END,
    val launchMode: LaunchMode = LaunchMode.ANCHORED,
    val marginStart: Int = DEFAULT_MARGIN,
    val marginTop: Int = DEFAULT_MARGIN,
    val marginEnd: Int = DEFAULT_MARGIN,
    val marginBottom: Int = DEFAULT_MARGIN,
    // The sample shows the badge by default even though the SDK default is false.
    val unreadBadgeEnabled: Boolean = true,
) {
    fun toLayoutParams(): LauncherLayoutParams = LauncherLayoutParams(
        launchMode = launchMode,
        margin = LauncherMargin(marginStart, marginTop, marginEnd, marginBottom),
        location = location,
    )

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put(KeySet.location, location.name)
            put(KeySet.launchMode, launchMode.name)
            put(KeySet.marginStart, marginStart)
            put(KeySet.marginTop, marginTop)
            put(KeySet.marginEnd, marginEnd)
            put(KeySet.marginBottom, marginBottom)
            put(KeySet.unreadBadgeEnabled, unreadBadgeEnabled)
        }
    }

    companion object {
        // Matches the SDK's LauncherLayoutParams default.
        const val DEFAULT_MARGIN = 12

        fun fromJsonOrNull(jsonString: String): SampleLauncherOptions? {
            val json = runCatching { JSONObject(jsonString) }.getOrNull() ?: return null
            val location = LauncherLocation.entries.firstOrNull { it.name == json.optString(KeySet.location) } ?: return null
            val launchMode = LaunchMode.entries.firstOrNull { it.name == json.optString(KeySet.launchMode) } ?: return null
            return SampleLauncherOptions(
                location = location,
                launchMode = launchMode,
                marginStart = json.optInt(KeySet.marginStart, DEFAULT_MARGIN),
                marginTop = json.optInt(KeySet.marginTop, DEFAULT_MARGIN),
                marginEnd = json.optInt(KeySet.marginEnd, DEFAULT_MARGIN),
                marginBottom = json.optInt(KeySet.marginBottom, DEFAULT_MARGIN),
                unreadBadgeEnabled = json.optBoolean(KeySet.unreadBadgeEnabled, true),
            )
        }
    }
}
