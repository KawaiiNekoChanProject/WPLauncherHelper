package net.nekocurit.g79.data.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.decodeFromJsonElement
import net.nekocurit.g79.data.ResponseG79Base
import net.nekocurit.utils.json

@Serializable
data class G79AuthenticationEntity(
    @SerialName("entity_id")
    val entityId: ULong,
    val aid: ULong = 0UL,
    val token: String,
    val seed: String = "",
) {
    companion object {
        fun ResponseG79Base.asG79AuthenticationEntity() = json.decodeFromJsonElement<G79AuthenticationEntity>(this.entity)
    }
}