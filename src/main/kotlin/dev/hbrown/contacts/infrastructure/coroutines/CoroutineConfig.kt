package dev.hbrown.contacts.infrastructure.coroutines

import dev.hbrown.contacts.LOG_CONFIG_PREFIX
import dev.hbrown.contacts.infrastructure.logging.CoroutineLogger
import dev.hbrown.contacts.infrastructure.logging.CorrelationIdContextElement
import kotlinx.coroutines.*
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.Executors

@Configuration
@OptIn(ExperimentalCoroutinesApi::class)
class CoroutineConfig {

    private val backgroundDispatcher = Executors.newVirtualThreadPerTaskExecutor()
        .asCoroutineDispatcher()

    private val handler = CoroutineExceptionHandler { ctx, e ->
        val correlationId = ctx[CorrelationIdContextElement]?.correlationId ?: "<no correlation id>"
        log.error("Error handling request, correlationId=[$correlationId]", ctx, e)
    }

    @Bean
    @Qualifier("backgroundScope")
    fun backgroundScope(): CoroutineScope {
        log.logger.info("$LOG_CONFIG_PREFIX Creating backgroundScope")
        return CoroutineScope(SupervisorJob() + handler + backgroundDispatcher + CoroutineName("backgroundScope"))
    }

    @Bean
    @Qualifier("ioScope")
    fun ioScope(): CoroutineScope {
        log.logger.info("$LOG_CONFIG_PREFIX Creating ioScope")
        return CoroutineScope(Dispatchers.IO.limitedParallelism(Int.MAX_VALUE) + CoroutineName("ioScope"))
    }

    companion object {
        private val log = CoroutineLogger(LoggerFactory.getLogger(CoroutineConfig::class.java))
    }
}
