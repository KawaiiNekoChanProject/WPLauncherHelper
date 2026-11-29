package net.nekocurit.x19

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import net.nekocurit.mc.MCEncryptUtils
import net.nekocurit.mc.response.ResponseBase.Companion.throwOnNotOk
import net.nekocurit.utils.json
import net.nekocurit.utils.newPrivateHttpClient
import net.nekocurit.x19.data.ResponseX19Base
import net.nekocurit.x19.data.X19Session
import net.nekocurit.x19.data.entity.X19AuthenticationEntity.Companion.asX19AuthenticationEntity

class X19UserAPI(
    val client: HttpClient,
    var session: X19Session
) {

    companion object {
        fun newInstance(session: X19Session) = X19UserAPI(newPrivateHttpClient(X19API.internal), session)
        fun <T : HttpClientEngineConfig> newInstance(
            session: X19Session,
            engine: HttpClientEngineFactory<T>,
            engineConfig: T.() -> Unit = { }
        ) = X19UserAPI(newPrivateHttpClient(engine, engineConfig, X19API.internal), session)
    }

    /**
     * 执行心跳
     * 执行后会更新 token 如果需要长期在线必须执行 否则账号会掉线
     */
    suspend fun refresh() = postWithAuth(
        path = "/authentication/update",
        body = """{"entity_id":${session.id}}""",
        url = "https://x19obtcore.nie.netease.com:8443",
        hasEncrypt = true
    )
        .let { MCEncryptUtils.httpDecrypt(it.bodyAsBytes()) }
        .let { json.decodeFromString<ResponseX19Base>(it) }
        .throwOnNotOk()
        .asX19AuthenticationEntity()
        .also { session.update(it) }

    /**
     * 向自定义端点发送数据
     * 
     * @parm path 路径
     * @param body 请求体
     * @param hasEncrypt 是否加密
     */
    suspend fun postWithAuth(path: String, body: String = "", url: String = "https://x19apigatewayobt.nie.netease.com", hasEncrypt: Boolean = false) = client.post("$url$path") {
        header("user-id", session.id)
        header("user-token", MCEncryptUtils.computeDynamicToken(session.token, path, body))

        setBody(if (hasEncrypt) MCEncryptUtils.httpEncrypt(body) else body)
    }

    /**
     * 执行内部登录状态标记
     * 账号一生中必须调用一次才能执行购买订单创建
     * 如果不需要创建购买订单 则不需要调用此接口
     */
    suspend fun doLoginStart() = postWithAuth("/interconn/web/game-play-v2/login-start", """{"strict_mode":true}""")
        .body<ResponseX19Base>()
        .throwOnNotOk()

    /**
     * 登出账号
     */
    suspend fun logout() = postWithAuth("/authentication/delete", """{"user_id":"${session.id}","logout_type":0}""")
        .body<ResponseX19Base>()
        .throwOnNotOk()
}