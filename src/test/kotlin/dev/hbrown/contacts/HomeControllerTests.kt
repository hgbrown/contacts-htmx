package dev.hbrown.contacts

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.doesNotContain
import org.junit.jupiter.api.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HomeControllerTests(
    @Autowired val restTestClient: RestTestClient,
    @Autowired val testDataHelper: TestDataHelper,
) {

    @BeforeAll
    fun setup() {
        println(">> Setup HomeControllerTests")
    }

    @BeforeEach
    fun resetData() {
        testDataHelper.clearAllData()
        testDataHelper.insertTestData()
    }

    @Nested
    inner class VersionEndpointTests {

        @Test
        fun `should not contain build-version in version endpoint response`() {
            val body = restTestClient.get().uri("/version")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).doesNotContain("build-version")
        }

        @Test
        fun `should contain build-time in version endpoint response`() {
            val body = restTestClient.get().uri("/version")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("build-time")
        }
    }

    @Nested
    inner class HealthEndpointTests {

        @Test
        fun `should return UP status from health endpoint`() {
            val body = restTestClient.get().uri("/health")
                .exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult()
                .responseBody!!

            assertThat(body).contains("UP")
        }
    }

    @Nested
    inner class HomeRedirectTests {

        @Test
        fun `should redirect root to contacts`() {
            restTestClient.get().uri("/")
                .exchange()
                .expectStatus().is3xxRedirection

                .expectHeader().valueMatches("Location", ".*/contacts$")
        }
    }

    @AfterAll
    fun teardown() {
        println(">> Tear down HomeControllerTests")
    }
}
