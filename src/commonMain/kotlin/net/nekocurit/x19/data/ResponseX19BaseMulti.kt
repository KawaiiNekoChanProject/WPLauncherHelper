package net.nekocurit.x19.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import net.nekocurit.mc.response.ResponseBaseMulti
import net.nekocurit.x19.X19UserAPI

@Serializable
data class ResponseX19BaseMulti(
    override val code: Int,
    override val message: String = "",
    override val details: String = "",
    override val entities: JsonElement = JsonNull
): ResponseBaseMulti<X19AuthEntity, X19UserAPI>() {
    override fun X19AuthEntity.appendApi(api: X19UserAPI) {
        this.api = api
    }
}