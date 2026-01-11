package dev.hbrown.contacts.contact.usecase

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.domain.ContactId
import dev.hbrown.contacts.contact.repository.ContactRepository
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class GetContactUseCase(
    private val contactRepository: ContactRepository
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(GetContactUseCase::class.java))

    suspend fun execute(id: ContactId): Contact = withContext(Dispatchers.IO) {
        log.debug("Getting contact, contactId=[{}]", id.id)
        contactRepository.findById(id) ?: throw ContactNotFoundException(id)
    }
}
