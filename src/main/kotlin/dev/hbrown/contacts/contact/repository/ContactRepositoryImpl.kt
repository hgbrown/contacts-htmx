package dev.hbrown.contacts.contact.repository

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.domain.ContactId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository

@Repository
class ContactRepositoryImpl(
    private val jpaRepository: ContactJpaRepository
) : ContactRepository {

    override fun findById(id: ContactId): Contact? {
        return jpaRepository.findById(id).orElse(null)
    }

    override fun findAll(pageable: Pageable): Page<Contact> {
        return jpaRepository.findAll(pageable)
    }

    override fun save(contact: Contact): Contact {
        return jpaRepository.save(contact)
    }

    override fun delete(contact: Contact) {
        jpaRepository.delete(contact)
    }

    override fun deleteById(id: ContactId) {
        jpaRepository.deleteById(id)
    }

    override fun count(): Long {
        return jpaRepository.count()
    }

    override fun searchByNameOrEmailOrMobile(query: String, pageable: Pageable): Page<Contact> {
        return jpaRepository.searchByNameOrEmailOrMobile(query, pageable)
    }

    override fun existsById(id: ContactId): Boolean {
        return jpaRepository.existsById(id)
    }
}
