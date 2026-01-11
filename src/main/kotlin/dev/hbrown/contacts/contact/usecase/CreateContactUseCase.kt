package dev.hbrown.contacts.contact.usecase

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.repository.ContactRepository
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

data class CreateContactCommand(
    val name: String,
    val mobileNumber: String,
    val email: String
)

@Service
class CreateContactUseCase(
    private val contactRepository: ContactRepository
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(CreateContactUseCase::class.java))

    suspend fun execute(command: CreateContactCommand): Contact = withContext(Dispatchers.IO) {
        log.debug("Creating contact, name=[{}] email=[{}]", command.name, command.email)
        val contact = Contact(
            name = command.name,
            mobileNumber = command.mobileNumber,
            email = command.email
        )
        contactRepository.save(contact)
    }
}
