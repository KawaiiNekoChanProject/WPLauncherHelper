package net.nekocurit.x19.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import net.nekocurit.mc.response.ResponseBase
import net.nekocurit.x19.X19UserAPI

@Serializable
data class ResponseX19Base(
    override val code: Int,
    override val message: String = "",
    override val details: String = "",
    override val entity: JsonElement
): ResponseBase<X19AuthEntity, X19UserAPI>() {
    override fun X19AuthEntity.appendApi(api: X19UserAPI) {
        this.api = api
    }
}