package dev.hbrown.contacts.contact.usecase

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.repository.ContactRepository
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class SearchContactsUseCase(
    private val contactRepository: ContactRepository
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(SearchContactsUseCase::class.java))

    suspend fun execute(query: String, pageable: Pageable): Page<Contact> = withContext(Dispatchers.IO) {
        log.debug("Searching contacts, query=[{}] page=[{}] size=[{}]", query, pageable.pageNumber, pageable.pageSize)
        if (query.isBlank()) {
            contactRepository.findAll(pageable)
        } else {
            contactRepository.searchByNameOrEmailOrMobile(query.trim(), pageable)
        }
    }
}
