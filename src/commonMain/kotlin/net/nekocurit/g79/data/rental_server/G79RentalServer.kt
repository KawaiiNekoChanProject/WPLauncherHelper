package net.nekocurit.g79.data.rental_server

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.jsonPrimitive
import net.nekocurit.g79.data.G79AuthEntity

/**
 * 租赁服
 *
 * @param id 服务器内部标识 并非服务器号
 * @param name 服务器号
 * @param displayName 服务器名称
 * @param version 游戏版本 例如 `1.21.130-release`
 */
@Serializable
data class G79RentalServer(
    @SerialName("entity_id")
    val id: ULong,
    @SerialName("name")
    val name: String = "",
    @SerialName("server_name")
    val displayName: String = "",
    @SerialName("owner_id")
    val ownerId: ULong = 0UL,
    @SerialName("world_id")
    val worldId: String = "",
    @SerialName("brief_summary")
    val briefSummary: String = "",
    @SerialName("mc_version")
    val version: String = "",
    @SerialName("image_url")
    val imageUrl: String = "",
    @SerialName("server_type")
    val type: String = "",
    @SerialName("capacity")
    val capacity: Int = 0,
    @SerialName("player_count")
    val playerCount: Int = 0,
    @SerialName("like_num")
    val likeCount: Int = 0,
    @SerialName("icon_index")
    val iconIndex: Int = 0,
    @SerialName("min_level")
    val minLevel: Int = 0,
    @SerialName("status")
    val status: Int = 0,
    @SerialName("visibility")
    val visibility: Int = 0,
    @SerialName("offset")
    val offset: Int? = null,
    @SerialName("begin_time")
    val beginTime: Long = 0,
    @SerialName("has_pwd")
    @Serializable(with = HasPasswordSerializer::class)
    val hasPassword: Boolean = false,
    @SerialName("pvp")
    val pvp: Boolean = false,
) : G79AuthEntity() {

    object HasPasswordSerializer: KSerializer<Boolean> {
        override val descriptor = PrimitiveSerialDescriptor("HasPassword", PrimitiveKind.BOOLEAN)

        override fun serialize(encoder: Encoder, value: Boolean) = encoder.encodeString(if (value) "1" else "0")
        override fun deserialize(decoder: Decoder) = (decoder as JsonDecoder)
            .decodeJsonElement()
            .jsonPrimitive
            .content == "1"
    }
}