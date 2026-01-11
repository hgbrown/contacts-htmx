package dev.hbrown.contacts.infrastructure.html

import kotlinx.html.*

fun HTML.layout(title: String, content: MAIN.() -> Unit) {
    head {
        meta { charset = "UTF-8" }
        meta { name = "viewport"; this.content = "width=device-width, initial-scale=1.0" }
        title { +title }
        link {
            rel = "stylesheet"
            href = "https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
            attributes["integrity"] = "sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH"
            attributes["crossorigin"] = "anonymous"
        }
        script {
            src = "https://unpkg.com/htmx.org@2.0.4"
            attributes["integrity"] = "sha384-HGfztofotfshcF7+8n44JQL2oJmowVChPTg48S+jvZoztPfvwD79OC/LTtG6dMp+"
            attributes["crossorigin"] = "anonymous"
        }
        style {
            unsafe {
                +"""
                    .htmx-indicator {
                        display: none;
                    }
                    .htmx-request .htmx-indicator {
                        display: inline-block;
                    }
                    .htmx-request.htmx-indicator {
                        display: inline-block;
                    }
                    .fade-out {
                        opacity: 0;
                        transition: opacity 0.5s ease-out;
                    }
                """.trimIndent()
            }
        }
    }
    body {
        nav(classes = "navbar navbar-expand-lg navbar-dark bg-primary mb-4") {
            div(classes = "container") {
                a(classes = "navbar-brand", href = "/") {
                    htmxAttributes(hxGet = "/", hxTarget = "#main-content", hxPushUrl = "/")
                    +"Contacts"
                }
            }
        }
        div(classes = "container") {
            main {
                id = "main-content"
                content()
            }
        }
        script {
            src = "https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
            attributes["integrity"] = "sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz"
            attributes["crossorigin"] = "anonymous"
        }
    }
}
