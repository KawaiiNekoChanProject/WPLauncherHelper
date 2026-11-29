package net.nekocurit.g79.data

import net.nekocurit.g79.data.entity.G79AuthenticationEntity
import net.nekocurit.mc.MCSession

data class G79Session(
    override val id: ULong,
    override var token: String,
    var name: String = "",
) : MCSession(id, token) {
    constructor(entity: G79AuthenticationEntity) : this(entity.entityId, entity.token)
}