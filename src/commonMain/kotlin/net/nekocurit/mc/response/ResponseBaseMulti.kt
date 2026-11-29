package net.nekocurit.mc.response

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement
import net.nekocurit.utils.json

abstract class ResponseBaseMulti<Entity, Api> {
    abstract val code: Int
    abstract val message: String
    abstract val details: String
    abstract val entities: JsonElement
    abstract fun Entity.appendApi(api: Api)

    val isOk
        get() = code == 0

    companion object {
        /**
         * 如果 API 是错误返回就抛出异常
         *
         * @param buildException 如何构造异常体 (理论上你也可以在构造阶段抛出异常)
         *
         * @param
         */
        fun <T: ResponseBaseMulti<*, *>> T.throwOnNotOk(buildException: (T) -> Any? = { message }) = apply {
            if (!isOk) {
                when(val e = buildException(this)) {
                    is Throwable -> throw e
                    else -> error(e ?: "unknown error")
                }
            }
        }
    }

    inline fun <reified T: Entity> decode(api: Api, block: T.() -> Unit = {}) = json
        .decodeFromJsonElement<List<T>>(entities)
        .onEach {
            it.appendApi(api)
            block(it)
        }

    inline fun <reified T: Entity> decodeUnAuth(block: T.() -> Unit = {}) = json
        .decodeFromJsonElement<List<T>>(entities)
        .onEach {
            block(it)
        }
}