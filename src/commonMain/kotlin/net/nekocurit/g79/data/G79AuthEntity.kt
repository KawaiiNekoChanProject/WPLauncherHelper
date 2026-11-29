package net.nekocurit.g79.data

import net.nekocurit.g79.G79UserAPI

abstract class G79AuthEntity: G79Entity() {
    lateinit var api: G79UserAPI
}
