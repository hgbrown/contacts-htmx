package dev.hbrown.contacts.contact.usecase

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.domain.ContactId
import dev.hbrown.contacts.contact.repository.ContactRepository
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

data class UpdateContactCommand(
    val id: ContactId,
    val name: String,
    val mobileNumber: String,
    val email: String
)

@Service
class UpdateContactUseCase(
    private val contactRepository: ContactRepository
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(UpdateContactUseCase::class.java))

    suspend fun execute(command: UpdateContactCommand): Contact = withContext(Dispatchers.IO) {
        log.debug("Updating contact, contactId=[{}]", command.id.id)
        val contact = contactRepository.findById(command.id) ?: throw ContactNotFoundException(command.id)
        contact.update(
            name = command.name,
            mobileNumber = command.mobileNumber,
            email = command.email
        )
        contactRepository.save(contact)
    }
}
