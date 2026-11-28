package net.nekocurit.x19.extensions

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import net.nekocurit.utils.nextString
import net.nekocurit.mc.cookie.AbstractMCCookie
import kotlin.random.Random

fun AbstractMCCookie.toCookieWithUni() = JsonObject(toCookie() + ("client_login_sn" to JsonPrimitive(Random.nextString(16))))