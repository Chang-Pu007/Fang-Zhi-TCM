package com.tcm.casebook.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE patients ADD COLUMN marked INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS visit_templates (
                templateId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                moduleConfigJson TEXT NOT NULL,
                mode TEXT NOT NULL,
                isDefault INTEGER NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                sortOrder INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS custom_groups (
                groupId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                templateId INTEGER,
                moduleId TEXT NOT NULL,
                name TEXT NOT NULL,
                hint TEXT NOT NULL,
                sort INTEGER NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_custom_groups_templateId ON custom_groups(templateId)")
    }
}

val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE custom_groups ADD COLUMN inputType TEXT NOT NULL DEFAULT 'text'")
        database.execSQL("ALTER TABLE custom_groups ADD COLUMN isRequired INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE custom_groups ADD COLUMN showInSummary INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE custom_groups ADD COLUMN fieldsJson TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS visit_custom_values (
                visitId INTEGER NOT NULL,
                moduleId TEXT NOT NULL,
                value TEXT NOT NULL,
                PRIMARY KEY(visitId, moduleId)
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_15_16 = object : Migration(15, 16) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tags (
                tagId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                color TEXT NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                presetId INTEGER,
                sortOrder INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_tags_category ON tags(category)")
        database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_tags_category_name ON tags(category, name)")
    }
}

val MIGRATION_16_17 = object : Migration(16, 17) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE herbs ADD COLUMN isMarked INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE formulas ADD COLUMN isMarked INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE patent_medicines ADD COLUMN isMarked INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE medical_cases ADD COLUMN isMarked INTEGER NOT NULL DEFAULT 0")
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS famous_doctor_cases (
                caseId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                doctorName TEXT NOT NULL,
                dynasty TEXT NOT NULL,
                symptoms TEXT NOT NULL,
                syndrome TEXT NOT NULL,
                treatment TEXT NOT NULL,
                prescriptionName TEXT NOT NULL,
                prescriptionComposition TEXT NOT NULL,
                caseText TEXT NOT NULL,
                tags TEXT NOT NULL,
                sourceBook TEXT NOT NULL,
                isMarked INTEGER NOT NULL,
                sourceType TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_famous_doctor_cases_doctorName ON famous_doctor_cases(doctorName)")
    }
}

val MIGRATION_17_18 = object : Migration(17, 18) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE medical_cases ADD COLUMN visitIdsJson TEXT NOT NULL DEFAULT ''")
        database.execSQL("ALTER TABLE medical_cases ADD COLUMN personalNote TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_18_19 = object : Migration(18, 19) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE famous_doctor_cases ADD COLUMN personalNote TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_19_20 = object : Migration(19, 20) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE tongue_images ADD COLUMN patientId INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE tongue_images ADD COLUMN photoType TEXT NOT NULL DEFAULT 'upper'")
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tongue_photo_annotations (
                annotationId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                imageId INTEGER NOT NULL,
                type TEXT NOT NULL,
                x REAL NOT NULL,
                y REAL NOT NULL,
                endX REAL NOT NULL,
                endY REAL NOT NULL,
                radius REAL NOT NULL,
                text TEXT NOT NULL,
                color TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_tongue_photo_annotations_imageId ON tongue_photo_annotations(imageId)")
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS term_dictionary (
                termId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                colloquial TEXT NOT NULL,
                standard TEXT NOT NULL,
                category TEXT NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                presetId INTEGER,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_term_dictionary_category ON term_dictionary(category)")
    }
}

val MIGRATION_22_23 = object : Migration(22, 23) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE visits ADD COLUMN patientSymptoms TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_21_22 = object : Migration(21, 22) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE drugs ADD COLUMN toxicity TEXT NOT NULL DEFAULT ''")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_drugs_toxicity ON drugs(toxicity)")

        // 将旧数据中混在 property 里的毒性描述提取到 toxicity 字段
        val cursor = database.query("SELECT drugId, property FROM drugs")
        val toxicPattern = Regex("[;；]([有大小剧无微]*毒)")
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("drugId"))
            val property = cursor.getString(cursor.getColumnIndexOrThrow("property")) ?: continue
            val match = toxicPattern.find(property)
            if (match != null) {
                val toxicity = match.groupValues[1].trim()
                val cleaned = property.replaceFirst(match.value, "").trimEnd('。')
                database.execSQL(
                    "UPDATE drugs SET toxicity = ?, property = ? WHERE drugId = ?",
                    arrayOf(toxicity, cleaned, id)
                )
            }
        }
        cursor.close()
    }
}

val MIGRATION_23_24 = object : Migration(23, 24) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS meridians (
                meridianId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                course TEXT NOT NULL,
                connection TEXT NOT NULL,
                indications TEXT NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                isMarked INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_meridians_category ON meridians(category)")
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS acupoints (
                acupointId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                code TEXT NOT NULL,
                meridianId INTEGER NOT NULL,
                meridianName TEXT NOT NULL,
                category TEXT NOT NULL,
                subCategory TEXT NOT NULL,
                location TEXT NOT NULL,
                anatomy TEXT NOT NULL,
                manipulation TEXT NOT NULL,
                indications TEXT NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                isMarked INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_acupoints_meridianId ON acupoints(meridianId)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_acupoints_category ON acupoints(category)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_acupoints_subCategory ON acupoints(subCategory)")
    }
}

val MIGRATION_20_21 = object : Migration(20, 21) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // 本草库（与 herbs 结构一致）
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS herbal_classics (
                classicId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                property TEXT NOT NULL,
                flavor TEXT NOT NULL,
                meridian TEXT NOT NULL,
                dosageMin REAL NOT NULL,
                dosageMax REAL NOT NULL,
                usageDetail TEXT NOT NULL,
                contraindications TEXT NOT NULL,
                attentionDetail TEXT NOT NULL,
                efficacy TEXT NOT NULL,
                processingVarieties TEXT NOT NULL,
                attachedHerbs TEXT NOT NULL,
                sourceClassics TEXT NOT NULL,
                classicExcerpts TEXT NOT NULL,
                modernResearch TEXT NOT NULL,
                notes TEXT NOT NULL,
                isToxic INTEGER NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                isMarked INTEGER NOT NULL,
                presetId INTEGER,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_herbal_classics_name ON herbal_classics(name)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_herbal_classics_category ON herbal_classics(category)")

        // 中药库（解析 herbs.txt 导入）
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS drugs (
                drugId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                property TEXT NOT NULL,
                flavor TEXT NOT NULL,
                meridian TEXT NOT NULL,
                usageDosage TEXT NOT NULL,
                efficacy TEXT NOT NULL,
                precautions TEXT NOT NULL,
                linkedClassicId INTEGER,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                isMarked INTEGER NOT NULL,
                sortOrder INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_drugs_name ON drugs(name)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_drugs_category ON drugs(category)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_drugs_property ON drugs(property)")

        // 中成药库（与 patent_medicines 结构一致）
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS proprietary_drugs (
                proprietaryDrugId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                brandName TEXT NOT NULL,
                composition TEXT NOT NULL,
                efficacy TEXT NOT NULL,
                indication TEXT NOT NULL,
                usage TEXT NOT NULL,
                contraindications TEXT NOT NULL,
                specification TEXT NOT NULL,
                category TEXT NOT NULL,
                sourceStandard TEXT NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                isMarked INTEGER NOT NULL,
                presetId INTEGER,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_proprietary_drugs_name ON proprietary_drugs(name)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_proprietary_drugs_category ON proprietary_drugs(category)")

        // 典籍库（与 medical_books 结构一致）
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS books (
                bookId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                author TEXT NOT NULL,
                dynasty TEXT NOT NULL,
                category TEXT NOT NULL,
                structureType TEXT NOT NULL,
                sourceType TEXT NOT NULL,
                isDeleted INTEGER NOT NULL,
                presetId INTEGER,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL("CREATE INDEX IF NOT EXISTS index_books_name ON books(name)")

        // 迁移已有数据（若旧表有数据且新表为空则复制）
        try {
            database.execSQL(
                """
                INSERT OR IGNORE INTO herbal_classics (
                    classicId, name, category, property, flavor, meridian, dosageMin, dosageMax,
                    usageDetail, contraindications, attentionDetail, efficacy, processingVarieties,
                    attachedHerbs, sourceClassics, classicExcerpts, modernResearch, notes, isToxic,
                    sourceType, isDeleted, isMarked, presetId, updatedAt
                )
                SELECT
                    herbId, name, category, property, flavor, meridian, dosageMin, dosageMax,
                    usageDetail, contraindications, attentionDetail, efficacy, processingVarieties,
                    attachedHerbs, sourceClassics, classicExcerpts, modernResearch, notes, isToxic,
                    sourceType, isDeleted, isMarked, presetId, updatedAt
                FROM herbs WHERE herbs.isDeleted = 0
                """.trimIndent()
            )
        } catch (_: Exception) { }
        try {
            database.execSQL(
                """
                INSERT OR IGNORE INTO proprietary_drugs (
                    proprietaryDrugId, name, brandName, composition, efficacy, indication, usage,
                    contraindications, specification, category, sourceStandard, sourceType, isDeleted,
                    isMarked, presetId, updatedAt
                )
                SELECT
                    medicineId, name, brandName, composition, efficacy, indication, usage,
                    contraindications, specification, category, sourceStandard, sourceType, isDeleted,
                    isMarked, presetId, updatedAt
                FROM patent_medicines WHERE patent_medicines.isDeleted = 0
                """.trimIndent()
            )
        } catch (_: Exception) { }
        try {
            database.execSQL(
                """
                INSERT OR IGNORE INTO books (
                    bookId, name, author, dynasty, category, structureType, sourceType, isDeleted,
                    presetId, updatedAt
                )
                SELECT
                    bookId, name, author, dynasty, category, structureType, sourceType, isDeleted,
                    presetId, updatedAt
                FROM medical_books WHERE medical_books.isDeleted = 0
                """.trimIndent()
            )
        } catch (_: Exception) { }
    }
}

val MIGRATION_24_25 = object : Migration(24, 25) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorite_formulas (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                sourceCaseId INTEGER NOT NULL,
                sourceCaseTitle TEXT NOT NULL,
                sourceDoctor TEXT NOT NULL,
                medicines TEXT NOT NULL,
                remark TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_25_26 = object : Migration(25, 26) {
    override fun migrate(database: SupportSQLiteDatabase) {
        try {
            database.execSQL("ALTER TABLE favorite_formulas ADD COLUMN sourceBook TEXT NOT NULL DEFAULT ''")
        } catch (_: Exception) { }
        try {
            database.execSQL("ALTER TABLE favorite_formulas ADD COLUMN customTags TEXT NOT NULL DEFAULT ''")
        } catch (_: Exception) { }
    }
}

val MIGRATION_26_27 = object : Migration(26, 27) {
    override fun migrate(database: SupportSQLiteDatabase) {
        try {
            database.execSQL("ALTER TABLE drugs ADD COLUMN drugIntroduction TEXT NOT NULL DEFAULT ''")
        } catch (_: Exception) { }
        try {
            database.execSQL("ALTER TABLE drugs ADD COLUMN classicAnnotations TEXT NOT NULL DEFAULT ''")
        } catch (_: Exception) { }
        try {
            database.execSQL("ALTER TABLE drugs ADD COLUMN modernResearch TEXT NOT NULL DEFAULT ''")
        } catch (_: Exception) { }
    }
}

val MIGRATION_27_28 = object : Migration(27, 28) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // 清除中药饮片库的预置145味药，保留表结构和功能
        try {
            database.execSQL("DELETE FROM herbs WHERE sourceType = '预置'")
        } catch (_: Exception) { }
        try {
            database.execSQL("DELETE FROM herbs WHERE sourceType = '预置' OR sourceType = ''")
        } catch (_: Exception) { }
        try {
            database.execSQL("DELETE FROM herbs")
        } catch (_: Exception) { }
    }
}

val MIGRATION_28_29 = object : Migration(28, 29) {
    override fun migrate(database: SupportSQLiteDatabase) {
        try {
            database.execSQL("ALTER TABLE herbs ADD COLUMN toxicity TEXT NOT NULL DEFAULT ''")
        } catch (_: Exception) { }
    }
}

val MIGRATION_29_30 = object : Migration(29, 30) {
    override fun migrate(database: SupportSQLiteDatabase) {
        try { database.execSQL("ALTER TABLE formulas ADD COLUMN category TEXT NOT NULL DEFAULT ''") } catch (_: Exception) { }
        try { database.execSQL("ALTER TABLE formulas ADD COLUMN dosageForm TEXT NOT NULL DEFAULT ''") } catch (_: Exception) { }
        try { database.execSQL("ALTER TABLE formulas ADD COLUMN formulaSong TEXT NOT NULL DEFAULT ''") } catch (_: Exception) { }
        try { database.execSQL("ALTER TABLE formulas ADD COLUMN originalComposition TEXT NOT NULL DEFAULT ''") } catch (_: Exception) { }
        try { database.execSQL("ALTER TABLE formulas ADD COLUMN dosagePerTime TEXT NOT NULL DEFAULT ''") } catch (_: Exception) { }
        try { database.execSQL("ALTER TABLE formulas ADD COLUMN differentiationPoints TEXT NOT NULL DEFAULT ''") } catch (_: Exception) { }
    }
}

val MIGRATION_30_31 = object : Migration(30, 31) {
    override fun migrate(database: SupportSQLiteDatabase) {
        try { database.execSQL("ALTER TABLE formulas ADD COLUMN subCategory TEXT NOT NULL DEFAULT ''") } catch (_: Exception) { }
    }
}
