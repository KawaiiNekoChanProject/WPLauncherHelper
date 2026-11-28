package net.nekocurit.x19.extensions

import net.nekocurit.x19.WPFLauncherAPI
import net.nekocurit.mc.cookie.AbstractMCCookie

suspend fun WPFLauncherAPI.login(cookie: AbstractMCCookie) = cookie
    .also { uniCookie(it) }
    .let { authentication(cookie, loginCookie(cookie)) }
    .toAccountAPI(client)