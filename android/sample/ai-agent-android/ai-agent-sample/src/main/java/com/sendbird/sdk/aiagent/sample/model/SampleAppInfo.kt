package com.sendbird.sdk.aiagent.sample.model

import com.sendbird.sdk.aiagent.sample.consts.KeySet
import com.sendbird.sdk.aiagent.sample.consts.Region
import org.json.JSONObject

internal data class SampleAppInfo(
    val region: Region,
    val appId: String,
    val aiAgentId: String
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put(KeySet.region, region.name)
            put(KeySet.appId, appId)
            put(KeySet.aiAgentId, aiAgentId)
        }
    }

    companion object {
        fun fromJsonOrNull(jsonString: String): SampleAppInfo? {
            val json = runCatching { JSONObject(jsonString) }.getOrNull() ?: return null
            val region = Region.fromNameOrNull(json.optString(KeySet.region)) ?: return null
            if (!json.has(KeySet.appId) || !json.has(KeySet.aiAgentId)) return null
            return SampleAppInfo(
                region = region,
                appId = json.getString(KeySet.appId),
                aiAgentId = json.getString(KeySet.aiAgentId)
            )
        }
    }
}

// region public app info
internal val us3 = SampleAppInfo(
    region = Region.PRODUCTION,
    appId = "10306808-B7F3-436F-9F5C-29F431B47B73",
    aiAgentId = "e4c57465-4773-432e-9740-f0284a951494"
)
// endregion

internal val preprod = SampleAppInfo(
    region = Region.PREPROD,
    appId = "52CEB701-BFBF-4215-9570-AAB640F2B5F0",
    aiAgentId = "52eaa4b0-86a6-45a8-819f-9a183f7a07fb"
)

internal val a11y = SampleAppInfo(
    region = Region.A11Y,
    appId = "A6219620-ABD2-4BBD-89C9-A1D071691125",
    aiAgentId = "4cc2864d-4ad5-46ed-af4e-316b5e5fb2d9"
)

internal val coA = SampleAppInfo(
    region = Region.CO_A,
    appId = "A854DEB3-1BD2-4CD7-81AA-6956EDD6AD47",
    aiAgentId = "9a31963a-721a-4d77-836a-03674bff6482"
)

internal val coB = SampleAppInfo(
    region = Region.CO_B,
    appId = "A6219620-ABD2-4BBD-89C9-A1D071691125",
    aiAgentId = "a61c6905-691b-4acd-a217-47e323104016"
)

internal val coC = SampleAppInfo(
    region = Region.CO_C,
    appId = "F3B431CE-9DA9-4664-A38A-8A6A7C84C5FC",
    aiAgentId = "26fd685d-cca2-420d-9f46-33323a1b81b7"
)

internal val coD = SampleAppInfo(
    region = Region.CO_D,
    appId = "AB5729DC-DB94-449F-8D11-1A04C8BAEF5F",
    aiAgentId = "1f956dab-325f-48eb-9c49-41ccd19b8c58"
)

internal val coE = SampleAppInfo(
    region = Region.CO_E,
    appId = "FDA26BB8-8727-4C85-A1EF-F47E8664AE97",
    aiAgentId = "485ed1e4-c4f6-4449-bf94-72a7f80d0c3a"
)
