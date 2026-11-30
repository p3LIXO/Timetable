package com.maksym.timetable

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class Lesson(
    val subject: String,
    val room: String,
    val icon: String,
    val start: LocalTime,
    val end: LocalTime,
    val themeKey: String
)

data class WidgetPalette(
    val key: String,
    val title: String,
    val startColor: Int,
    val endColor: Int,
    val accentText: Int,
    val cardBg: Int
)

data class WidgetState(
    val lessons: List<Lesson>,
    val activeIndex: Int,
    val dayLabel: String,
    val palette: WidgetPalette
)

object ScheduleData {
    private const val PREFS_NAME = "timetable_prefs"
    private const val KEY_THEME = "selected_theme"

    val PALETTES: List<WidgetPalette> = listOf(
        WidgetPalette("gold", "Warm Gold (Default)", 0xFF5C3D14.toInt(), 0xFFB8832A.toInt(), 0xFFFFE599.toInt(), 0x612B1B06),
        WidgetPalette("blue", "Sapphire Blue (Math)", 0xFF16325C.toInt(), 0xFF2E6BB8.toInt(), 0xFFB8DAFF.toInt(), 0x610B192E),
        WidgetPalette("purple", "Royal Indigo (Physics)", 0xFF2E1A5C.toInt(), 0xFF6B3FA0.toInt(), 0xFFE2C9FF.toInt(), 0x61170D2E),
        WidgetPalette("green", "Emerald (Chemistry)", 0xFF134734.toInt(), 0xFF27916B.toInt(), 0xFFB8F7DF.toInt(), 0x6109241A),
        WidgetPalette("teal", "Ocean Teal (Geography)", 0xFF134652.toInt(), 0xFF268BA3.toInt(), 0xFFB8F0FF.toInt(), 0x61092329),
        WidgetPalette("crimson", "Ruby Red (Economics)", 0xFF591928.toInt(), 0xFFA8324E.toInt(), 0xFFFFC2D0.toInt(), 0x612B0C14),
        WidgetPalette("sage", "Sage Green (Wellbeing / SPHE)", 0xFF2E4728.toInt(), 0xFF5B8C4F.toInt(), 0xFFD4F5CC.toInt(), 0x61162413),
        WidgetPalette("orange", "Terracotta (PE)", 0xFF632B12.toInt(), 0xFFC45A27.toInt(), 0xFFFFD4BD.toInt(), 0x61301509),
        WidgetPalette("slate", "Graphite Slate (IT)", 0xFF1F2937.toInt(), 0xFF4B6382.toInt(), 0xFFD1E2F7.toInt(), 0x610F141C)
    )

    fun getSelectedThemeKey(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME, "auto") ?: "auto"
    }

    fun setSelectedThemeKey(context: Context, key: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, key)
            .apply()
    }

    fun resolvePalette(context: Context, subjectThemeKey: String?): WidgetPalette {
        val selected = getSelectedThemeKey(context)
        val targetKey = if (selected == "auto") (subjectThemeKey ?: "gold") else selected
        return PALETTES.find { it.key == targetKey } ?: PALETTES.first()
    }

    fun createGradientBitmap(palette: WidgetPalette, width: Int = 720, height: Int = 340): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            palette.startColor, palette.endColor,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 48f, 48f, paint)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x26FFFFFF
        }
        canvas.drawOval(
            RectF(width * 0.45f, -height * 0.2f, width * 1.2f, height * 1.2f),
            glowPaint
        )
        return bitmap
    }

    private fun t(hhmm: String): LocalTime = LocalTime.parse(hhmm, DateTimeFormatter.ofPattern("H:mm"))

    private val SLOTS_WEEK = listOf(
        t("8:50") to t("9:48"),
        t("9:48") to t("10:03"),
        t("10:03") to t("11:01"),
        t("11:16") to t("12:14"),
        t("12:14") to t("13:12"),
        t("13:49") to t("14:47"),
        t("14:47") to t("15:45")
    )

    private val SLOTS_FRI = listOf(
        t("8:50") to t("9:48"),
        t("9:48") to t("10:46"),
        t("11:01") to t("12:00"),
        t("12:00") to t("12:58")
    )

    private fun lessonsForDay(day: DayOfWeek): List<Lesson> {
        fun build(slots: List<Pair<LocalTime, LocalTime>>, items: List<Triple<String, String, String>>): List<Lesson> {
            return items.mapIndexed { idx, (subj, room, meta) ->
                val (icon, theme) = meta.split("|")
                val (s, e) = slots[idx]
                Lesson(subj, room, icon, s, e, theme)
            }
        }

        return when (day) {
            DayOfWeek.MONDAY -> build(
                SLOTS_WEEK,
                listOf(
                    Triple("English", "H4", "🇬🇧|gold"),
                    Triple("Wellbeing", "C10-Bungalow", "🌿|sage"),
                    Triple("Physics", "S3", "⚛️|purple"),
                    Triple("Career Guidance", "S6", "🧭|sage"),
                    Triple("Chemistry", "S4", "🧪|green"),
                    Triple("Mathematics", "R4", "📐|blue"),
                    Triple("Economics", "L2", "📈|crimson")
                )
            )
            DayOfWeek.TUESDAY -> build(
                SLOTS_WEEK,
                listOf(
                    Triple("EAL", "M4", "🗣️|gold"),
                    Triple("Wellbeing", "C10-Bungalow", "🌿|sage"),
                    Triple("Economics", "L2", "📈|crimson"),
                    Triple("Physical Education", "Sports Hall", "🏃|orange"),
                    Triple("Mathematics", "R5", "📐|blue"),
                    Triple("English", "H4", "🇬🇧|gold"),
                    Triple("Chemistry", "S4", "🧪|green")
                )
            )
            DayOfWeek.WEDNESDAY -> build(
                SLOTS_WEEK,
                listOf(
                    Triple("Geography", "E4", "🌍|teal"),
                    Triple("Wellbeing", "C10-Bungalow", "🌿|sage"),
                    Triple("EAL", "E1", "🗣️|gold"),
                    Triple("English", "H4", "🇬🇧|gold"),
                    Triple("Economics", "L2", "📈|crimson"),
                    Triple("Physics", "S3", "⚛️|purple"),
                    Triple("Resource", "E3", "📘|sage")
                )
            )
            DayOfWeek.THURSDAY -> build(
                SLOTS_WEEK,
                listOf(
                    Triple("Mathematics", "R4", "📐|blue"),
                    Triple("Wellbeing", "C10-Bungalow", "🌿|sage"),
                    Triple("IT", "R4", "💻|slate"),
                    Triple("Geography", "E4", "🌍|teal"),
                    Triple("SPHE", "L2", "🤝|sage"),
                    Triple("EAL", "M5", "🗣️|gold"),
                    Triple("Physics", "S3", "⚛️|purple")
                )
            )
            DayOfWeek.FRIDAY -> build(
                SLOTS_FRI,
                listOf(
                    Triple("English", "H4", "🇬🇧|gold"),
                    Triple("Chemistry", "S4", "🧪|green"),
                    Triple("Mathematics", "R4", "📐|blue"),
                    Triple("Geography", "E4", "🌍|teal")
                )
            )
            else -> emptyList()
        }
    }

    fun getCurrentState(context: Context): WidgetState {
        val today = LocalDate.now()
        val now = LocalTime.now()
        val todayLessons = lessonsForDay(today.dayOfWeek)
        val idx = todayLessons.indexOfFirst { now.isBefore(it.end) }

        if (idx != -1) {
            val current = todayLessons[idx]
            return WidgetState(
                lessons = todayLessons,
                activeIndex = idx,
                dayLabel = "Today",
                palette = resolvePalette(context, current.themeKey)
            )
        }

        for (offset in 1..7) {
            val nextDate = today.plusDays(offset.toLong())
            val nextLessons = lessonsForDay(nextDate.dayOfWeek)
            if (nextLessons.isNotEmpty()) {
                val label = if (offset == 1) "Tomorrow" else nextDate.dayOfWeek.name.lowercase()
                    .replaceFirstChar { it.uppercase() }
                return WidgetState(
                    lessons = nextLessons,
                    activeIndex = 0,
                    dayLabel = label,
                    palette = resolvePalette(context, nextLessons.first().themeKey)
                )
            }
        }

        return WidgetState(emptyList(), -1, "Today", resolvePalette(context, null))
    }
}
