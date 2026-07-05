package com.tcm.casebook.util

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.Serializable

object CustomPrefs {

    private const val NAME = "casebook_custom"

    private const val KEY_CHIEF_TAGS = "chief_tags"
    private const val KEY_INSPECTION_OPTIONS_PREFIX = "inspection_options_"
    private const val KEY_SYNDROME_TAGS = "syndrome_tags"
    private const val KEY_TREATMENT_TAGS = "treatment_tags"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    // ===== 主诉标签 =====
    fun getChiefTags(context: Context): List<String> =
        prefs(context).getStringSet(KEY_CHIEF_TAGS, defaultChiefTags())?.toList()?.sorted() ?: emptyList()

    fun addChiefTag(context: Context, tag: String) {
        val set = getChiefTags(context).toMutableSet()
        set.add(tag.trim())
        prefs(context).edit().putStringSet(KEY_CHIEF_TAGS, set).apply()
    }

    fun removeChiefTag(context: Context, tag: String) {
        val set = getChiefTags(context).toMutableSet()
        set.remove(tag)
        prefs(context).edit().putStringSet(KEY_CHIEF_TAGS, set).apply()
    }

    fun renameChiefTag(context: Context, old: String, new: String) {
        val set = getChiefTags(context).toMutableSet()
        set.remove(old)
        set.add(new.trim())
        prefs(context).edit().putStringSet(KEY_CHIEF_TAGS, set).apply()
    }

    private fun defaultChiefTags() = setOf(
        "月经后期", "不孕", "失眠", "胃脘痛", "头痛", "眩晕", "咳嗽", "便秘", "心悸", "腰痛"
    )

    fun isPresetChiefTag(tag: String): Boolean = defaultChiefTags().contains(tag)

    // ===== 望诊选项 =====
    fun getInspectionOptions(context: Context, category: String): List<String> {
        val key = KEY_INSPECTION_OPTIONS_PREFIX + category
        val json = prefs(context).getString(key, null) ?: return defaultInspectionOptions(category)
        return JsonUtil.fromJson(json, defaultInspectionOptions(category))
    }

    fun addInspectionOption(context: Context, category: String, option: String) {
        val list = getInspectionOptions(context, category).toMutableList()
        if (!list.contains(option.trim())) list.add(option.trim())
        prefs(context).edit().putString(
            KEY_INSPECTION_OPTIONS_PREFIX + category,
            JsonUtil.toJson(list)
        ).apply()
    }

    fun removeInspectionOption(context: Context, category: String, option: String) {
        val list = getInspectionOptions(context, category).toMutableList()
        list.remove(option)
        prefs(context).edit().putString(
            KEY_INSPECTION_OPTIONS_PREFIX + category,
            JsonUtil.toJson(list)
        ).apply()
    }

    fun isPresetInspectionOption(context: Context, category: String, option: String): Boolean {
        return defaultInspectionOptions(category).contains(option)
    }

    private fun defaultInspectionOptions(category: String): List<String> = when (category) {
        "faceColor" -> listOf("萎黄", "苍白", "红赤", "晦暗", "黧黑", "潮红")
        "tongueColor" -> listOf("淡红", "淡白", "红", "绛", "紫暗", "青紫")
        "tongueCoating" -> listOf("薄白", "白腻", "黄腻", "黄燥", "灰黑", "剥落")
        "tongueMoisture" -> listOf("润", "干", "滑", "燥", "津液少")
        "specialInspection" -> listOf("有齿痕", "有裂纹", "舌体胖大", "舌下络脉紫暗", "眼睑浮肿")
        else -> emptyList()
    }

    // ===== 辨证/治法标签 =====
    @Serializable
    data class TagCategory(
        val id: String,
        val name: String,
        val color: String,
        val tags: MutableList<String> = mutableListOf()
    )

    private const val KEY_SYNDROME_CATEGORIES = "syndrome_categories"
    private const val KEY_TREATMENT_CATEGORIES = "treatment_categories"

    // 就诊模板上次使用记录
    private const val KEY_LAST_VISIT_TEMPLATE_ID = "last_visit_template_id"
    private const val KEY_REMEMBER_VISIT_TEMPLATE = "remember_visit_template"

    private val defaultSyndromeCategories = listOf(
        TagCategory("bagang", "八纲", "#E8B86D", mutableListOf("阴", "阳", "表", "里", "寒", "热", "虚", "实")),
        TagCategory("zangfu", "脏腑", "#8FBC8F", mutableListOf("肝郁", "脾虚", "肾虚", "心虚", "肺虚", "胃热")),
        TagCategory("qixue", "气血津液", "#87CEEB", mutableListOf("气虚", "血虚", "血瘀", "痰湿", "阴虚", "阳虚"))
    )

    private val defaultTreatmentCategories = listOf(
        TagCategory("han", "汗", "#FFB6C1", mutableListOf("发汗解表")),
        TagCategory("tu", "吐", "#DDA0DD", mutableListOf("涌吐痰涎")),
        TagCategory("xia", "下", "#F0E68C", mutableListOf("泻下攻积")),
        TagCategory("he", "和", "#98FB98", mutableListOf("和解少阳")),
        TagCategory("wen", "温", "#FFA07A", mutableListOf("温里散寒")),
        TagCategory("qing", "清", "#87CEFA", mutableListOf("清热泻火")),
        TagCategory("xiao", "消", "#D2B48C", mutableListOf("消食导滞")),
        TagCategory("bu", "补", "#E6E6FA", mutableListOf("补气养血"))
    )

    fun getSyndromeCategories(context: Context): List<TagCategory> {
        val json = prefs(context).getString(KEY_SYNDROME_CATEGORIES, null) ?: return defaultSyndromeCategories
        return JsonUtil.fromJson(json, defaultSyndromeCategories)
    }

    fun saveSyndromeCategories(context: Context, categories: List<TagCategory>) {
        prefs(context).edit().putString(KEY_SYNDROME_CATEGORIES, JsonUtil.toJson(categories)).apply()
    }

    fun getTreatmentCategories(context: Context): List<TagCategory> {
        val json = prefs(context).getString(KEY_TREATMENT_CATEGORIES, null) ?: return defaultTreatmentCategories
        return JsonUtil.fromJson(json, defaultTreatmentCategories)
    }

    fun saveTreatmentCategories(context: Context, categories: List<TagCategory>) {
        prefs(context).edit().putString(KEY_TREATMENT_CATEGORIES, JsonUtil.toJson(categories)).apply()
    }

    private val presetColors = listOf(
        "#E8B86D", "#8FBC8F", "#87CEEB", "#FFB6C1", "#DDA0DD",
        "#F0E68C", "#98FB98", "#FFA07A", "#87CEFA", "#D2B48C"
    )

    fun presetColors(): List<String> = presetColors

    // ===== 就诊模板选择记忆 =====
    fun getLastVisitTemplateId(context: Context): Long =
        prefs(context).getLong(KEY_LAST_VISIT_TEMPLATE_ID, 0L)

    fun setLastVisitTemplateId(context: Context, templateId: Long) {
        prefs(context).edit().putLong(KEY_LAST_VISIT_TEMPLATE_ID, templateId).apply()
    }

    fun isRememberVisitTemplate(context: Context): Boolean =
        prefs(context).getBoolean(KEY_REMEMBER_VISIT_TEMPLATE, false)

    fun setRememberVisitTemplate(context: Context, remember: Boolean) {
        prefs(context).edit().putBoolean(KEY_REMEMBER_VISIT_TEMPLATE, remember).apply()
    }
}
