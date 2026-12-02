package com.takahome.server.jcommon.symlinks

import com.dkn.jvm.dcommon.ATAssert
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path


data class SoftLinkMeta(
    val target: String,
    val linkName: String,
    val linkParent: String,
) {
    companion object {


    }
}


fun Path.asLinkRealPath(): Path {
    ATAssert(Files.isSymbolicLink(this)) { "err16975" }
    return Files.readSymbolicLink(this)
}


/*
用kotlin实现此函数
对于每一个 SoftLinkMeta
检查 link的状态 如果存在且target也匹配 则不用改动
如果 link不存在， 或者 target不符合 则重建softlink
此处的target是相对路径的字符串。

20261001 ai给出的答案有逻辑bug 只好修改之

Path a = "/a/b/c/d"
a.resolve("./x/y") = "/a/b/c/d/x/y"
a.resolve("../../x/y") = "/a/b/x/y"




对，**完全正确**。

```java
Path a = Path.of("/a/b/c/d");
```

那么：

```java
a.resolve("./x/y")
```

得到：

```text
/a/b/c/d/x/y
```

而：

```java
a.resolve("../../x/y")
```

首先相当于：

```text
/a/b/c/d/../../x/y
```

如果 `.normalize()`：

```java
a.resolve("../../x/y").normalize()
```

得到：

```text
/a/b/x/y
```

所以需要注意一个细节：

```java
a.resolve("../../x/y")
```

**本身不一定会消除 `..`**，结果逻辑上是：

```text
/a/b/c/d/../../x/y
```

而：

```java
a.resolve("../../x/y").normalize()
```

才是：

```text
/a/b/x/y
```

这在你前面处理软链接相对路径时尤其重要：

```kotlin
val target = linkParent
    .resolve(relativeTarget)
    .normalize()
```

这种写法就是正确的。




*/
fun execute_fs_symlinks(links: Sequence<SoftLinkMeta>) {
    for (meta in links) {
        val parent = Path.of(meta.linkParent)
        val link = parent.resolve(meta.linkName).normalize()
        val target = Path.of(meta.target)

        val isSymbolicLink = Files.isSymbolicLink(link)

        val currTargetAbsolute by lazy {
            parent.resolve(Files.readSymbolicLink(link)).normalize()
        }
        val targetAbsolute by lazy {
            parent.resolve(target).normalize()
        }

        when {

            isSymbolicLink && currTargetAbsolute == targetAbsolute -> {
                // 已經正確，不需要任何操作
                //do nothing
            }

            isSymbolicLink -> {
                // target 不一致
                Files.delete(link)
                Files.createSymbolicLink(link, target)
            }

            !isSymbolicLink && Files.exists(link) -> {
                // 存在，但 是普通文件/目錄
                throw IllegalStateException(
                    "err88116 Link path exists but is not symbolic link: $link"
                )
            }

            !isSymbolicLink -> {
                // link 不存在
                Files.createSymbolicLink(link, target)
            }


        }

    }
}


fun File.exists_NoFollowLinks(): Boolean {
    return Files.exists(
        this.toPath(),
        LinkOption.NOFOLLOW_LINKS
    )
}

fun File.isSymbolicLink(): Boolean {
    return Files.isSymbolicLink(toPath())
}