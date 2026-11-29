package net.nekocurit.g79.data

import net.nekocurit.g79.data.entity.G79AuthenticationEntity

data class G79Session(
    val id: ULong,
    val token: String
) {
    constructor(entity: G79AuthenticationEntity) : this(entity.entityId, entity.token)
}