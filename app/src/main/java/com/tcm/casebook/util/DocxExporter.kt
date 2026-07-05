package com.tcm.casebook.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.tcm.casebook.data.entity.MedicalCase
import com.tcm.casebook.data.model.CaseSection
import com.tcm.casebook.util.JsonUtil
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object DocxExporter {

    fun exportCase(context: Context, case: MedicalCase, patientName: String = ""): Uri? {
        return try {
            val exportDir = File(context.getExternalFilesDir(null), "Export").apply { mkdirs() }
            val safeName = (case.title.ifBlank { "未命名医案" }).replace(Regex("[\\\\/:*?\"<>|]"), "_")
            val file = File(exportDir, "${safeName}_${DateUtil.formatDate(case.updatedAt)}.docx")
            FileOutputStream(file).use { out ->
                ZipOutputStream(out).use { zip ->
                    addEntry(zip, "[Content_Types].xml", contentTypes())
                    addEntry(zip, "_rels/.rels", rels())
                    addEntry(zip, "word/_rels/document.xml.rels", documentRels())
                    addEntry(zip, "word/document.xml", documentXml(case, patientName))
                }
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun addEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun escapeXml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private fun contentTypes(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
          <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
          <Default Extension="xml" ContentType="application/xml"/>
          <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
        </Types>
    """.trimIndent()

    private fun rels(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
        </Relationships>
    """.trimIndent()

    private fun documentRels(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
        </Relationships>
    """.trimIndent()

    private fun documentXml(case: MedicalCase, patientName: String): String {
        val title = (case.title.ifBlank { "未命名医案" }).let { escapeXml(it) }
        val meta = buildString {
            if (patientName.isNotBlank()) append("患者：$patientName  ")
            append("更新时间：${DateUtil.formatDateTime(case.updatedAt)}")
        }.let { escapeXml(it) }
        val sections = JsonUtil.fromJsonList<CaseSection>(case.sections)

        val body = buildString {
            append("<w:p><w:pPr><w:pStyle w:val=\"Heading1\"/></w:pPr><w:r><w:t>$title</w:t></w:r></w:p>")
            append("<w:p><w:r><w:t>$meta</w:t></w:r></w:p>")
            sections.forEach { section ->
                append("<w:p><w:pPr><w:pStyle w:val=\"Heading2\"/></w:pPr><w:r><w:t>${escapeXml(section.name)}</w:t></w:r></w:p>")
                section.content.split("\n").filter { it.isNotBlank() }.forEach { line ->
                    append("<w:p><w:r><w:t>${escapeXml(line)}</w:t></w:r></w:p>")
                }
                section.annotations.forEach { annotation ->
                    append("<w:p><w:r><w:t>批注：${escapeXml(annotation.text)}</w:t></w:r></w:p>")
                }
            }
            append(sectPr())
        }

        return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"
                        xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
              <w:body>
                $body
              </w:body>
            </w:document>
        """.trimIndent()
    }

    private fun sectPr(): String = """
        <w:sectPr>
          <w:pgSz w:w="11906" w:h="16838"/>
          <w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440" w:header="720" w:footer="720" w:gutter="0"/>
        </w:sectPr>
    """.trimIndent()

    fun exportSearchResults(context: Context, query: String, results: List<SearchResultItem>): File? {
        return try {
            val exportDir = context.getExternalFilesDir("Export/检索结果")?.apply { mkdirs() } ?: return null
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(Date())
            val safeQuery = query.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(20)
            val file = File(exportDir, "检索结果_${safeQuery}_$timeStamp.docx")
            FileOutputStream(file).use { out ->
                ZipOutputStream(out).use { zip ->
                    addEntry(zip, "[Content_Types].xml", contentTypes())
                    addEntry(zip, "_rels/.rels", rels())
                    addEntry(zip, "word/_rels/document.xml.rels", documentRels())
                    addEntry(zip, "word/document.xml", searchDocumentXml(query, results))
                }
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun searchDocumentXml(query: String, results: List<SearchResultItem>): String {
        val title = escapeXml("典籍检索结果")
        val meta = buildString {
            if (query.isNotBlank()) append("检索词：${escapeXml(query)}  ")
            append("结果数：${results.size}  ")
            append("导出时间：${DateUtil.formatDateTime(System.currentTimeMillis())}")
        }

        val body = buildString {
            append("<w:p><w:pPr><w:pStyle w:val=\"Heading1\"/></w:pPr><w:r><w:t xml:space=\"preserve\">$title</w:t></w:r></w:p>")
            append("<w:p><w:r><w:t xml:space=\"preserve\">$meta</w:t></w:r></w:p>")
            results.forEachIndexed { index, item ->
                append("<w:p><w:pPr><w:pStyle w:val=\"Heading2\"/></w:pPr><w:r><w:t xml:space=\"preserve\">${index + 1}. ${escapeXml(item.bookTitle)}</w:t></w:r></w:p>")
                if (item.author.isNotBlank()) {
                    append("<w:p><w:r><w:t xml:space=\"preserve\">作者：${escapeXml(item.author)}</w:t></w:r></w:p>")
                }
                append("<w:p><w:pPr><w:pStyle w:val=\"Heading3\"/></w:pPr><w:r><w:t xml:space=\"preserve\">${escapeXml(item.chapterTitle)}</w:t></w:r></w:p>")
                append("<w:p>${highlightedRuns(item.snippet, item.keywords)}</w:p>")
            }
            append(sectPr())
        }

        return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"
                        xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
              <w:body>
                $body
              </w:body>
            </w:document>
        """.trimIndent()
    }

    private fun highlightedRuns(text: String, keywords: List<String>): String {
        val pattern = keywords.filter { it.isNotBlank() }.joinToString("|") { Regex.escape(it) }
        if (pattern.isBlank()) return normalRun(text)
        val regex = Regex("($pattern)", RegexOption.IGNORE_CASE)
        return regex.split(text).joinToString("") { token ->
            when {
                token.isEmpty() -> ""
                regex.matches(token) -> {
                    "<w:r><w:rPr><w:color w:val=\"8B4513\"/><w:b/></w:rPr><w:t xml:space=\"preserve\">${escapeXml(token)}</w:t></w:r>"
                }
                else -> normalRun(token)
            }
        }
    }

    private fun normalRun(text: String): String {
        return "<w:r><w:t xml:space=\"preserve\">${escapeXml(text)}</w:t></w:r>"
    }
}
