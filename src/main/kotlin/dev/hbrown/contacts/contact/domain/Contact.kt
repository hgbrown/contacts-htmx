package dev.hbrown.contacts.contact.domain

import io.github.wimdeblauwe.jpearl.AbstractEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "contacts")
class Contact(
    id: ContactId = ContactId(),

    @Column(nullable = false)
    var name: String,

    @Column(name = "mobile_number", nullable = false)
    var mobileNumber: String,

    @Column(nullable = false)
    var email: String,
) : AbstractEntity<ContactId>(id) {

    fun update(name: String, mobileNumber: String, email: String) {
        this.name = name
        this.mobileNumber = mobileNumber
        this.email = email
    }

    override fun toString(): String = "Contact(id=$id, name='$name', mobileNumber='$mobileNumber', email='$email')"
}
