package dev.hbrown.contacts.contact.web

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.contact.domain.ContactId
import dev.hbrown.contacts.contact.usecase.*
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/contacts")
class ContactController(
    private val listContactsUseCase: ListContactsUseCase,
    private val searchContactsUseCase: SearchContactsUseCase,
    private val getContactUseCase: GetContactUseCase,
    private val createContactUseCase: CreateContactUseCase,
    private val updateContactUseCase: UpdateContactUseCase,
    private val deleteContactUseCase: DeleteContactUseCase
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(ContactController::class.java))

    @GetMapping(produces = [MediaType.TEXT_HTML_VALUE])
    suspend fun listContacts(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "") q: String,
        @RequestHeader("HX-Request", required = false) htmxRequest: String?
    ): String {
        log.debug("Listing contacts, page=[{}] size=[{}] q=[{}]", page, size, q)
        val pageable = PageRequest.of(page, size, Sort.by("name").ascending())
        val contacts = if (q.isBlank()) {
            listContactsUseCase.execute(pageable)
        } else {
            searchContactsUseCase.execute(q, pageable)
        }

        return if (htmxRequest != null) {
            ContactViews.contactListFragment(contacts, q)
        } else {
            ContactViews.contactListPage(contacts, q)
        }
    }

    @GetMapping("/search", produces = [MediaType.TEXT_HTML_VALUE])
    suspend fun searchContacts(
        @RequestParam(defaultValue = "") q: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): String {
        log.debug("Searching contacts, q=[{}] page=[{}] size=[{}]", q, page, size)
        val pageable = PageRequest.of(page, size, Sort.by("name").ascending())
        val contacts = searchContactsUseCase.execute(q, pageable)
        return ContactViews.contactResultsFragment(contacts, q)
    }

    @GetMapping("/new", produces = [MediaType.TEXT_HTML_VALUE])
    suspend fun newContactForm(
        @RequestHeader("HX-Request", required = false) htmxRequest: String?
    ): String {
        log.debug("Showing new contact form")
        return if (htmxRequest != null) {
            ContactViews.contactFormFragment()
        } else {
            ContactViews.contactFormPage()
        }
    }

    @GetMapping("/{id}/edit", produces = [MediaType.TEXT_HTML_VALUE])
    suspend fun editContactForm(
        @PathVariable id: String,
        @RequestHeader("HX-Request", required = false) htmxRequest: String?
    ): String {
        log.debug("Showing edit contact form, contactId=[{}]", id)
        val contact = getContactUseCase.execute(ContactId.fromString(id))
        return if (htmxRequest != null) {
            ContactViews.contactFormFragment(contact)
        } else {
            ContactViews.contactFormPage(contact)
        }
    }

    @PostMapping(produces = [MediaType.TEXT_HTML_VALUE])
    suspend fun createContact(
        @Valid @ModelAttribute request: ContactFormRequest,
        bindingResult: BindingResult,
        @RequestHeader("HX-Request", required = false) htmxRequest: String?
    ): String {
        log.debug("Creating contact, name=[{}] email=[{}]", request.name, request.email)

        if (bindingResult.hasErrors()) {
            val errors = bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Invalid value") }
            val tempContact = Contact(name = request.name, mobileNumber = request.mobileNumber, email = request.email)
            return if (htmxRequest != null) {
                ContactViews.contactFormFragment(tempContact, errors)
            } else {
                ContactViews.contactFormPage(tempContact, errors)
            }
        }

        createContactUseCase.execute(
            CreateContactCommand(
                name = request.name,
                mobileNumber = request.mobileNumber,
                email = request.email
            )
        )

        val pageable = PageRequest.of(0, 10, Sort.by("name").ascending())
        val contacts = listContactsUseCase.execute(pageable)
        return if (htmxRequest != null) {
            ContactViews.contactListFragment(contacts)
        } else {
            ContactViews.contactListPage(contacts)
        }
    }

    @PutMapping("/{id}", produces = [MediaType.TEXT_HTML_VALUE])
    suspend fun updateContact(
        @PathVariable id: String,
        @Valid @ModelAttribute request: ContactFormRequest,
        bindingResult: BindingResult,
        @RequestHeader("HX-Request", required = false) htmxRequest: String?
    ): String {
        log.debug("Updating contact, contactId=[{}]", id)
        val contactId = ContactId.fromString(id)

        if (bindingResult.hasErrors()) {
            val errors = bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Invalid value") }
            val existingContact = getContactUseCase.execute(contactId)
            val tempContact = Contact(
                id = existingContact.id,
                name = request.name,
                mobileNumber = request.mobileNumber,
                email = request.email
            )
            return if (htmxRequest != null) {
                ContactViews.contactFormFragment(tempContact, errors)
            } else {
                ContactViews.contactFormPage(tempContact, errors)
            }
        }

        updateContactUseCase.execute(
            UpdateContactCommand(
                id = contactId,
                name = request.name,
                mobileNumber = request.mobileNumber,
                email = request.email
            )
        )

        val pageable = PageRequest.of(0, 10, Sort.by("name").ascending())
        val contacts = listContactsUseCase.execute(pageable)
        return if (htmxRequest != null) {
            ContactViews.contactListFragment(contacts)
        } else {
            ContactViews.contactListPage(contacts)
        }
    }

    @DeleteMapping("/{id}", produces = [MediaType.TEXT_HTML_VALUE])
    suspend fun deleteContact(@PathVariable id: String): ResponseEntity<String> {
        log.debug("Deleting contact, contactId=[{}]", id)
        deleteContactUseCase.execute(ContactId.fromString(id))
        return ResponseEntity.ok("")
    }
}
