package dev.hbrown.contacts.infrastructure.html

import kotlinx.html.*
import kotlinx.html.stream.createHTML

object HtmlRenderer {

    fun render(block: HTML.() -> Unit): String {
        return createHTML().html(block = block)
    }

    fun renderFragment(block: FlowContent.() -> Unit): String {
        return createHTML().div {
            block()
        }.removePrefix("<div>").removeSuffix("</div>")
    }
}

fun FlowContent.htmxAttributes(
    hxGet: String? = null,
    hxPost: String? = null,
    hxPut: String? = null,
    hxDelete: String? = null,
    hxTarget: String? = null,
    hxSwap: String? = null,
    hxTrigger: String? = null,
    hxPushUrl: String? = null,
    hxConfirm: String? = null,
    hxIndicator: String? = null,
    hxBoost: Boolean? = null
) {
    hxGet?.let { attributes["hx-get"] = it }
    hxPost?.let { attributes["hx-post"] = it }
    hxPut?.let { attributes["hx-put"] = it }
    hxDelete?.let { attributes["hx-delete"] = it }
    hxTarget?.let { attributes["hx-target"] = it }
    hxSwap?.let { attributes["hx-swap"] = it }
    hxTrigger?.let { attributes["hx-trigger"] = it }
    hxPushUrl?.let { attributes["hx-push-url"] = it }
    hxConfirm?.let { attributes["hx-confirm"] = it }
    hxIndicator?.let { attributes["hx-indicator"] = it }
    hxBoost?.let { attributes["hx-boost"] = it.toString() }
}

fun INPUT.htmxAttributes(
    hxGet: String? = null,
    hxPost: String? = null,
    hxTarget: String? = null,
    hxSwap: String? = null,
    hxTrigger: String? = null,
    hxIndicator: String? = null
) {
    hxGet?.let { attributes["hx-get"] = it }
    hxPost?.let { attributes["hx-post"] = it }
    hxTarget?.let { attributes["hx-target"] = it }
    hxSwap?.let { attributes["hx-swap"] = it }
    hxTrigger?.let { attributes["hx-trigger"] = it }
    hxIndicator?.let { attributes["hx-indicator"] = it }
}

fun BUTTON.htmxAttributes(
    hxGet: String? = null,
    hxPost: String? = null,
    hxPut: String? = null,
    hxDelete: String? = null,
    hxTarget: String? = null,
    hxSwap: String? = null,
    hxPushUrl: String? = null,
    hxConfirm: String? = null,
    hxIndicator: String? = null
) {
    hxGet?.let { attributes["hx-get"] = it }
    hxPost?.let { attributes["hx-post"] = it }
    hxPut?.let { attributes["hx-put"] = it }
    hxDelete?.let { attributes["hx-delete"] = it }
    hxTarget?.let { attributes["hx-target"] = it }
    hxSwap?.let { attributes["hx-swap"] = it }
    hxPushUrl?.let { attributes["hx-push-url"] = it }
    hxConfirm?.let { attributes["hx-confirm"] = it }
    hxIndicator?.let { attributes["hx-indicator"] = it }
}

fun A.htmxAttributes(
    hxGet: String? = null,
    hxTarget: String? = null,
    hxSwap: String? = null,
    hxPushUrl: String? = null,
    hxBoost: Boolean? = null
) {
    hxGet?.let { attributes["hx-get"] = it }
    hxTarget?.let { attributes["hx-target"] = it }
    hxSwap?.let { attributes["hx-swap"] = it }
    hxPushUrl?.let { attributes["hx-push-url"] = it }
    hxBoost?.let { attributes["hx-boost"] = it.toString() }
}

fun FORM.htmxAttributes(
    hxPost: String? = null,
    hxPut: String? = null,
    hxTarget: String? = null,
    hxSwap: String? = null,
    hxIndicator: String? = null
) {
    hxPost?.let { attributes["hx-post"] = it }
    hxPut?.let { attributes["hx-put"] = it }
    hxTarget?.let { attributes["hx-target"] = it }
    hxSwap?.let { attributes["hx-swap"] = it }
    hxIndicator?.let { attributes["hx-indicator"] = it }
}
