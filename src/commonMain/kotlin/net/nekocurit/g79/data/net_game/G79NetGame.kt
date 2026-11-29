package net.nekocurit.g79.data.net_game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.nekocurit.g79.data.G79AuthEntity
import net.nekocurit.utils.serializer.InstantLongSSerializer
import kotlin.time.Instant

/**
 * 网络游戏
 *
 * @param id 游戏标识
 * @param name 游戏名称
 * @param onlineCount 在线人数 接口以字符串形式返回
 */
@Serializable
data class G79NetGame(
    @SerialName("item_id")
    val id: ULong,
    @SerialName("res_name")
    val name: String = "",
    @SerialName("brief")
    val brief: String = "",
    @SerialName("tag_names")
    val tagNames: List<String> = emptyList(),
    @SerialName("title_image_url")
    val titleImageUrl: String = "",
    @SerialName("pic_url_list")
    val pictureUrls: List<String> = emptyList(),
    @SerialName("stars")
    val stars: Float = 0f,
    @SerialName("online_num")
    val onlineCount: String = "0",
    @SerialName("sort_description")
    val sortDescription: String = "",
    @SerialName("running_status")
    val runningStatus: String = "",
    @SerialName("game_type")
    val gameType: String = "",
    @SerialName("developer_id")
    val developerId: Int = 0,
    @SerialName("total_play_num")
    val totalPlayCount: Long = 0,
    @SerialName("create_time")
    @Serializable(with = InstantLongSSerializer::class)
    val createTime: Instant
) : G79AuthEntity()