package dev.hbrown.contacts.contact.usecase

import dev.hbrown.contacts.contact.domain.ContactId
import dev.hbrown.contacts.contact.repository.ContactRepository
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class DeleteContactUseCase(
    private val contactRepository: ContactRepository
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(DeleteContactUseCase::class.java))

    suspend fun execute(id: ContactId) = withContext(Dispatchers.IO) {
        log.debug("Deleting contact, contactId=[{}]", id.id)
        if (!contactRepository.existsById(id)) {
            throw ContactNotFoundException(id)
        }
        contactRepository.deleteById(id)
    }
}
