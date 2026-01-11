package dev.hbrown.contacts.infrastructure.actuator

import org.springframework.boot.actuate.endpoint.annotation.Endpoint
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation
import org.springframework.boot.info.BuildProperties
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component

@Component
@Endpoint(id = "version")
class VersionEndpoint(
    private val buildProperties: BuildProperties,
    private val environment: Environment,
) {

    @ReadOperation
    fun version(): Map<String, Any> {
        return mapOf(
            KEY_BUILD_VERSION to buildVersion(),
            "build-time" to buildTime(),
            "build-name" to buildName(),
            "active-profiles" to environment.activeProfiles
        )
    }

    private fun buildVersion(): String = buildProperties.version ?: UNKNOWN
    private fun buildTime(): String = buildProperties.time?.toString() ?: UNKNOWN
    private fun buildName(): String = buildProperties.name ?: UNKNOWN
}

const val UNKNOWN = "unknown"
const val KEY_BUILD_VERSION = "build-version"
