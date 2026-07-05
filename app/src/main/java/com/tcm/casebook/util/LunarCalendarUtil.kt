package com.tcm.casebook.util

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * 离线农历/节气工具。
 * 支持 1900-2100 年公历转农历、干支纪年；2020-2050 年节气查询（assets/solar_terms.json）。
 */
object LunarCalendarUtil {

    @Serializable
    private data class TermItem(val name: String, val month: Int, val day: Int)

    // 1900-2100 年农历信息表（源自公开算法，每年一个十六进制数编码闰月与大小月）
    private val lunarInfo = intArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2,
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977,
        0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970,
        0x06566, 0x0d4a0, 0x0ea50, 0x06e95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950,
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557,
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0,
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0,
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6,
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570,
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x05ac0, 0x0ab60, 0x096d5, 0x092e0,
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5,
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930,
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530,
        0x05aa0, 0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45,
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0,
        0x14b63, 0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0,
        0x0a2e0, 0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4,
        0x052d0, 0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0,
        0x0b273, 0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160,
        0x0e968, 0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a2d0, 0x0d150, 0x0f252,
        0x0d520
    )

    private val gan = listOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
    private val zhi = listOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")
    private val animals = listOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")
    private val lunarMonths = listOf("正", "二", "三", "四", "五", "六", "七", "八", "九", "十", "冬", "腊")
    private val lunarDays = listOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    private var termCache: Map<String, List<TermItem>>? = null

    /** 农历年天数 */
    private fun lYearDays(year: Int): Int {
        var sum = 348
        var i = 0x8000
        val info = lunarInfo[year - 1900]
        while (i > 0x8) {
            if (info and i != 0) sum++
            i = i shr 1
        }
        return sum + leapDays(year)
    }

    /** 闰月天数 */
    private fun leapDays(year: Int): Int {
        val leap = leapMonth(year)
        return if (leap != 0) {
            if (lunarInfo[year - 1900] and 0x10000 != 0) 30 else 29
        } else 0
    }

    /** 闰月月份，0 表示无闰月 */
    private fun leapMonth(year: Int): Int = lunarInfo[year - 1900] and 0xf

    /** 普通月天数 */
    private fun monthDays(year: Int, month: Int): Int {
        return if (lunarInfo[year - 1900] and (0x10000 shr month) != 0) 30 else 29
    }

    /** 返回农历日期字符串，如“丙午年五月初九”。超出范围返回空字符串。 */
    fun getLunarDate(year: Int, month: Int, day: Int): String {
        if (year < 1900 || year > 2100) return ""
        if (year == 1900 && (month < 1 || (month == 1 && day < 31))) return ""

        val offset = daysBetween(1900, 1, 31, year, month, day)
        if (offset < 0) return ""

        var remain = offset
        var lunarYear = 1900
        var temp: Int
        while (lunarYear <= 2100 && remain >= 0) {
            temp = lYearDays(lunarYear)
            if (remain < temp) break
            remain -= temp
            lunarYear++
        }

        val leap = leapMonth(lunarYear)
        var isLeap = false
        var lunarMonth = 1
        while (lunarMonth < 13 && remain >= 0) {
            if (leap > 0 && lunarMonth == leap + 1 && !isLeap) {
                lunarMonth--
                isLeap = true
                temp = leapDays(lunarYear)
            } else {
                temp = monthDays(lunarYear, lunarMonth)
            }
            if (isLeap && lunarMonth == leap + 1) {
                isLeap = false
            }
            if (remain < temp) break
            remain -= temp
            lunarMonth++
        }

        val lunarDay = remain + 1
        if (lunarDay < 1 || lunarDay > 30) return ""

        val stem = gan[(lunarYear - 4) % 10]
        val branch = zhi[(lunarYear - 4) % 12]
        return "${stem}${branch}年${lunarMonths[lunarMonth - 1]}月${lunarDays[lunarDay - 1]}"
    }

    /** 获取当前日期的节气名称，无节气返回空字符串。 */
    fun getSolarTerm(context: Context, year: Int, month: Int, day: Int): String {
        if (year < 2020 || year > 2050) return ""
        val cache = termCache ?: loadTerms(context)
        val list = cache[year.toString()] ?: return ""
        return list.firstOrNull { it.month == month && it.day == day }?.name ?: ""
    }

    /** 组合显示：农历日期 + 节气，如“丙午年五月初九 · 夏至”。 */
    fun getFullLabel(context: Context, year: Int, month: Int, day: Int): String {
        val lunar = getLunarDate(year, month, day)
        val term = getSolarTerm(context, year, month, day)
        return if (lunar.isNotBlank() && term.isNotBlank()) "$lunar · $term"
        else lunar + term
    }

    private fun loadTerms(context: Context): Map<String, List<TermItem>> {
        return try {
            val text = context.assets.open("solar_terms.json").bufferedReader().use { it.readText() }
            val parsed: Map<String, List<TermItem>> = JsonUtil.json.decodeFromString(text)
            termCache = parsed
            parsed
        } catch (e: Exception) {
            emptyMap<String, List<TermItem>>().also { termCache = it }
        }
    }

    private fun daysBetween(y1: Int, m1: Int, d1: Int, y2: Int, m2: Int, d2: Int): Int {
        val base = Calendar.getInstance().apply {
            set(y1, m1 - 1, d1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val target = Calendar.getInstance().apply {
            set(y2, m2 - 1, d2, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = target.timeInMillis - base.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }
}
