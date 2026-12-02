package com.takahome.server.p30service.pgsql

import java.io.Closeable
import java.io.IOException
import java.nio.file.DirectoryStream
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes
import java.util.*

class MyFileTreeIterator(
    root: Path,
    private val followLinks: Boolean = false,
) : Iterator<Pair<Path, BasicFileAttributes>>, Closeable {

    private data class DirIterator(
        val stream: DirectoryStream<Path>,
        val iterator: Iterator<Path>,
    )

    private val stack = ArrayDeque<DirIterator>()

    private var nextItem: Pair<Path, BasicFileAttributes>? = null

    private var closed = false

    private var filter: (Path, BasicFileAttributes) -> Boolean =
        { _, _ -> true }

    private var maxCount: Int = Int.MAX_VALUE
    private var count: Int = 0

    private val linkOptions: Array<LinkOption> =
        if (followLinks) {
            emptyArray()
        } else {
            arrayOf(LinkOption.NOFOLLOW_LINKS)
        }

    init {
        openDirectory(root)
    }

    /**
     * 设置过滤条件。
     *
     * 不符合条件的文件不会从 iterator 中返回，
     * 但如果它是目录，仍然会继续进入该目录进行遍历。
     */
    fun filter(
        predicate: (Path, BasicFileAttributes) -> Boolean
    ): MyFileTreeIterator {
        filter = predicate
        return this
    }

    /**
     * 最多返回多少个符合 filter 条件的项目。
     */
    fun limit(max: Int): MyFileTreeIterator {
        require(max >= 0) {
            "max must be >= 0"
        }

        maxCount = max
        return this
    }

    private fun openDirectory(path: Path) {
        val stream = Files.newDirectoryStream(path)

        stack.addLast(
            DirIterator(
                stream = stream,
                iterator = stream.iterator(),
            )
        )
    }

    override fun hasNext(): Boolean {
        if (nextItem != null) {
            return true
        }

        if (closed) {
            return false
        }

        if (count >= maxCount) {
            return false
        }

        while (stack.isNotEmpty()) {
            val current = stack.peekLast()

            /*
             * 当前目录已经遍历完。
             */
            if (!current.iterator.hasNext()) {
                current.stream.close()
                stack.removeLast()
                continue
            }

            val path = current.iterator.next()

            /*
             * 一次读取所有需要的文件属性。
             */
            val attrs = try {
                Files.readAttributes(
                    path,
                    BasicFileAttributes::class.java,
                    *linkOptions,
                )
            } catch (_: IOException) {
                /*
                 * 文件可能在遍历过程中被删除，
                 * 或者没有权限访问。
                 */
                continue
            }

            /*
             * 即使 filter 不匹配，
             * 如果它是目录，仍然必须进入目录。
             *
             * 例如 filter 只允许 jpg：
             *
             * /root
             *   /pictures       <- filter 不匹配
             *       a.jpg        <- 仍然需要找到
             */
            if (attrs.isDirectory) {
                try {
                    openDirectory(path)
                } catch (_: IOException) {
                    /*
                     * 无法打开目录就跳过。
                     */
                }
            }

            /*
             * 不符合过滤条件。
             */
            if (!filter(path, attrs)) {
                continue
            }

            nextItem = path to attrs

            return true
        }

        return false
    }

    override fun next(): Pair<Path, BasicFileAttributes> {
        if (!hasNext()) {
            throw NoSuchElementException()
        }

        val result = nextItem!!

        nextItem = null
        count++

        return result
    }

    override fun close() {
        if (closed) {
            return
        }

        closed = true

        /*
         * 关闭所有还没有遍历完成的 DirectoryStream。
         *
         * 因为可能由于 limit() / break 提前结束，
         * 所以这些 stream 不一定已经自然关闭。
         */
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()

            try {
                current.stream.close()
            } catch (_: Exception) {
                // ignore
            }
        }

        nextItem = null
    }
}