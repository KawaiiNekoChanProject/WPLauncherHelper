package net.nekocurit.g79.data.net_game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.nekocurit.g79.data.G79AuthEntity

/**
 * 网络游戏列表
 *
 * @param games 游戏列表
 * @param campaignId 活动标识
 * @param recommendSortMap 推荐排序  Map<分类, 按推荐顺序排列的游戏标识>
 */
@Serializable
data class G79NetGameList(
    @SerialName("res")
    val games: List<G79NetGame> = emptyList(),
    @SerialName("tag")
    val tag: Int = 0,
    @SerialName("campaign_id")
    val campaignId: Long = 0,
    @SerialName("recommend_sort_map")
    val recommendSortMap: Map<String, List<String>> = emptyMap()
) : G79AuthEntity()