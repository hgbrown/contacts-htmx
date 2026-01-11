package dev.hbrown.contacts.infrastructure.logging

import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

class ActionNameContextElement(
    val actionName: String,
) : AbstractCoroutineContextElement(Key) {
    companion object Key : CoroutineContext.Key<ActionNameContextElement>
}
