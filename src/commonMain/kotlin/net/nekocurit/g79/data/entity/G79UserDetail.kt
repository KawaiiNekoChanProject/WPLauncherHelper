package net.nekocurit.g79.data.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.nekocurit.g79.data.G79AuthEntity

@Serializable
data class G79UserDetail(
    @SerialName("entity_id")
    val entityId: String = "",
    @SerialName("account")
    val account: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("gender")
    val gender: String = "",
    @SerialName("signature")
    val signature: String = "",
    @SerialName("avatar_image_url")
    val avatarImageUrl: String = "",
    @SerialName("head_image")
    val headImage: String = "",
    @SerialName("level")
    val level: Int = 0,
    @SerialName("score")
    val score: Int = 0,
    @SerialName("skin_number")
    val skinNumber: Int = 0,
    @SerialName("cape_number")
    val capeNumber: Int = 0,
    @SerialName("is_vip")
    val isVip: Boolean = false,
    @SerialName("register_time")
    val registerTime: Long = 0,
    @SerialName("login_time")
    val loginTime: Long = 0,
    @SerialName("realname_status")
    val realnameStatus: Int = 0,
    @SerialName("need_realname_auth")
    val needRealnameAuth: Boolean = false,
    @SerialName("remain_revise_name_cnt")
    val remainReviseNameCount: Int = 0,
) : G79AuthEntity()