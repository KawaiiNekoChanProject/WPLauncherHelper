package net.nekocurit.x19.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement
import net.nekocurit.utils.json
import net.nekocurit.x19.X19UserAPI

@Serializable
data class ResponseX19Base(
    val code: Int,
    val message: String = "",
    val details: String = "",
    val entity: JsonElement
) {
    val isOk
        get() = code == 0

    /**
     * 如果 API 是错误返回就抛出异常
     *
     * @param buildException 如何构造异常体 (理论上你也可以在构造阶段抛出异常)
     *
     * @param
     */
    fun throwOnNotOk(buildException: (ResponseX19Base) -> Any? = { message }) = apply {
        if (!isOk) {
            when(val e = buildException(this)) {
                is Throwable -> throw e
                else -> error(e ?: "unknown error")
            }
        }
    }

    fun unit() = let { }

    inline fun <reified T: X19AuthEntity> decode(api: X19UserAPI, block: T.() -> Unit = {}) = json
        .decodeFromJsonElement<T>(entity)
        .also {
            it.api = api
            block(it)
        }

    inline fun <reified T: X19Entity> decodeNoAuth(block: T.() -> Unit = {}) = json
        .decodeFromJsonElement<T>(entity)
        .also {
            block(it)
        }
}