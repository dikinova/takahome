@file:OptIn(kotlin.js.ExperimentalJsExport::class)

package com.dkn.common.acommon


interface INode<T> {
    val guid: MyGuid
    var tmpParentGuid: MyGuid?

    val children: MutableList<out INode<T>>

}

