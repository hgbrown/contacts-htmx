package dev.hbrown.contacts.infrastructure.logging

import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

class CorrelationIdContextElement(
    val correlationId: String
) : AbstractCoroutineContextElement(Key) {
    companion object Key : CoroutineContext.Key<CorrelationIdContextElement>
}
