package net.nekocurit.g79.extensions

import net.nekocurit.g79.G79API
import net.nekocurit.mc.cookie.AbstractMCCookie

suspend fun G79API.login(cookie: AbstractMCCookie) = authentication(cookie).toAccountAPI(client)