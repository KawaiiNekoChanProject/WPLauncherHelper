package net.nekocurit.g79

import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import net.nekocurit.g79.data.G79Session
import net.nekocurit.g79.data.RequestG79PeAuth
import net.nekocurit.g79.data.ResponseG79Base
import net.nekocurit.g79.data.entity.G79AuthenticationEntity.Companion.asG79AuthenticationEntity
import net.nekocurit.g79.utils.G79EncryptUtils
import net.nekocurit.mc.cookie.AbstractMCCookie
import net.nekocurit.utils.json
import net.nekocurit.utils.newPrivateHttpClient

class G79API(
    val client: HttpClient,
) {
    companion object {
        val internal: HttpClientConfig<*>.() -> Unit = {
            install(ContentNegotiation) {
                json(json, contentType = ContentType.Any)
            }
            defaultRequest {
                userAgent("libhttpclient/1.0.0.0")
                url("https://g79obtapigtcoregray.minecraft.cn")
            }
        }

        fun newInstance() = G79API(newPrivateHttpClient(internal))
        fun <T : HttpClientEngineConfig> newInstance(
            engine: HttpClientEngineFactory<T>,
            engineConfig: T.() -> Unit = { }
        ) = G79API(newPrivateHttpClient(engine, engineConfig, internal))
    }

    suspend fun authentication(cookie: AbstractMCCookie) = client.post("pe-authentication") {
        contentType(ContentType.Application.Json)
        setBody(RequestG79PeAuth.from(cookie).generateRequestBody())
    }
        .let { G79EncryptUtils.httpDecrypt(it.bodyAsBytes()) }
        .let { json.decodeFromString<ResponseG79Base>(it) }
        .throwOnNotOk()
        .asG79AuthenticationEntity()

    suspend fun login(cookie: AbstractMCCookie) = G79Session(authentication(cookie))
}