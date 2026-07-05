package com.tcm.casebook.util

import android.content.Context
import com.tcm.casebook.data.entity.EbookChapter

object EbookHtmlUtil {

    data class ReaderStyle(
        val fontName: String = "仿宋",
        val fontSize: Int = 18,
        val lineHeight: Float = 1.8f,
        val paragraphSpacing: Int = 12,
        val margin: Int = 16,
        val letterSpacing: Float = 0f,
        val isDark: Boolean = false,
        val pageTurnMode: PageTurnMode = PageTurnMode.VERTICAL_SCROLL,
        val backgroundColorHex: String? = null,
        val textColorHex: String? = null
    ) {
        enum class PageTurnMode { VERTICAL_SCROLL, TAP_PAGE }

        fun fontFile(): String = when (fontName) {
            "仿宋" -> "fonts/FangSong.ttf"
            "霞鹜文楷" -> "fonts/LXGWWenKai-Regular.ttf"
            "宋体" -> "fonts/NotoSerifSC-Regular.otf"
            else -> "fonts/FangSong.ttf"
        }

        fun bodyFontFamily(): String = when (fontName) {
            "仿宋" -> "'CustomFangSong', 'FangSong', 'STFangsong', '仿宋', serif"
            "霞鹜文楷" -> "'CustomWenKai', 'LXGW WenKai', '霞鹜文楷', 'KaiTi', '楷体', serif"
            "宋体" -> "'CustomSong', 'Noto Serif SC', 'Songti SC', '宋体', serif"
            else -> "'CustomFangSong', 'FangSong', '仿宋', serif"
        }

        fun titleFontFamily(): String = when (fontName) {
            "仿宋" -> "'CustomFangSong', 'FangSong', '仿宋', serif"
            "霞鹜文楷" -> "'CustomWenKai', 'LXGW WenKai', '霞鹜文楷', 'KaiTi', '楷体', serif"
            "宋体" -> "'CustomSong', 'Noto Serif SC', 'Songti SC', '宋体', serif"
            else -> "'CustomWenKai', 'LXGW WenKai', '霞鹜文楷', serif"
        }

        fun bgColor(): String = backgroundColorHex ?: if (isDark) "#1D2D35" else "#F5FAFA"
        fun textColor(): String = textColorHex ?: if (isDark) "#E8F0F2" else "#264653"
    }

    fun buildHtml(
        context: Context,
        chapter: EbookChapter,
        style: ReaderStyle = ReaderStyle(),
        query: String = ""
    ): String {
        val basePath = "file:///android_asset/"
        val bodyColor = style.textColor()
        val bgColor = style.bgColor()
        val queryArray = query.split(Regex("\\s+")).filter { it.isNotBlank() }
        val queryJson = queryArray.joinToString(",", "[", "]") { "\"${it.replace("\"", "\\\"")}\"" }
        val accentColor = "#2A9D8F"

        return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=3.0, user-scalable=yes">
        <style>
            @font-face { font-family: 'CustomFangSong'; src: url('${basePath}fonts/FangSong.ttf'); }
            @font-face { font-family: 'CustomWenKai'; src: url('${basePath}fonts/LXGWWenKai-Regular.ttf'); }
            @font-face { font-family: 'CustomSong'; src: url('${basePath}fonts/NotoSerifSC-Regular.otf'); }
            * { margin: 0; padding: 0; box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
            html { height: auto; }
            body {
                font-family: ${style.bodyFontFamily()};
                font-size: ${style.fontSize}px;
                line-height: ${style.lineHeight};
                letter-spacing: ${style.letterSpacing}em;
                color: $bodyColor;
                background-color: $bgColor;
                padding: ${style.margin}px ${style.margin}px 120px ${style.margin}px;
                text-align: justify;
                word-break: break-word;
                min-height: 100vh;
                overflow-y: visible;
                overflow-x: hidden;
                -webkit-overflow-scrolling: touch;
            }
            h1, h2, h3, h4, h5, h6 {
                font-family: ${style.titleFontFamily()};
                margin-top: 28px;
                margin-bottom: 18px;
                color: $bodyColor;
                text-align: center;
            }
            h1 { font-size: ${style.fontSize + 8}px; }
            h2 { font-size: ${style.fontSize + 6}px; }
            h3 { font-size: ${style.fontSize + 4}px; }
            p { margin-bottom: ${style.paragraphSpacing}px; text-indent: 2em; }
            p.no-indent { text-indent: 0; }
            blockquote { margin: 16px 0; padding: 12px 16px; border-left: 3px solid $accentColor; background: ${if (style.isDark) "#263C47" else "#E8F3F2"}; }
            img { max-width: 100%; height: auto; display: block; margin: 16px auto; }
            table { width: 100%; border-collapse: collapse; margin: 16px 0; }
            th, td { border: 1px solid ${if (style.isDark) "#4A6B75" else "#D5E8E4"}; padding: 8px; }
            th { background: ${if (style.isDark) "#263C47" else "#EDF6F5"}; }
            ul, ol { margin: 12px 0 12px 2em; }
            li { margin-bottom: 6px; }
            a { color: $accentColor; text-decoration: none; }
            pre { background: ${if (style.isDark) "#263C47" else "#EDF6F5"}; padding: 12px; overflow-x: auto; border-radius: 4px; }
            code { font-family: monospace; background: ${if (style.isDark) "#263C47" else "#EDF6F5"}; padding: 2px 4px; border-radius: 3px; }
            .chapter-title {
                font-family: ${style.titleFontFamily()};
                font-size: ${style.fontSize + 10}px;
                text-align: center;
                margin-bottom: 32px;
                margin-top: 8px;
                text-indent: 0;
            }
            .search-highlight {
                color: #8B4513 !important;
                font-weight: bold !important;
                font-family: "Microsoft YaHei", "微软雅黑", sans-serif !important;
            }
            .note-marker {
                background: linear-gradient(transparent 60%, ${if (style.isDark) "#E9C46A55" else "#E9C46A66"} 60%);
                border-radius: 2px;
            }
            ::selection { background: ${if (style.isDark) "#4ECDC4" else "#B7E4E0"}; color: ${if (style.isDark) "#1D2D35" else "#264653"}; }

        </style>
        <script>
            var queryWords = $queryJson;
            var pageTurnMode = "${style.pageTurnMode.name}";
            function toggleBars() {
                if (window.AndroidBridge && window.AndroidBridge.toggleBars) {
                    window.AndroidBridge.toggleBars();
                }
            }
            function pageTurn(direction) {
                window.scrollBy(0, direction * (window.innerHeight * 0.85));
            }
            function isInCenterZone(x, y) {
                var w = window.innerWidth;
                var h = window.innerHeight;
                return x > w * 0.25 && x < w * 0.75 && y > h * 0.2 && y < h * 0.8;
            }
            function isInLeftZone(x) { return x < window.innerWidth * 0.25; }
            function isInRightZone(x) { return x > window.innerWidth * 0.75; }
            function setupTapZones() {
                document.addEventListener('click', function(e) {
                    var selection = window.getSelection ? window.getSelection().toString().trim() : '';
                    if (selection.length > 0) return;
                    var x = e.clientX;
                    var y = e.clientY;
                    if (isInCenterZone(x, y)) {
                        e.preventDefault();
                        e.stopPropagation();
                        toggleBars();
                    } else if (pageTurnMode === 'TAP_PAGE') {
                        e.preventDefault();
                        e.stopPropagation();
                        if (isInLeftZone(x)) pageTurn(-1);
                        else if (isInRightZone(x)) pageTurn(1);
                    }
                });
            }
            function highlightQuery() {
                if (!queryWords || queryWords.length === 0) return;
                var body = document.body;
                var walker = document.createTreeWalker(body, NodeFilter.SHOW_TEXT, null, false);
                var nodes = [];
                var n;
                while (n = walker.nextNode()) { nodes.push(n); }
                nodes.forEach(function(node) {
                    var text = node.textContent;
                    var changed = false;
                    queryWords.forEach(function(q) {
                        var regex = new RegExp(q.replace(/[.*+?^${'$'}{}()|[\]\\\\]/g, '\\\\$&'), 'g');
                        if (regex.test(text)) {
                            changed = true;
                            text = text.replace(regex, '<span class="search-highlight">$&</span>');
                        }
                    });
                    if (changed) {
                        var span = document.createElement('span');
                        span.innerHTML = text;
                        node.parentNode.replaceChild(span, node);
                    }
                });
                var first = document.querySelector('.search-highlight');
                if (first) {
                    first.scrollIntoView({ behavior: 'smooth', block: 'center' });
                }
            }
            function clearHighlights() {
                document.querySelectorAll('.search-highlight').forEach(function(el) {
                    var parent = el.parentNode;
                    while (el.firstChild) parent.insertBefore(el.firstChild, el);
                    parent.removeChild(el);
                    parent.normalize();
                });
            }
            function getScrollPercent() {
                var h = document.documentElement;
                var b = document.body;
                var st = h.scrollTop || b.scrollTop;
                var sh = h.scrollHeight || b.scrollHeight;
                var ch = h.clientHeight;
                if (sh <= ch) return 0;
                return st / (sh - ch);
            }
            function scrollToPercent(pct) {
                var h = document.documentElement;
                var b = document.body;
                var sh = h.scrollHeight || b.scrollHeight;
                var ch = h.clientHeight;
                window.scrollTo({ top: (sh - ch) * pct, behavior: 'smooth' });
            }
            function notifySelection() {
                var text = window.getSelection ? window.getSelection().toString().trim() : '';
                if (text && window.AndroidBridge && window.AndroidBridge.onSelectionChange) {
                    window.AndroidBridge.onSelectionChange(text);
                }
            }
            document.addEventListener('selectionchange', function() {
                clearTimeout(window.__selectionTimer);
                window.__selectionTimer = setTimeout(notifySelection, 200);
            });
            document.addEventListener('DOMContentLoaded', function() {
                setupTapZones();
                highlightQuery();
            });
        </script>
        </head>
        <body>
            <h1 class="chapter-title">${escapeHtml(chapter.title)}</h1>
            ${chapter.content}
        </body>
        </html>
        """.trimIndent()
    }

    fun extractSnippet(text: String, keywords: List<String>, maxLength: Int = 200): String {
        if (keywords.isEmpty()) return text.take(maxLength)
        val lower = text.lowercase()
        val indices = keywords.mapNotNull { kw ->
            val idx = lower.indexOf(kw.lowercase())
            if (idx >= 0) idx else null
        }
        if (indices.isEmpty()) return text.take(maxLength)
        val center = indices.average().toInt()
        val half = maxLength / 2
        var start = (center - half).coerceAtLeast(0)
        var end = (center + half).coerceAtMost(text.length)
        while (start > 0 && text[start - 1] !in setOf('。', '！', '？', '\n', '.', '!', '?')) start--
        while (end < text.length && text[end] !in setOf('。', '！', '？', '\n', '.', '!', '?')) end++
        return text.substring(start, end).trim()
    }

    fun highlightSnippet(snippet: String, keywords: List<String>): String {
        var result = escapeHtml(snippet)
        keywords.forEach { kw ->
            val escaped = escapeHtml(kw)
            result = result.replace(
                Regex("(${Regex.escape(escaped)})", RegexOption.IGNORE_CASE),
                "<span class=\"search-highlight\">$1</span>"
            )
        }
        return result
    }

    private fun escapeHtml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
