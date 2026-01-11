package dev.hbrown.contacts.contact.usecase

import dev.hbrown.contacts.contact.domain.ContactId

class ContactNotFoundException(val contactId: ContactId) : RuntimeException("Contact not found, contactId=[${contactId.id}]")
