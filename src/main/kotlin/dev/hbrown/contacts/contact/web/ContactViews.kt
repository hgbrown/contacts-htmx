package dev.hbrown.contacts.contact.web

import dev.hbrown.contacts.contact.domain.Contact
import dev.hbrown.contacts.infrastructure.html.*
import kotlinx.html.*
import kotlinx.html.stream.createHTML
import org.springframework.data.domain.Page

object ContactViews {

    fun contactListPage(contacts: Page<Contact>, searchQuery: String = ""): String {
        return HtmlRenderer.render {
            layout("Contacts") {
                contactListContent(contacts, searchQuery)
            }
        }
    }

    fun contactListFragment(contacts: Page<Contact>, searchQuery: String = ""): String {
        return createHTML().main {
            id = "main-content"
            contactListContent(contacts, searchQuery)
        }
    }

    private fun MAIN.contactListContent(contacts: Page<Contact>, searchQuery: String) {
        div(classes = "d-flex justify-content-between align-items-center mb-4") {
            h1 { +"Contact List" }
            a(classes = "btn btn-primary", href = "/contacts/new") {
                htmxAttributes(hxGet = "/contacts/new", hxTarget = "#main-content", hxPushUrl = "/contacts/new")
                +"Add Contact"
            }
        }

        div(classes = "mb-4") {
            div(classes = "input-group") {
                span(classes = "input-group-text") {
                    i(classes = "bi bi-search") { +"🔍" }
                }
                input(type = InputType.text, classes = "form-control") {
                    id = "search-input"
                    name = "q"
                    placeholder = "Search contacts..."
                    value = searchQuery
                    htmxAttributes(
                        hxGet = "/contacts/search",
                        hxTarget = "#contacts-results",
                        hxSwap = "innerHTML",
                        hxTrigger = "input changed delay:300ms, search",
                        hxIndicator = "#search-indicator"
                    )
                }
                button(type = ButtonType.button, classes = "btn btn-outline-secondary") {
                    id = "clear-search"
                    htmxAttributes(
                        hxGet = "/contacts",
                        hxTarget = "#main-content",
                        hxPushUrl = "/contacts"
                    )
                    +"Clear"
                }
                span(classes = "input-group-text htmx-indicator") {
                    id = "search-indicator"
                    +"Loading..."
                }
            }
        }

        div {
            id = "contacts-results"
            div(classes = "table-responsive") {
                table(classes = "table table-striped table-hover") {
                    thead {
                        tr {
                            th { +"Name" }
                            th { +"Mobile" }
                            th { +"Email" }
                            th(classes = "text-end") { +"Actions" }
                        }
                    }
                    tbody {
                        id = "contacts-table-body"
                        contactTableRows(contacts)
                    }
                }
            }

            paginationControls(contacts, searchQuery)
        }
    }

    fun contactResultsFragment(contacts: Page<Contact>, searchQuery: String = ""): String {
        return createHTML().div {
            id = "contacts-results"
            div(classes = "table-responsive") {
                table(classes = "table table-striped table-hover") {
                    thead {
                        tr {
                            th { +"Name" }
                            th { +"Mobile" }
                            th { +"Email" }
                            th(classes = "text-end") { +"Actions" }
                        }
                    }
                    tbody {
                        id = "contacts-table-body"
                        contactTableRows(contacts)
                    }
                }
            }
            paginationControls(contacts, searchQuery)
        }.removePrefix("<div id=\"contacts-results\">").removeSuffix("</div>")
    }

    fun contactTableRowsFragment(contacts: Page<Contact>): String {
        return createHTML().tbody {
            id = "contacts-table-body"
            contactTableRows(contacts)
        }.removePrefix("<tbody id=\"contacts-table-body\">").removeSuffix("</tbody>")
    }

    private fun TBODY.contactTableRows(contacts: Page<Contact>) {
        if (contacts.isEmpty) {
            tr {
                td {
                    colSpan = "4"
                    classes = setOf("text-center", "text-muted", "py-4")
                    +"No contacts found"
                }
            }
        } else {
            contacts.content.forEach { contact ->
                tr {
                    id = "contact-row-${contact.id.id}"
                    td { +contact.name }
                    td { +contact.mobileNumber }
                    td { +contact.email }
                    td(classes = "text-end") {
                        div(classes = "btn-group btn-group-sm") {
                            a(classes = "btn btn-outline-primary", href = "/contacts/${contact.id.id}/edit") {
                                htmxAttributes(
                                    hxGet = "/contacts/${contact.id.id}/edit",
                                    hxTarget = "#main-content",
                                    hxPushUrl = "/contacts/${contact.id.id}/edit"
                                )
                                +"Edit"
                            }
                            button(classes = "btn btn-outline-danger") {
                                htmxAttributes(
                                    hxDelete = "/contacts/${contact.id.id}",
                                    hxTarget = "#contact-row-${contact.id.id}",
                                    hxSwap = "outerHTML swap:0.5s",
                                    hxConfirm = "Are you sure you want to delete ${contact.name}?"
                                )
                                +"Delete"
                            }
                        }
                    }
                }
            }
        }
    }

    private fun FlowContent.paginationControls(contacts: Page<Contact>, searchQuery: String) {
        if (searchQuery.isNotBlank()) {
            p(classes = "text-center text-muted") {
                +"Found ${contacts.totalElements} contacts matching your search"
            }
            return
        }

        if (contacts.totalPages <= 1) return

        val queryParam = if (searchQuery.isNotBlank()) "&q=$searchQuery" else ""

        nav {
            attributes["aria-label"] = "Contact pagination"
            ul(classes = "pagination justify-content-center") {
                li(classes = "page-item${if (contacts.isFirst) " disabled" else ""}") {
                    a(classes = "page-link", href = "/contacts?page=${contacts.number - 1}$queryParam") {
                        if (!contacts.isFirst) {
                            htmxAttributes(
                                hxGet = "/contacts?page=${contacts.number - 1}$queryParam",
                                hxTarget = "#main-content",
                                hxPushUrl = "/contacts?page=${contacts.number - 1}$queryParam"
                            )
                        }
                        +"Previous"
                    }
                }

                val startPage = maxOf(0, contacts.number - 2)
                val endPage = minOf(contacts.totalPages - 1, contacts.number + 2)

                for (i in startPage..endPage) {
                    li(classes = "page-item${if (i == contacts.number) " active" else ""}") {
                        a(classes = "page-link", href = "/contacts?page=$i$queryParam") {
                            if (i != contacts.number) {
                                htmxAttributes(
                                    hxGet = "/contacts?page=$i$queryParam",
                                    hxTarget = "#main-content",
                                    hxPushUrl = "/contacts?page=$i$queryParam"
                                )
                            }
                            +"${i + 1}"
                        }
                    }
                }

                li(classes = "page-item${if (contacts.isLast) " disabled" else ""}") {
                    a(classes = "page-link", href = "/contacts?page=${contacts.number + 1}$queryParam") {
                        if (!contacts.isLast) {
                            htmxAttributes(
                                hxGet = "/contacts?page=${contacts.number + 1}$queryParam",
                                hxTarget = "#main-content",
                                hxPushUrl = "/contacts?page=${contacts.number + 1}$queryParam"
                            )
                        }
                        +"Next"
                    }
                }
            }
        }

        p(classes = "text-center text-muted") {
            +"Showing ${contacts.number * contacts.size + 1} to ${minOf((contacts.number + 1) * contacts.size, contacts.totalElements.toInt())} of ${contacts.totalElements} contacts"
        }
    }

    fun contactFormPage(contact: Contact? = null, errors: Map<String, String> = emptyMap()): String {
        val isEdit = contact != null
        val title = if (isEdit) "Edit Contact" else "New Contact"

        return HtmlRenderer.render {
            layout(title) {
                contactFormContent(contact, errors)
            }
        }
    }

    fun contactFormFragment(contact: Contact? = null, errors: Map<String, String> = emptyMap()): String {
        return createHTML().main {
            id = "main-content"
            contactFormContent(contact, errors)
        }
    }

    private fun MAIN.contactFormContent(contact: Contact?, errors: Map<String, String>) {
        val isEdit = contact != null
        val title = if (isEdit) "Edit Contact" else "New Contact"
        val action = if (isEdit) "/contacts/${contact?.id?.id}" else "/contacts"

        h1(classes = "mb-4") { +title }

        form(classes = "needs-validation") {
            if (isEdit) {
                htmxAttributes(hxPut = action, hxTarget = "#main-content", hxSwap = "innerHTML")
            } else {
                htmxAttributes(hxPost = action, hxTarget = "#main-content", hxSwap = "innerHTML")
            }

            div(classes = "mb-3") {
                label(classes = "form-label") {
                    htmlFor = "name"
                    +"Name"
                }
                input(type = InputType.text, classes = "form-control${if (errors.containsKey("name")) " is-invalid" else ""}") {
                    id = "name"
                    name = "name"
                    value = contact?.name ?: ""
                    required = true
                    placeholder = "Enter name"
                }
                errors["name"]?.let {
                    div(classes = "invalid-feedback") { +it }
                }
            }

            div(classes = "mb-3") {
                label(classes = "form-label") {
                    htmlFor = "mobileNumber"
                    +"Mobile Number"
                }
                input(type = InputType.tel, classes = "form-control${if (errors.containsKey("mobileNumber")) " is-invalid" else ""}") {
                    id = "mobileNumber"
                    name = "mobileNumber"
                    value = contact?.mobileNumber ?: ""
                    required = true
                    placeholder = "Enter mobile number"
                }
                errors["mobileNumber"]?.let {
                    div(classes = "invalid-feedback") { +it }
                }
            }

            div(classes = "mb-3") {
                label(classes = "form-label") {
                    htmlFor = "email"
                    +"Email"
                }
                input(type = InputType.email, classes = "form-control${if (errors.containsKey("email")) " is-invalid" else ""}") {
                    id = "email"
                    name = "email"
                    value = contact?.email ?: ""
                    required = true
                    placeholder = "Enter email"
                }
                errors["email"]?.let {
                    div(classes = "invalid-feedback") { +it }
                }
            }

            div(classes = "d-flex gap-2") {
                button(type = ButtonType.submit, classes = "btn btn-primary") {
                    +if (isEdit) "Update Contact" else "Create Contact"
                }
                a(classes = "btn btn-secondary", href = "/contacts") {
                    htmxAttributes(hxGet = "/contacts", hxTarget = "#main-content", hxPushUrl = "/contacts")
                    +"Cancel"
                }
            }
        }
    }
}
