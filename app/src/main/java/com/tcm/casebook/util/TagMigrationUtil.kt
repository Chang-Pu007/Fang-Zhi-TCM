package com.tcm.casebook.util

import android.content.Context
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.data.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * 将旧版 SharedPreferences 中存储的标签数据迁移到数据库 tags 表。
 * 该过程幂等，仅在新表为空时执行一次，保留用户自定义标签。
 */
object TagMigrationUtil {

    suspend fun migrateIfNeeded(context: Context, repo: AppRepository) = withContext(Dispatchers.IO) {
        val existing = repo.getAllTags().first()
        if (existing.isNotEmpty()) return@withContext

        val tags = mutableListOf<Tag>()

        // 主诉标签
        CustomPrefs.getChiefTags(context).forEach { name ->
            tags.add(Tag(name = name, category = "chief_complaint", sourceType = if (CustomPrefs.isPresetChiefTag(name)) "预置" else "自定义"))
        }

        // 辨证标签
        CustomPrefs.getSyndromeCategories(context).forEach { category ->
            category.tags.forEach { name ->
                tags.add(Tag(name = name, category = "syndrome", color = category.color, sourceType = "预置"))
            }
        }

        // 治法标签
        CustomPrefs.getTreatmentCategories(context).forEach { category ->
            category.tags.forEach { name ->
                tags.add(Tag(name = name, category = "treatment", color = category.color, sourceType = "预置"))
            }
        }

        // 望诊选项
        listOf("faceColor", "tongueColor", "tongueCoating", "tongueMoisture", "specialInspection").forEach { key ->
            CustomPrefs.getInspectionOptions(context, key).forEach { name ->
                tags.add(Tag(
                    name = name,
                    category = "inspection_$key",
                    sourceType = if (CustomPrefs.isPresetInspectionOption(context, key, name)) "预置" else "自定义"
                ))
            }
        }

        // 问诊基础标签：闻诊面板自定义选项也并入问诊大类
        // 寒热
        listOf("恶寒发热", "但寒不热", "但热不寒", "寒热往来").forEach {
            tags.add(Tag(name = it, category = "inquiry_coldHeat", sourceType = "预置"))
        }
        // 热型
        listOf("壮热", "潮热", "低热", "五心烦热", "骨蒸潮热").forEach {
            tags.add(Tag(name = it, category = "inquiry_coldHeatDetail", sourceType = "预置"))
        }
        // 汗
        listOf("自汗", "盗汗", "战汗", "黄汗", "无汗", "头汗", "手足心汗").forEach {
            tags.add(Tag(name = it, category = "inquiry_sweat", sourceType = "预置"))
        }
        // 疼痛
        listOf("头", "项", "胸", "胁", "脘", "腹", "腰", "四肢", "关节").forEach {
            tags.add(Tag(name = it, category = "inquiry_painLocation", sourceType = "预置"))
        }
        listOf("胀痛", "刺痛", "隐痛", "绞痛", "掣痛", "酸痛", "空痛").forEach {
            tags.add(Tag(name = it, category = "inquiry_painNature", sourceType = "预置"))
        }
        listOf("喜按", "拒按", "无").forEach {
            tags.add(Tag(name = it, category = "inquiry_painPress", sourceType = "预置"))
        }
        listOf("得温", "得凉", "无").forEach {
            tags.add(Tag(name = it, category = "inquiry_painTemp", sourceType = "预置"))
        }
        listOf("昼甚", "夜甚", "无").forEach {
            tags.add(Tag(name = it, category = "inquiry_painTime", sourceType = "预置"))
        }
        // 饮食
        listOf("多饮", "少饮", "不欲饮").forEach {
            tags.add(Tag(name = it, category = "inquiry_thirst", sourceType = "预置"))
        }
        listOf("喜冷", "喜热", "无").forEach {
            tags.add(Tag(name = it, category = "inquiry_temperaturePref", sourceType = "预置"))
        }
        listOf("旺盛", "一般", "减退", "厌食").forEach {
            tags.add(Tag(name = it, category = "inquiry_appetite", sourceType = "预置"))
        }
        listOf("口苦", "口甜", "口酸", "口咸", "口淡", "口黏").forEach {
            tags.add(Tag(name = it, category = "inquiry_taste", sourceType = "预置"))
        }
        // 睡眠
        listOf("入睡易", "入睡难", "多梦", "易醒", "早醒", "嗜睡", "昼夜颠倒").forEach {
            tags.add(Tag(name = it, category = "inquiry_sleep", sourceType = "预置"))
        }
        // 二便
        listOf("便秘", "溏泄", "不爽", "里急后重", "先干后溏", "完谷不化").forEach {
            tags.add(Tag(name = it, category = "inquiry_stool", sourceType = "预置"))
        }
        listOf("清长", "短赤", "频数", "癃闭", "夜尿多").forEach {
            tags.add(Tag(name = it, category = "inquiry_urine", sourceType = "预置"))
        }
        // 胸腹
        listOf("胸闷", "心悸", "胁胀", "胃脘痞满", "腹胀", "肠鸣").forEach {
            tags.add(Tag(name = it, category = "inquiry_chestAbdomen", sourceType = "预置"))
        }
        // 耳目
        listOf("耳鸣如蝉", "耳鸣如雷", "耳鸣如潮", "耳聋", "目眩", "目涩", "视物模糊").forEach {
            tags.add(Tag(name = it, category = "inquiry_earsEyes", sourceType = "预置"))
        }
        // 经带
        listOf("月经先期", "月经后期", "月经先后不定期", "量多", "量少", "色淡", "色暗", "有血块", "痛经").forEach {
            tags.add(Tag(name = it, category = "inquiry_menstruation", sourceType = "预置"))
        }
        // 详细采集
        listOf("情志不畅", "易怒", "易悲", "焦虑", "抑郁", "烦躁", "神疲乏力").forEach {
            tags.add(Tag(name = it, category = "inquiry_emotionState", sourceType = "预置"))
        }
        listOf("晨重暮轻", "暮重晨轻", "遇劳加重", "休息缓解", "遇寒加重", "遇热加重", "情绪波动加重").forEach {
            tags.add(Tag(name = it, category = "inquiry_symptomRhythm", sourceType = "预置"))
        }
        listOf("得温则减", "得凉则减", "按之则减", "活动缓解", "静卧缓解", "进食缓解").forEach {
            tags.add(Tag(name = it, category = "inquiry_reliefFactors", sourceType = "预置"))
        }
        listOf("嗜辛辣", "嗜生冷", "嗜油腻", "嗜甜食", "嗜茶", "嗜酒", "素食", "偏食").forEach {
            tags.add(Tag(name = it, category = "inquiry_dietPreference", sourceType = "预置"))
        }
        listOf("大便日行多次", "大便数日一行", "小便灼热", "小便清长", "夜尿频", "尿急", "尿痛").forEach {
            tags.add(Tag(name = it, category = "inquiry_stoolDetail", sourceType = "预置"))
        }
        listOf("头面", "颈项", "胸背", "腰腹", "四肢", "关节", "全身").forEach {
            tags.add(Tag(name = it, category = "inquiry_bodyAreaSymptoms", sourceType = "预置"))
        }
        listOf("瘙痒", "皮疹", "湿疹", "疮疡", "干燥", "水肿", "瘀斑").forEach {
            tags.add(Tag(name = it, category = "inquiry_skinSymptoms", sourceType = "预置"))
        }
        listOf("肌肉酸痛", "关节痛", "颈肩痛", "腰腿痛", "抽筋", "震颤", "无力").forEach {
            tags.add(Tag(name = it, category = "inquiry_muscleBone", sourceType = "预置"))
        }

        if (tags.isNotEmpty()) {
            repo.saveTags(tags)
        }
    }
}
