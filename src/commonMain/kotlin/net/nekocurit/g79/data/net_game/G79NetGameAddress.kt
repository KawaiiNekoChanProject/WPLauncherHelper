package net.nekocurit.g79.data.net_game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.nekocurit.g79.data.G79AuthEntity

/**
 * 网络游戏连接信息
 *
 * @param host 服务器地址
 * @param port 服务器端口
 * @param needUpgrade 是否需要更新
 * @param ispEnable 是否启用运营商加速
 * @param hasMall 是否有商城
 */
@Serializable
data class G79NetGameAddress(
    @SerialName("host")
    val host: String,
    @SerialName("ip")
    val ip: String = "",
    @SerialName("port")
    val port: Int,
    @SerialName("need_upgrade")
    val needUpgrade: Int = 0,
    @SerialName("isp_enable")
    val ispEnable: Boolean = false,
    @SerialName("b_has_mall")
    val hasMall: Int = 0,
) : G79AuthEntity() {
    val address
        get() = "$host:$port"
}