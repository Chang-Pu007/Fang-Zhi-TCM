package com.tcm.casebook.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.tcm.casebook.data.entity.*
import com.tcm.casebook.data.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object KnowledgeExportUtil {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Serializable
    data class CustomNotebookExport(
        val moduleId: Long = 0,
        val title: String = "",
        val content: String = "",
        val images: String? = null,
        val createdAt: Long = 0,
        val updatedAt: Long = 0
    )

    @Serializable
    data class ExportWrapper<T>(val items: List<T> = emptyList())

    enum class ConflictStrategy { SKIP, OVERWRITE, RENAME }

    data class ImportResult(
        val herbs: Int = 0,
        val formulas: Int = 0,
        val patents: Int = 0,
        val books: Int = 0,
        val modules: Int = 0,
        val notebooks: Int = 0,
        val skipped: Int = 0,
        val renamed: Int = 0
    )

    suspend fun exportAllKnowledge(context: Context, repo: AppRepository): Uri? = withContext(Dispatchers.IO) {
        val baseDir = context.getExternalFilesDir(null) ?: context.filesDir
        val exportDir = File(baseDir, "KnowledgeExport").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(Date())
        val zipFile = File(exportDir, "中医知识库_$timeStamp.zip")

        val herbs = repo.herbDao.getAll().first().filter { !it.isDeleted }
        val formulas = repo.formulaDao.getAll().first().filter { !it.isDeleted }
        val patents = repo.patentMedicineDao.getAll().first().filter { !it.isDeleted }
        val books = repo.medicalBookDao.getAll().first().filter { !it.isDeleted }
        val modules = repo.knowledgeModuleDao.getAll().first().filter { !it.isDeleted }
        val notebooks = repo.customNotebookItemDao.getAll().first()

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            zos.putJsonEntry("herbs.json", ExportWrapper(herbs.map { it.toPreset() }))
            zos.putJsonEntry("formulas.json", ExportWrapper(formulas.map { it.toPreset() }))
            zos.putJsonEntry("patents.json", ExportWrapper(patents.map { it.toPreset() }))
            zos.putJsonEntry("modules.json", ExportWrapper(modules.map { it.toPreset() }))
            zos.putJsonEntry("custom_notebooks.json", ExportWrapper(notebooks.map { it.toExport() }))

            val bookPresets = books.map { book ->
                val chapters = repo.bookChapterDao.getByBook(book.bookId).first()
                book.toPreset(chapters, repo)
            }
            zos.putJsonEntry("books.json", ExportWrapper(bookPresets))
        }

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", zipFile)
    }

    private inline fun <reified T> ZipOutputStream.putJsonEntry(name: String, data: ExportWrapper<T>) {
        val serializer = ExportWrapper.serializer(kotlinx.serialization.serializer<T>())
        putNextEntry(ZipEntry(name))
        write(json.encodeToString(serializer, data).toByteArray(Charsets.UTF_8))
        closeEntry()
    }

    suspend fun importKnowledge(
        context: Context,
        repo: AppRepository,
        uri: Uri,
        strategy: ConflictStrategy = ConflictStrategy.RENAME
    ): ImportResult = withContext(Dispatchers.IO) {
        var result = ImportResult()
        context.contentResolver.openInputStream(uri)?.use { input ->
            val fileName = uri.lastPathSegment ?: ""
            val buffered = if (input.markSupported()) input else java.io.BufferedInputStream(input)
            result = if (fileName.endsWith(".zip", ignoreCase = true) || isZipStream(buffered)) {
                importFromZip(buffered, repo, strategy)
            } else {
                val text = buffered.bufferedReader().use { it.readText() }
                importJsonByName(fileName, text, repo, strategy)
            }
        }
        result
    }

    private fun isZipStream(input: java.io.InputStream): Boolean {
        return try {
            val header = ByteArray(2)
            input.mark(4)
            input.read(header)
            input.reset()
            header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun importFromZip(input: java.io.InputStream, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        var result = ImportResult()
        ZipInputStream(input).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.endsWith(".json", ignoreCase = true)) {
                    val text = zis.readBytes().toString(Charsets.UTF_8)
                    val part = importJsonByName(entry.name, text, repo, strategy)
                    result = result.merge(part)
                }
                entry = zis.nextEntry
            }
        }
        return result
    }

    private fun ImportResult.merge(other: ImportResult): ImportResult = ImportResult(
        herbs = herbs + other.herbs,
        formulas = formulas + other.formulas,
        patents = patents + other.patents,
        books = books + other.books,
        modules = modules + other.modules,
        notebooks = notebooks + other.notebooks,
        skipped = skipped + other.skipped,
        renamed = renamed + other.renamed
    )

    private suspend fun importJsonByName(fileName: String, text: String, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        return try {
            when {
                fileName.contains("herbs", ignoreCase = true) -> importHerbs(text, repo, strategy)
                fileName.contains("formulas", ignoreCase = true) -> importFormulas(text, repo, strategy)
                fileName.contains("patents", ignoreCase = true) -> importPatents(text, repo, strategy)
                fileName.contains("books", ignoreCase = true) -> importBooks(text, repo, strategy)
                fileName.contains("modules", ignoreCase = true) -> importModules(text, repo, strategy)
                fileName.contains("custom_notebooks", ignoreCase = true) -> importNotebooks(text, repo, strategy)
                else -> ImportResult()
            }
        } catch (e: Exception) {
            ImportResult()
        }
    }

    private suspend fun importHerbs(text: String, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        val data = json.decodeFromString<ExportWrapper<PresetDataImporter.HerbPreset>>(text)
        var count = 0
        var skipped = 0
        var renamed = 0
        data.items.forEach { h ->
            val existing = repo.getHerbByName(h.name)
            val name = resolveName(existing?.name, h.name, strategy) { n ->
                if (repo.getHerbByName(n) != null) Unit else null
            }
            if (name == null) {
                skipped++
                return@forEach
            }
            if (name != h.name) renamed++
            repo.saveHerb(
                Herb(
                    name = name,
                    category = h.category,
                    property = h.property,
                    flavor = h.flavor,
                    meridian = h.meridian,
                    dosageMin = h.dosageMin,
                    dosageMax = h.dosageMax,
                    usageDetail = h.usageDetail,
                    contraindications = h.contraindications,
                    attentionDetail = h.attentionDetail,
                    efficacy = h.efficacy,
                    processingVarieties = JsonUtil.toJson(h.processingVarieties ?: emptyList()),
                    attachedHerbs = JsonUtil.toJson(h.attachedHerbs ?: emptyList()),
                    sourceClassics = JsonUtil.toJson(h.sourceClassics ?: emptyList()),
                    classicExcerpts = JsonUtil.toJson(h.classicExcerpts ?: emptyList()),
                    modernResearch = h.modernResearch,
                    isToxic = h.isToxic,
                    sourceType = "自定义"
                )
            )
            count++
        }
        return ImportResult(herbs = count, skipped = skipped, renamed = renamed)
    }

    private suspend fun importFormulas(text: String, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        val data = json.decodeFromString<ExportWrapper<PresetDataImporter.FormulaPreset>>(text)
        var count = 0
        var skipped = 0
        var renamed = 0
        data.items.forEach { f ->
            val existing = repo.formulaDao.getAll().first().find { it.name == f.name }
            val name = resolveName(existing?.name, f.name, strategy) { n ->
                if (repo.formulaDao.getAll().first().any { it.name == n }) Unit else null
            }
            if (name == null) {
                skipped++
                return@forEach
            }
            if (name != f.name) renamed++
            repo.saveFormula(
                Formula(
                    name = name,
                    category = f.category,
                    subCategory = f.subCategory,
                    dosageForm = f.dosageForm,
                    source = f.source,
                    formulaSong = f.formulaSong,
                    originalComposition = f.originalComposition,
                    dosagePerTime = f.dosagePerTime,
                    efficacy = f.efficacy,
                    indication = f.indication,
                    differentiationPoints = f.differentiationPoints,
                    composition = JsonUtil.toJson(f.composition ?: emptyList()),
                    analysis = f.analysis,
                    pageNumber = f.pageNumber,
                    originalText = f.originalText,
                    sourceType = "自定义"
                )
            )
            count++
        }
        return ImportResult(formulas = count, skipped = skipped, renamed = renamed)
    }

    private suspend fun importPatents(text: String, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        val data = json.decodeFromString<ExportWrapper<PresetDataImporter.PatentMedicinePreset>>(text)
        var count = 0
        var skipped = 0
        var renamed = 0
        data.items.forEach { m ->
            val existing = repo.patentMedicineDao.getAll().first().find { it.name == m.name }
            val name = resolveName(existing?.name, m.name, strategy) { n ->
                if (repo.patentMedicineDao.getAll().first().any { it.name == n }) Unit else null
            }
            if (name == null) {
                skipped++
                return@forEach
            }
            if (name != m.name) renamed++
            repo.savePatentMedicine(
                PatentMedicine(
                    name = name,
                    brandName = m.brandName,
                    composition = m.composition,
                    efficacy = m.efficacy,
                    indication = m.indication,
                    usage = m.usage,
                    contraindications = m.contraindications,
                    specification = m.specification,
                    category = m.category,
                    sourceStandard = m.sourceStandard,
                    sourceType = "自定义"
                )
            )
            count++
        }
        return ImportResult(patents = count, skipped = skipped, renamed = renamed)
    }

    private suspend fun importBooks(text: String, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        val data = json.decodeFromString<ExportWrapper<PresetDataImporter.BookPreset>>(text)
        var count = 0
        var skipped = 0
        var renamed = 0
        data.items.forEach { b ->
            val existing = repo.medicalBookDao.getAll().first().find { it.name == b.name }
            val name = resolveName(existing?.name, b.name, strategy) { n ->
                if (repo.medicalBookDao.getAll().first().any { it.name == n }) Unit else null
            }
            if (name == null) {
                skipped++
                return@forEach
            }
            if (name != b.name) renamed++
            val bookId = repo.saveBook(
                MedicalBook(
                    name = name,
                    author = b.author,
                    dynasty = b.dynasty,
                    category = b.category,
                    structureType = b.structureType,
                    sourceType = "自定义"
                )
            )
            importChaptersRecursive(repo, bookId, b.chapters)
            count++
        }
        return ImportResult(books = count, skipped = skipped, renamed = renamed)
    }

    private suspend fun importModules(text: String, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        val data = json.decodeFromString<ExportWrapper<PresetDataImporter.KnowledgeModulePreset>>(text)
        var count = 0
        var skipped = 0
        var renamed = 0
        data.items.forEach { m ->
            val existing = repo.knowledgeModuleDao.getAll().first()
                .find { it.name == m.name && it.category == m.category }
            val name = resolveName(existing?.name, m.name, strategy) { n ->
                if (repo.knowledgeModuleDao.getAll().first().any { it.name == n && it.category == m.category }) Unit else null
            }
            if (name == null) {
                skipped++
                return@forEach
            }
            if (name != m.name) renamed++
            repo.saveKnowledgeModule(
                KnowledgeModule(
                    name = name,
                    iconName = m.iconName,
                    category = m.category,
                    sortOrder = m.sortOrder,
                    sourceType = "自定义"
                )
            )
            count++
        }
        return ImportResult(modules = count, skipped = skipped, renamed = renamed)
    }

    private suspend fun importNotebooks(text: String, repo: AppRepository, strategy: ConflictStrategy): ImportResult {
        val data = json.decodeFromString<ExportWrapper<CustomNotebookExport>>(text)
        var count = 0
        data.items.forEach { item ->
            repo.saveCustomNotebookItem(
                CustomNotebookItem(
                    moduleId = item.moduleId,
                    title = item.title,
                    content = item.content,
                    images = item.images,
                    createdAt = item.createdAt,
                    updatedAt = item.updatedAt
                )
            )
            count++
        }
        return ImportResult(notebooks = count)
    }

    private suspend fun importChaptersRecursive(
        repo: AppRepository,
        bookId: Long,
        chapters: List<PresetDataImporter.ChapterPreset>,
        parentId: Long? = null
    ) {
        chapters.forEachIndexed { index, chapter ->
            val chapterId = repo.saveChapter(
                BookChapter(
                    bookId = bookId,
                    parentChapterId = parentId,
                    title = chapter.title,
                    sequence = if (chapter.sequence == 0) index else chapter.sequence,
                    level = chapter.level
                )
            )
            val contents = chapter.contents.mapIndexed { i, c ->
                BookContent(
                    chapterId = chapterId,
                    sequence = if (c.sequence == 0) i else c.sequence,
                    originalText = c.originalText,
                    annotation = c.annotation,
                    translation = c.translation
                )
            }
            if (contents.isNotEmpty()) repo.saveContents(contents)
            if (chapter.children.isNotEmpty()) {
                importChaptersRecursive(repo, bookId, chapter.children, chapterId)
            }
        }
    }

    private suspend fun resolveName(
        existingName: String?,
        originalName: String,
        strategy: ConflictStrategy,
        exists: suspend (String) -> Any?
    ): String? {
        if (existingName == null) return originalName
        return when (strategy) {
            ConflictStrategy.SKIP -> null
            ConflictStrategy.OVERWRITE -> originalName
            ConflictStrategy.RENAME -> {
                var suffix = 1
                var candidate: String
                do {
                    candidate = "${originalName}_导入$suffix"
                    suffix++
                } while (exists(candidate) != null)
                candidate
            }
        }
    }

    private fun Herb.toPreset(): PresetDataImporter.HerbPreset = PresetDataImporter.HerbPreset(
        name = name,
        category = category,
        property = property,
        flavor = flavor,
        meridian = meridian,
        dosageMin = dosageMin,
        dosageMax = dosageMax,
        usageDetail = usageDetail,
        contraindications = contraindications,
        attentionDetail = attentionDetail,
        efficacy = efficacy,
        processingVarieties = JsonUtil.fromJsonList(processingVarieties),
        attachedHerbs = JsonUtil.fromJsonList(attachedHerbs),
        sourceClassics = JsonUtil.fromJsonList(sourceClassics),
        classicExcerpts = JsonUtil.fromJsonList(classicExcerpts),
        modernResearch = modernResearch,
        isToxic = isToxic
    )

    private fun Formula.toPreset(): PresetDataImporter.FormulaPreset = PresetDataImporter.FormulaPreset(
        name = name,
        category = category,
        subCategory = subCategory,
        dosageForm = dosageForm,
        source = source,
        formulaSong = formulaSong,
        originalComposition = originalComposition,
        dosagePerTime = dosagePerTime,
        efficacy = efficacy,
        indication = indication,
        differentiationPoints = differentiationPoints,
        composition = JsonUtil.fromJsonList(composition),
        analysis = analysis,
        pageNumber = pageNumber,
        originalText = originalText
    )

    private fun PatentMedicine.toPreset(): PresetDataImporter.PatentMedicinePreset = PresetDataImporter.PatentMedicinePreset(
        name = name,
        brandName = brandName,
        composition = composition,
        efficacy = efficacy,
        indication = indication,
        usage = usage,
        contraindications = contraindications,
        specification = specification,
        category = category,
        sourceStandard = sourceStandard
    )

    private fun KnowledgeModule.toPreset(): PresetDataImporter.KnowledgeModulePreset = PresetDataImporter.KnowledgeModulePreset(
        name = name,
        iconName = iconName,
        category = category,
        sortOrder = sortOrder
    )

    private fun CustomNotebookItem.toExport(): CustomNotebookExport = CustomNotebookExport(
        moduleId = moduleId,
        title = title,
        content = content,
        images = images,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private suspend fun MedicalBook.toPreset(chapters: List<BookChapter>, repo: AppRepository): PresetDataImporter.BookPreset = PresetDataImporter.BookPreset(
        name = name,
        author = author,
        dynasty = dynasty,
        category = category,
        structureType = structureType,
        chapters = chapters.filter { it.parentChapterId == null }.map { it.toPreset(repo) }
    )

    private suspend fun BookChapter.toPreset(repo: AppRepository): PresetDataImporter.ChapterPreset {
        val children = repo.bookChapterDao.getByBook(bookId).first()
            .filter { it.parentChapterId == chapterId }
            .map { it.toPreset(repo) }
        val contents = repo.bookContentDao.getByChapter(chapterId).first()
            .map { it.toPreset() }
        return PresetDataImporter.ChapterPreset(
            title = title,
            level = level,
            sequence = sequence,
            contents = contents,
            children = children
        )
    }

    private fun BookContent.toPreset(): PresetDataImporter.ContentPreset = PresetDataImporter.ContentPreset(
        sequence = sequence,
        originalText = originalText,
        annotation = annotation,
        translation = translation
    )
}
