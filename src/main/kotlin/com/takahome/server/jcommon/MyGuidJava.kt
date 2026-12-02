package com.takahome.server.jcommon

import java.io.Serializable

data class MyGuidJava(val value: String) : Serializable {

    companion object {
        val root = MyGuidJava("root")

        fun from(pre: String, v: String): MyGuidJava {
            return MyGuidJava(value = "$pre-$v")

        }

        fun String.toMyGuidJava(): MyGuidJava {
            return MyGuidJava(value = this)
        }

        fun fromTag(tag: String): MyGuidJava = from("tag", tag)


        fun fromFF(tag: String): MyGuidJava = from("ff", tag)

    }

}