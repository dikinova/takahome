package com.takahome.server.p30service.pgsql

import java.io.Closeable
import java.io.IOException
import java.nio.file.DirectoryStream
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes
import java.util.*

class FileTreeIteratorOLD(
    root: Path,
    private val followLinks: Boolean = false
) : Iterator<Pair<Path, BasicFileAttributes>>, Closeable {

    private data class DirIterator(
        val stream: DirectoryStream<Path>,
        val iterator: Iterator<Path>
    )

    private val stack = ArrayDeque<DirIterator>()

    private var nextItem: Pair<Path, BasicFileAttributes>? = null
    private var closed = false

    private val linkOptions: Array<LinkOption> =
        if (followLinks) {
            emptyArray()
        } else {
            arrayOf(LinkOption.NOFOLLOW_LINKS)
        }

    init {
        openDirectory(root)
    }

    private fun openDirectory(path: Path) {
        val stream = Files.newDirectoryStream(path)
        stack.addLast(
            DirIterator(
                stream = stream,
                iterator = stream.iterator()
            )
        )
    }

    override fun hasNext(): Boolean {
        if (nextItem != null) {
            return true
        }

        while (stack.isNotEmpty()) {
            val current = stack.peekLast()

            if (!current.iterator.hasNext()) {
                current.stream.close()
                stack.removeLast()
                continue
            }

            val path = current.iterator.next()

            val attrs = try {
                Files.readAttributes(
                    path,
                    BasicFileAttributes::class.java,
                    *linkOptions
                )
            } catch (_: IOException) {
                continue
            }

            if (attrs.isDirectory) {
                try {
                    openDirectory(path)
                } catch (_: IOException) {
                    // 无法读取目录，跳过
                }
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
        return result
    }

    override fun close() {
        if (closed) {
            return
        }

        closed = true

        while (stack.isNotEmpty()) {
            stack.removeLast().stream.close()
        }

        nextItem = null
    }
}