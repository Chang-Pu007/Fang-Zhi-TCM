package com.tcm.casebook.util

object MarkdownUtil {

    fun toHtml(markdown: String): String {
        val codeBlocks = mutableListOf<String>()
        var text = markdown.replace("\r\n", "\n").replace("\r", "\n")
        text = preserveCodeBlocks(text, codeBlocks)
        text = escapeHtmlChars(text)
        text = parseTables(text)
        text = parseHeaders(text)
        text = parseHorizontalRules(text)
        text = parseBlockQuotes(text)
        text = parseLists(text)
        text = parseImages(text)
        text = parseLinks(text)
        text = parseInlineCode(text)
        text = parseBoldAndItalic(text)
        text = restoreCodeBlocks(text, codeBlocks)
        text = parseParagraphs(text)
        return text.trim()
    }

    private fun preserveCodeBlocks(text: String, codeBlocks: MutableList<String>): String {
        var result = text
        val regex = Regex("```[\\s\\S]*?```", RegexOption.MULTILINE)
        result = regex.replace(result) { match ->
            codeBlocks.add(match.value)
            "\u0000CODEBLOCK${codeBlocks.size - 1}\u0000"
        }
        val inlineRegex = Regex("`([^`]+)`")
        result = inlineRegex.replace(result) { match ->
            codeBlocks.add(match.groupValues[1])
            "\u0000CODEBLOCK${codeBlocks.size - 1}\u0000"
        }
        return result
    }

    private fun restoreCodeBlocks(text: String, codeBlocks: List<String>): String {
        var result = text
        codeBlocks.forEachIndexed { index, code ->
            val raw = if (code.startsWith("```")) {
                val content = code.removePrefix("```").removeSuffix("```").trim()
                "<pre><code>$content</code></pre>"
            } else {
                "<code>$code</code>"
            }
            result = result.replace("\u0000CODEBLOCK$index\u0000", raw)
        }
        return result
    }

    private fun escapeHtmlChars(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }

    private fun parseHeaders(text: String): String {
        return text.replace(Regex("^#{6}\\s*(.*)$", RegexOption.MULTILINE), "<h6>$1</h6>")
            .replace(Regex("^#{5}\\s*(.*)$", RegexOption.MULTILINE), "<h5>$1</h5>")
            .replace(Regex("^#{4}\\s*(.*)$", RegexOption.MULTILINE), "<h4>$1</h4>")
            .replace(Regex("^#{3}\\s*(.*)$", RegexOption.MULTILINE), "<h3>$1</h3>")
            .replace(Regex("^#{2}\\s*(.*)$", RegexOption.MULTILINE), "<h2>$1</h2>")
            .replace(Regex("^#{1}\\s*(.*)$", RegexOption.MULTILINE), "<h1>$1</h1>")
            .replace(Regex("^(.+)\\n=+$", RegexOption.MULTILINE), "<h1>$1</h1>")
            .replace(Regex("^(.+)\\n-+$", RegexOption.MULTILINE), "<h2>$1</h2>")
    }

    private fun parseHorizontalRules(text: String): String {
        return text.replace(Regex("^\\s*(-{3,}|\\*{3,}|_{3,})\\s*$", RegexOption.MULTILINE), "<hr/>")
    }

    private fun parseBlockQuotes(text: String): String {
        val regex = Regex("^((?:>\\s?.*\\n?)+)$", RegexOption.MULTILINE)
        return regex.replace(text) { match ->
            val inner = match.groupValues[1]
                .replace(Regex("^>\\s?", RegexOption.MULTILINE), "")
                .trim()
            "<blockquote>$inner</blockquote>"
        }
    }

    private fun parseLists(text: String): String {
        val orderedRegex = Regex("^\\s*\\d+\\.\\s+(.*)$", RegexOption.MULTILINE)
        val unorderedRegex = Regex("^\\s*[-*+]\\s+(.*)$", RegexOption.MULTILINE)
        var result = text
        result = convertListGroup(result, unorderedRegex, "ul")
        result = convertListGroup(result, orderedRegex, "ol")
        return result
    }

    private fun convertListGroup(text: String, itemRegex: Regex, tag: String): String {
        var result = text
        val matches = itemRegex.findAll(result).toList()
        if (matches.isEmpty()) return result
        var index = 0
        val sb = StringBuilder()
        var lastEnd = 0
        for (match in matches) {
            if (match.range.first > lastEnd) {
                sb.append(result.substring(lastEnd, match.range.first))
            }
            if (index == 0 || (match.range.first - matches[index - 1].range.last) > 1) {
                if (index > 0) sb.append("</$tag>")
                sb.append("<$tag>")
            }
            sb.append("<li>${match.groupValues[1]}</li>")
            lastEnd = match.range.last + 1
            index++
        }
        if (matches.isNotEmpty()) {
            sb.append("</$tag>")
            sb.append(result.substring(lastEnd))
        }
        return sb.toString()
    }

    private fun parseTables(text: String): String {
        val regex = Regex("^\\|(.+)\\|$", RegexOption.MULTILINE)
        val lines = text.lines()
        val sb = StringBuilder()
        var i = 0
        var inTable = false
        while (i < lines.size) {
            val line = lines[i]
            if (regex.matches(line)) {
                if (!inTable) {
                    sb.append("<table>")
                    inTable = true
                }
                val cells = line.trim().removePrefix("|").removeSuffix("|").split("|").map { it.trim() }
                if (cells.all { it.matches(Regex("^[-:]+$")) }) {
                    // separator line, skip
                } else {
                    sb.append("<tr>")
                    val tag = if (i > 0 && regex.matches(lines[i - 1]) && lines.getOrNull(i - 1)
                            ?.let { it.trim().removePrefix("|").removeSuffix("|").split("|").map { c -> c.trim() }
                                ?.all { c -> c.matches(Regex("^[-:]+$")) } } == true) "th" else "td"
                    cells.forEach { sb.append("<$tag>$it</$tag>") }
                    sb.append("</tr>")
                }
            } else {
                if (inTable) {
                    sb.append("</table>")
                    inTable = false
                }
                sb.appendLine(line)
            }
            i++
        }
        if (inTable) sb.append("</table>")
        return sb.toString()
    }

    private fun parseImages(text: String): String {
        return text.replace(Regex("!\\[([^\\]]*)\\]\\(([^)]+)\\)"), "<img src=\"$2\" alt=\"$1\" />")
    }

    private fun parseLinks(text: String): String {
        return text.replace(Regex("\\[([^\\]]+)\\]\\(([^)]+)\\)"), "<a href=\"$2\">$1</a>")
    }

    private fun parseInlineCode(text: String): String {
        return text
    }

    private fun parseBoldAndItalic(text: String): String {
        var result = text
        result = result.replace(Regex("\\*\\*\\*([^*]+)\\*\\*\\*"), "<strong><em>$1</em></strong>")
        result = result.replace(Regex("\\*\\*([^*]+)\\*\\*"), "<strong>$1</strong>")
        result = result.replace(Regex("\\*([^*]+)\\*"), "<em>$1</em>")
        result = result.replace(Regex("___([^_]+)___"), "<strong><em>$1</em></strong>")
        result = result.replace(Regex("__([^_]+)__"), "<strong>$1</strong>")
        result = result.replace(Regex("_([^_]+)_"), "<em>$1</em>")
        return result
    }

    private fun parseParagraphs(text: String): String {
        val blocks = text.split("\n\n")
        return blocks.joinToString("\n\n") { block ->
            val trimmed = block.trim()
            if (trimmed.isEmpty() ||
                trimmed.startsWith("<h") ||
                trimmed.startsWith("<ul") ||
                trimmed.startsWith("<ol") ||
                trimmed.startsWith("<blockquote") ||
                trimmed.startsWith("<pre") ||
                trimmed.startsWith("<table") ||
                trimmed.startsWith("<hr")
            ) {
                trimmed
            } else {
                "<p>$trimmed</p>"
            }
        }
    }

    fun extractTitle(markdown: String): String {
        val body = removeFrontMatter(markdown)
        val h1 = Regex("^#\\s*(.+)$", RegexOption.MULTILINE).find(body)?.groupValues?.get(1)?.trim()
        if (!h1.isNullOrBlank()) return h1
        val yaml = Regex("^title\\s*:\\s*(.+)$", RegexOption.MULTILINE).find(markdown)?.groupValues?.get(1)?.trim()
        if (!yaml.isNullOrBlank()) return yaml
        return ""
    }

    fun extractAuthor(markdown: String): String {
        return Regex("^author\\s*:\\s*(.+)$", RegexOption.MULTILINE).find(markdown)?.groupValues?.get(1)?.trim() ?: ""
    }

    private fun removeFrontMatter(markdown: String): String {
        val trimmed = markdown.trim()
        if (!trimmed.startsWith("---")) return trimmed
        val end = trimmed.indexOf("---", 3)
        return if (end > 0) trimmed.substring(end + 3).trim() else trimmed
    }

    fun splitMdByHeadings(markdown: String): List<Pair<String, String>> {
        val body = removeFrontMatter(markdown)
        // Split by any heading level H1-H6
        val pattern = Regex("^#{1,6}\\s+(.+)$", RegexOption.MULTILINE)
        val matches = pattern.findAll(body).toList()
        if (matches.isEmpty()) {
            val title = extractTitle(markdown).ifBlank { "正文" }
            return listOf(title to body)
        }
        val result = mutableListOf<Pair<String, String>>()
        // Add preamble before first heading as a chapter if non-empty
        val firstStart = matches.first().range.first
        if (firstStart > 0) {
            val preamble = body.substring(0, firstStart).trim()
            if (preamble.isNotBlank()) {
                result.add(extractTitle(markdown).ifBlank { "前言" } to preamble)
            }
        }
        for (i in matches.indices) {
            val start = matches[i].range.first
            val end = if (i + 1 < matches.size) matches[i + 1].range.first else body.length
            val section = body.substring(start, end).trim()
            val title = matches[i].groupValues[1].trim()
            val content = section.substringAfter(matches[i].value).trim()
            result.add(title to content)
        }
        return result
    }

    fun splitTxtByBlankLines(text: String): List<Pair<String, String>> {
        val blocks = text.replace("\r\n", "\n").replace("\r", "\n").split(Regex("\\n\\s*\\n"))
        return blocks.map { block ->
            val lines = block.trim().lines()
            val title = lines.firstOrNull { it.isNotBlank() }?.trim() ?: "未命名章节"
            val content = block.trim()
            title to content
        }.filter { it.second.isNotBlank() }
    }
}
