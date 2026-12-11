package com.delight.sdk.aiagent.sample.model

import com.delight.sdk.aiagent.sample.consts.KeySet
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
    userId = "",
    authToken = "",
)

internal val userA11y = ManualUserInfo(
    userId = "",
    authToken = "",
)

internal val userCoA = ManualUserInfo(
    userId = "",
    authToken = "",
)

internal val userCoB = ManualUserInfo(
    userId = "",
    authToken = "",
)

internal val userCoC = ManualUserInfo(
    userId = "",
    authToken = "",
)

internal val userCoD = ManualUserInfo(
    userId = "",
    authToken = "",
)

internal val userCoE = ManualUserInfo(
    userId = "",
    authToken = "",
)

internal val userNo1 = ManualUserInfo(
    userId = "",
    authToken = "",
)
