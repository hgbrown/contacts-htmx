package dev.hbrown.contacts.infrastructure.persistence

import dev.hbrown.contacts.LOG_CONFIG_PREFIX
import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.repository.ContactRepository
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class DataInitializer(
    private val contactRepository: ContactRepository
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(DataInitializer::class.java))

    @EventListener(ApplicationReadyEvent::class)
    fun onApplicationReady() {
        val count = contactRepository.count()
        log.logger.info("$LOG_CONFIG_PREFIX Checking database, contactCount=[$count]")

        if (count == 0L) {
            log.logger.info("$LOG_CONFIG_PREFIX Database empty, loading initial data")
            loadInitialData()
        }
    }

    private fun loadInitialData() {
        val contacts = generateContacts()
        contacts.forEach { contactRepository.save(it) }
        log.logger.info("$LOG_CONFIG_PREFIX Loaded initial contacts, count=[${contacts.size}]")
    }

    private fun generateContacts(): List<Contact> {
        val firstNames = listOf(
            "Alice", "Bob", "Charlie", "Diana", "Edward", "Fiona", "George", "Hannah",
            "Ivan", "Julia", "Kevin", "Laura", "Michael", "Nina", "Oscar", "Patricia",
            "Quentin", "Rachel", "Steven", "Tina", "Ulrich", "Victoria", "William", "Xena",
            "Yuri", "Zoe", "Adam", "Bella", "Carlos", "Deborah", "Eric", "Frances",
            "Gary", "Helen", "Isaac", "Janet", "Kyle", "Linda", "Marcus", "Nancy",
            "Oliver", "Pamela", "Raphael", "Sandra", "Thomas", "Uma", "Vincent", "Wendy",
            "Xavier", "Yvonne"
        )

        val lastNames = listOf(
            "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis",
            "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson",
            "Thomas", "Taylor", "Moore", "Jackson", "Martin", "Lee", "Perez", "Thompson",
            "White", "Harris", "Sanchez", "Clark", "Ramirez", "Lewis", "Robinson", "Walker",
            "Young", "Allen", "King", "Wright", "Scott", "Torres", "Nguyen", "Hill",
            "Flores", "Green", "Adams", "Nelson", "Baker", "Hall", "Rivera", "Campbell",
            "Mitchell", "Carter"
        )

        val domains = listOf("gmail.com", "yahoo.com", "outlook.com", "proton.me", "company.com")

        return (1..100).map { index ->
            val firstName = firstNames[index % firstNames.size]
            val lastName = lastNames[(index * 7) % lastNames.size]
            val domain = domains[index % domains.size]

            Contact(
                name = "$firstName $lastName",
                mobileNumber = "+1${(200 + index % 800).toString().padStart(3, '0')}${(1000000 + index * 1234).toString().takeLast(7)}",
                email = "${firstName.lowercase()}.${lastName.lowercase()}$index@$domain"
            )
        }
    }
}
