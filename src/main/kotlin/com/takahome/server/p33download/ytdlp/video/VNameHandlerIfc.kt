package com.takahome.server.p33download.ytdlp.video

import java.util.concurrent.atomic.AtomicLong

interface VNameHandlerIfc {
    val next_r: Long get() = _r_id.incrementAndGet()


    companion object {
        val _r_id = AtomicLong(1000)


        val _defaultB: VNameHandlerIfc by lazy {
            val r = object : VNameHandlerIfc {}
            r
        }

    }

}