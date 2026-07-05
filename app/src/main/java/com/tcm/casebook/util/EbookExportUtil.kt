package com.tcm.casebook.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SearchResultItem(
    val bookTitle: String,
    val author: String,
    val chapterTitle: String,
    val snippet: String,
    val keywords: List<String>
)

object EbookExportUtil {

    fun exportToMarkdown(context: Context, query: String, results: List<SearchResultItem>): File? {
        if (results.isEmpty()) return null
        return try {
            val dir = context.getExternalFilesDir("Export/检索结果")?.apply { mkdirs() } ?: return null
            val time = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(Date())
            val safeQuery = query.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(20)
            val file = File(dir, "检索结果_${safeQuery}_$time.md")
            file.writeText(buildMarkdown(query, results))
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun buildMarkdown(query: String, results: List<SearchResultItem>): String = buildString {
        appendLine("# 典籍检索结果")
        if (query.isNotBlank()) appendLine("- 检索词：$query")
        appendLine("- 结果数：${results.size}")
        appendLine("- 导出时间：${DateUtil.formatDateTime(System.currentTimeMillis())}")
        appendLine()
        results.forEachIndexed { index, item ->
            appendLine("## ${index + 1}. ${item.bookTitle}")
            if (item.author.isNotBlank()) appendLine("- 作者：${item.author}")
            appendLine("### ${item.chapterTitle}")
            appendLine("> ${item.snippet.replace("\n", " ")}")
            appendLine()
        }
    }

    suspend fun exportToDocx(context: Context, query: String, results: List<SearchResultItem>): File? =
        withContext(Dispatchers.IO) {
            DocxExporter.exportSearchResults(context, query, results)
        }

    fun shareFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = when (file.extension.lowercase(Locale.ROOT)) {
                "md" -> "text/markdown"
                "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                else -> "*/*"
            }
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "分享文件")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun shareFiles(context: Context, files: List<File>, title: String = "分享检索结果") {
        if (files.isEmpty()) {
            Toast.makeText(context, "没有可分享的文件", Toast.LENGTH_SHORT).show()
            return
        }
        val uris = files.map { file ->
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = mimeTypeFor(files.first())
                putExtra(Intent.EXTRA_STREAM, uris.first())
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "*/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            }
        }.apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun mimeTypeFor(file: File): String = when (file.extension.lowercase(Locale.ROOT)) {
        "md" -> "text/markdown"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        else -> "*/*"
    }
}
