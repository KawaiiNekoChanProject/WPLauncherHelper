package net.nekocurit.g79.api

import io.ktor.client.call.*
import net.nekocurit.g79.G79UserAPI
import net.nekocurit.g79.data.ResponseG79Base
import net.nekocurit.g79.data.net_game.G79NetGameAddress
import net.nekocurit.g79.data.net_game.G79NetGameList
import net.nekocurit.mc.response.ResponseBase.Companion.throwOnNotOk

/**
 * 获取网络游戏列表
 */
suspend fun G79UserAPI.getAvailableNetGames() = postWithAuth("/pe-game/query/get-list-v4")
    .body<ResponseG79Base>()
    .throwOnNotOk()
    .decode<G79NetGameList>(this)

/**
 * 获取网络游戏进服地址
 *
 * @param itemId 游戏标识
 */
suspend fun G79UserAPI.getNetGameServerAddress(itemId: ULong) = postWithAuth(
    path = "/pe-game/query/get-server-address",
    body = """{"item_id":"$itemId"}"""
)
    .body<ResponseG79Base>()
    .throwOnNotOk()
    .decode<G79NetGameAddress>(this)