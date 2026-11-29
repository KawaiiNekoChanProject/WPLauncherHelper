package net.nekocurit.x19.extensions

import net.nekocurit.x19.X19API
import net.nekocurit.mc.cookie.AbstractMCCookie

suspend fun X19API.login(cookie: AbstractMCCookie) = cookie
    .also { uniCookie(it) }
    .let { authentication(cookie, loginCookie(cookie)) }
    .toAccountAPI(client)