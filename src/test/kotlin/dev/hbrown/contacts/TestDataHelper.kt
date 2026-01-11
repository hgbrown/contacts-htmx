package dev.hbrown.contacts

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.repository.ContactJpaRepository
import org.springframework.stereotype.Component

@Component
class TestDataHelper(
    private val contactJpaRepository: ContactJpaRepository
) {
    fun clearAllData() {
        contactJpaRepository.deleteAll()
    }

    fun insertTestData(): List<Contact> {
        val contacts = listOf(
            Contact(name = "Alice Anderson", mobileNumber = "+1234567890", email = "alice@test.com"),
            Contact(name = "Bob Brown", mobileNumber = "+1234567891", email = "bob@test.com"),
            Contact(name = "Charlie Clark", mobileNumber = "+1234567892", email = "charlie@test.com"),
            Contact(name = "Diana Davis", mobileNumber = "+1234567893", email = "diana@test.com"),
            Contact(name = "Edward Evans", mobileNumber = "+1234567894", email = "edward@test.com")
        )
        return contacts.map { contactJpaRepository.save(it) }
    }

    fun createContact(name: String, mobileNumber: String, email: String): Contact {
        return contactJpaRepository.save(Contact(name = name, mobileNumber = mobileNumber, email = email))
    }
}
