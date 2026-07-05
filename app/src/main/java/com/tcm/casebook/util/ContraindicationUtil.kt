package com.tcm.casebook.util

import com.tcm.casebook.data.entity.Herb
import com.tcm.casebook.data.model.MedicineItem

object ContraindicationUtil {

    // 十八反
    private val shiBaFan = listOf(
        Pair(listOf("乌头", "附子", "草乌", "川乌"), listOf("半夏", "瓜蒌", "贝母", "白蔹", "白及")),
        Pair(listOf("甘草"), listOf("海藻", "大戟", "甘遂", "芫花")),
        Pair(listOf("藜芦"), listOf("人参", "西洋参", "丹参", "沙参", "玄参", "细辛", "芍药"))
    )

    // 十九畏
    private val shiJiuWei = listOf(
        Pair("硫黄", "朴硝"),
        Pair("水银", "砒霜"),
        Pair("狼毒", "密陀僧"),
        Pair("巴豆", "牵牛"),
        Pair("丁香", "郁金"),
        Pair("川乌", "犀角"),
        Pair("草乌", "犀角"),
        Pair("牙硝", "三棱"),
        Pair("官桂", "石脂"),
        Pair("人参", "五灵脂")
    )

    // 毒性药超量警示
    private val toxicLimits = mapOf(
        "附子" to 15f,
        "川乌" to 10f,
        "草乌" to 10f,
        "细辛" to 10f,
        "麻黄" to 15f,
        "苦杏仁" to 10f,
        "吴茱萸" to 6f,
        "苍耳子" to 10f,
        "朱砂" to 0.5f,
        "雄黄" to 0.3f,
        "全蝎" to 5f,
        "蜈蚣" to 3f,
        "水蛭" to 3f,
        "斑蝥" to 0.03f,
        "甘遂" to 1f,
        "大戟" to 1.5f,
        "芫花" to 1.5f,
        "巴豆" to 0.3f
    )

    // 妊娠禁忌（简化常用）
    private val pregnancyContra = listOf(
        "附子", "川乌", "草乌", "半夏", "三棱", "莪术", "水蛭", "虻虫",
        "斑蝥", "麝香", "牵牛", "巴豆", "大戟", "甘遂", "芫花", "雄黄", "朱砂"
    )

    data class CheckResult(
        val hasWarning: Boolean,
        val message: String
    )

    fun checkMedicine(
        medicine: MedicineItem,
        allMedicines: List<MedicineItem>,
        herbDb: Herb? = null,
        isPregnancy: Boolean = false
    ): CheckResult {
        val warnings = mutableListOf<String>()

        // 十八反
        for ((groupA, groupB) in shiBaFan) {
            if (groupA.any { medicine.name.contains(it) }) {
                for (other in allMedicines) {
                    if (other !== medicine) {
                        for (b in groupB) {
                            if (other.name.contains(b)) {
                                warnings.add("十八反：${medicine.name}反${other.name}")
                            }
                        }
                    }
                }
            }
            if (groupB.any { medicine.name.contains(it) }) {
                for (other in allMedicines) {
                    if (other !== medicine) {
                        for (a in groupA) {
                            if (other.name.contains(a)) {
                                warnings.add("十八反：${medicine.name}反${other.name}")
                            }
                        }
                    }
                }
            }
        }

        // 十九畏
        for ((a, b) in shiJiuWei) {
            if (medicine.name.contains(a)) {
                for (other in allMedicines) {
                    if (other !== medicine && other.name.contains(b)) {
                        warnings.add("十九畏：${medicine.name}畏${other.name}")
                    }
                }
            }
            if (medicine.name.contains(b)) {
                for (other in allMedicines) {
                    if (other !== medicine && other.name.contains(a)) {
                        warnings.add("十九畏：${medicine.name}畏${other.name}")
                    }
                }
            }
        }

        // 妊娠禁忌
        if (isPregnancy && pregnancyContra.any { medicine.name.contains(it) }) {
            warnings.add("妊娠禁忌：${medicine.name}孕妇慎用或禁用")
        }

        // 毒性超量
        toxicLimits[medicine.name]?.let { limit ->
            if (medicine.dosage > limit) {
                warnings.add("毒性超量：${medicine.name}超过常用量${limit}g")
            }
        }

        // 超出知识库剂量范围
        herbDb?.let {
            if (it.dosageMax > 0 && medicine.dosage > it.dosageMax) {
                warnings.add("剂量偏大：超出知识库标注常用量${it.dosageMin}-${it.dosageMax}g")
            }
        }

        return CheckResult(
            hasWarning = warnings.isNotEmpty(),
            message = warnings.joinToString("；")
        )
    }
}
