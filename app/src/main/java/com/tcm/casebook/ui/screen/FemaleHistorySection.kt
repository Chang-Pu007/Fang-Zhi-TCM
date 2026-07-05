@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tcm.casebook.ui.screen

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.data.model.FemaleHistory
import com.tcm.casebook.ui.component.CustomizableMultiSelectRow
import com.tcm.casebook.ui.component.CustomizableSingleSelectRow
import com.tcm.casebook.ui.component.CustomizableTextQuickTags
import com.tcm.casebook.ui.component.SectionTitle
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.util.DateUtil
import java.util.*

@Composable
fun FemaleHistorySection(
    history: FemaleHistory,
    allTags: List<Tag> = emptyList(),
    onAddTag: (Tag) -> Unit = {},
    onChange: (FemaleHistory) -> Unit
) {
    Column {
        // 注意：此组件本身不再独立滚动，嵌入 PatientEditScreen 外层滚动容器中
        // 月经
        SectionTitle("月经")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = history.menarcheAge,
                onValueChange = { onChange(history.copy(menarcheAge = it)) },
                label = { Text("初潮年龄") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = history.cycleDays,
                onValueChange = { onChange(history.copy(cycleDays = it)) },
                label = { Text("周期天数") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = history.periodDays,
                onValueChange = { onChange(history.copy(periodDays = it)) },
                label = { Text("经期天数") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        CustomizableTextQuickTags(
            category = "female_menarche_age",
            presets = listOf("11", "12", "13", "14", "15", "16"),
            currentValue = history.menarcheAge,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(menarcheAge = it)) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        LastMenstrualDatePicker(history) { onChange(history.copy(lastMenstrual = it)) }
        Spacer(modifier = Modifier.height(8.dp))
        CustomizableSingleSelectRow(
            label = "经量",
            category = "female_menstrual_volume",
            presets = listOf("少", "中", "多"),
            selected = history.menstrualVolume,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(menstrualVolume = it)) }
        )
        CustomizableSingleSelectRow(
            label = "经色",
            category = "female_menstrual_color",
            presets = listOf("淡红", "鲜红", "暗红", "紫黑", "淡黯"),
            selected = history.menstrualColor,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(menstrualColor = it)) }
        )
        CustomizableSingleSelectRow(
            label = "血块",
            category = "female_blood_clot",
            presets = listOf("无", "少量", "多"),
            selected = history.bloodClot,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(bloodClot = it)) }
        )
        if (history.bloodClot == "少量" || history.bloodClot == "多") {
            CustomizableSingleSelectRow(
                label = "血块颜色",
                category = "female_blood_clot_color",
                presets = listOf("暗红", "紫黑", "淡红"),
                selected = history.bloodClotColor,
                allTags = allTags,
                onAddTag = onAddTag,
                onSelect = { onChange(history.copy(bloodClotColor = it)) }
            )
        }
        CustomizableSingleSelectRow(
            label = "气味",
            category = "female_menstrual_smell",
            presets = listOf("无", "腥", "臭", "酸", "腐"),
            selected = history.menstrualSmell,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(menstrualSmell = it)) }
        )
        DysmenorrheaSlider(history.dysmenorrhea) { onChange(history.copy(dysmenorrhea = it)) }
        CustomizableMultiSelectRow(
            label = "疼痛性质",
            category = "female_pain_nature",
            presets = defaultPainNatures,
            selected = history.painNature,
            allTags = allTags,
            onAddTag = onAddTag,
            onChange = { onChange(history.copy(painNature = it)) }
        )
        CustomizableMultiSelectRow(
            label = "疼痛时间",
            category = "female_pain_time",
            presets = defaultPainTimes,
            selected = history.painTime,
            allTags = allTags,
            onAddTag = onAddTag,
            onChange = { onChange(history.copy(painTime = it)) }
        )
        CustomizableMultiSelectRow(
            label = "疼痛部位",
            category = "female_pain_location",
            presets = defaultPainLocations,
            selected = history.painLocation,
            allTags = allTags,
            onAddTag = onAddTag,
            onChange = { onChange(history.copy(painLocation = it)) }
        )
        CustomizableMultiSelectRow(
            label = "伴随症状",
            category = "female_accompanying_symptoms",
            presets = defaultAccompanyingSymptoms,
            selected = history.accompanyingSymptoms,
            allTags = allTags,
            onAddTag = onAddTag,
            onChange = { onChange(history.copy(accompanyingSymptoms = it)) }
        )
        CustomizableMultiSelectRow(
            label = "缓解因素",
            category = "female_relief_factors",
            presets = defaultReliefFactors,
            selected = history.reliefFactors,
            allTags = allTags,
            onAddTag = onAddTag,
            onChange = { onChange(history.copy(reliefFactors = it)) }
        )

        // 经期状态
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("是否处于经期", modifier = Modifier.weight(1f))
            Switch(checked = history.inMenstruation, onCheckedChange = { checked ->
                val endDate = if (checked && history.lastMenstrual > 0 && history.periodDays.isNotBlank()) {
                    calculateEndDate(history.lastMenstrual, history.periodDays)
                } else 0L
                onChange(history.copy(inMenstruation = checked, periodEndDate = endDate))
            })
        }
        if (history.inMenstruation && history.periodEndDate > 0) {
            Text("预计经期结束日：${DateUtil.formatDate(history.periodEndDate)}", fontSize = 13.sp, color = Ochre)
        }

        // 带下
        SectionTitle("带下")
        CustomizableSingleSelectRow(
            label = "量",
            category = "female_leukorrhea_amount",
            presets = listOf("少", "中", "多"),
            selected = history.leukorrheaAmount,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(leukorrheaAmount = it)) }
        )
        CustomizableSingleSelectRow(
            label = "色",
            category = "female_leukorrhea_color",
            presets = listOf("白", "黄", "赤白", "青", "灰黑", "淡红"),
            selected = history.leukorrheaColor,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(leukorrheaColor = it)) }
        )
        CustomizableSingleSelectRow(
            label = "质",
            category = "female_leukorrhea_quality",
            presets = listOf("清稀", "黏稠", "脓性", "豆腐渣样", "泡沫样", "凝乳样", "水样"),
            selected = history.leukorrheaQuality,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(leukorrheaQuality = it)) }
        )
        CustomizableSingleSelectRow(
            label = "气味",
            category = "female_leukorrhea_smell",
            presets = listOf("无", "腥", "臭", "酸"),
            selected = history.leukorrheaSmell,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(leukorrheaSmell = it)) }
        )

        // 胎产
        SectionTitle("胎产")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("哺乳期", modifier = Modifier.weight(1f))
            Switch(checked = history.breastfeeding, onCheckedChange = { onChange(history.copy(breastfeeding = it)) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("绝经状态", modifier = Modifier.weight(1f))
            Switch(checked = history.menopause, onCheckedChange = { onChange(history.copy(menopause = it)) })
        }

        // 杂项
        SectionTitle("杂项")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("月经是否规律", modifier = Modifier.weight(1f))
            Switch(checked = history.regularMenstruation, onCheckedChange = { onChange(history.copy(regularMenstruation = it)) })
        }
        if (!history.regularMenstruation) {
            OutlinedTextField(
                value = history.irregularDescription,
                onValueChange = { onChange(history.copy(irregularDescription = it)) },
                label = { Text("不规律情况描述") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }
        CustomizableSingleSelectRow(
            label = "经前乳胀",
            category = "female_premenstrual_breast_tenderness",
            presets = listOf("无", "轻度", "中度", "重度"),
            selected = history.premenstrualBreastTenderness,
            allTags = allTags,
            onAddTag = onAddTag,
            onSelect = { onChange(history.copy(premenstrualBreastTenderness = it)) }
        )
    }
}

@Composable
private fun LastMenstrualDatePicker(history: FemaleHistory, onDateSelected: (Long) -> Unit) {
    val context = LocalContext.current
    val dateText = if (history.lastMenstrual > 0) DateUtil.formatDate(history.lastMenstrual) else ""
    OutlinedTextField(
        value = dateText,
        onValueChange = { },
        label = { Text("末次月经") },
        readOnly = true,
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
            TextButton(onClick = {
                val cal = Calendar.getInstance()
                if (history.lastMenstrual > 0) cal.timeInMillis = history.lastMenstrual
                DatePickerDialog(
                    context,
                    { _: DatePicker, year: Int, month: Int, day: Int ->
                        val selectedCal = Calendar.getInstance().apply { set(year, month, day, 0, 0, 0) }
                        val time = selectedCal.timeInMillis
                        onDateSelected(time)
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            }) { Text("选择") }
        }
    )
}

@Composable
private fun DysmenorrheaSlider(value: Int, onChange: (Int) -> Unit) {
    Column {
        Text("痛经程度：$value - ${dysmenorrheaText(value)}")
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 0f..10f,
            steps = 9,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

fun dysmenorrheaText(value: Int): String = when (value) {
    0 -> "无痛"
    in 1..3 -> "轻微不适，不影响日常"
    in 4..6 -> "中度疼痛，需休息或热敷缓解"
    in 7..9 -> "重度疼痛，影响工作学习，可能伴恶心呕吐"
    10 -> "剧痛难忍，伴晕厥或需药物止痛"
    else -> "未知"
}

fun calculateEndDate(startDate: Long, periodDaysStr: String): Long {
    val days = periodDaysStr.toIntOrNull() ?: return 0L
    if (days <= 0) return 0L
    val cal = Calendar.getInstance().apply { timeInMillis = startDate }
    cal.add(Calendar.DAY_OF_MONTH, days - 1)
    return cal.timeInMillis
}

val defaultPainNatures = listOf("闷痛", "胀痛", "刺痛", "冷痛", "酸痛", "隐痛", "绞痛", "坠痛", "灼痛", "牵拉痛")
val defaultPainTimes = listOf("经前1-3天", "经期第1天", "经期第2-3天", "经期全程", "经后1-3天", "排卵期")
val defaultPainLocations = listOf("下腹正中", "少腹左侧", "少腹右侧", "腰骶部", "腰部", "乳房", "大腿内侧", "会阴部", "头部", "全身")
val defaultAccompanyingSymptoms = listOf("痤疮", "腹泻", "呕吐", "烦躁易怒", "乏力", "头晕", "头痛", "发热", "乳房胀痛", "水肿", "失眠", "食欲异常")
val defaultReliefFactors = listOf("热敷缓解", "按压缓解", "得温缓解", "活动后缓解", "静卧缓解", "无缓解")
