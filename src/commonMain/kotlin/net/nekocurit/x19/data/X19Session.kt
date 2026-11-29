package net.nekocurit.x19.data

import net.nekocurit.mc.MCSession
import net.nekocurit.x19.data.entity.X19AuthenticationEntity

data class X19Session(
    override val id: ULong,
    override var token: String,
    var name: String = ""
): MCSession(id, token) {
    constructor(entity: X19AuthenticationEntity): this(entity.entityId, entity.token)
    fun update(entity: X19AuthenticationEntity) {
        require(entity.entityId == id) { "Entity ID mismatch." }
        token = entity.token
    }
}