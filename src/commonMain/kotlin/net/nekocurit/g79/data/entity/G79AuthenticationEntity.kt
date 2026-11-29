package net.nekocurit.g79.data.entity

import io.ktor.client.*
import io.ktor.client.engine.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.decodeFromJsonElement
import net.nekocurit.g79.G79UserAPI
import net.nekocurit.g79.data.G79Session
import net.nekocurit.g79.data.ResponseG79Base
import net.nekocurit.utils.json

@Serializable
data class G79AuthenticationEntity(
    @SerialName("entity_id")
    val entityId: ULong,
    @SerialName("aid")
    val aid: ULong = 0UL,
    val token: String,
    /**
     * 注意字段名为 `sead` 而非 `seed`
     */
    val sead: String = "",
    @SerialName("verify_status")
    val verifyStatus: Int = 2,
    @SerialName("hasGmail")
    val hasGmail: Boolean = false,
    @SerialName("is_register")
    val isNew: Boolean = false,
) {

    fun toAccountAPI(client: HttpClient) = G79UserAPI(client, G79Session(this))
    fun toAccountAPI() = G79UserAPI.newInstance(G79Session(this))
    fun <T : HttpClientEngineConfig> toAccountAPI(engine: HttpClientEngineFactory<T>, engineConfig: T.() -> Unit = { }) = G79UserAPI.newInstance(G79Session(this), engine, engineConfig)

    companion object {
        fun ResponseG79Base.asG79AuthenticationEntity() = json.decodeFromJsonElement<G79AuthenticationEntity>(this.entity)
    }
}