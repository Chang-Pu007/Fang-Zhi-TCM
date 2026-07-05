package com.tcm.casebook.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tcm.casebook.data.dao.*
import com.tcm.casebook.data.entity.*

@Database(
    entities = [
        Patient::class,
        Visit::class,
        Prescription::class,
        TongueImage::class,
        MedicalCase::class,
        MedicalCaseTemplate::class,
        VisitTemplate::class,
        CustomGroup::class,
        Herb::class,
        Formula::class,
        ClassicQuote::class,
        PatentMedicine::class,
        MedicalBook::class,
        BookChapter::class,
        BookContent::class,
        BookNote::class,
        BookCorrection::class,
        NormativePhrase::class,
        KnowledgeModule::class,
        CustomNotebookItem::class,
        EbookBook::class,
        EbookChapter::class,
        EbookComment::class,
        EbookChapterFts::class,
        EbookNote::class,
        VisitCustomValue::class,
        RecycleBinItem::class,
        PatientDraft::class,
        PatientFieldConfig::class,
        PatientFemaleHistory::class,
        PatientCustomValue::class,
        Tag::class,
        FamousDoctorCase::class,
        TonguePhotoAnnotation::class,
        TermDictionary::class,
        HerbalClassic::class,
        Drug::class,
        ProprietaryDrug::class,
        Book::class,
        Meridian::class,
        Acupoint::class,
        FavoriteFormula::class
    ],
    version = 31,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun visitDao(): VisitDao
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun tongueImageDao(): TongueImageDao
    abstract fun medicalCaseDao(): MedicalCaseDao
    abstract fun medicalCaseTemplateDao(): MedicalCaseTemplateDao
    abstract fun visitTemplateDao(): VisitTemplateDao
    abstract fun customGroupDao(): CustomGroupDao
    abstract fun herbDao(): HerbDao
    abstract fun formulaDao(): FormulaDao
    abstract fun classicQuoteDao(): ClassicQuoteDao
    abstract fun patentMedicineDao(): PatentMedicineDao
    abstract fun medicalBookDao(): MedicalBookDao
    abstract fun bookChapterDao(): BookChapterDao
    abstract fun bookContentDao(): BookContentDao
    abstract fun bookNoteDao(): BookNoteDao
    abstract fun bookCorrectionDao(): BookCorrectionDao
    abstract fun normativePhraseDao(): NormativePhraseDao
    abstract fun knowledgeModuleDao(): KnowledgeModuleDao
    abstract fun customNotebookItemDao(): CustomNotebookItemDao
    abstract fun ebookBookDao(): EbookBookDao
    abstract fun ebookChapterDao(): EbookChapterDao
    abstract fun ebookCommentDao(): EbookCommentDao
    abstract fun ebookChapterFtsDao(): EbookChapterFtsDao
    abstract fun ebookNoteDao(): EbookNoteDao
    abstract fun recycleBinDao(): RecycleBinDao
    abstract fun patientDraftDao(): PatientDraftDao
    abstract fun patientFieldConfigDao(): PatientFieldConfigDao
    abstract fun patientFemaleHistoryDao(): PatientFemaleHistoryDao
    abstract fun patientCustomValueDao(): PatientCustomValueDao

    abstract fun visitCustomValueDao(): VisitCustomValueDao

    abstract fun tagDao(): TagDao
    abstract fun famousDoctorCaseDao(): FamousDoctorCaseDao
    abstract fun tonguePhotoAnnotationDao(): TonguePhotoAnnotationDao
    abstract fun termDictionaryDao(): TermDictionaryDao
    abstract fun herbalClassicDao(): HerbalClassicDao
    abstract fun drugDao(): DrugDao
    abstract fun proprietaryDrugDao(): ProprietaryDrugDao
    abstract fun bookDao(): BookDao
    abstract fun meridianDao(): MeridianDao
    abstract fun acupointDao(): AcupointDao
    abstract fun favoriteFormulaDao(): FavoriteFormulaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "casebook_database.db"
                )
                    .addMigrations(MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19, MIGRATION_19_20, MIGRATION_20_21, MIGRATION_21_22, MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25, MIGRATION_25_26, MIGRATION_26_27, MIGRATION_27_28, MIGRATION_28_29, MIGRATION_29_30, MIGRATION_30_31)
                .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
