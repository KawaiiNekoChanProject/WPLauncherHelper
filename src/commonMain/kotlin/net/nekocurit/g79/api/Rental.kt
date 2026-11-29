package net.nekocurit.g79.api

import io.ktor.client.call.*
import net.nekocurit.g79.G79UserAPI
import net.nekocurit.g79.data.ResponseG79Base
import net.nekocurit.g79.data.ResponseG79BaseMulti
import net.nekocurit.g79.data.rental_server.G79RentalServer
import net.nekocurit.mc.response.ResponseBase.Companion.throwOnNotOk
import net.nekocurit.mc.response.ResponseBaseMulti.Companion.throwOnNotOk

/**
 * 按排序获取租赁服列表
 *
 * @param sortType 排序类型
 * @param orderType 排序方向
 * @param offset 起始偏移
 */
suspend fun G79UserAPI.getRentalServersBySortType(
    sortType: Int = 0,
    orderType: Int = 0,
    offset: Int = 0,
) = postWithAuth(
    path = "/rental-server/query/available-by-sort-type",
    body = """{"sort_type":$sortType,"order_type":$orderType,"offset":$offset}"""
)
    .body<ResponseG79BaseMulti>()
    .throwOnNotOk()
    .decode<G79RentalServer>(this)

/**
 * 搜索公开租赁服
 *
 * @param key 关键词 可直接填写服务器号
 * @param sortType 排序类型
 * @param offset 起始偏移
 */
suspend fun G79UserAPI.searchRentalServers(
    key: String,
    sortType: Int = 0,
    offset: Int = 0,
) = postWithAuth(
    path = "/rental-server/query/available-public-server",
    body = """{"offset":$offset,"sort_type":$sortType,"world_name_key":"$key"}"""
)
    .body<ResponseG79BaseMulti>()
    .throwOnNotOk()
    .decode<G79RentalServer>(this)

/**
 * 获取租赁服详细信息
 *
 * @param serverId 服务器内部标识 并非服务器号
 */
suspend fun G79UserAPI.getRentalServerDetails(serverId: ULong) = postWithAuth(
    path = "/rental-server-details/get",
    body = """{"server_id":"$serverId"}"""
)
    .body<ResponseG79Base>()
    .throwOnNotOk()
    .decode<G79RentalServer>(this)