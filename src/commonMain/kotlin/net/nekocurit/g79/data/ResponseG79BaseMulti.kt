package net.nekocurit.g79.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.decodeFromJsonElement
import net.nekocurit.g79.G79UserAPI
import net.nekocurit.utils.json

@Serializable
data class ResponseG79BaseMulti(
    val code: Int,
    val message: String = "",
    val details: String = "",
    val entities: JsonElement = JsonNull,
) {
    val isOk
        get() = code == 0

    fun throwOnNotOk() = apply {
        if (!isOk) error("$message (code: $code, details: $details)")
    }

    inline fun <reified T: G79AuthEntity> decode(api: G79UserAPI, block: T.() -> Unit = {}) = json
        .decodeFromJsonElement<List<T>>(entities)
        .onEach {
            it.api = api
            block(it)
        }

    inline fun <reified T: G79Entity> decodeNoAuth(block: T.() -> Unit = {}) = json
        .decodeFromJsonElement<List<T>>(entities)
        .onEach {
            block(it)
        }
}