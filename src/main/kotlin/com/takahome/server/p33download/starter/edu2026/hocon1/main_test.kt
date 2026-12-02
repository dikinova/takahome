package com.takahome.server.p33download.starter.edu2026.hocon1

import java.io.File


fun writefile(){
    val ctt="""
        
plugins {
  pluginA {
    type = "video"
    enabled = true
    options {
      url = "https://example.com/a"
      retries = 3
    }
  }

  pluginB {
    type = "translate"
    enabled = false
    options {
      language = "en"
      model = "default"
    }
  }
}        
        
        
    """.trimIndent()


    File("/tmp/testa.txt").writeText(ctt)
}