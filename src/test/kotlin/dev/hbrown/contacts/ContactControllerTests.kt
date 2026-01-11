package dev.hbrown.contacts

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import dev.hbrown.contacts.contact.repository.ContactJpaRepository
import org.junit.jupiter.api.*
import org.junit.jupiter.api.TestInstance.Lifecycle
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
@TestInstance(Lifecycle.PER_CLASS)
class ContactControllerTests(
    @Autowired val restTestClient: RestTestClient,
    @Autowired val testDataHelper: TestDataHelper,
    @Autowired val contactJpaRepository: ContactJpaRepository
) {

    @BeforeAll
    fun setup() {
        println(">> Setup ContactControllerTests")
    }

    @BeforeEach
    fun resetData() {
        testDataHelper.clearAllData()
        testDataHelper.insertTestData()
    }

    @Nested
    inner class ListContactsTests {

        @Test
        fun `should return contact list page`() {
            val body = restTestClient.get().uri("/contacts")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Contact List")
            assertThat(body).contains("Alice Anderson")
            assertThat(body).contains("Bob Brown")
        }

        @Test
        fun `should return contact list fragment for htmx request`() {
            val body = restTestClient.get().uri("/contacts")
                .header("HX-Request", "true")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Alice Anderson")
            assertThat(body).doesNotContain("<!DOCTYPE html>")
        }

        @Test
        fun `should support pagination`() {
            val body = restTestClient.get().uri("/contacts?page=0&size=2")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Showing 1 to 2 of 5 contacts")
        }
    }

    @Nested
    inner class SearchContactsTests {

        @Test
        fun `should search contacts by name and show found message`() {
            val body = restTestClient.get().uri("/contacts/search?q=alice")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Alice Anderson")
            assertThat(body).doesNotContain("Bob Brown")
            assertThat(body).contains("Found 1 contacts matching your search")
            assertThat(body).doesNotContain("Showing")
        }

        @Test
        fun `should search contacts by email and show found message`() {
            val body = restTestClient.get().uri("/contacts/search?q=bob@test.com")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Bob Brown")
            assertThat(body).doesNotContain("Alice Anderson")
            assertThat(body).contains("Found 1 contacts matching your search")
            assertThat(body).doesNotContain("Showing")
        }

        @Test
        fun `should return all contacts for empty search`() {
            val body = restTestClient.get().uri("/contacts/search?q=")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Alice Anderson")
            assertThat(body).contains("Bob Brown")
        }
    }

    @Nested
    inner class CreateContactTests {

        @Test
        fun `should show new contact form`() {
            val body = restTestClient.get().uri("/contacts/new")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("New Contact")
            assertThat(body).contains("name")
            assertThat(body).contains("mobileNumber")
            assertThat(body).contains("email")
        }

        @Test
        fun `should create new contact`() {
            val initialCount = contactJpaRepository.count()

            val body = restTestClient.post().uri("/contacts")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("name=New Person&mobileNumber=+1999888777&email=new@test.com")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Contact List")
            assertThat(contactJpaRepository.count()).isEqualTo(initialCount + 1)
        }

        @Test
        fun `should show validation errors for invalid contact`() {
            val body = restTestClient.post().uri("/contacts")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("name=&mobileNumber=&email=invalid-email")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("is-invalid")
        }
    }

    @Nested
    inner class UpdateContactTests {

        @Test
        fun `should show edit contact form`() {
            val contacts = testDataHelper.insertTestData()
            val contact = contacts.first()

            val body = restTestClient.get().uri("/contacts/${contact.id.id}/edit")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Edit Contact")
            assertThat(body).contains(contact.name)
            assertThat(body).contains(contact.email)
        }

        @Test
        fun `should update contact`() {
            val contacts = testDataHelper.insertTestData()
            val contact = contacts.first()

            val body = restTestClient.put().uri("/contacts/${contact.id.id}")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("name=Updated Name&mobileNumber=+1111222333&email=updated@test.com")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("Contact List")

            val updatedContact = contactJpaRepository.findById(contact.id).get()
            assertThat(updatedContact.name).isEqualTo("Updated Name")
            assertThat(updatedContact.email).isEqualTo("updated@test.com")
        }
    }

    @Nested
    inner class DeleteContactTests {

        @Test
        fun `should delete contact`() {
            val contacts = testDataHelper.insertTestData()
            val contact = contacts.first()
            val initialCount = contactJpaRepository.count()

            restTestClient.delete().uri("/contacts/${contact.id.id}")
                .exchange()
                .expectStatus().isOk

            assertThat(contactJpaRepository.count()).isEqualTo(initialCount - 1)
            assertThat(contactJpaRepository.existsById(contact.id)).isEqualTo(false)
        }
    }

    @AfterAll
    fun teardown() {
        println(">> Tear down ContactControllerTests")
    }
}
