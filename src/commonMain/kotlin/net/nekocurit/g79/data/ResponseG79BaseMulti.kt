package net.nekocurit.g79.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import net.nekocurit.g79.G79UserAPI
import net.nekocurit.mc.response.ResponseBaseMulti

@Serializable
data class ResponseG79BaseMulti(
    override val code: Int,
    override val message: String = "",
    override val details: String = "",
    override val entities: JsonElement = JsonNull
): ResponseBaseMulti<G79AuthEntity, G79UserAPI>() {
    override fun G79AuthEntity.appendApi(api: G79UserAPI) {
        this.api = api
    }
}