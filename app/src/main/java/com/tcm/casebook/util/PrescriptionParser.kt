package com.tcm.casebook.util

import com.tcm.casebook.data.entity.Herb

/**
 * 处方自然语言解析结果。
 *
 * @property name 原始识别名称
 * @property dosage 剂量数值（已统一换算为克）
 * @property unit 原始单位
 * @property herbId 若模糊匹配到本草库，则为对应 herbId，否则 null
 * @property matchedHerbName 匹配到的本草名称
 * @property confidence 匹配置信度 0.0~1.0
 */
data class ParsedPrescriptionItem(
    val name: String,
    val dosage: Double,
    val unit: String,
    val herbId: Long?,
    val matchedHerbName: String?,
    val confidence: Double
)

object PrescriptionParser {

    /** 剂量单位换算到克的系数 */
    private val unitFactors = mapOf(
        "g" to 1.0,
        "克" to 1.0,
        "gram" to 1.0,
        "grams" to 1.0,
        "kg" to 1000.0,
        "千克" to 1000.0,
        "斤" to 500.0,
        "两" to 50.0,
        "钱" to 3.0,
        "分" to 0.3
    )

    /** 中文数字解析 */
    private fun parseChineseNumber(text: String): Double? {
        if (text.isBlank()) return null
        val map = mapOf(
            '一' to 1.0, '二' to 2.0, '三' to 3.0, '四' to 4.0, '五' to 5.0,
            '六' to 6.0, '七' to 7.0, '八' to 8.0, '九' to 9.0, '十' to 10.0, '两' to 2.0
        )
        if (text == "半") return 0.5
        var total = 0.0
        var last = 0.0
        text.forEach { c ->
            val v = map[c] ?: return null
            if (v == 10.0) {
                if (last == 0.0) total += 10.0 else total += last * 10.0
                last = 0.0
            } else {
                total += v
                last = v
            }
        }
        return total
    }

    private fun parseNumber(text: String?): Double? {
        if (text.isNullOrBlank()) return null
        return text.toDoubleOrNull()
            ?: text.replace(" ", "").toDoubleOrNull()
            ?: parseChineseNumber(text)
    }

    /**
     * 将自由文本解析为处方条目。
     * 支持的分隔符：逗号、顿号、换行、空格。
     */
    fun parse(
        text: String,
        herbs: List<Herb>
    ): List<ParsedPrescriptionItem> {
        if (text.isBlank()) return emptyList()
        val parts = text.split(Regex("[,，、\\n\\r\\t]+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        return parts.mapNotNull { part ->
            parseSingle(part, herbs)
        }
    }

    private fun parseSingle(part: String, herbs: List<Herb>): ParsedPrescriptionItem? {
        // 优先匹配“药名 剂量单位”或“药名：剂量单位”
        val regex = Regex("""
            ^(?<name>.+?)
            [\\s:：]*
            (?<num>(?:\\d+)?(?:\\.\\d+)?|半|一|二|三|四|五|六|七|八|九|十)?
            (?<unit>g|克|千克|kg|斤|两|钱|分|gram|grams)?
            \s*$
        """.trimIndent().replace("\\s".toRegex(), ""))

        val m = regex.matchEntire(part) ?: return null
        val rawName = m.groups["name"]?.value?.trim() ?: return null
        val rawNum = m.groups["num"]?.value
        val rawUnit = m.groups["unit"]?.value ?: "g"

        val factor = unitFactors[rawUnit] ?: 1.0
        val number = parseNumber(rawNum) ?: 0.0
        val dosageInGram = number * factor

        val match = fuzzyMatchHerb(rawName, herbs)
        return ParsedPrescriptionItem(
            name = rawName,
            dosage = dosageInGram,
            unit = rawUnit,
            herbId = match?.first?.herbId,
            matchedHerbName = match?.first?.name,
            confidence = match?.second ?: 0.0
        )
    }

    /** 模糊匹配本草库，返回命中草药与置信度。 */
    fun fuzzyMatchHerb(name: String, herbs: List<Herb>): Pair<Herb, Double>? {
        if (name.isBlank() || herbs.isEmpty()) return null
        val query = name.lowercase().trim()
        var best: Pair<Herb, Double>? = null

        herbs.forEach { herb ->
            val hName = herb.name.lowercase().trim()

            // 完全相等
            if (hName == query) return herb to 1.0

            // 包含关系
            val containsScore = when {
                hName.contains(query) -> 0.85
                query.contains(hName) -> 0.75
                else -> 0.0
            }

            // 编辑距离
            val dist = levenshtein(query, hName)
            val maxLen = maxOf(query.length, hName.length).coerceAtLeast(1)
            val editScore = 1.0 - (dist.toDouble() / maxLen)

            val score = maxOf(containsScore, editScore)
            val currentBest = best
            if (score >= 0.5 && (currentBest == null || score > currentBest.second)) {
                best = herb to score
            }
        }
        return best
    }

    private fun levenshtein(s: String, t: String): Int {
        if (s == t) return 0
        if (s.isEmpty()) return t.length
        if (t.isEmpty()) return s.length
        val dp = Array(s.length + 1) { IntArray(t.length + 1) }
        for (i in 0..s.length) dp[i][0] = i
        for (j in 0..t.length) dp[0][j] = j
        for (i in 1..s.length) {
            for (j in 1..t.length) {
                val cost = if (s[i - 1] == t[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[s.length][t.length]
    }

}
