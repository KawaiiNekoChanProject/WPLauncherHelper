package net.nekocurit.g79

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.*
import io.ktor.client.request.*
import io.ktor.http.*
import net.nekocurit.g79.data.G79Session
import net.nekocurit.g79.data.ResponseG79Base
import net.nekocurit.g79.data.entity.G79UserDetail
import net.nekocurit.utils.newPrivateHttpClient
import net.nekocurit.x19.NetEaseEncryptUtils

class G79UserAPI(
    val client: HttpClient,
    var session: G79Session,
) {
    companion object {
        fun newInstance(session: G79Session) = G79UserAPI(newPrivateHttpClient(G79API.internal), session)
        fun <T : HttpClientEngineConfig> newInstance(
            session: G79Session,
            engine: HttpClientEngineFactory<T>,
            engineConfig: T.() -> Unit = { }
        ) = G79UserAPI(newPrivateHttpClient(engine, engineConfig, G79API.internal), session)
    }

    /**
     * 获取自身信息
     */
    suspend fun getUserDetail() = postWithAuth("/pe-user-detail/get")
        .body<ResponseG79Base>()
        .throwOnNotOk()
        .decode<G79UserDetail>(this)

    /**
     * 向自定义端点发送数据
     *
     * @param path 路径
     * @param body 请求体
     */
    suspend fun postWithAuth(path: String, body: String = "{}") = client.post(path) {
        contentType(ContentType.Application.Json)
        header("user-id", session.id.toString())
        header("user-token", NetEaseEncryptUtils.computeDynamicToken(session.token, path, body))

        setBody(body)
    }
}