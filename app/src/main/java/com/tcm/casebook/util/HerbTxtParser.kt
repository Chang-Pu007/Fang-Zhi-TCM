package com.tcm.casebook.util

import android.content.Context
import com.tcm.casebook.data.entity.Drug
import com.tcm.casebook.data.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object HerbTxtParser {

    private val categoryRegex = Regex("^[一二三四五六七八九十百千万零]+、(\\S+)$")
    private val propertyRegex = Regex("性味归经[：:](.+)$")
    private val usageRegex = Regex("用法用量[：:](.+)$")
    private val efficacyRegex = Regex("功效[：:](.+)$")
    private val precautionsRegex = Regex("注意事项/禁忌[：:](.+)$")

    suspend fun importIfNeeded(context: Context, repo: AppRepository) {
        withContext(Dispatchers.IO) {
            if (repo.drugDao.count() == 0) {
                val drugs = parse(context)
                if (drugs.isNotEmpty()) {
                    repo.saveDrugs(drugs)
                }
            }
        }
    }

    fun parse(context: Context): List<Drug> {
        val text = try {
            context.assets.open("herbs.txt").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            return emptyList()
        }
        return parseText(text)
    }

    fun parseText(text: String): List<Drug> {
        val lines = text.lines()
        val drugs = mutableListOf<Drug>()
        var currentCategory = ""
        var currentBuilder: DrugBuilder? = null

        fun flush() {
            currentBuilder?.build(currentCategory)?.let { drugs.add(it) }
            currentBuilder = null
        }

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty() || line == "药名+性味归经+用法（煎煮方法）用量（g）+功效+注意事项/禁忌") {
                continue
            }

            val categoryMatch = categoryRegex.matchEntire(line)
            if (categoryMatch != null) {
                flush()
                currentCategory = categoryMatch.groupValues[1]
                continue
            }

            val propMatch = propertyRegex.find(line)
            if (propMatch != null) {
                flush()
                val before = line.substringBefore("性味归经").trim()
                val name = before.trim()
                if (name.isNotBlank()) {
                    val builder = DrugBuilder(name = name)
                    builder.propertyFlavorMeridian = propMatch.groupValues[1].trim()
                    currentBuilder = builder
                }
                continue
            }

            val builder = currentBuilder ?: continue

            val usageMatch = usageRegex.find(line)
            if (usageMatch != null) {
                builder.usageDosage = usageMatch.groupValues[1].trim()
                val remainder = line.substringAfter(usageMatch.value).trim()
                appendRemainder(builder, remainder)
                continue
            }

            val effMatch = efficacyRegex.find(line)
            if (effMatch != null) {
                builder.efficacy = effMatch.groupValues[1].trim()
                val remainder = line.substringAfter(effMatch.value).trim()
                appendRemainder(builder, remainder)
                continue
            }

            val precMatch = precautionsRegex.find(line)
            if (precMatch != null) {
                builder.precautions = precMatch.groupValues[1].trim()
                continue
            }

            // 无标签的续行，追加到最近一个非空字段
            appendContinuation(builder, line)
        }
        flush()

        return drugs.mapIndexed { index, drug -> drug.copy(sortOrder = index) }
    }

    private fun appendRemainder(builder: DrugBuilder, remainder: String) {
        if (remainder.isBlank()) return
        when {
            remainder.startsWith("功效") -> {
                val v = remainder.substringAfter("功效").trimStart { it == '：' || it == ':' }
                builder.efficacy = v
            }
            remainder.startsWith("注意事项/禁忌") -> {
                val v = remainder.substringAfter("注意事项/禁忌").trimStart { it == '：' || it == ':' }
                builder.precautions = v
            }
            else -> appendContinuation(builder, remainder)
        }
    }

    private fun appendContinuation(builder: DrugBuilder, line: String) {
        when {
            builder.usageDosage.isNotBlank() && builder.efficacy.isBlank() && builder.precautions.isBlank() -> {
                builder.usageDosage += " " + line
            }
            builder.efficacy.isNotBlank() && builder.precautions.isBlank() -> {
                builder.efficacy += " " + line
            }
            builder.precautions.isNotBlank() -> {
                builder.precautions += " " + line
            }
            builder.propertyFlavorMeridian.isNotBlank() -> {
                builder.propertyFlavorMeridian += " " + line
            }
        }
    }

    private class DrugBuilder(val name: String) {
        var propertyFlavorMeridian: String = ""
        var usageDosage: String = ""
        var efficacy: String = ""
        var precautions: String = ""

        fun build(category: String): Drug? {
            if (name.isBlank()) return null
            val (property, flavor, toxicity, meridian) = splitPropertyFlavorMeridian(propertyFlavorMeridian)
            return Drug(
                name = name,
                category = category,
                property = property,
                flavor = flavor,
                toxicity = toxicity,
                meridian = meridian,
                usageDosage = usageDosage,
                efficacy = efficacy,
                precautions = precautions
            )
        }
    }

    private data class PropertyFlavor(
        val property: String,
        val flavor: String,
        val toxicity: String,
        val meridian: String
    )

    private fun splitPropertyFlavorMeridian(text: String): PropertyFlavor {
        var t = text.trim().trimEnd('。')
        // eg: "辛、微苦，温。归肺、膀胱经。" or "辛、苦，微寒；有小毒。归膀胱、肝、胃经。"
        val meridianPrefix = "归"
        val meridianIdx = t.indexOf(meridianPrefix)
        var meridian = ""
        if (meridianIdx >= 0) {
            meridian = t.substring(meridianIdx + 1).trim().trimEnd('。')
            t = t.substring(0, meridianIdx).trim()
        }

        // 先提取毒性描述（;；有毒 / 有小毒 / 大毒 / 剧毒）
        val toxicPattern = Regex("[;；]([有大小剧微]*毒)")
        val toxicMatch = toxicPattern.find(t)
        val toxicity = toxicMatch?.groupValues?.get(1)?.trim() ?: ""
        t = t.replaceFirst(toxicPattern, "").trim().trimEnd('。')

        // 性味 eg "辛、微苦，温" -> flavor = "辛、微苦", property = "温"
        val commaIdx = t.lastIndexOf("，")
        val property = if (commaIdx >= 0) t.substring(commaIdx + 1).trim().trimEnd('。') else ""
        val flavorPart = if (commaIdx >= 0) t.substring(0, commaIdx).trim() else t
        // 味为顿号分隔
        val flavor = flavorPart.replace("、", ",").trimEnd('，').trimEnd('。')
        return PropertyFlavor(property, flavor, toxicity, meridian)
    }
}
