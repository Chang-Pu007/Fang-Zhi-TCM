package com.tcm.casebook.util

import android.content.Context
import android.net.Uri
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

object EbookImporter {

    data class ChapterCandidate(
        val title: String,
        val contentMarkdown: String? = null,
        val contentText: String? = null
    )

    data class ImportPreview(
        val fileName: String,
        val title: String,
        val author: String,
        val chapters: List<ChapterCandidate>
    )

    suspend fun preview(context: Context, uri: Uri): ImportPreview? {
        val fileName = getFileName(context, uri) ?: "未命名"
        val ext = fileName.substringAfterLast(".", "").lowercase()
        return when (ext) {
            "epub" -> previewEpub(context, uri, fileName)
            "pdf" -> previewPdf(fileName)
            "md", "markdown" -> {
                val text = readText(context, uri) ?: return null
                previewMarkdown(fileName, text)
            }
            "txt" -> {
                val text = readText(context, uri) ?: return null
                previewTxt(fileName, text)
            }
            else -> {
                val text = readText(context, uri) ?: return null
                previewTxt(fileName, text)
            }
        }
    }

    private fun previewPdf(fileName: String): ImportPreview {
        val title = fileName.substringBeforeLast(".")
        return ImportPreview(
            fileName = fileName,
            title = title,
            author = "",
            chapters = listOf(
                ChapterCandidate(
                    title = "PDF 全文",
                    contentText = "当前版本对 PDF 仅支持导入书壳与目录占位。请在后续版本中查阅完整正文内容，或先转换为 TXT/EPUB 后导入。"
                )
            )
        )
    }

    private fun previewEpub(context: Context, uri: Uri, fileName: String): ImportPreview? {
        val zipEntries = mutableMapOf<String, ByteArray>()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        try {
                            zipEntries[entry.name] = zis.readBytes()
                        } catch (_: Exception) { }
                    }
                    entry = zis.nextEntry
                }
            }
        } ?: return null

        val containerBytes = zipEntries["META-INF/container.xml"] ?: return null
        val containerText = String(containerBytes, Charsets.UTF_8)
        val opfPath = parseContainerRootfile(containerText) ?: return null
        val opfBytes = zipEntries[opfPath] ?: return null
        val opfText = String(opfBytes, Charsets.UTF_8)
        val opfDir = opfPath.substringBeforeLast("/", "")
        val (manifest, spine) = parseOpf(opfText)

        val chapters = spine.mapNotNull { idref ->
            val href = manifest[idref] ?: return@mapNotNull null
            val chapterPath = if (opfDir.isEmpty()) href else "$opfDir/$href"
            val bytes = zipEntries[chapterPath] ?: return@mapNotNull null
            val html = String(bytes, Charsets.UTF_8)
            val title = extractChapterTitle(html)
            val text = htmlToText(html)
            ChapterCandidate(title = title, contentText = text)
        }

        val title = fileName.substringBeforeLast(".")
        return ImportPreview(fileName, title, "", chapters)
    }

    private fun parseContainerRootfile(xml: String): String? {
        return try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(xml.reader())
            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "rootfile") {
                    val path = parser.getAttributeValue(null, "full-path")
                    if (!path.isNullOrBlank()) return path
                }
                eventType = parser.next()
            }
            null
        } catch (e: Exception) { null }
    }

    private fun parseOpf(xml: String): Pair<Map<String, String>, List<String>> {
        val manifest = mutableMapOf<String, String>()
        val spine = mutableListOf<String>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(xml.reader())
            var eventType = parser.eventType
            var inManifest = false
            var inSpine = false
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "manifest" -> inManifest = true
                            "spine" -> inSpine = true
                            "item" -> if (inManifest) {
                                val id = parser.getAttributeValue(null, "id") ?: ""
                                val href = parser.getAttributeValue(null, "href") ?: ""
                                if (id.isNotBlank() && href.isNotBlank()) manifest[id] = href
                            }
                            "itemref" -> if (inSpine) {
                                val idref = parser.getAttributeValue(null, "idref") ?: ""
                                if (idref.isNotBlank()) spine.add(idref)
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        when (parser.name) {
                            "manifest" -> inManifest = false
                            "spine" -> inSpine = false
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) { }
        return manifest to spine
    }

    private fun extractChapterTitle(html: String): String {
        val titleRegex = Regex("<title[^>]*>(.*?)</title>", RegexOption.IGNORE_CASE)
        titleRegex.find(html)?.groupValues?.get(1)?.let { return stripTags(it).trim() }
        for (tag in listOf("h1", "h2", "h3")) {
            val regex = Regex("<$tag[^>]*>(.*?)</$tag>", RegexOption.IGNORE_CASE)
            regex.find(html)?.groupValues?.get(1)?.let {
                val t = stripTags(it).trim()
                if (t.isNotBlank()) return t
            }
        }
        return "章节"
    }

    private fun htmlToText(html: String): String {
        var text = stripTags(html)
        text = text.replace(Regex("\\s+"), " ")
        text = text.replace("&nbsp;", " ")
        text = text.replace("&lt;", "<")
        text = text.replace("&gt;", ">")
        text = text.replace("&amp;", "&")
        text = text.replace("&quot;", "\"")
        return text.trim()
    }

    private fun stripTags(html: String): String {
        return html.replace(Regex("<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("<style[^>]*>.*?</style>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("<[^>]+>"), "")
    }

    private fun previewMarkdown(fileName: String, text: String): ImportPreview {
        var title = MarkdownUtil.extractTitle(text)
        if (title.isBlank()) title = fileName.substringBeforeLast(".")
        val author = MarkdownUtil.extractAuthor(text)
        val parts = MarkdownUtil.splitMdByHeadings(text)
        val chapters = parts.map { (chapterTitle, content) ->
            ChapterCandidate(title = chapterTitle, contentMarkdown = content)
        }
        return ImportPreview(fileName, title, author, chapters)
    }

    private fun previewTxt(fileName: String, text: String): ImportPreview {
        val title = fileName.substringBeforeLast(".")
        val parts = MarkdownUtil.splitTxtByBlankLines(text)
        val chapters = parts.map { (chapterTitle, content) ->
            ChapterCandidate(title = chapterTitle, contentText = content)
        }
        return ImportPreview(fileName, title, "", chapters)
    }

    fun readText(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                decodeWithFallback(bytes, Charsets.UTF_8, java.nio.charset.Charset.forName("GB18030"))
            }
        } catch (e: Exception) { null }
    }

    private fun decodeWithFallback(bytes: ByteArray, vararg charsets: java.nio.charset.Charset): String {
        for (charset in charsets) {
            try {
                val decoded = String(bytes, charset)
                if (charset == Charsets.UTF_8 && decoded.contains('\uFFFD')) continue
                return decoded
            } catch (e: Exception) { continue }
        }
        return String(bytes, Charsets.UTF_8)
    }

    fun getFileName(context: Context, uri: Uri): String? {
        return when (uri.scheme) {
            "content" -> {
                var name: String? = null
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) name = cursor.getString(idx)
                    }
                }
                name
            }
            "file" -> File(uri.path ?: "").name
            else -> null
        }
    }
}
