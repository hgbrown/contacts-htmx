package dev.hbrown.contacts.home

import dev.hbrown.contacts.infrastructure.actuator.KEY_BUILD_VERSION
import dev.hbrown.contacts.infrastructure.actuator.VersionEndpoint
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ResponseBody
import java.time.Instant

@Controller
class HomeController(
    private val versionEndpoint: VersionEndpoint,
) {
    private val log = CoroutineLogger(LoggerFactory.getLogger(HomeController::class.java))

    @GetMapping("/")
    suspend fun home(): String {
        log.debug("Redirecting to contacts, time=[{}]", Instant.now())
        return "redirect:/contacts"
    }

    @GetMapping(
        path = ["/version"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseBody
    suspend fun version(): Map<String, Any> {
        log.debug("Request to version endpoint, time=[{}]", Instant.now())
        return versionEndpoint.version().filterNot { it.key == KEY_BUILD_VERSION }
    }

    @GetMapping(
        path = ["/health"],
        produces = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseBody
    suspend fun health(): Map<String, String> {
        log.debug("Request to health endpoint, time=[{}]", Instant.now())
        return mapOf("status" to "UP")
    }
}
