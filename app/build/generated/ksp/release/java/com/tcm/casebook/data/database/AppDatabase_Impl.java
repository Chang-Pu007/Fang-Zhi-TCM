package com.tcm.casebook.data.database;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.FtsTableInfo;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.tcm.casebook.data.dao.AcupointDao;
import com.tcm.casebook.data.dao.AcupointDao_Impl;
import com.tcm.casebook.data.dao.BookChapterDao;
import com.tcm.casebook.data.dao.BookChapterDao_Impl;
import com.tcm.casebook.data.dao.BookContentDao;
import com.tcm.casebook.data.dao.BookContentDao_Impl;
import com.tcm.casebook.data.dao.BookCorrectionDao;
import com.tcm.casebook.data.dao.BookCorrectionDao_Impl;
import com.tcm.casebook.data.dao.BookDao;
import com.tcm.casebook.data.dao.BookDao_Impl;
import com.tcm.casebook.data.dao.BookNoteDao;
import com.tcm.casebook.data.dao.BookNoteDao_Impl;
import com.tcm.casebook.data.dao.ClassicQuoteDao;
import com.tcm.casebook.data.dao.ClassicQuoteDao_Impl;
import com.tcm.casebook.data.dao.CustomGroupDao;
import com.tcm.casebook.data.dao.CustomGroupDao_Impl;
import com.tcm.casebook.data.dao.CustomNotebookItemDao;
import com.tcm.casebook.data.dao.CustomNotebookItemDao_Impl;
import com.tcm.casebook.data.dao.DrugDao;
import com.tcm.casebook.data.dao.DrugDao_Impl;
import com.tcm.casebook.data.dao.EbookBookDao;
import com.tcm.casebook.data.dao.EbookBookDao_Impl;
import com.tcm.casebook.data.dao.EbookChapterDao;
import com.tcm.casebook.data.dao.EbookChapterDao_Impl;
import com.tcm.casebook.data.dao.EbookChapterFtsDao;
import com.tcm.casebook.data.dao.EbookChapterFtsDao_Impl;
import com.tcm.casebook.data.dao.EbookCommentDao;
import com.tcm.casebook.data.dao.EbookCommentDao_Impl;
import com.tcm.casebook.data.dao.EbookNoteDao;
import com.tcm.casebook.data.dao.EbookNoteDao_Impl;
import com.tcm.casebook.data.dao.FamousDoctorCaseDao;
import com.tcm.casebook.data.dao.FamousDoctorCaseDao_Impl;
import com.tcm.casebook.data.dao.FavoriteFormulaDao;
import com.tcm.casebook.data.dao.FavoriteFormulaDao_Impl;
import com.tcm.casebook.data.dao.FormulaDao;
import com.tcm.casebook.data.dao.FormulaDao_Impl;
import com.tcm.casebook.data.dao.HerbDao;
import com.tcm.casebook.data.dao.HerbDao_Impl;
import com.tcm.casebook.data.dao.HerbalClassicDao;
import com.tcm.casebook.data.dao.HerbalClassicDao_Impl;
import com.tcm.casebook.data.dao.KnowledgeModuleDao;
import com.tcm.casebook.data.dao.KnowledgeModuleDao_Impl;
import com.tcm.casebook.data.dao.MedicalBookDao;
import com.tcm.casebook.data.dao.MedicalBookDao_Impl;
import com.tcm.casebook.data.dao.MedicalCaseDao;
import com.tcm.casebook.data.dao.MedicalCaseDao_Impl;
import com.tcm.casebook.data.dao.MedicalCaseTemplateDao;
import com.tcm.casebook.data.dao.MedicalCaseTemplateDao_Impl;
import com.tcm.casebook.data.dao.MeridianDao;
import com.tcm.casebook.data.dao.MeridianDao_Impl;
import com.tcm.casebook.data.dao.NormativePhraseDao;
import com.tcm.casebook.data.dao.NormativePhraseDao_Impl;
import com.tcm.casebook.data.dao.PatentMedicineDao;
import com.tcm.casebook.data.dao.PatentMedicineDao_Impl;
import com.tcm.casebook.data.dao.PatientCustomValueDao;
import com.tcm.casebook.data.dao.PatientCustomValueDao_Impl;
import com.tcm.casebook.data.dao.PatientDao;
import com.tcm.casebook.data.dao.PatientDao_Impl;
import com.tcm.casebook.data.dao.PatientDraftDao;
import com.tcm.casebook.data.dao.PatientDraftDao_Impl;
import com.tcm.casebook.data.dao.PatientFemaleHistoryDao;
import com.tcm.casebook.data.dao.PatientFemaleHistoryDao_Impl;
import com.tcm.casebook.data.dao.PatientFieldConfigDao;
import com.tcm.casebook.data.dao.PatientFieldConfigDao_Impl;
import com.tcm.casebook.data.dao.PrescriptionDao;
import com.tcm.casebook.data.dao.PrescriptionDao_Impl;
import com.tcm.casebook.data.dao.ProprietaryDrugDao;
import com.tcm.casebook.data.dao.ProprietaryDrugDao_Impl;
import com.tcm.casebook.data.dao.RecycleBinDao;
import com.tcm.casebook.data.dao.RecycleBinDao_Impl;
import com.tcm.casebook.data.dao.TagDao;
import com.tcm.casebook.data.dao.TagDao_Impl;
import com.tcm.casebook.data.dao.TermDictionaryDao;
import com.tcm.casebook.data.dao.TermDictionaryDao_Impl;
import com.tcm.casebook.data.dao.TongueImageDao;
import com.tcm.casebook.data.dao.TongueImageDao_Impl;
import com.tcm.casebook.data.dao.TonguePhotoAnnotationDao;
import com.tcm.casebook.data.dao.TonguePhotoAnnotationDao_Impl;
import com.tcm.casebook.data.dao.VisitCustomValueDao;
import com.tcm.casebook.data.dao.VisitCustomValueDao_Impl;
import com.tcm.casebook.data.dao.VisitDao;
import com.tcm.casebook.data.dao.VisitDao_Impl;
import com.tcm.casebook.data.dao.VisitTemplateDao;
import com.tcm.casebook.data.dao.VisitTemplateDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile PatientDao _patientDao;

  private volatile VisitDao _visitDao;

  private volatile PrescriptionDao _prescriptionDao;

  private volatile TongueImageDao _tongueImageDao;

  private volatile MedicalCaseDao _medicalCaseDao;

  private volatile MedicalCaseTemplateDao _medicalCaseTemplateDao;

  private volatile VisitTemplateDao _visitTemplateDao;

  private volatile CustomGroupDao _customGroupDao;

  private volatile HerbDao _herbDao;

  private volatile FormulaDao _formulaDao;

  private volatile ClassicQuoteDao _classicQuoteDao;

  private volatile PatentMedicineDao _patentMedicineDao;

  private volatile MedicalBookDao _medicalBookDao;

  private volatile BookChapterDao _bookChapterDao;

  private volatile BookContentDao _bookContentDao;

  private volatile BookNoteDao _bookNoteDao;

  private volatile BookCorrectionDao _bookCorrectionDao;

  private volatile NormativePhraseDao _normativePhraseDao;

  private volatile KnowledgeModuleDao _knowledgeModuleDao;

  private volatile CustomNotebookItemDao _customNotebookItemDao;

  private volatile EbookBookDao _ebookBookDao;

  private volatile EbookChapterDao _ebookChapterDao;

  private volatile EbookCommentDao _ebookCommentDao;

  private volatile EbookChapterFtsDao _ebookChapterFtsDao;

  private volatile EbookNoteDao _ebookNoteDao;

  private volatile RecycleBinDao _recycleBinDao;

  private volatile PatientDraftDao _patientDraftDao;

  private volatile PatientFieldConfigDao _patientFieldConfigDao;

  private volatile PatientFemaleHistoryDao _patientFemaleHistoryDao;

  private volatile PatientCustomValueDao _patientCustomValueDao;

  private volatile VisitCustomValueDao _visitCustomValueDao;

  private volatile TagDao _tagDao;

  private volatile FamousDoctorCaseDao _famousDoctorCaseDao;

  private volatile TonguePhotoAnnotationDao _tonguePhotoAnnotationDao;

  private volatile TermDictionaryDao _termDictionaryDao;

  private volatile HerbalClassicDao _herbalClassicDao;

  private volatile DrugDao _drugDao;

  private volatile ProprietaryDrugDao _proprietaryDrugDao;

  private volatile BookDao _bookDao;

  private volatile MeridianDao _meridianDao;

  private volatile AcupointDao _acupointDao;

  private volatile FavoriteFormulaDao _favoriteFormulaDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(31) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `patients` (`patientId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `gender` TEXT NOT NULL, `birthDate` INTEGER NOT NULL, `age` INTEGER NOT NULL, `marriage` TEXT NOT NULL, `occupation` TEXT NOT NULL, `address` TEXT NOT NULL, `phone` TEXT NOT NULL, `medicalHistory` TEXT NOT NULL, `surgeryHistory` TEXT NOT NULL, `traumaHistory` TEXT NOT NULL, `allergyHistory` TEXT NOT NULL, `familyHistory` TEXT NOT NULL, `femaleProfile` TEXT NOT NULL, `maleProfile` TEXT NOT NULL, `marked` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `visits` (`visitId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `patientId` INTEGER NOT NULL, `visitType` TEXT NOT NULL, `visitDate` INTEGER NOT NULL, `chiefComplaint` TEXT NOT NULL, `presentIllness` TEXT NOT NULL, `patientSymptoms` TEXT NOT NULL, `inspection` TEXT NOT NULL, `auscultationOlfaction` TEXT NOT NULL, `inquiry` TEXT NOT NULL, `palpation` TEXT NOT NULL, `syndromeDifferentiation` TEXT NOT NULL, `treatmentPrinciple` TEXT NOT NULL, `syndromeBasis` TEXT NOT NULL, `prescriptionId` INTEGER NOT NULL, `doctorAdvice` TEXT NOT NULL, `efficacyEvaluation` TEXT NOT NULL, `tags` TEXT NOT NULL, `isUpgradedToCase` INTEGER NOT NULL, `previousVisitId` INTEGER, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`patientId`) REFERENCES `patients`(`patientId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `prescriptions` (`prescriptionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `visitId` INTEGER NOT NULL, `formulaName` TEXT NOT NULL, `medicines` TEXT NOT NULL, `patentMedicines` TEXT NOT NULL, `totalDoses` INTEGER NOT NULL, `decoctionMethod` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`visitId`) REFERENCES `visits`(`visitId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `tongue_images` (`imageId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `visitId` INTEGER NOT NULL, `patientId` INTEGER NOT NULL, `filePath` TEXT NOT NULL, `thumbnailPath` TEXT NOT NULL, `captureTime` INTEGER NOT NULL, `notes` TEXT NOT NULL, `photoType` TEXT NOT NULL, FOREIGN KEY(`visitId`) REFERENCES `visits`(`visitId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `medical_cases` (`caseId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `visitId` INTEGER NOT NULL, `templateId` INTEGER NOT NULL, `title` TEXT NOT NULL, `sections` TEXT NOT NULL, `tags` TEXT NOT NULL, `efficacyEvaluation` TEXT NOT NULL, `difficultyLevel` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `visitIdsJson` TEXT NOT NULL, `personalNote` TEXT NOT NULL, FOREIGN KEY(`visitId`) REFERENCES `visits`(`visitId`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`templateId`) REFERENCES `medical_case_templates`(`templateId`) ON UPDATE NO ACTION ON DELETE SET DEFAULT )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `medical_case_templates` (`templateId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `groups` TEXT NOT NULL, `isDefault` INTEGER NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `visit_templates` (`templateId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `category` TEXT NOT NULL, `moduleConfigJson` TEXT NOT NULL, `mode` TEXT NOT NULL, `isDefault` INTEGER NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `custom_groups` (`groupId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `templateId` INTEGER, `moduleId` TEXT NOT NULL, `name` TEXT NOT NULL, `hint` TEXT NOT NULL, `sort` INTEGER NOT NULL, `inputType` TEXT NOT NULL, `isRequired` INTEGER NOT NULL, `showInSummary` INTEGER NOT NULL, `fieldsJson` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `herbs` (`herbId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `property` TEXT NOT NULL, `flavor` TEXT NOT NULL, `meridian` TEXT NOT NULL, `dosageMin` REAL NOT NULL, `dosageMax` REAL NOT NULL, `usageDetail` TEXT NOT NULL, `contraindications` TEXT NOT NULL, `attentionDetail` TEXT NOT NULL, `efficacy` TEXT NOT NULL, `processingVarieties` TEXT NOT NULL, `attachedHerbs` TEXT NOT NULL, `sourceClassics` TEXT NOT NULL, `classicExcerpts` TEXT NOT NULL, `modernResearch` TEXT NOT NULL, `notes` TEXT NOT NULL, `toxicity` TEXT NOT NULL, `isToxic` INTEGER NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `formulas` (`formulaId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `subCategory` TEXT NOT NULL, `dosageForm` TEXT NOT NULL, `source` TEXT NOT NULL, `formulaSong` TEXT NOT NULL, `originalComposition` TEXT NOT NULL, `dosagePerTime` TEXT NOT NULL, `efficacy` TEXT NOT NULL, `indication` TEXT NOT NULL, `differentiationPoints` TEXT NOT NULL, `composition` TEXT NOT NULL, `analysis` TEXT NOT NULL, `bookId` INTEGER, `chapterId` INTEGER, `pageNumber` TEXT NOT NULL, `originalText` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`bookId`) REFERENCES `medical_books`(`bookId`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`chapterId`) REFERENCES `book_chapters`(`chapterId`) ON UPDATE NO ACTION ON DELETE SET NULL )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `classic_quotes` (`quoteId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `source` TEXT NOT NULL, `chapter` TEXT NOT NULL, `content` TEXT NOT NULL, `keywords` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `patent_medicines` (`medicineId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `brandName` TEXT NOT NULL, `composition` TEXT NOT NULL, `efficacy` TEXT NOT NULL, `indication` TEXT NOT NULL, `usage` TEXT NOT NULL, `contraindications` TEXT NOT NULL, `specification` TEXT NOT NULL, `category` TEXT NOT NULL, `sourceStandard` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `medical_books` (`bookId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `author` TEXT NOT NULL, `dynasty` TEXT NOT NULL, `category` TEXT NOT NULL, `structureType` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `book_chapters` (`chapterId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `bookId` INTEGER NOT NULL, `parentChapterId` INTEGER, `title` TEXT NOT NULL, `sequence` INTEGER NOT NULL, `level` INTEGER NOT NULL, FOREIGN KEY(`bookId`) REFERENCES `medical_books`(`bookId`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`parentChapterId`) REFERENCES `book_chapters`(`chapterId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `book_contents` (`contentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `chapterId` INTEGER NOT NULL, `sequence` INTEGER NOT NULL, `originalText` TEXT NOT NULL, `annotation` TEXT NOT NULL, `translation` TEXT NOT NULL, `classicQuoteId` INTEGER, FOREIGN KEY(`chapterId`) REFERENCES `book_chapters`(`chapterId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `book_notes` (`noteId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `bookId` INTEGER NOT NULL, `chapterId` INTEGER NOT NULL, `contentId` INTEGER NOT NULL, `anchorText` TEXT NOT NULL, `noteText` TEXT NOT NULL, `highlightColor` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `book_corrections` (`correctionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contentId` INTEGER NOT NULL, `originalPresetText` TEXT NOT NULL, `userText` TEXT NOT NULL, `reason` TEXT NOT NULL, `status` TEXT NOT NULL, `sourceType` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `normative_phrases` (`phraseId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `triggerText` TEXT NOT NULL, `category` TEXT NOT NULL, `suggestions` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `knowledge_modules` (`moduleId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `iconName` TEXT NOT NULL, `category` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `custom_notebook_items` (`itemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `moduleId` INTEGER NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `images` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`moduleId`) REFERENCES `knowledge_modules`(`moduleId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ebook_books` (`ebookId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `author` TEXT NOT NULL, `coverPath` TEXT, `filePath` TEXT NOT NULL, `totalChapters` INTEGER NOT NULL, `lastReadChapterId` INTEGER, `lastReadPosition` INTEGER NOT NULL, `importDate` INTEGER NOT NULL, `sourceType` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ebook_chapters` (`chapterId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `ebookId` INTEGER NOT NULL, `parentChapterId` INTEGER, `title` TEXT NOT NULL, `sequence` INTEGER NOT NULL, `level` INTEGER NOT NULL, `content` TEXT NOT NULL, FOREIGN KEY(`ebookId`) REFERENCES `ebook_books`(`ebookId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ebook_comments` (`commentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `ebookId` INTEGER NOT NULL, `chapterId` INTEGER NOT NULL, `content` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`ebookId`) REFERENCES `ebook_books`(`ebookId`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`chapterId`) REFERENCES `ebook_chapters`(`chapterId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS `ebook_chapter_fts` USING FTS4(`content` TEXT NOT NULL, tokenize=unicode61, content=`ebook_chapters`)");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_BEFORE_UPDATE BEFORE UPDATE ON `ebook_chapters` BEGIN DELETE FROM `ebook_chapter_fts` WHERE `docid`=OLD.`rowid`; END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_BEFORE_DELETE BEFORE DELETE ON `ebook_chapters` BEGIN DELETE FROM `ebook_chapter_fts` WHERE `docid`=OLD.`rowid`; END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_AFTER_UPDATE AFTER UPDATE ON `ebook_chapters` BEGIN INSERT INTO `ebook_chapter_fts`(`docid`, `content`) VALUES (NEW.`rowid`, NEW.`content`); END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_AFTER_INSERT AFTER INSERT ON `ebook_chapters` BEGIN INSERT INTO `ebook_chapter_fts`(`docid`, `content`) VALUES (NEW.`rowid`, NEW.`content`); END");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ebook_notes` (`noteId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `ebookId` INTEGER NOT NULL, `chapterId` INTEGER NOT NULL, `selectedText` TEXT NOT NULL, `noteContent` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`ebookId`) REFERENCES `ebook_books`(`ebookId`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`chapterId`) REFERENCES `ebook_chapters`(`chapterId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ebook_notes_ebookId` ON `ebook_notes` (`ebookId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ebook_notes_chapterId` ON `ebook_notes` (`chapterId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `visit_custom_values` (`visitId` INTEGER NOT NULL, `moduleId` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`visitId`, `moduleId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `recycle_bin` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type` TEXT NOT NULL, `originalId` INTEGER, `name` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `deletedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `patient_drafts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `draftJson` TEXT NOT NULL, `updateTime` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `patient_field_config` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fieldName` TEXT NOT NULL, `fieldType` TEXT NOT NULL, `isRequired` INTEGER NOT NULL, `showInSummary` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `optionsJson` TEXT NOT NULL, `category` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `patient_female_history` (`patientId` INTEGER NOT NULL, `detailsJson` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`patientId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `patient_custom_values` (`patientId` INTEGER NOT NULL, `fieldName` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`patientId`, `fieldName`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `tags` (`tagId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `color` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `sortOrder` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tags_category_name` ON `tags` (`category`, `name`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `famous_doctor_cases` (`caseId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `doctorName` TEXT NOT NULL, `dynasty` TEXT NOT NULL, `symptoms` TEXT NOT NULL, `syndrome` TEXT NOT NULL, `treatment` TEXT NOT NULL, `prescriptionName` TEXT NOT NULL, `prescriptionComposition` TEXT NOT NULL, `caseText` TEXT NOT NULL, `tags` TEXT NOT NULL, `sourceBook` TEXT NOT NULL, `personalNote` TEXT NOT NULL, `isMarked` INTEGER NOT NULL, `sourceType` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `tongue_photo_annotations` (`annotationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `imageId` INTEGER NOT NULL, `type` TEXT NOT NULL, `x` REAL NOT NULL, `y` REAL NOT NULL, `endX` REAL NOT NULL, `endY` REAL NOT NULL, `radius` REAL NOT NULL, `text` TEXT NOT NULL, `color` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`imageId`) REFERENCES `tongue_images`(`imageId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `term_dictionary` (`termId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `colloquial` TEXT NOT NULL, `standard` TEXT NOT NULL, `category` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `herbal_classics` (`classicId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `property` TEXT NOT NULL, `flavor` TEXT NOT NULL, `meridian` TEXT NOT NULL, `dosageMin` REAL NOT NULL, `dosageMax` REAL NOT NULL, `usageDetail` TEXT NOT NULL, `contraindications` TEXT NOT NULL, `attentionDetail` TEXT NOT NULL, `efficacy` TEXT NOT NULL, `processingVarieties` TEXT NOT NULL, `attachedHerbs` TEXT NOT NULL, `sourceClassics` TEXT NOT NULL, `classicExcerpts` TEXT NOT NULL, `modernResearch` TEXT NOT NULL, `notes` TEXT NOT NULL, `isToxic` INTEGER NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `drugs` (`drugId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `property` TEXT NOT NULL, `flavor` TEXT NOT NULL, `toxicity` TEXT NOT NULL, `meridian` TEXT NOT NULL, `drugIntroduction` TEXT NOT NULL, `usageDosage` TEXT NOT NULL, `efficacy` TEXT NOT NULL, `precautions` TEXT NOT NULL, `classicAnnotations` TEXT NOT NULL, `modernResearch` TEXT NOT NULL, `linkedClassicId` INTEGER, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `proprietary_drugs` (`proprietaryDrugId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `brandName` TEXT NOT NULL, `composition` TEXT NOT NULL, `efficacy` TEXT NOT NULL, `indication` TEXT NOT NULL, `usage` TEXT NOT NULL, `contraindications` TEXT NOT NULL, `specification` TEXT NOT NULL, `category` TEXT NOT NULL, `sourceStandard` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `books` (`bookId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `author` TEXT NOT NULL, `dynasty` TEXT NOT NULL, `category` TEXT NOT NULL, `structureType` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `presetId` INTEGER, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `meridians` (`meridianId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `course` TEXT NOT NULL, `connection` TEXT NOT NULL, `indications` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `acupoints` (`acupointId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `code` TEXT NOT NULL, `meridianId` INTEGER NOT NULL, `meridianName` TEXT NOT NULL, `category` TEXT NOT NULL, `subCategory` TEXT NOT NULL, `location` TEXT NOT NULL, `anatomy` TEXT NOT NULL, `manipulation` TEXT NOT NULL, `indications` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `isDeleted` INTEGER NOT NULL, `isMarked` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `favorite_formulas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `sourceCaseId` INTEGER NOT NULL, `sourceCaseTitle` TEXT NOT NULL, `sourceDoctor` TEXT NOT NULL, `sourceBook` TEXT NOT NULL, `medicines` TEXT NOT NULL, `customTags` TEXT NOT NULL, `remark` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '35eae14bd1aa2d57b2fd428375b38127')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `patients`");
        db.execSQL("DROP TABLE IF EXISTS `visits`");
        db.execSQL("DROP TABLE IF EXISTS `prescriptions`");
        db.execSQL("DROP TABLE IF EXISTS `tongue_images`");
        db.execSQL("DROP TABLE IF EXISTS `medical_cases`");
        db.execSQL("DROP TABLE IF EXISTS `medical_case_templates`");
        db.execSQL("DROP TABLE IF EXISTS `visit_templates`");
        db.execSQL("DROP TABLE IF EXISTS `custom_groups`");
        db.execSQL("DROP TABLE IF EXISTS `herbs`");
        db.execSQL("DROP TABLE IF EXISTS `formulas`");
        db.execSQL("DROP TABLE IF EXISTS `classic_quotes`");
        db.execSQL("DROP TABLE IF EXISTS `patent_medicines`");
        db.execSQL("DROP TABLE IF EXISTS `medical_books`");
        db.execSQL("DROP TABLE IF EXISTS `book_chapters`");
        db.execSQL("DROP TABLE IF EXISTS `book_contents`");
        db.execSQL("DROP TABLE IF EXISTS `book_notes`");
        db.execSQL("DROP TABLE IF EXISTS `book_corrections`");
        db.execSQL("DROP TABLE IF EXISTS `normative_phrases`");
        db.execSQL("DROP TABLE IF EXISTS `knowledge_modules`");
        db.execSQL("DROP TABLE IF EXISTS `custom_notebook_items`");
        db.execSQL("DROP TABLE IF EXISTS `ebook_books`");
        db.execSQL("DROP TABLE IF EXISTS `ebook_chapters`");
        db.execSQL("DROP TABLE IF EXISTS `ebook_comments`");
        db.execSQL("DROP TABLE IF EXISTS `ebook_chapter_fts`");
        db.execSQL("DROP TABLE IF EXISTS `ebook_notes`");
        db.execSQL("DROP TABLE IF EXISTS `visit_custom_values`");
        db.execSQL("DROP TABLE IF EXISTS `recycle_bin`");
        db.execSQL("DROP TABLE IF EXISTS `patient_drafts`");
        db.execSQL("DROP TABLE IF EXISTS `patient_field_config`");
        db.execSQL("DROP TABLE IF EXISTS `patient_female_history`");
        db.execSQL("DROP TABLE IF EXISTS `patient_custom_values`");
        db.execSQL("DROP TABLE IF EXISTS `tags`");
        db.execSQL("DROP TABLE IF EXISTS `famous_doctor_cases`");
        db.execSQL("DROP TABLE IF EXISTS `tongue_photo_annotations`");
        db.execSQL("DROP TABLE IF EXISTS `term_dictionary`");
        db.execSQL("DROP TABLE IF EXISTS `herbal_classics`");
        db.execSQL("DROP TABLE IF EXISTS `drugs`");
        db.execSQL("DROP TABLE IF EXISTS `proprietary_drugs`");
        db.execSQL("DROP TABLE IF EXISTS `books`");
        db.execSQL("DROP TABLE IF EXISTS `meridians`");
        db.execSQL("DROP TABLE IF EXISTS `acupoints`");
        db.execSQL("DROP TABLE IF EXISTS `favorite_formulas`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_BEFORE_UPDATE BEFORE UPDATE ON `ebook_chapters` BEGIN DELETE FROM `ebook_chapter_fts` WHERE `docid`=OLD.`rowid`; END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_BEFORE_DELETE BEFORE DELETE ON `ebook_chapters` BEGIN DELETE FROM `ebook_chapter_fts` WHERE `docid`=OLD.`rowid`; END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_AFTER_UPDATE AFTER UPDATE ON `ebook_chapters` BEGIN INSERT INTO `ebook_chapter_fts`(`docid`, `content`) VALUES (NEW.`rowid`, NEW.`content`); END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_ebook_chapter_fts_AFTER_INSERT AFTER INSERT ON `ebook_chapters` BEGIN INSERT INTO `ebook_chapter_fts`(`docid`, `content`) VALUES (NEW.`rowid`, NEW.`content`); END");
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsPatients = new HashMap<String, TableInfo.Column>(19);
        _columnsPatients.put("patientId", new TableInfo.Column("patientId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("gender", new TableInfo.Column("gender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("birthDate", new TableInfo.Column("birthDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("age", new TableInfo.Column("age", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("marriage", new TableInfo.Column("marriage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("occupation", new TableInfo.Column("occupation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("medicalHistory", new TableInfo.Column("medicalHistory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("surgeryHistory", new TableInfo.Column("surgeryHistory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("traumaHistory", new TableInfo.Column("traumaHistory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("allergyHistory", new TableInfo.Column("allergyHistory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("familyHistory", new TableInfo.Column("familyHistory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("femaleProfile", new TableInfo.Column("femaleProfile", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("maleProfile", new TableInfo.Column("maleProfile", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("marked", new TableInfo.Column("marked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatients.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPatients = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPatients = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPatients = new TableInfo("patients", _columnsPatients, _foreignKeysPatients, _indicesPatients);
        final TableInfo _existingPatients = TableInfo.read(db, "patients");
        if (!_infoPatients.equals(_existingPatients)) {
          return new RoomOpenHelper.ValidationResult(false, "patients(com.tcm.casebook.data.entity.Patient).\n"
                  + " Expected:\n" + _infoPatients + "\n"
                  + " Found:\n" + _existingPatients);
        }
        final HashMap<String, TableInfo.Column> _columnsVisits = new HashMap<String, TableInfo.Column>(21);
        _columnsVisits.put("visitId", new TableInfo.Column("visitId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("patientId", new TableInfo.Column("patientId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("visitType", new TableInfo.Column("visitType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("visitDate", new TableInfo.Column("visitDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("chiefComplaint", new TableInfo.Column("chiefComplaint", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("presentIllness", new TableInfo.Column("presentIllness", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("patientSymptoms", new TableInfo.Column("patientSymptoms", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("inspection", new TableInfo.Column("inspection", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("auscultationOlfaction", new TableInfo.Column("auscultationOlfaction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("inquiry", new TableInfo.Column("inquiry", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("palpation", new TableInfo.Column("palpation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("syndromeDifferentiation", new TableInfo.Column("syndromeDifferentiation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("treatmentPrinciple", new TableInfo.Column("treatmentPrinciple", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("syndromeBasis", new TableInfo.Column("syndromeBasis", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("prescriptionId", new TableInfo.Column("prescriptionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("doctorAdvice", new TableInfo.Column("doctorAdvice", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("efficacyEvaluation", new TableInfo.Column("efficacyEvaluation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("tags", new TableInfo.Column("tags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("isUpgradedToCase", new TableInfo.Column("isUpgradedToCase", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("previousVisitId", new TableInfo.Column("previousVisitId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisits.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysVisits = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysVisits.add(new TableInfo.ForeignKey("patients", "CASCADE", "NO ACTION", Arrays.asList("patientId"), Arrays.asList("patientId")));
        final HashSet<TableInfo.Index> _indicesVisits = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoVisits = new TableInfo("visits", _columnsVisits, _foreignKeysVisits, _indicesVisits);
        final TableInfo _existingVisits = TableInfo.read(db, "visits");
        if (!_infoVisits.equals(_existingVisits)) {
          return new RoomOpenHelper.ValidationResult(false, "visits(com.tcm.casebook.data.entity.Visit).\n"
                  + " Expected:\n" + _infoVisits + "\n"
                  + " Found:\n" + _existingVisits);
        }
        final HashMap<String, TableInfo.Column> _columnsPrescriptions = new HashMap<String, TableInfo.Column>(8);
        _columnsPrescriptions.put("prescriptionId", new TableInfo.Column("prescriptionId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrescriptions.put("visitId", new TableInfo.Column("visitId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrescriptions.put("formulaName", new TableInfo.Column("formulaName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrescriptions.put("medicines", new TableInfo.Column("medicines", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrescriptions.put("patentMedicines", new TableInfo.Column("patentMedicines", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrescriptions.put("totalDoses", new TableInfo.Column("totalDoses", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrescriptions.put("decoctionMethod", new TableInfo.Column("decoctionMethod", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrescriptions.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPrescriptions = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysPrescriptions.add(new TableInfo.ForeignKey("visits", "CASCADE", "NO ACTION", Arrays.asList("visitId"), Arrays.asList("visitId")));
        final HashSet<TableInfo.Index> _indicesPrescriptions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPrescriptions = new TableInfo("prescriptions", _columnsPrescriptions, _foreignKeysPrescriptions, _indicesPrescriptions);
        final TableInfo _existingPrescriptions = TableInfo.read(db, "prescriptions");
        if (!_infoPrescriptions.equals(_existingPrescriptions)) {
          return new RoomOpenHelper.ValidationResult(false, "prescriptions(com.tcm.casebook.data.entity.Prescription).\n"
                  + " Expected:\n" + _infoPrescriptions + "\n"
                  + " Found:\n" + _existingPrescriptions);
        }
        final HashMap<String, TableInfo.Column> _columnsTongueImages = new HashMap<String, TableInfo.Column>(8);
        _columnsTongueImages.put("imageId", new TableInfo.Column("imageId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTongueImages.put("visitId", new TableInfo.Column("visitId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTongueImages.put("patientId", new TableInfo.Column("patientId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTongueImages.put("filePath", new TableInfo.Column("filePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTongueImages.put("thumbnailPath", new TableInfo.Column("thumbnailPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTongueImages.put("captureTime", new TableInfo.Column("captureTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTongueImages.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTongueImages.put("photoType", new TableInfo.Column("photoType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTongueImages = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysTongueImages.add(new TableInfo.ForeignKey("visits", "CASCADE", "NO ACTION", Arrays.asList("visitId"), Arrays.asList("visitId")));
        final HashSet<TableInfo.Index> _indicesTongueImages = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTongueImages = new TableInfo("tongue_images", _columnsTongueImages, _foreignKeysTongueImages, _indicesTongueImages);
        final TableInfo _existingTongueImages = TableInfo.read(db, "tongue_images");
        if (!_infoTongueImages.equals(_existingTongueImages)) {
          return new RoomOpenHelper.ValidationResult(false, "tongue_images(com.tcm.casebook.data.entity.TongueImage).\n"
                  + " Expected:\n" + _infoTongueImages + "\n"
                  + " Found:\n" + _existingTongueImages);
        }
        final HashMap<String, TableInfo.Column> _columnsMedicalCases = new HashMap<String, TableInfo.Column>(13);
        _columnsMedicalCases.put("caseId", new TableInfo.Column("caseId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("visitId", new TableInfo.Column("visitId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("templateId", new TableInfo.Column("templateId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("sections", new TableInfo.Column("sections", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("tags", new TableInfo.Column("tags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("efficacyEvaluation", new TableInfo.Column("efficacyEvaluation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("difficultyLevel", new TableInfo.Column("difficultyLevel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("visitIdsJson", new TableInfo.Column("visitIdsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCases.put("personalNote", new TableInfo.Column("personalNote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedicalCases = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysMedicalCases.add(new TableInfo.ForeignKey("visits", "CASCADE", "NO ACTION", Arrays.asList("visitId"), Arrays.asList("visitId")));
        _foreignKeysMedicalCases.add(new TableInfo.ForeignKey("medical_case_templates", "SET DEFAULT", "NO ACTION", Arrays.asList("templateId"), Arrays.asList("templateId")));
        final HashSet<TableInfo.Index> _indicesMedicalCases = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMedicalCases = new TableInfo("medical_cases", _columnsMedicalCases, _foreignKeysMedicalCases, _indicesMedicalCases);
        final TableInfo _existingMedicalCases = TableInfo.read(db, "medical_cases");
        if (!_infoMedicalCases.equals(_existingMedicalCases)) {
          return new RoomOpenHelper.ValidationResult(false, "medical_cases(com.tcm.casebook.data.entity.MedicalCase).\n"
                  + " Expected:\n" + _infoMedicalCases + "\n"
                  + " Found:\n" + _existingMedicalCases);
        }
        final HashMap<String, TableInfo.Column> _columnsMedicalCaseTemplates = new HashMap<String, TableInfo.Column>(8);
        _columnsMedicalCaseTemplates.put("templateId", new TableInfo.Column("templateId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCaseTemplates.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCaseTemplates.put("groups", new TableInfo.Column("groups", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCaseTemplates.put("isDefault", new TableInfo.Column("isDefault", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCaseTemplates.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCaseTemplates.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCaseTemplates.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalCaseTemplates.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedicalCaseTemplates = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMedicalCaseTemplates = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMedicalCaseTemplates = new TableInfo("medical_case_templates", _columnsMedicalCaseTemplates, _foreignKeysMedicalCaseTemplates, _indicesMedicalCaseTemplates);
        final TableInfo _existingMedicalCaseTemplates = TableInfo.read(db, "medical_case_templates");
        if (!_infoMedicalCaseTemplates.equals(_existingMedicalCaseTemplates)) {
          return new RoomOpenHelper.ValidationResult(false, "medical_case_templates(com.tcm.casebook.data.entity.MedicalCaseTemplate).\n"
                  + " Expected:\n" + _infoMedicalCaseTemplates + "\n"
                  + " Found:\n" + _existingMedicalCaseTemplates);
        }
        final HashMap<String, TableInfo.Column> _columnsVisitTemplates = new HashMap<String, TableInfo.Column>(11);
        _columnsVisitTemplates.put("templateId", new TableInfo.Column("templateId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("moduleConfigJson", new TableInfo.Column("moduleConfigJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("mode", new TableInfo.Column("mode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("isDefault", new TableInfo.Column("isDefault", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitTemplates.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysVisitTemplates = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesVisitTemplates = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoVisitTemplates = new TableInfo("visit_templates", _columnsVisitTemplates, _foreignKeysVisitTemplates, _indicesVisitTemplates);
        final TableInfo _existingVisitTemplates = TableInfo.read(db, "visit_templates");
        if (!_infoVisitTemplates.equals(_existingVisitTemplates)) {
          return new RoomOpenHelper.ValidationResult(false, "visit_templates(com.tcm.casebook.data.entity.VisitTemplate).\n"
                  + " Expected:\n" + _infoVisitTemplates + "\n"
                  + " Found:\n" + _existingVisitTemplates);
        }
        final HashMap<String, TableInfo.Column> _columnsCustomGroups = new HashMap<String, TableInfo.Column>(13);
        _columnsCustomGroups.put("groupId", new TableInfo.Column("groupId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("templateId", new TableInfo.Column("templateId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("moduleId", new TableInfo.Column("moduleId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("hint", new TableInfo.Column("hint", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("sort", new TableInfo.Column("sort", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("inputType", new TableInfo.Column("inputType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("isRequired", new TableInfo.Column("isRequired", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("showInSummary", new TableInfo.Column("showInSummary", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("fieldsJson", new TableInfo.Column("fieldsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomGroups.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCustomGroups = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCustomGroups = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCustomGroups = new TableInfo("custom_groups", _columnsCustomGroups, _foreignKeysCustomGroups, _indicesCustomGroups);
        final TableInfo _existingCustomGroups = TableInfo.read(db, "custom_groups");
        if (!_infoCustomGroups.equals(_existingCustomGroups)) {
          return new RoomOpenHelper.ValidationResult(false, "custom_groups(com.tcm.casebook.data.entity.CustomGroup).\n"
                  + " Expected:\n" + _infoCustomGroups + "\n"
                  + " Found:\n" + _existingCustomGroups);
        }
        final HashMap<String, TableInfo.Column> _columnsHerbs = new HashMap<String, TableInfo.Column>(25);
        _columnsHerbs.put("herbId", new TableInfo.Column("herbId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("property", new TableInfo.Column("property", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("flavor", new TableInfo.Column("flavor", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("meridian", new TableInfo.Column("meridian", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("dosageMin", new TableInfo.Column("dosageMin", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("dosageMax", new TableInfo.Column("dosageMax", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("usageDetail", new TableInfo.Column("usageDetail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("contraindications", new TableInfo.Column("contraindications", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("attentionDetail", new TableInfo.Column("attentionDetail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("efficacy", new TableInfo.Column("efficacy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("processingVarieties", new TableInfo.Column("processingVarieties", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("attachedHerbs", new TableInfo.Column("attachedHerbs", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("sourceClassics", new TableInfo.Column("sourceClassics", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("classicExcerpts", new TableInfo.Column("classicExcerpts", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("modernResearch", new TableInfo.Column("modernResearch", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("toxicity", new TableInfo.Column("toxicity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("isToxic", new TableInfo.Column("isToxic", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbs.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHerbs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHerbs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHerbs = new TableInfo("herbs", _columnsHerbs, _foreignKeysHerbs, _indicesHerbs);
        final TableInfo _existingHerbs = TableInfo.read(db, "herbs");
        if (!_infoHerbs.equals(_existingHerbs)) {
          return new RoomOpenHelper.ValidationResult(false, "herbs(com.tcm.casebook.data.entity.Herb).\n"
                  + " Expected:\n" + _infoHerbs + "\n"
                  + " Found:\n" + _existingHerbs);
        }
        final HashMap<String, TableInfo.Column> _columnsFormulas = new HashMap<String, TableInfo.Column>(23);
        _columnsFormulas.put("formulaId", new TableInfo.Column("formulaId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("subCategory", new TableInfo.Column("subCategory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("dosageForm", new TableInfo.Column("dosageForm", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("source", new TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("formulaSong", new TableInfo.Column("formulaSong", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("originalComposition", new TableInfo.Column("originalComposition", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("dosagePerTime", new TableInfo.Column("dosagePerTime", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("efficacy", new TableInfo.Column("efficacy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("indication", new TableInfo.Column("indication", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("differentiationPoints", new TableInfo.Column("differentiationPoints", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("composition", new TableInfo.Column("composition", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("analysis", new TableInfo.Column("analysis", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("bookId", new TableInfo.Column("bookId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("chapterId", new TableInfo.Column("chapterId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("pageNumber", new TableInfo.Column("pageNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("originalText", new TableInfo.Column("originalText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFormulas.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFormulas = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysFormulas.add(new TableInfo.ForeignKey("medical_books", "SET NULL", "NO ACTION", Arrays.asList("bookId"), Arrays.asList("bookId")));
        _foreignKeysFormulas.add(new TableInfo.ForeignKey("book_chapters", "SET NULL", "NO ACTION", Arrays.asList("chapterId"), Arrays.asList("chapterId")));
        final HashSet<TableInfo.Index> _indicesFormulas = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFormulas = new TableInfo("formulas", _columnsFormulas, _foreignKeysFormulas, _indicesFormulas);
        final TableInfo _existingFormulas = TableInfo.read(db, "formulas");
        if (!_infoFormulas.equals(_existingFormulas)) {
          return new RoomOpenHelper.ValidationResult(false, "formulas(com.tcm.casebook.data.entity.Formula).\n"
                  + " Expected:\n" + _infoFormulas + "\n"
                  + " Found:\n" + _existingFormulas);
        }
        final HashMap<String, TableInfo.Column> _columnsClassicQuotes = new HashMap<String, TableInfo.Column>(9);
        _columnsClassicQuotes.put("quoteId", new TableInfo.Column("quoteId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("source", new TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("chapter", new TableInfo.Column("chapter", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("content", new TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("keywords", new TableInfo.Column("keywords", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassicQuotes.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysClassicQuotes = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesClassicQuotes = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoClassicQuotes = new TableInfo("classic_quotes", _columnsClassicQuotes, _foreignKeysClassicQuotes, _indicesClassicQuotes);
        final TableInfo _existingClassicQuotes = TableInfo.read(db, "classic_quotes");
        if (!_infoClassicQuotes.equals(_existingClassicQuotes)) {
          return new RoomOpenHelper.ValidationResult(false, "classic_quotes(com.tcm.casebook.data.entity.ClassicQuote).\n"
                  + " Expected:\n" + _infoClassicQuotes + "\n"
                  + " Found:\n" + _existingClassicQuotes);
        }
        final HashMap<String, TableInfo.Column> _columnsPatentMedicines = new HashMap<String, TableInfo.Column>(16);
        _columnsPatentMedicines.put("medicineId", new TableInfo.Column("medicineId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("brandName", new TableInfo.Column("brandName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("composition", new TableInfo.Column("composition", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("efficacy", new TableInfo.Column("efficacy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("indication", new TableInfo.Column("indication", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("usage", new TableInfo.Column("usage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("contraindications", new TableInfo.Column("contraindications", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("specification", new TableInfo.Column("specification", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("sourceStandard", new TableInfo.Column("sourceStandard", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatentMedicines.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPatentMedicines = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPatentMedicines = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPatentMedicines = new TableInfo("patent_medicines", _columnsPatentMedicines, _foreignKeysPatentMedicines, _indicesPatentMedicines);
        final TableInfo _existingPatentMedicines = TableInfo.read(db, "patent_medicines");
        if (!_infoPatentMedicines.equals(_existingPatentMedicines)) {
          return new RoomOpenHelper.ValidationResult(false, "patent_medicines(com.tcm.casebook.data.entity.PatentMedicine).\n"
                  + " Expected:\n" + _infoPatentMedicines + "\n"
                  + " Found:\n" + _existingPatentMedicines);
        }
        final HashMap<String, TableInfo.Column> _columnsMedicalBooks = new HashMap<String, TableInfo.Column>(10);
        _columnsMedicalBooks.put("bookId", new TableInfo.Column("bookId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("author", new TableInfo.Column("author", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("dynasty", new TableInfo.Column("dynasty", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("structureType", new TableInfo.Column("structureType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicalBooks.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedicalBooks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMedicalBooks = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMedicalBooks = new TableInfo("medical_books", _columnsMedicalBooks, _foreignKeysMedicalBooks, _indicesMedicalBooks);
        final TableInfo _existingMedicalBooks = TableInfo.read(db, "medical_books");
        if (!_infoMedicalBooks.equals(_existingMedicalBooks)) {
          return new RoomOpenHelper.ValidationResult(false, "medical_books(com.tcm.casebook.data.entity.MedicalBook).\n"
                  + " Expected:\n" + _infoMedicalBooks + "\n"
                  + " Found:\n" + _existingMedicalBooks);
        }
        final HashMap<String, TableInfo.Column> _columnsBookChapters = new HashMap<String, TableInfo.Column>(6);
        _columnsBookChapters.put("chapterId", new TableInfo.Column("chapterId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookChapters.put("bookId", new TableInfo.Column("bookId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookChapters.put("parentChapterId", new TableInfo.Column("parentChapterId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookChapters.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookChapters.put("sequence", new TableInfo.Column("sequence", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookChapters.put("level", new TableInfo.Column("level", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBookChapters = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysBookChapters.add(new TableInfo.ForeignKey("medical_books", "CASCADE", "NO ACTION", Arrays.asList("bookId"), Arrays.asList("bookId")));
        _foreignKeysBookChapters.add(new TableInfo.ForeignKey("book_chapters", "CASCADE", "NO ACTION", Arrays.asList("parentChapterId"), Arrays.asList("chapterId")));
        final HashSet<TableInfo.Index> _indicesBookChapters = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBookChapters = new TableInfo("book_chapters", _columnsBookChapters, _foreignKeysBookChapters, _indicesBookChapters);
        final TableInfo _existingBookChapters = TableInfo.read(db, "book_chapters");
        if (!_infoBookChapters.equals(_existingBookChapters)) {
          return new RoomOpenHelper.ValidationResult(false, "book_chapters(com.tcm.casebook.data.entity.BookChapter).\n"
                  + " Expected:\n" + _infoBookChapters + "\n"
                  + " Found:\n" + _existingBookChapters);
        }
        final HashMap<String, TableInfo.Column> _columnsBookContents = new HashMap<String, TableInfo.Column>(7);
        _columnsBookContents.put("contentId", new TableInfo.Column("contentId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookContents.put("chapterId", new TableInfo.Column("chapterId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookContents.put("sequence", new TableInfo.Column("sequence", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookContents.put("originalText", new TableInfo.Column("originalText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookContents.put("annotation", new TableInfo.Column("annotation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookContents.put("translation", new TableInfo.Column("translation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookContents.put("classicQuoteId", new TableInfo.Column("classicQuoteId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBookContents = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysBookContents.add(new TableInfo.ForeignKey("book_chapters", "CASCADE", "NO ACTION", Arrays.asList("chapterId"), Arrays.asList("chapterId")));
        final HashSet<TableInfo.Index> _indicesBookContents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBookContents = new TableInfo("book_contents", _columnsBookContents, _foreignKeysBookContents, _indicesBookContents);
        final TableInfo _existingBookContents = TableInfo.read(db, "book_contents");
        if (!_infoBookContents.equals(_existingBookContents)) {
          return new RoomOpenHelper.ValidationResult(false, "book_contents(com.tcm.casebook.data.entity.BookContent).\n"
                  + " Expected:\n" + _infoBookContents + "\n"
                  + " Found:\n" + _existingBookContents);
        }
        final HashMap<String, TableInfo.Column> _columnsBookNotes = new HashMap<String, TableInfo.Column>(8);
        _columnsBookNotes.put("noteId", new TableInfo.Column("noteId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookNotes.put("bookId", new TableInfo.Column("bookId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookNotes.put("chapterId", new TableInfo.Column("chapterId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookNotes.put("contentId", new TableInfo.Column("contentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookNotes.put("anchorText", new TableInfo.Column("anchorText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookNotes.put("noteText", new TableInfo.Column("noteText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookNotes.put("highlightColor", new TableInfo.Column("highlightColor", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookNotes.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBookNotes = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBookNotes = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBookNotes = new TableInfo("book_notes", _columnsBookNotes, _foreignKeysBookNotes, _indicesBookNotes);
        final TableInfo _existingBookNotes = TableInfo.read(db, "book_notes");
        if (!_infoBookNotes.equals(_existingBookNotes)) {
          return new RoomOpenHelper.ValidationResult(false, "book_notes(com.tcm.casebook.data.entity.BookNote).\n"
                  + " Expected:\n" + _infoBookNotes + "\n"
                  + " Found:\n" + _existingBookNotes);
        }
        final HashMap<String, TableInfo.Column> _columnsBookCorrections = new HashMap<String, TableInfo.Column>(7);
        _columnsBookCorrections.put("correctionId", new TableInfo.Column("correctionId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookCorrections.put("contentId", new TableInfo.Column("contentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookCorrections.put("originalPresetText", new TableInfo.Column("originalPresetText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookCorrections.put("userText", new TableInfo.Column("userText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookCorrections.put("reason", new TableInfo.Column("reason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookCorrections.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBookCorrections.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBookCorrections = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBookCorrections = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBookCorrections = new TableInfo("book_corrections", _columnsBookCorrections, _foreignKeysBookCorrections, _indicesBookCorrections);
        final TableInfo _existingBookCorrections = TableInfo.read(db, "book_corrections");
        if (!_infoBookCorrections.equals(_existingBookCorrections)) {
          return new RoomOpenHelper.ValidationResult(false, "book_corrections(com.tcm.casebook.data.entity.BookCorrection).\n"
                  + " Expected:\n" + _infoBookCorrections + "\n"
                  + " Found:\n" + _existingBookCorrections);
        }
        final HashMap<String, TableInfo.Column> _columnsNormativePhrases = new HashMap<String, TableInfo.Column>(8);
        _columnsNormativePhrases.put("phraseId", new TableInfo.Column("phraseId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNormativePhrases.put("triggerText", new TableInfo.Column("triggerText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNormativePhrases.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNormativePhrases.put("suggestions", new TableInfo.Column("suggestions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNormativePhrases.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNormativePhrases.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNormativePhrases.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNormativePhrases.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysNormativePhrases = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesNormativePhrases = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoNormativePhrases = new TableInfo("normative_phrases", _columnsNormativePhrases, _foreignKeysNormativePhrases, _indicesNormativePhrases);
        final TableInfo _existingNormativePhrases = TableInfo.read(db, "normative_phrases");
        if (!_infoNormativePhrases.equals(_existingNormativePhrases)) {
          return new RoomOpenHelper.ValidationResult(false, "normative_phrases(com.tcm.casebook.data.entity.NormativePhrase).\n"
                  + " Expected:\n" + _infoNormativePhrases + "\n"
                  + " Found:\n" + _existingNormativePhrases);
        }
        final HashMap<String, TableInfo.Column> _columnsKnowledgeModules = new HashMap<String, TableInfo.Column>(9);
        _columnsKnowledgeModules.put("moduleId", new TableInfo.Column("moduleId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("iconName", new TableInfo.Column("iconName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKnowledgeModules.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysKnowledgeModules = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesKnowledgeModules = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoKnowledgeModules = new TableInfo("knowledge_modules", _columnsKnowledgeModules, _foreignKeysKnowledgeModules, _indicesKnowledgeModules);
        final TableInfo _existingKnowledgeModules = TableInfo.read(db, "knowledge_modules");
        if (!_infoKnowledgeModules.equals(_existingKnowledgeModules)) {
          return new RoomOpenHelper.ValidationResult(false, "knowledge_modules(com.tcm.casebook.data.entity.KnowledgeModule).\n"
                  + " Expected:\n" + _infoKnowledgeModules + "\n"
                  + " Found:\n" + _existingKnowledgeModules);
        }
        final HashMap<String, TableInfo.Column> _columnsCustomNotebookItems = new HashMap<String, TableInfo.Column>(7);
        _columnsCustomNotebookItems.put("itemId", new TableInfo.Column("itemId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomNotebookItems.put("moduleId", new TableInfo.Column("moduleId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomNotebookItems.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomNotebookItems.put("content", new TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomNotebookItems.put("images", new TableInfo.Column("images", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomNotebookItems.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomNotebookItems.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCustomNotebookItems = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysCustomNotebookItems.add(new TableInfo.ForeignKey("knowledge_modules", "CASCADE", "NO ACTION", Arrays.asList("moduleId"), Arrays.asList("moduleId")));
        final HashSet<TableInfo.Index> _indicesCustomNotebookItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCustomNotebookItems = new TableInfo("custom_notebook_items", _columnsCustomNotebookItems, _foreignKeysCustomNotebookItems, _indicesCustomNotebookItems);
        final TableInfo _existingCustomNotebookItems = TableInfo.read(db, "custom_notebook_items");
        if (!_infoCustomNotebookItems.equals(_existingCustomNotebookItems)) {
          return new RoomOpenHelper.ValidationResult(false, "custom_notebook_items(com.tcm.casebook.data.entity.CustomNotebookItem).\n"
                  + " Expected:\n" + _infoCustomNotebookItems + "\n"
                  + " Found:\n" + _existingCustomNotebookItems);
        }
        final HashMap<String, TableInfo.Column> _columnsEbookBooks = new HashMap<String, TableInfo.Column>(10);
        _columnsEbookBooks.put("ebookId", new TableInfo.Column("ebookId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("author", new TableInfo.Column("author", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("coverPath", new TableInfo.Column("coverPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("filePath", new TableInfo.Column("filePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("totalChapters", new TableInfo.Column("totalChapters", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("lastReadChapterId", new TableInfo.Column("lastReadChapterId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("lastReadPosition", new TableInfo.Column("lastReadPosition", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("importDate", new TableInfo.Column("importDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookBooks.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysEbookBooks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesEbookBooks = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoEbookBooks = new TableInfo("ebook_books", _columnsEbookBooks, _foreignKeysEbookBooks, _indicesEbookBooks);
        final TableInfo _existingEbookBooks = TableInfo.read(db, "ebook_books");
        if (!_infoEbookBooks.equals(_existingEbookBooks)) {
          return new RoomOpenHelper.ValidationResult(false, "ebook_books(com.tcm.casebook.data.entity.EbookBook).\n"
                  + " Expected:\n" + _infoEbookBooks + "\n"
                  + " Found:\n" + _existingEbookBooks);
        }
        final HashMap<String, TableInfo.Column> _columnsEbookChapters = new HashMap<String, TableInfo.Column>(7);
        _columnsEbookChapters.put("chapterId", new TableInfo.Column("chapterId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookChapters.put("ebookId", new TableInfo.Column("ebookId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookChapters.put("parentChapterId", new TableInfo.Column("parentChapterId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookChapters.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookChapters.put("sequence", new TableInfo.Column("sequence", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookChapters.put("level", new TableInfo.Column("level", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookChapters.put("content", new TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysEbookChapters = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysEbookChapters.add(new TableInfo.ForeignKey("ebook_books", "CASCADE", "NO ACTION", Arrays.asList("ebookId"), Arrays.asList("ebookId")));
        final HashSet<TableInfo.Index> _indicesEbookChapters = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoEbookChapters = new TableInfo("ebook_chapters", _columnsEbookChapters, _foreignKeysEbookChapters, _indicesEbookChapters);
        final TableInfo _existingEbookChapters = TableInfo.read(db, "ebook_chapters");
        if (!_infoEbookChapters.equals(_existingEbookChapters)) {
          return new RoomOpenHelper.ValidationResult(false, "ebook_chapters(com.tcm.casebook.data.entity.EbookChapter).\n"
                  + " Expected:\n" + _infoEbookChapters + "\n"
                  + " Found:\n" + _existingEbookChapters);
        }
        final HashMap<String, TableInfo.Column> _columnsEbookComments = new HashMap<String, TableInfo.Column>(5);
        _columnsEbookComments.put("commentId", new TableInfo.Column("commentId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookComments.put("ebookId", new TableInfo.Column("ebookId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookComments.put("chapterId", new TableInfo.Column("chapterId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookComments.put("content", new TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookComments.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysEbookComments = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysEbookComments.add(new TableInfo.ForeignKey("ebook_books", "CASCADE", "NO ACTION", Arrays.asList("ebookId"), Arrays.asList("ebookId")));
        _foreignKeysEbookComments.add(new TableInfo.ForeignKey("ebook_chapters", "CASCADE", "NO ACTION", Arrays.asList("chapterId"), Arrays.asList("chapterId")));
        final HashSet<TableInfo.Index> _indicesEbookComments = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoEbookComments = new TableInfo("ebook_comments", _columnsEbookComments, _foreignKeysEbookComments, _indicesEbookComments);
        final TableInfo _existingEbookComments = TableInfo.read(db, "ebook_comments");
        if (!_infoEbookComments.equals(_existingEbookComments)) {
          return new RoomOpenHelper.ValidationResult(false, "ebook_comments(com.tcm.casebook.data.entity.EbookComment).\n"
                  + " Expected:\n" + _infoEbookComments + "\n"
                  + " Found:\n" + _existingEbookComments);
        }
        final HashSet<String> _columnsEbookChapterFts = new HashSet<String>(1);
        _columnsEbookChapterFts.add("content");
        final FtsTableInfo _infoEbookChapterFts = new FtsTableInfo("ebook_chapter_fts", _columnsEbookChapterFts, "CREATE VIRTUAL TABLE IF NOT EXISTS `ebook_chapter_fts` USING FTS4(`content` TEXT NOT NULL, tokenize=unicode61, content=`ebook_chapters`)");
        final FtsTableInfo _existingEbookChapterFts = FtsTableInfo.read(db, "ebook_chapter_fts");
        if (!_infoEbookChapterFts.equals(_existingEbookChapterFts)) {
          return new RoomOpenHelper.ValidationResult(false, "ebook_chapter_fts(com.tcm.casebook.data.entity.EbookChapterFts).\n"
                  + " Expected:\n" + _infoEbookChapterFts + "\n"
                  + " Found:\n" + _existingEbookChapterFts);
        }
        final HashMap<String, TableInfo.Column> _columnsEbookNotes = new HashMap<String, TableInfo.Column>(6);
        _columnsEbookNotes.put("noteId", new TableInfo.Column("noteId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookNotes.put("ebookId", new TableInfo.Column("ebookId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookNotes.put("chapterId", new TableInfo.Column("chapterId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookNotes.put("selectedText", new TableInfo.Column("selectedText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookNotes.put("noteContent", new TableInfo.Column("noteContent", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEbookNotes.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysEbookNotes = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysEbookNotes.add(new TableInfo.ForeignKey("ebook_books", "CASCADE", "NO ACTION", Arrays.asList("ebookId"), Arrays.asList("ebookId")));
        _foreignKeysEbookNotes.add(new TableInfo.ForeignKey("ebook_chapters", "CASCADE", "NO ACTION", Arrays.asList("chapterId"), Arrays.asList("chapterId")));
        final HashSet<TableInfo.Index> _indicesEbookNotes = new HashSet<TableInfo.Index>(2);
        _indicesEbookNotes.add(new TableInfo.Index("index_ebook_notes_ebookId", false, Arrays.asList("ebookId"), Arrays.asList("ASC")));
        _indicesEbookNotes.add(new TableInfo.Index("index_ebook_notes_chapterId", false, Arrays.asList("chapterId"), Arrays.asList("ASC")));
        final TableInfo _infoEbookNotes = new TableInfo("ebook_notes", _columnsEbookNotes, _foreignKeysEbookNotes, _indicesEbookNotes);
        final TableInfo _existingEbookNotes = TableInfo.read(db, "ebook_notes");
        if (!_infoEbookNotes.equals(_existingEbookNotes)) {
          return new RoomOpenHelper.ValidationResult(false, "ebook_notes(com.tcm.casebook.data.entity.EbookNote).\n"
                  + " Expected:\n" + _infoEbookNotes + "\n"
                  + " Found:\n" + _existingEbookNotes);
        }
        final HashMap<String, TableInfo.Column> _columnsVisitCustomValues = new HashMap<String, TableInfo.Column>(3);
        _columnsVisitCustomValues.put("visitId", new TableInfo.Column("visitId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitCustomValues.put("moduleId", new TableInfo.Column("moduleId", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitCustomValues.put("value", new TableInfo.Column("value", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysVisitCustomValues = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesVisitCustomValues = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoVisitCustomValues = new TableInfo("visit_custom_values", _columnsVisitCustomValues, _foreignKeysVisitCustomValues, _indicesVisitCustomValues);
        final TableInfo _existingVisitCustomValues = TableInfo.read(db, "visit_custom_values");
        if (!_infoVisitCustomValues.equals(_existingVisitCustomValues)) {
          return new RoomOpenHelper.ValidationResult(false, "visit_custom_values(com.tcm.casebook.data.entity.VisitCustomValue).\n"
                  + " Expected:\n" + _infoVisitCustomValues + "\n"
                  + " Found:\n" + _existingVisitCustomValues);
        }
        final HashMap<String, TableInfo.Column> _columnsRecycleBin = new HashMap<String, TableInfo.Column>(6);
        _columnsRecycleBin.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecycleBin.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecycleBin.put("originalId", new TableInfo.Column("originalId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecycleBin.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecycleBin.put("contentJson", new TableInfo.Column("contentJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecycleBin.put("deletedAt", new TableInfo.Column("deletedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRecycleBin = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRecycleBin = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRecycleBin = new TableInfo("recycle_bin", _columnsRecycleBin, _foreignKeysRecycleBin, _indicesRecycleBin);
        final TableInfo _existingRecycleBin = TableInfo.read(db, "recycle_bin");
        if (!_infoRecycleBin.equals(_existingRecycleBin)) {
          return new RoomOpenHelper.ValidationResult(false, "recycle_bin(com.tcm.casebook.data.entity.RecycleBinItem).\n"
                  + " Expected:\n" + _infoRecycleBin + "\n"
                  + " Found:\n" + _existingRecycleBin);
        }
        final HashMap<String, TableInfo.Column> _columnsPatientDrafts = new HashMap<String, TableInfo.Column>(3);
        _columnsPatientDrafts.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientDrafts.put("draftJson", new TableInfo.Column("draftJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientDrafts.put("updateTime", new TableInfo.Column("updateTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPatientDrafts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPatientDrafts = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPatientDrafts = new TableInfo("patient_drafts", _columnsPatientDrafts, _foreignKeysPatientDrafts, _indicesPatientDrafts);
        final TableInfo _existingPatientDrafts = TableInfo.read(db, "patient_drafts");
        if (!_infoPatientDrafts.equals(_existingPatientDrafts)) {
          return new RoomOpenHelper.ValidationResult(false, "patient_drafts(com.tcm.casebook.data.entity.PatientDraft).\n"
                  + " Expected:\n" + _infoPatientDrafts + "\n"
                  + " Found:\n" + _existingPatientDrafts);
        }
        final HashMap<String, TableInfo.Column> _columnsPatientFieldConfig = new HashMap<String, TableInfo.Column>(8);
        _columnsPatientFieldConfig.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFieldConfig.put("fieldName", new TableInfo.Column("fieldName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFieldConfig.put("fieldType", new TableInfo.Column("fieldType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFieldConfig.put("isRequired", new TableInfo.Column("isRequired", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFieldConfig.put("showInSummary", new TableInfo.Column("showInSummary", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFieldConfig.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFieldConfig.put("optionsJson", new TableInfo.Column("optionsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFieldConfig.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPatientFieldConfig = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPatientFieldConfig = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPatientFieldConfig = new TableInfo("patient_field_config", _columnsPatientFieldConfig, _foreignKeysPatientFieldConfig, _indicesPatientFieldConfig);
        final TableInfo _existingPatientFieldConfig = TableInfo.read(db, "patient_field_config");
        if (!_infoPatientFieldConfig.equals(_existingPatientFieldConfig)) {
          return new RoomOpenHelper.ValidationResult(false, "patient_field_config(com.tcm.casebook.data.entity.PatientFieldConfig).\n"
                  + " Expected:\n" + _infoPatientFieldConfig + "\n"
                  + " Found:\n" + _existingPatientFieldConfig);
        }
        final HashMap<String, TableInfo.Column> _columnsPatientFemaleHistory = new HashMap<String, TableInfo.Column>(3);
        _columnsPatientFemaleHistory.put("patientId", new TableInfo.Column("patientId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFemaleHistory.put("detailsJson", new TableInfo.Column("detailsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientFemaleHistory.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPatientFemaleHistory = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPatientFemaleHistory = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPatientFemaleHistory = new TableInfo("patient_female_history", _columnsPatientFemaleHistory, _foreignKeysPatientFemaleHistory, _indicesPatientFemaleHistory);
        final TableInfo _existingPatientFemaleHistory = TableInfo.read(db, "patient_female_history");
        if (!_infoPatientFemaleHistory.equals(_existingPatientFemaleHistory)) {
          return new RoomOpenHelper.ValidationResult(false, "patient_female_history(com.tcm.casebook.data.entity.PatientFemaleHistory).\n"
                  + " Expected:\n" + _infoPatientFemaleHistory + "\n"
                  + " Found:\n" + _existingPatientFemaleHistory);
        }
        final HashMap<String, TableInfo.Column> _columnsPatientCustomValues = new HashMap<String, TableInfo.Column>(3);
        _columnsPatientCustomValues.put("patientId", new TableInfo.Column("patientId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientCustomValues.put("fieldName", new TableInfo.Column("fieldName", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPatientCustomValues.put("value", new TableInfo.Column("value", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPatientCustomValues = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPatientCustomValues = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPatientCustomValues = new TableInfo("patient_custom_values", _columnsPatientCustomValues, _foreignKeysPatientCustomValues, _indicesPatientCustomValues);
        final TableInfo _existingPatientCustomValues = TableInfo.read(db, "patient_custom_values");
        if (!_infoPatientCustomValues.equals(_existingPatientCustomValues)) {
          return new RoomOpenHelper.ValidationResult(false, "patient_custom_values(com.tcm.casebook.data.entity.PatientCustomValue).\n"
                  + " Expected:\n" + _infoPatientCustomValues + "\n"
                  + " Found:\n" + _existingPatientCustomValues);
        }
        final HashMap<String, TableInfo.Column> _columnsTags = new HashMap<String, TableInfo.Column>(9);
        _columnsTags.put("tagId", new TableInfo.Column("tagId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("color", new TableInfo.Column("color", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTags.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTags = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTags = new HashSet<TableInfo.Index>(1);
        _indicesTags.add(new TableInfo.Index("index_tags_category_name", true, Arrays.asList("category", "name"), Arrays.asList("ASC", "ASC")));
        final TableInfo _infoTags = new TableInfo("tags", _columnsTags, _foreignKeysTags, _indicesTags);
        final TableInfo _existingTags = TableInfo.read(db, "tags");
        if (!_infoTags.equals(_existingTags)) {
          return new RoomOpenHelper.ValidationResult(false, "tags(com.tcm.casebook.data.entity.Tag).\n"
                  + " Expected:\n" + _infoTags + "\n"
                  + " Found:\n" + _existingTags);
        }
        final HashMap<String, TableInfo.Column> _columnsFamousDoctorCases = new HashMap<String, TableInfo.Column>(17);
        _columnsFamousDoctorCases.put("caseId", new TableInfo.Column("caseId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("doctorName", new TableInfo.Column("doctorName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("dynasty", new TableInfo.Column("dynasty", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("symptoms", new TableInfo.Column("symptoms", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("syndrome", new TableInfo.Column("syndrome", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("treatment", new TableInfo.Column("treatment", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("prescriptionName", new TableInfo.Column("prescriptionName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("prescriptionComposition", new TableInfo.Column("prescriptionComposition", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("caseText", new TableInfo.Column("caseText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("tags", new TableInfo.Column("tags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("sourceBook", new TableInfo.Column("sourceBook", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("personalNote", new TableInfo.Column("personalNote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFamousDoctorCases.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFamousDoctorCases = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFamousDoctorCases = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFamousDoctorCases = new TableInfo("famous_doctor_cases", _columnsFamousDoctorCases, _foreignKeysFamousDoctorCases, _indicesFamousDoctorCases);
        final TableInfo _existingFamousDoctorCases = TableInfo.read(db, "famous_doctor_cases");
        if (!_infoFamousDoctorCases.equals(_existingFamousDoctorCases)) {
          return new RoomOpenHelper.ValidationResult(false, "famous_doctor_cases(com.tcm.casebook.data.entity.FamousDoctorCase).\n"
                  + " Expected:\n" + _infoFamousDoctorCases + "\n"
                  + " Found:\n" + _existingFamousDoctorCases);
        }
        final HashMap<String, TableInfo.Column> _columnsTonguePhotoAnnotations = new HashMap<String, TableInfo.Column>(11);
        _columnsTonguePhotoAnnotations.put("annotationId", new TableInfo.Column("annotationId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("imageId", new TableInfo.Column("imageId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("x", new TableInfo.Column("x", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("y", new TableInfo.Column("y", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("endX", new TableInfo.Column("endX", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("endY", new TableInfo.Column("endY", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("radius", new TableInfo.Column("radius", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("text", new TableInfo.Column("text", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("color", new TableInfo.Column("color", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTonguePhotoAnnotations.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTonguePhotoAnnotations = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysTonguePhotoAnnotations.add(new TableInfo.ForeignKey("tongue_images", "CASCADE", "NO ACTION", Arrays.asList("imageId"), Arrays.asList("imageId")));
        final HashSet<TableInfo.Index> _indicesTonguePhotoAnnotations = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTonguePhotoAnnotations = new TableInfo("tongue_photo_annotations", _columnsTonguePhotoAnnotations, _foreignKeysTonguePhotoAnnotations, _indicesTonguePhotoAnnotations);
        final TableInfo _existingTonguePhotoAnnotations = TableInfo.read(db, "tongue_photo_annotations");
        if (!_infoTonguePhotoAnnotations.equals(_existingTonguePhotoAnnotations)) {
          return new RoomOpenHelper.ValidationResult(false, "tongue_photo_annotations(com.tcm.casebook.data.entity.TonguePhotoAnnotation).\n"
                  + " Expected:\n" + _infoTonguePhotoAnnotations + "\n"
                  + " Found:\n" + _existingTonguePhotoAnnotations);
        }
        final HashMap<String, TableInfo.Column> _columnsTermDictionary = new HashMap<String, TableInfo.Column>(8);
        _columnsTermDictionary.put("termId", new TableInfo.Column("termId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTermDictionary.put("colloquial", new TableInfo.Column("colloquial", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTermDictionary.put("standard", new TableInfo.Column("standard", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTermDictionary.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTermDictionary.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTermDictionary.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTermDictionary.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTermDictionary.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTermDictionary = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTermDictionary = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTermDictionary = new TableInfo("term_dictionary", _columnsTermDictionary, _foreignKeysTermDictionary, _indicesTermDictionary);
        final TableInfo _existingTermDictionary = TableInfo.read(db, "term_dictionary");
        if (!_infoTermDictionary.equals(_existingTermDictionary)) {
          return new RoomOpenHelper.ValidationResult(false, "term_dictionary(com.tcm.casebook.data.entity.TermDictionary).\n"
                  + " Expected:\n" + _infoTermDictionary + "\n"
                  + " Found:\n" + _existingTermDictionary);
        }
        final HashMap<String, TableInfo.Column> _columnsHerbalClassics = new HashMap<String, TableInfo.Column>(24);
        _columnsHerbalClassics.put("classicId", new TableInfo.Column("classicId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("property", new TableInfo.Column("property", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("flavor", new TableInfo.Column("flavor", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("meridian", new TableInfo.Column("meridian", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("dosageMin", new TableInfo.Column("dosageMin", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("dosageMax", new TableInfo.Column("dosageMax", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("usageDetail", new TableInfo.Column("usageDetail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("contraindications", new TableInfo.Column("contraindications", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("attentionDetail", new TableInfo.Column("attentionDetail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("efficacy", new TableInfo.Column("efficacy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("processingVarieties", new TableInfo.Column("processingVarieties", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("attachedHerbs", new TableInfo.Column("attachedHerbs", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("sourceClassics", new TableInfo.Column("sourceClassics", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("classicExcerpts", new TableInfo.Column("classicExcerpts", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("modernResearch", new TableInfo.Column("modernResearch", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("isToxic", new TableInfo.Column("isToxic", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHerbalClassics.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHerbalClassics = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHerbalClassics = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHerbalClassics = new TableInfo("herbal_classics", _columnsHerbalClassics, _foreignKeysHerbalClassics, _indicesHerbalClassics);
        final TableInfo _existingHerbalClassics = TableInfo.read(db, "herbal_classics");
        if (!_infoHerbalClassics.equals(_existingHerbalClassics)) {
          return new RoomOpenHelper.ValidationResult(false, "herbal_classics(com.tcm.casebook.data.entity.HerbalClassic).\n"
                  + " Expected:\n" + _infoHerbalClassics + "\n"
                  + " Found:\n" + _existingHerbalClassics);
        }
        final HashMap<String, TableInfo.Column> _columnsDrugs = new HashMap<String, TableInfo.Column>(19);
        _columnsDrugs.put("drugId", new TableInfo.Column("drugId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("property", new TableInfo.Column("property", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("flavor", new TableInfo.Column("flavor", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("toxicity", new TableInfo.Column("toxicity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("meridian", new TableInfo.Column("meridian", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("drugIntroduction", new TableInfo.Column("drugIntroduction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("usageDosage", new TableInfo.Column("usageDosage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("efficacy", new TableInfo.Column("efficacy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("precautions", new TableInfo.Column("precautions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("classicAnnotations", new TableInfo.Column("classicAnnotations", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("modernResearch", new TableInfo.Column("modernResearch", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("linkedClassicId", new TableInfo.Column("linkedClassicId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrugs.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDrugs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDrugs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDrugs = new TableInfo("drugs", _columnsDrugs, _foreignKeysDrugs, _indicesDrugs);
        final TableInfo _existingDrugs = TableInfo.read(db, "drugs");
        if (!_infoDrugs.equals(_existingDrugs)) {
          return new RoomOpenHelper.ValidationResult(false, "drugs(com.tcm.casebook.data.entity.Drug).\n"
                  + " Expected:\n" + _infoDrugs + "\n"
                  + " Found:\n" + _existingDrugs);
        }
        final HashMap<String, TableInfo.Column> _columnsProprietaryDrugs = new HashMap<String, TableInfo.Column>(16);
        _columnsProprietaryDrugs.put("proprietaryDrugId", new TableInfo.Column("proprietaryDrugId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("brandName", new TableInfo.Column("brandName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("composition", new TableInfo.Column("composition", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("efficacy", new TableInfo.Column("efficacy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("indication", new TableInfo.Column("indication", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("usage", new TableInfo.Column("usage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("contraindications", new TableInfo.Column("contraindications", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("specification", new TableInfo.Column("specification", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("sourceStandard", new TableInfo.Column("sourceStandard", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProprietaryDrugs.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProprietaryDrugs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesProprietaryDrugs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoProprietaryDrugs = new TableInfo("proprietary_drugs", _columnsProprietaryDrugs, _foreignKeysProprietaryDrugs, _indicesProprietaryDrugs);
        final TableInfo _existingProprietaryDrugs = TableInfo.read(db, "proprietary_drugs");
        if (!_infoProprietaryDrugs.equals(_existingProprietaryDrugs)) {
          return new RoomOpenHelper.ValidationResult(false, "proprietary_drugs(com.tcm.casebook.data.entity.ProprietaryDrug).\n"
                  + " Expected:\n" + _infoProprietaryDrugs + "\n"
                  + " Found:\n" + _existingProprietaryDrugs);
        }
        final HashMap<String, TableInfo.Column> _columnsBooks = new HashMap<String, TableInfo.Column>(10);
        _columnsBooks.put("bookId", new TableInfo.Column("bookId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("author", new TableInfo.Column("author", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("dynasty", new TableInfo.Column("dynasty", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("structureType", new TableInfo.Column("structureType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("presetId", new TableInfo.Column("presetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBooks.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBooks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBooks = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBooks = new TableInfo("books", _columnsBooks, _foreignKeysBooks, _indicesBooks);
        final TableInfo _existingBooks = TableInfo.read(db, "books");
        if (!_infoBooks.equals(_existingBooks)) {
          return new RoomOpenHelper.ValidationResult(false, "books(com.tcm.casebook.data.entity.Book).\n"
                  + " Expected:\n" + _infoBooks + "\n"
                  + " Found:\n" + _existingBooks);
        }
        final HashMap<String, TableInfo.Column> _columnsMeridians = new HashMap<String, TableInfo.Column>(9);
        _columnsMeridians.put("meridianId", new TableInfo.Column("meridianId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("course", new TableInfo.Column("course", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("connection", new TableInfo.Column("connection", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("indications", new TableInfo.Column("indications", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeridians.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMeridians = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMeridians = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMeridians = new TableInfo("meridians", _columnsMeridians, _foreignKeysMeridians, _indicesMeridians);
        final TableInfo _existingMeridians = TableInfo.read(db, "meridians");
        if (!_infoMeridians.equals(_existingMeridians)) {
          return new RoomOpenHelper.ValidationResult(false, "meridians(com.tcm.casebook.data.entity.Meridian).\n"
                  + " Expected:\n" + _infoMeridians + "\n"
                  + " Found:\n" + _existingMeridians);
        }
        final HashMap<String, TableInfo.Column> _columnsAcupoints = new HashMap<String, TableInfo.Column>(14);
        _columnsAcupoints.put("acupointId", new TableInfo.Column("acupointId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("code", new TableInfo.Column("code", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("meridianId", new TableInfo.Column("meridianId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("meridianName", new TableInfo.Column("meridianName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("subCategory", new TableInfo.Column("subCategory", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("location", new TableInfo.Column("location", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("anatomy", new TableInfo.Column("anatomy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("manipulation", new TableInfo.Column("manipulation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("indications", new TableInfo.Column("indications", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("sourceType", new TableInfo.Column("sourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("isDeleted", new TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcupoints.put("isMarked", new TableInfo.Column("isMarked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAcupoints = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAcupoints = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAcupoints = new TableInfo("acupoints", _columnsAcupoints, _foreignKeysAcupoints, _indicesAcupoints);
        final TableInfo _existingAcupoints = TableInfo.read(db, "acupoints");
        if (!_infoAcupoints.equals(_existingAcupoints)) {
          return new RoomOpenHelper.ValidationResult(false, "acupoints(com.tcm.casebook.data.entity.Acupoint).\n"
                  + " Expected:\n" + _infoAcupoints + "\n"
                  + " Found:\n" + _existingAcupoints);
        }
        final HashMap<String, TableInfo.Column> _columnsFavoriteFormulas = new HashMap<String, TableInfo.Column>(10);
        _columnsFavoriteFormulas.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("sourceCaseId", new TableInfo.Column("sourceCaseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("sourceCaseTitle", new TableInfo.Column("sourceCaseTitle", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("sourceDoctor", new TableInfo.Column("sourceDoctor", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("sourceBook", new TableInfo.Column("sourceBook", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("medicines", new TableInfo.Column("medicines", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("customTags", new TableInfo.Column("customTags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("remark", new TableInfo.Column("remark", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsFavoriteFormulas.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysFavoriteFormulas = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesFavoriteFormulas = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoFavoriteFormulas = new TableInfo("favorite_formulas", _columnsFavoriteFormulas, _foreignKeysFavoriteFormulas, _indicesFavoriteFormulas);
        final TableInfo _existingFavoriteFormulas = TableInfo.read(db, "favorite_formulas");
        if (!_infoFavoriteFormulas.equals(_existingFavoriteFormulas)) {
          return new RoomOpenHelper.ValidationResult(false, "favorite_formulas(com.tcm.casebook.data.entity.FavoriteFormula).\n"
                  + " Expected:\n" + _infoFavoriteFormulas + "\n"
                  + " Found:\n" + _existingFavoriteFormulas);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "35eae14bd1aa2d57b2fd428375b38127", "bb57d8e73425f7b32b2e7ec0a0be5424");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(1);
    _shadowTablesMap.put("ebook_chapter_fts", "ebook_chapters");
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "patients","visits","prescriptions","tongue_images","medical_cases","medical_case_templates","visit_templates","custom_groups","herbs","formulas","classic_quotes","patent_medicines","medical_books","book_chapters","book_contents","book_notes","book_corrections","normative_phrases","knowledge_modules","custom_notebook_items","ebook_books","ebook_chapters","ebook_comments","ebook_chapter_fts","ebook_notes","visit_custom_values","recycle_bin","patient_drafts","patient_field_config","patient_female_history","patient_custom_values","tags","famous_doctor_cases","tongue_photo_annotations","term_dictionary","herbal_classics","drugs","proprietary_drugs","books","meridians","acupoints","favorite_formulas");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `patients`");
      _db.execSQL("DELETE FROM `visits`");
      _db.execSQL("DELETE FROM `prescriptions`");
      _db.execSQL("DELETE FROM `tongue_images`");
      _db.execSQL("DELETE FROM `medical_cases`");
      _db.execSQL("DELETE FROM `medical_case_templates`");
      _db.execSQL("DELETE FROM `visit_templates`");
      _db.execSQL("DELETE FROM `custom_groups`");
      _db.execSQL("DELETE FROM `herbs`");
      _db.execSQL("DELETE FROM `formulas`");
      _db.execSQL("DELETE FROM `classic_quotes`");
      _db.execSQL("DELETE FROM `patent_medicines`");
      _db.execSQL("DELETE FROM `medical_books`");
      _db.execSQL("DELETE FROM `book_chapters`");
      _db.execSQL("DELETE FROM `book_contents`");
      _db.execSQL("DELETE FROM `book_notes`");
      _db.execSQL("DELETE FROM `book_corrections`");
      _db.execSQL("DELETE FROM `normative_phrases`");
      _db.execSQL("DELETE FROM `knowledge_modules`");
      _db.execSQL("DELETE FROM `custom_notebook_items`");
      _db.execSQL("DELETE FROM `ebook_books`");
      _db.execSQL("DELETE FROM `ebook_chapters`");
      _db.execSQL("DELETE FROM `ebook_comments`");
      _db.execSQL("DELETE FROM `ebook_chapter_fts`");
      _db.execSQL("DELETE FROM `ebook_notes`");
      _db.execSQL("DELETE FROM `visit_custom_values`");
      _db.execSQL("DELETE FROM `recycle_bin`");
      _db.execSQL("DELETE FROM `patient_drafts`");
      _db.execSQL("DELETE FROM `patient_field_config`");
      _db.execSQL("DELETE FROM `patient_female_history`");
      _db.execSQL("DELETE FROM `patient_custom_values`");
      _db.execSQL("DELETE FROM `tags`");
      _db.execSQL("DELETE FROM `famous_doctor_cases`");
      _db.execSQL("DELETE FROM `tongue_photo_annotations`");
      _db.execSQL("DELETE FROM `term_dictionary`");
      _db.execSQL("DELETE FROM `herbal_classics`");
      _db.execSQL("DELETE FROM `drugs`");
      _db.execSQL("DELETE FROM `proprietary_drugs`");
      _db.execSQL("DELETE FROM `books`");
      _db.execSQL("DELETE FROM `meridians`");
      _db.execSQL("DELETE FROM `acupoints`");
      _db.execSQL("DELETE FROM `favorite_formulas`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(PatientDao.class, PatientDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VisitDao.class, VisitDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PrescriptionDao.class, PrescriptionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TongueImageDao.class, TongueImageDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MedicalCaseDao.class, MedicalCaseDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MedicalCaseTemplateDao.class, MedicalCaseTemplateDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VisitTemplateDao.class, VisitTemplateDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CustomGroupDao.class, CustomGroupDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(HerbDao.class, HerbDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(FormulaDao.class, FormulaDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ClassicQuoteDao.class, ClassicQuoteDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PatentMedicineDao.class, PatentMedicineDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MedicalBookDao.class, MedicalBookDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BookChapterDao.class, BookChapterDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BookContentDao.class, BookContentDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BookNoteDao.class, BookNoteDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BookCorrectionDao.class, BookCorrectionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(NormativePhraseDao.class, NormativePhraseDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(KnowledgeModuleDao.class, KnowledgeModuleDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CustomNotebookItemDao.class, CustomNotebookItemDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(EbookBookDao.class, EbookBookDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(EbookChapterDao.class, EbookChapterDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(EbookCommentDao.class, EbookCommentDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(EbookChapterFtsDao.class, EbookChapterFtsDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(EbookNoteDao.class, EbookNoteDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(RecycleBinDao.class, RecycleBinDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PatientDraftDao.class, PatientDraftDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PatientFieldConfigDao.class, PatientFieldConfigDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PatientFemaleHistoryDao.class, PatientFemaleHistoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PatientCustomValueDao.class, PatientCustomValueDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VisitCustomValueDao.class, VisitCustomValueDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TagDao.class, TagDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(FamousDoctorCaseDao.class, FamousDoctorCaseDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TonguePhotoAnnotationDao.class, TonguePhotoAnnotationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TermDictionaryDao.class, TermDictionaryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(HerbalClassicDao.class, HerbalClassicDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DrugDao.class, DrugDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ProprietaryDrugDao.class, ProprietaryDrugDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BookDao.class, BookDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MeridianDao.class, MeridianDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AcupointDao.class, AcupointDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(FavoriteFormulaDao.class, FavoriteFormulaDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public PatientDao patientDao() {
    if (_patientDao != null) {
      return _patientDao;
    } else {
      synchronized(this) {
        if(_patientDao == null) {
          _patientDao = new PatientDao_Impl(this);
        }
        return _patientDao;
      }
    }
  }

  @Override
  public VisitDao visitDao() {
    if (_visitDao != null) {
      return _visitDao;
    } else {
      synchronized(this) {
        if(_visitDao == null) {
          _visitDao = new VisitDao_Impl(this);
        }
        return _visitDao;
      }
    }
  }

  @Override
  public PrescriptionDao prescriptionDao() {
    if (_prescriptionDao != null) {
      return _prescriptionDao;
    } else {
      synchronized(this) {
        if(_prescriptionDao == null) {
          _prescriptionDao = new PrescriptionDao_Impl(this);
        }
        return _prescriptionDao;
      }
    }
  }

  @Override
  public TongueImageDao tongueImageDao() {
    if (_tongueImageDao != null) {
      return _tongueImageDao;
    } else {
      synchronized(this) {
        if(_tongueImageDao == null) {
          _tongueImageDao = new TongueImageDao_Impl(this);
        }
        return _tongueImageDao;
      }
    }
  }

  @Override
  public MedicalCaseDao medicalCaseDao() {
    if (_medicalCaseDao != null) {
      return _medicalCaseDao;
    } else {
      synchronized(this) {
        if(_medicalCaseDao == null) {
          _medicalCaseDao = new MedicalCaseDao_Impl(this);
        }
        return _medicalCaseDao;
      }
    }
  }

  @Override
  public MedicalCaseTemplateDao medicalCaseTemplateDao() {
    if (_medicalCaseTemplateDao != null) {
      return _medicalCaseTemplateDao;
    } else {
      synchronized(this) {
        if(_medicalCaseTemplateDao == null) {
          _medicalCaseTemplateDao = new MedicalCaseTemplateDao_Impl(this);
        }
        return _medicalCaseTemplateDao;
      }
    }
  }

  @Override
  public VisitTemplateDao visitTemplateDao() {
    if (_visitTemplateDao != null) {
      return _visitTemplateDao;
    } else {
      synchronized(this) {
        if(_visitTemplateDao == null) {
          _visitTemplateDao = new VisitTemplateDao_Impl(this);
        }
        return _visitTemplateDao;
      }
    }
  }

  @Override
  public CustomGroupDao customGroupDao() {
    if (_customGroupDao != null) {
      return _customGroupDao;
    } else {
      synchronized(this) {
        if(_customGroupDao == null) {
          _customGroupDao = new CustomGroupDao_Impl(this);
        }
        return _customGroupDao;
      }
    }
  }

  @Override
  public HerbDao herbDao() {
    if (_herbDao != null) {
      return _herbDao;
    } else {
      synchronized(this) {
        if(_herbDao == null) {
          _herbDao = new HerbDao_Impl(this);
        }
        return _herbDao;
      }
    }
  }

  @Override
  public FormulaDao formulaDao() {
    if (_formulaDao != null) {
      return _formulaDao;
    } else {
      synchronized(this) {
        if(_formulaDao == null) {
          _formulaDao = new FormulaDao_Impl(this);
        }
        return _formulaDao;
      }
    }
  }

  @Override
  public ClassicQuoteDao classicQuoteDao() {
    if (_classicQuoteDao != null) {
      return _classicQuoteDao;
    } else {
      synchronized(this) {
        if(_classicQuoteDao == null) {
          _classicQuoteDao = new ClassicQuoteDao_Impl(this);
        }
        return _classicQuoteDao;
      }
    }
  }

  @Override
  public PatentMedicineDao patentMedicineDao() {
    if (_patentMedicineDao != null) {
      return _patentMedicineDao;
    } else {
      synchronized(this) {
        if(_patentMedicineDao == null) {
          _patentMedicineDao = new PatentMedicineDao_Impl(this);
        }
        return _patentMedicineDao;
      }
    }
  }

  @Override
  public MedicalBookDao medicalBookDao() {
    if (_medicalBookDao != null) {
      return _medicalBookDao;
    } else {
      synchronized(this) {
        if(_medicalBookDao == null) {
          _medicalBookDao = new MedicalBookDao_Impl(this);
        }
        return _medicalBookDao;
      }
    }
  }

  @Override
  public BookChapterDao bookChapterDao() {
    if (_bookChapterDao != null) {
      return _bookChapterDao;
    } else {
      synchronized(this) {
        if(_bookChapterDao == null) {
          _bookChapterDao = new BookChapterDao_Impl(this);
        }
        return _bookChapterDao;
      }
    }
  }

  @Override
  public BookContentDao bookContentDao() {
    if (_bookContentDao != null) {
      return _bookContentDao;
    } else {
      synchronized(this) {
        if(_bookContentDao == null) {
          _bookContentDao = new BookContentDao_Impl(this);
        }
        return _bookContentDao;
      }
    }
  }

  @Override
  public BookNoteDao bookNoteDao() {
    if (_bookNoteDao != null) {
      return _bookNoteDao;
    } else {
      synchronized(this) {
        if(_bookNoteDao == null) {
          _bookNoteDao = new BookNoteDao_Impl(this);
        }
        return _bookNoteDao;
      }
    }
  }

  @Override
  public BookCorrectionDao bookCorrectionDao() {
    if (_bookCorrectionDao != null) {
      return _bookCorrectionDao;
    } else {
      synchronized(this) {
        if(_bookCorrectionDao == null) {
          _bookCorrectionDao = new BookCorrectionDao_Impl(this);
        }
        return _bookCorrectionDao;
      }
    }
  }

  @Override
  public NormativePhraseDao normativePhraseDao() {
    if (_normativePhraseDao != null) {
      return _normativePhraseDao;
    } else {
      synchronized(this) {
        if(_normativePhraseDao == null) {
          _normativePhraseDao = new NormativePhraseDao_Impl(this);
        }
        return _normativePhraseDao;
      }
    }
  }

  @Override
  public KnowledgeModuleDao knowledgeModuleDao() {
    if (_knowledgeModuleDao != null) {
      return _knowledgeModuleDao;
    } else {
      synchronized(this) {
        if(_knowledgeModuleDao == null) {
          _knowledgeModuleDao = new KnowledgeModuleDao_Impl(this);
        }
        return _knowledgeModuleDao;
      }
    }
  }

  @Override
  public CustomNotebookItemDao customNotebookItemDao() {
    if (_customNotebookItemDao != null) {
      return _customNotebookItemDao;
    } else {
      synchronized(this) {
        if(_customNotebookItemDao == null) {
          _customNotebookItemDao = new CustomNotebookItemDao_Impl(this);
        }
        return _customNotebookItemDao;
      }
    }
  }

  @Override
  public EbookBookDao ebookBookDao() {
    if (_ebookBookDao != null) {
      return _ebookBookDao;
    } else {
      synchronized(this) {
        if(_ebookBookDao == null) {
          _ebookBookDao = new EbookBookDao_Impl(this);
        }
        return _ebookBookDao;
      }
    }
  }

  @Override
  public EbookChapterDao ebookChapterDao() {
    if (_ebookChapterDao != null) {
      return _ebookChapterDao;
    } else {
      synchronized(this) {
        if(_ebookChapterDao == null) {
          _ebookChapterDao = new EbookChapterDao_Impl(this);
        }
        return _ebookChapterDao;
      }
    }
  }

  @Override
  public EbookCommentDao ebookCommentDao() {
    if (_ebookCommentDao != null) {
      return _ebookCommentDao;
    } else {
      synchronized(this) {
        if(_ebookCommentDao == null) {
          _ebookCommentDao = new EbookCommentDao_Impl(this);
        }
        return _ebookCommentDao;
      }
    }
  }

  @Override
  public EbookChapterFtsDao ebookChapterFtsDao() {
    if (_ebookChapterFtsDao != null) {
      return _ebookChapterFtsDao;
    } else {
      synchronized(this) {
        if(_ebookChapterFtsDao == null) {
          _ebookChapterFtsDao = new EbookChapterFtsDao_Impl(this);
        }
        return _ebookChapterFtsDao;
      }
    }
  }

  @Override
  public EbookNoteDao ebookNoteDao() {
    if (_ebookNoteDao != null) {
      return _ebookNoteDao;
    } else {
      synchronized(this) {
        if(_ebookNoteDao == null) {
          _ebookNoteDao = new EbookNoteDao_Impl(this);
        }
        return _ebookNoteDao;
      }
    }
  }

  @Override
  public RecycleBinDao recycleBinDao() {
    if (_recycleBinDao != null) {
      return _recycleBinDao;
    } else {
      synchronized(this) {
        if(_recycleBinDao == null) {
          _recycleBinDao = new RecycleBinDao_Impl(this);
        }
        return _recycleBinDao;
      }
    }
  }

  @Override
  public PatientDraftDao patientDraftDao() {
    if (_patientDraftDao != null) {
      return _patientDraftDao;
    } else {
      synchronized(this) {
        if(_patientDraftDao == null) {
          _patientDraftDao = new PatientDraftDao_Impl(this);
        }
        return _patientDraftDao;
      }
    }
  }

  @Override
  public PatientFieldConfigDao patientFieldConfigDao() {
    if (_patientFieldConfigDao != null) {
      return _patientFieldConfigDao;
    } else {
      synchronized(this) {
        if(_patientFieldConfigDao == null) {
          _patientFieldConfigDao = new PatientFieldConfigDao_Impl(this);
        }
        return _patientFieldConfigDao;
      }
    }
  }

  @Override
  public PatientFemaleHistoryDao patientFemaleHistoryDao() {
    if (_patientFemaleHistoryDao != null) {
      return _patientFemaleHistoryDao;
    } else {
      synchronized(this) {
        if(_patientFemaleHistoryDao == null) {
          _patientFemaleHistoryDao = new PatientFemaleHistoryDao_Impl(this);
        }
        return _patientFemaleHistoryDao;
      }
    }
  }

  @Override
  public PatientCustomValueDao patientCustomValueDao() {
    if (_patientCustomValueDao != null) {
      return _patientCustomValueDao;
    } else {
      synchronized(this) {
        if(_patientCustomValueDao == null) {
          _patientCustomValueDao = new PatientCustomValueDao_Impl(this);
        }
        return _patientCustomValueDao;
      }
    }
  }

  @Override
  public VisitCustomValueDao visitCustomValueDao() {
    if (_visitCustomValueDao != null) {
      return _visitCustomValueDao;
    } else {
      synchronized(this) {
        if(_visitCustomValueDao == null) {
          _visitCustomValueDao = new VisitCustomValueDao_Impl(this);
        }
        return _visitCustomValueDao;
      }
    }
  }

  @Override
  public TagDao tagDao() {
    if (_tagDao != null) {
      return _tagDao;
    } else {
      synchronized(this) {
        if(_tagDao == null) {
          _tagDao = new TagDao_Impl(this);
        }
        return _tagDao;
      }
    }
  }

  @Override
  public FamousDoctorCaseDao famousDoctorCaseDao() {
    if (_famousDoctorCaseDao != null) {
      return _famousDoctorCaseDao;
    } else {
      synchronized(this) {
        if(_famousDoctorCaseDao == null) {
          _famousDoctorCaseDao = new FamousDoctorCaseDao_Impl(this);
        }
        return _famousDoctorCaseDao;
      }
    }
  }

  @Override
  public TonguePhotoAnnotationDao tonguePhotoAnnotationDao() {
    if (_tonguePhotoAnnotationDao != null) {
      return _tonguePhotoAnnotationDao;
    } else {
      synchronized(this) {
        if(_tonguePhotoAnnotationDao == null) {
          _tonguePhotoAnnotationDao = new TonguePhotoAnnotationDao_Impl(this);
        }
        return _tonguePhotoAnnotationDao;
      }
    }
  }

  @Override
  public TermDictionaryDao termDictionaryDao() {
    if (_termDictionaryDao != null) {
      return _termDictionaryDao;
    } else {
      synchronized(this) {
        if(_termDictionaryDao == null) {
          _termDictionaryDao = new TermDictionaryDao_Impl(this);
        }
        return _termDictionaryDao;
      }
    }
  }

  @Override
  public HerbalClassicDao herbalClassicDao() {
    if (_herbalClassicDao != null) {
      return _herbalClassicDao;
    } else {
      synchronized(this) {
        if(_herbalClassicDao == null) {
          _herbalClassicDao = new HerbalClassicDao_Impl(this);
        }
        return _herbalClassicDao;
      }
    }
  }

  @Override
  public DrugDao drugDao() {
    if (_drugDao != null) {
      return _drugDao;
    } else {
      synchronized(this) {
        if(_drugDao == null) {
          _drugDao = new DrugDao_Impl(this);
        }
        return _drugDao;
      }
    }
  }

  @Override
  public ProprietaryDrugDao proprietaryDrugDao() {
    if (_proprietaryDrugDao != null) {
      return _proprietaryDrugDao;
    } else {
      synchronized(this) {
        if(_proprietaryDrugDao == null) {
          _proprietaryDrugDao = new ProprietaryDrugDao_Impl(this);
        }
        return _proprietaryDrugDao;
      }
    }
  }

  @Override
  public BookDao bookDao() {
    if (_bookDao != null) {
      return _bookDao;
    } else {
      synchronized(this) {
        if(_bookDao == null) {
          _bookDao = new BookDao_Impl(this);
        }
        return _bookDao;
      }
    }
  }

  @Override
  public MeridianDao meridianDao() {
    if (_meridianDao != null) {
      return _meridianDao;
    } else {
      synchronized(this) {
        if(_meridianDao == null) {
          _meridianDao = new MeridianDao_Impl(this);
        }
        return _meridianDao;
      }
    }
  }

  @Override
  public AcupointDao acupointDao() {
    if (_acupointDao != null) {
      return _acupointDao;
    } else {
      synchronized(this) {
        if(_acupointDao == null) {
          _acupointDao = new AcupointDao_Impl(this);
        }
        return _acupointDao;
      }
    }
  }

  @Override
  public FavoriteFormulaDao favoriteFormulaDao() {
    if (_favoriteFormulaDao != null) {
      return _favoriteFormulaDao;
    } else {
      synchronized(this) {
        if(_favoriteFormulaDao == null) {
          _favoriteFormulaDao = new FavoriteFormulaDao_Impl(this);
        }
        return _favoriteFormulaDao;
      }
    }
  }
}
