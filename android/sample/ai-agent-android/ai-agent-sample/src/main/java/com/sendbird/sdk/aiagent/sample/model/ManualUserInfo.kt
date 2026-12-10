package com.sendbird.sdk.aiagent.sample.model

import com.sendbird.sdk.aiagent.sample.consts.KeySet
import org.json.JSONObject

internal data class ManualUserInfo(
    val userId: String,
    val authToken: String,
) {
    constructor(json: JSONObject): this(
        userId = json.getString(KeySet.userId),
        authToken = json.getString(KeySet.authToken),
    )

    constructor(jsonString: String): this(JSONObject(jsonString))

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put(KeySet.userId, userId)
            put(KeySet.authToken, authToken)
        }
    }
}
// region public user info
internal val userUs3 = ManualUserInfo(
    userId = "client_user2",
    authToken = "4e257a7d92d70eae46c016cdef4ab224e3e48f30",
)
// endregion

internal val userPreprod = ManualUserInfo(
    userId = "ai-agent-test",
    authToken = "5552b0bdbbdcd32c01ce785f2f8b6f17bc4f9da9",
)

internal val userA11y = ManualUserInfo(
    userId = "client-user-android",
    authToken = "fe65b4f07af3a28868ffb53d1211cfd8d1f1fa11",
)

internal val userCoA = ManualUserInfo(
    userId = "client-user-android",
    authToken = "c986fac41d1ff5554dffeda8f676cfbcf1665409",
)

internal val userCoB = ManualUserInfo(
    userId = "client-user-android",
    authToken = "fe65b4f07af3a28868ffb53d1211cfd8d1f1fa11",
)

internal val userCoC = ManualUserInfo(
    userId = "client-user-android",
    authToken = "30d5f1f3e4476aaad7e235016aa8a9b6f02efd0e",
)

internal val userCoD = ManualUserInfo(
    userId = "client-user-android",
    authToken = "f3b6dd6729a1d84268399022e33d26037c85ce45",
)

internal val userCoE = ManualUserInfo(
    userId = "client-user-android",
    authToken = "361d253b693618b740023afe951c5d119ed2f9a1",
)
