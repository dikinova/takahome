package com.dkn.jvm.ytbtool

import io.ktor.http.*
import java.net.URL

fun URL.toUrl(): Url {
    return Url(this.toURI())
}

fun Url.toURL(): URL {
    return this.toURI().toURL()
}