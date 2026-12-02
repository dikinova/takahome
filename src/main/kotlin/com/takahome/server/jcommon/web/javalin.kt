package com.takahome.server.jcommon.web

import io.javalin.Javalin
import io.javalin.http.HttpStatus
import java.net.URLEncoder
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

private val DATE_FORMATTER =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        .withZone(ZoneId.systemDefault())

fun setupDirectoryListing(
    app: Javalin,
    urlPrefix: String,
    root: Path
) {
    val normalizedRoot = root.toAbsolutePath().normalize()

    app.get("$urlPrefix/{path...}") { ctx ->

        val relativePath = ctx.pathParam("path")

        // path 参数可能为空
        val relative = if (relativePath.isBlank()) {
            Paths.get("")
        } else {
            Paths.get(relativePath)
        }

        val target = normalizedRoot
            .resolve(relative)
            .normalize()

        // 防止 ../ 路径穿越
        if (!target.startsWith(normalizedRoot)) {
            ctx.status(HttpStatus.FORBIDDEN)
                .result("Forbidden")
            return@get
        }

        if (!Files.exists(target)) {
            ctx.status(HttpStatus.NOT_FOUND)
                .result("Not Found")
            return@get
        }

        if (!Files.isDirectory(target)) {
            ctx.status(HttpStatus.NOT_FOUND)
                .result("Not a directory")
            return@get
        }

        val entries = Files.list(target).use { stream ->
            stream.sorted { a, b ->
                val aDir = Files.isDirectory(a)
                val bDir = Files.isDirectory(b)

                when {
                    aDir && !bDir -> -1
                    !aDir && bDir -> 1
                    else -> a.fileName.toString()
                        .compareTo(
                            b.fileName.toString(),
                            ignoreCase = true
                        )
                }
            }.toList()
        }

        val html = buildDirectoryHtml(
            urlPrefix = urlPrefix,
            relativePath = relative,
            entries = entries
        )

        ctx.contentType("text/html; charset=UTF-8")
            .result(html)
    }
}

private fun buildDirectoryHtml(
    urlPrefix: String,
    relativePath: Path,
    entries: List<Path>
): String {

    val titlePath =
        if (relativePath.toString().isBlank()) {
            "/"
        } else {
            "/" + relativePath
                .toString()
                .replace('\\', '/')
        }

    return buildString {

        append("<!DOCTYPE html>")
        append("<html lang=\"en\">")
        append("<head>")
        append("<meta charset=\"UTF-8\">")
        append("<meta name=\"viewport\" ")
        append("content=\"width=device-width, initial-scale=1\">")

        append("<title>Index of ")
        append(htmlEscape(titlePath))
        append("</title>")

        append("""
            <style>
                body {
                    font-family: system-ui, sans-serif;
                    margin: 2rem;
                }

                h1 {
                    font-size: 1.4rem;
                    word-break: break-all;
                }

                table {
                    border-collapse: collapse;
                    width: 100%;
                    max-width: 1200px;
                }

                th, td {
                    padding: 8px 12px;
                    border-bottom: 1px solid #ddd;
                    text-align: left;
                }

                tr:hover {
                    background: #f5f5f5;
                }

                .size {
                    text-align: right;
                    white-space: nowrap;
                }

                .date {
                    white-space: nowrap;
                }

                .dir {
                    font-weight: 500;
                }

                @media (max-width: 700px) {
                    .date {
                        display: none;
                    }
                }
            </style>
        """.trimIndent())

        append("</head>")
        append("<body>")

        append("<h1>Index of ")
        append(htmlEscape(titlePath))
        append("</h1>")

        append("<table>")

        append("""
            <thead>
                <tr>
                    <th>Name</th>
                    <th class="size">Size</th>
                    <th class="date">Modified</th>
                </tr>
            </thead>
        """.trimIndent())

        append("<tbody>")

        // 上一级
        if (relativePath.toString().isNotBlank()) {

            append("<tr>")
            append("<td colspan=\"3\">")

            val parentUrl = buildParentUrl(
                urlPrefix,
                relativePath
            )

            append("<a href=\"")
            append(htmlEscape(parentUrl))
            append("\">../</a>")

            append("</td>")
            append("</tr>")
        }

        for (entry in entries) {

            val name = entry.fileName.toString()
            val directory = Files.isDirectory(entry)

            val href = buildEntryUrl(
                urlPrefix,
                relativePath,
                name,
                directory
            )

            val size =
                if (directory) {
                    "-"
                } else {
                    formatSize(Files.size(entry))
                }

            val modified =
                try {
                    DATE_FORMATTER.format(
                        Files.getLastModifiedTime(entry).toInstant()
                    )
                } catch (_: Exception) {
                    "-"
                }

            append("<tr>")

            append("<td")

            if (directory) {
                append(" class=\"dir\"")
            }

            append(">")

            append("<a href=\"")
            append(htmlEscape(href))
            append("\">")

            if (directory) {
                append("📁 ")
            }

            append(htmlEscape(name))

            if (directory) {
                append("/")
            }

            append("</a>")

            append("</td>")

            append("<td class=\"size\">")
            append(htmlEscape(size))
            append("</td>")

            append("<td class=\"date\">")
            append(htmlEscape(modified))
            append("</td>")

            append("</tr>")
        }

        append("</tbody>")
        append("</table>")

        append("</body>")
        append("</html>")
    }
}

private fun buildEntryUrl(
    urlPrefix: String,
    relativePath: Path,
    name: String,
    directory: Boolean
): String {

    val pathParts = mutableListOf<String>()

    for (part in relativePath) {
        pathParts += part.toString()
    }

    pathParts += name

    val encoded = pathParts.joinToString("/") {
        URLEncoder
            .encode(it, Charsets.UTF_8)
            .replace("+", "%20")
    }

    return if (directory) {
        "$urlPrefix/$encoded/"
    } else {
        "$urlPrefix/$encoded"
    }
}

private fun buildParentUrl(
    urlPrefix: String,
    relativePath: Path
): String {

    val parent = relativePath.parent

    return if (parent == null) {
        "$urlPrefix/"
    } else {
        val encoded = parent
            .map {
                URLEncoder
                    .encode(it.toString(), Charsets.UTF_8)
                    .replace("+", "%20")
            }
            .joinToString("/")

        "$urlPrefix/$encoded/"
    }
}

private fun htmlEscape(value: String): String =
    buildString {
        for (c in value) {
            when (c) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(c)
            }
        }
    }

private fun formatSize(size: Long): String {

    if (size < 1024) {
        return "$size B"
    }

    if (size < 1024 * 1024) {
        return "%.1f KiB".format(
            Locale.ROOT,
            size / 1024.0
        )
    }

    if (size < 1024L * 1024 * 1024) {
        return "%.1f MiB".format(
            Locale.ROOT,
            size / 1024.0 / 1024.0
        )
    }

    return "%.1f GiB".format(
        Locale.ROOT,
        size / 1024.0 / 1024.0 / 1024.0
    )
}