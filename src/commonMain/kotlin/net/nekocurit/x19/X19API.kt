package net.nekocurit.x19

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import net.nekocurit.utils.json
import net.nekocurit.x19.data.RequestX19Authentication
import net.nekocurit.x19.data.ResponseX19Base
import net.nekocurit.x19.data.ResponseX19UniSAuth
import net.nekocurit.mc.cookie.AbstractMCCookie
import net.nekocurit.mc.MCEncryptUtils
import net.nekocurit.mc.response.ResponseBase.Companion.throwOnNotOk
import net.nekocurit.x19.data.entity.X19AuthenticationEntity.Companion.asX19AuthenticationEntity
import net.nekocurit.x19.data.entity.X19LoginOtp
import net.nekocurit.x19.data.entity.X19LoginOtp.Companion.asX19LoginOtp
import net.nekocurit.utils.newPrivateHttpClient
import net.nekocurit.x19.extensions.toCookieWithUni

class X19API(
    val client: HttpClient,
) {
    companion object {
        val internal: HttpClientConfig<*>.() -> Unit = {
            install(ContentNegotiation) {
                json(json, contentType = ContentType.Any)
            }
            defaultRequest {
                userAgent("WPFLauncher/0.0.0.0")
            }
        }
        fun newInstance() = X19API(newPrivateHttpClient(internal))
        fun <T : HttpClientEngineConfig> newInstance(
            engine: HttpClientEngineFactory<T>,
            engineConfig: T.() -> Unit = { }
        ) = X19API(newPrivateHttpClient(engine, engineConfig, internal))
    }

    suspend fun uniCookie(cookie: AbstractMCCookie) = client.post("https://mgbsdk.matrix.netease.com/x19/sdk/uni_sauth") {
        contentType(ContentType.Application.Json)
        setBody(cookie.toCookieWithUni())
    }
        .body<ResponseX19UniSAuth>()

    suspend fun loginCookie(cookie: AbstractMCCookie) = client.post("https://x19obtcore.nie.netease.com:8443/login-otp") {
        contentType(ContentType.Application.Json)
        setBody(cookie.toWrappedCookie())
    }
        .body<ResponseX19Base>()
        .throwOnNotOk { it.entity.jsonObject["status"]?.jsonPrimitive?.content }
        .asX19LoginOtp()

    suspend fun authentication(cookie: AbstractMCCookie, login: X19LoginOtp) = client.post("https://x19obtcore.nie.netease.com:8443/authentication-otp") {
        contentType(ContentType.Application.Json)
        setBody(RequestX19Authentication.fromLoginOtpRespond(cookie, login).generateRequestBody())
    }
        .let { MCEncryptUtils.httpDecrypt(it.bodyAsBytes()) }
        .let { json.decodeFromString<ResponseX19Base>(it) }
        .throwOnNotOk()
        .asX19AuthenticationEntity()

    /**
     * 向自定义端点发送数据
     *
     * @parm path 路径
     */
    suspend fun get(path: String, url: String = "https://x19apigatewayobt.nie.netease.com") = client.get("$url$path")
}