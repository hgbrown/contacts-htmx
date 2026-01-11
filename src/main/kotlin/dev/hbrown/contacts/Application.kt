package dev.hbrown.contacts

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

const val LOG_CONFIG_PREFIX = "[CONFIG]"

@SpringBootApplication
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
