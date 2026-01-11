package dev.hbrown.contacts.contact.domain

import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import java.util.*

@Converter(autoApply = true)
class ContactIdConverter : AttributeConverter<ContactId, String> {

    override fun convertToDatabaseColumn(attribute: ContactId?): String? {
        return attribute?.id?.toString()
    }

    override fun convertToEntityAttribute(dbData: String?): ContactId? {
        return dbData?.let { ContactId(UUID.fromString(it)) }
    }
}
