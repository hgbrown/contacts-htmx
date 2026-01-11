package dev.hbrown.contacts.contact.web

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class ContactFormRequest(
    @field:NotBlank(message = "Name is required")
    val name: String = "",

    @field:NotBlank(message = "Mobile number is required")
    @field:Pattern(regexp = "^[+]?[0-9\\s\\-()]+$", message = "Invalid mobile number format")
    val mobileNumber: String = "",

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String = ""
)
