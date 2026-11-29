package net.nekocurit.g79.api

import io.ktor.client.call.*
import net.nekocurit.g79.G79UserAPI
import net.nekocurit.g79.data.ResponseG79Base
import net.nekocurit.g79.data.entity.G79UserDetail
import net.nekocurit.mc.response.ResponseBase.Companion.throwOnNotOk

/**
 * 获取自身信息
 */
suspend fun G79UserAPI.getUserDetail() = postWithAuth("/pe-user-detail/get")
    .body<ResponseG79Base>()
    .throwOnNotOk()
    .decode<G79UserDetail>(this) { session.name = name }