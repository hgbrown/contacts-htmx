package dev.hbrown.contacts.contact.domain

import io.github.wimdeblauwe.jpearl.AbstractEntityId
import java.util.*

class ContactId(id: UUID = UUID.randomUUID()) : AbstractEntityId<UUID>(id) {
    companion object {
        fun fromString(value: String): ContactId = ContactId(UUID.fromString(value))
    }
}
