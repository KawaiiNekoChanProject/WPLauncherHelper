package net.nekocurit.g79.data.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.nekocurit.g79.data.G79AuthEntity

@Serializable
data class G79UserDetail(
    @SerialName("entity_id")
    val entityId: String = "",
    val account: String = "",
    val name: String = "",
    val gender: String = "",
    val signature: String = "",
    @SerialName("avatar_image_url")
    val avatarImageUrl: String = "",
    @SerialName("head_image")
    val headImage: String = ""
): G79AuthEntity()