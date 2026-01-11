package dev.hbrown.contacts.contact.repository

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.domain.ContactId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ContactRepository {
    fun findById(id: ContactId): Contact?
    fun findAll(pageable: Pageable): Page<Contact>
    fun save(contact: Contact): Contact
    fun delete(contact: Contact)
    fun deleteById(id: ContactId)
    fun count(): Long
    fun searchByNameOrEmailOrMobile(query: String, pageable: Pageable): Page<Contact>
    fun existsById(id: ContactId): Boolean
}
