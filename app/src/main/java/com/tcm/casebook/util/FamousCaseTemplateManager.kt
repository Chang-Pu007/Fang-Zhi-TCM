package com.tcm.casebook.util

import android.content.Context
import android.content.SharedPreferences
import com.tcm.casebook.data.entity.FamousDoctorCase
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object FamousCaseTemplateManager {
    private const val PREFS_NAME = "famous_case_templates"
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    data class Template(
        val name: String,
        val title: String = "",
        val doctorName: String = "",
        val dynasty: String = "",
        val symptoms: String = "",
        val syndrome: String = "",
        val treatment: String = "",
        val prescriptionName: String = "",
        val prescriptionComposition: String = "",
        val caseText: String = "",
        val tags: String = "",
        val sourceBook: String = ""
    )

    private fun getTemplatesJson(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("templates", null) ?: defaultTemplatesJson()
    }

    private fun defaultTemplatesJson(): String {
        val defaults = listOf(
            Template(
                name = "空白模板",
                title = "",
                doctorName = "",
                dynasty = "",
                symptoms = "",
                syndrome = "",
                treatment = "",
                prescriptionName = "",
                prescriptionComposition = "",
                caseText = "",
                tags = "",
                sourceBook = ""
            ),
            Template(
                name = "伤寒医案",
                title = "伤寒治案",
                doctorName = "张仲景",
                dynasty = "东汉",
                symptoms = "发热恶寒，头痛身疼",
                syndrome = "太阳表证",
                treatment = "发汗解表",
                prescriptionName = "麻黄汤",
                prescriptionComposition = "",
                caseText = "患者发热恶寒，头痛身疼，无汗而喘，脉浮紧。此为太阳伤寒，治宜发汗解表，方用麻黄汤。",
                tags = "伤寒,经方",
                sourceBook = "《伤寒论》"
            ),
            Template(
                name = "温病医案",
                title = "温病初起治案",
                doctorName = "叶天士",
                dynasty = "清",
                symptoms = "发热微恶风寒，头痛口渴",
                syndrome = "卫分证",
                treatment = "辛凉解表",
                prescriptionName = "银翘散",
                prescriptionComposition = "",
                caseText = "温邪上受，首先犯肺。症见发热微恶风寒，头痛口渴，咳嗽咽痛。治宜辛凉解表，方用银翘散。",
                tags = "温病,叶天士",
                sourceBook = "《温热论》"
            )
        )
        return json.encodeToString(serializer(), defaults)
    }

    fun getTemplates(context: Context): List<Template> {
        return runCatching {
            json.decodeFromString(serializer(), getTemplatesJson(context))
        }.getOrElse {
            runCatching {
                json.decodeFromString(serializer(), defaultTemplatesJson())
            }.getOrElse { emptyList() }
        }
    }

    fun saveTemplates(context: Context, templates: List<Template>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString("templates", json.encodeToString(serializer(), templates)).apply()
    }

    fun addTemplate(context: Context, template: Template) {
        val list = getTemplates(context).toMutableList()
        list.add(template)
        saveTemplates(context, list)
    }

    fun deleteTemplate(context: Context, templateName: String) {
        val list = getTemplates(context).filter { it.name != templateName }
        saveTemplates(context, list)
    }

    fun toCase(template: Template): FamousDoctorCase {
        return FamousDoctorCase(
            title = template.title,
            doctorName = template.doctorName,
            dynasty = template.dynasty,
            symptoms = template.symptoms,
            syndrome = template.syndrome,
            treatment = template.treatment,
            prescriptionName = template.prescriptionName,
            prescriptionComposition = template.prescriptionComposition,
            caseText = template.caseText,
            tags = template.tags,
            sourceBook = template.sourceBook
        )
    }

    private fun serializer() = kotlinx.serialization.builtins.ListSerializer(Template.serializer())
}
