package com.dkn.jvm.ccommon.etc


import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.html.*
import io.ktor.server.routing.*
import kotlinx.html.*
import kotlinx.html.stream.appendHTML


class LayoutTemplate : Template<HTML> {
    val header = Placeholder<FlowContent>()
    val content = TemplatePlaceholder<ContentTemplate>()
    override fun HTML.apply() {
        body {
            h1 {
                insert(header)
            }
            insert(ContentTemplate(), content)
        }
    }
}

class ContentTemplate : Template<FlowContent> {
    val articleTitle = Placeholder<FlowContent>()
    val articleText = Placeholder<FlowContent>()
    override fun FlowContent.apply() {
        article {
            h2 {
                insert(articleTitle)
            }
            p {
                insert(articleText)
            }
        }
    }
}

fun faaaa() {
    val sb = StringBuilder()
    val tagConsumer = sb.appendHTML()

    with(tagConsumer) {
        html {
            body {
                div {
                    if (true) {
                        p { +"There are no persons." }
                    } else {
                        ul {
//                            persons.forEach { person ->
//                                li {
//                                    +"${person.name}(${person.age})"
//                                }
//                            }
                        }
                    }
                }
            }
        }
    }

    println(sb.toString())
}


fun Application.module() {
    routing {
        get("/") {
            val name = "Ktor"
            call.respondHtml(HttpStatusCode.OK) {
                head {
                    title {
                        +name
                    }
                }
                body {
                    h1 {
                        +"Hello from $name!"
                    }
                }
            }
        }

        get("/hello") {
            call.respondHtmlTemplate(LayoutTemplate()) {
                header {
                    +"Ktor"
                }
                content {
                    articleTitle {
                        +"Hello from Ktor!"
                    }
                    articleText {
                        +"Kotlin Framework for creating connected systems."
                    }
                }
            }
        }

    }
}


/*



 */