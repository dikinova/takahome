package com.dkn.common.acommon

import kotlinx.serialization.Serializable

@Serializable
data class MyGuid(val value: String) {

    companion object {
        val root = MyGuid("root")

        fun from(pre: String, v: String): MyGuid {
            return MyGuid(value = "$pre-$v")

        }

        fun fromTag(tag: String): MyGuid = from("tag", tag)


        fun fromFF(tag: String): MyGuid = from("ff", tag)

    }

}