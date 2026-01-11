package dev.hbrown.contacts.contact.repository

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.domain.ContactId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ContactJpaRepository : JpaRepository<Contact, ContactId> {

    @Query("""
        SELECT c FROM Contact c 
        WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(c.email) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(c.mobileNumber) LIKE LOWER(CONCAT('%', :query, '%'))
    """)
    fun searchByNameOrEmailOrMobile(@Param("query") query: String, pageable: Pageable): Page<Contact>
}
