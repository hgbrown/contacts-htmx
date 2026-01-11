package dev.hbrown.contacts.infrastructure.logging

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.currentCoroutineContext
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.event.Level
import kotlin.coroutines.CoroutineContext

class CoroutineLogger(
    val logger: Logger,
) {

    suspend fun trace(format: String, vararg arguments: Any?) {
        if (!logger.isTraceEnabled) return
        log(Level.TRACE, format, currentCoroutineContext(), arguments = arguments)
    }

    suspend fun debug(msg: String, vararg arguments: Any?) {
        if (!logger.isDebugEnabled) return
        log(Level.DEBUG, msg, currentCoroutineContext(), arguments = arguments)
    }

    suspend fun info(msg: String, vararg arguments: Any?) {
        if (!logger.isInfoEnabled) return
        log(level = Level.INFO, message = msg, ctx = currentCoroutineContext(), throwable = null, arguments = arguments)
    }

    suspend fun warn(msg: String, vararg arguments: Any?) {
        if (!logger.isWarnEnabled) return
        log(level = Level.WARN, message = msg, ctx = currentCoroutineContext(), throwable = null, arguments = arguments)
    }

    suspend fun error(msg: String, vararg arguments: Any?) {
        if (!logger.isErrorEnabled) return
        log(level = Level.ERROR, message = msg, ctx = currentCoroutineContext(), throwable = null, arguments = arguments)
    }

    suspend fun error(msg: String, t: Throwable) {
        if (!logger.isErrorEnabled) return
        log(level = Level.ERROR, message = msg, ctx = currentCoroutineContext(), throwable = null)
        errorLog.error(msg, t)
    }

    fun error(msg: String, ctx: CoroutineContext, t: Throwable) {
        if (!logger.isErrorEnabled) return
        log(level = Level.ERROR, message = msg, ctx = ctx, throwable = null)
        errorLog.error(msg, t)
    }

    private fun log(level: Level, message: String, ctx: CoroutineContext, throwable: Throwable? = null, vararg arguments: Any?) {
        if (!logger.isEnabledForLevel(level)) {
            return
        }

        val extra = buildList {
            ctx[ActionNameContextElement]?.let {
                add("act=[${it.actionName}]")
            }
            ctx[CorrelationIdContextElement]?.let {
                add("cid=[${it.correlationId}]")
            }
            ctx[CoroutineDispatcher]?.let {
                add("dis=[${it}]")
            }
            ctx[CoroutineName]?.let {
                add("nam=[${it}]")
            }
        }.joinToString(separator = " ")
        val enhancedMessage = "$message $extra"

        logger
            .atLevel(level)
            .setCause(throwable)
            .log(enhancedMessage, *arguments)
    }

    @Deprecated("Do not log exceptions at this level - use trace(msg, arguments) to log at this level or error(msg: String, t: Throwable) to log exceptions at ERROR level")
    suspend fun trace(msg: String, t: Throwable) {
        log(Level.TRACE, msg, currentCoroutineContext(), t)
    }

    @Deprecated("Do not log exceptions at this level - use debug(msg, arguments) to log at this level or error(msg: String, t: Throwable) to log exceptions at ERROR level")
    suspend fun debug(msg: String, t: Throwable) {
        log(Level.DEBUG, msg, currentCoroutineContext(), t)
    }

    @Deprecated("Do not log exceptions at this level - use info(msg, arguments) to log at this level or error(msg: String, t: Throwable) to log exceptions at ERROR level")
    suspend fun info(msg: String, t: Throwable) {
        log(Level.INFO, msg, currentCoroutineContext(), t)
    }

    @Deprecated("Do not log exceptions at this level - use warn(msg, arguments) to log at this level or error(msg: String, t: Throwable) to log exceptions at ERROR level")
    suspend fun warn(msg: String, t: Throwable) {
        log(Level.WARN, msg, currentCoroutineContext(), t)
    }

    companion object {
        val errorLog: Logger = LoggerFactory.getLogger("error.logger")
    }
}
