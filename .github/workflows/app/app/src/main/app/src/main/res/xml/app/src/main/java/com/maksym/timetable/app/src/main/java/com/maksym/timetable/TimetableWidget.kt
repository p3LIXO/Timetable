package com.maksym.timetable

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.format.DateTimeFormatter

class TimetableWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = ScheduleData.getCurrentState(context)
        val bgBitmap = ScheduleData.createGradientBitmap(state.palette)

        provideContent {
            WidgetContent(state, bgBitmap)
        }
    }

    @Composable
    private fun WidgetContent(state: WidgetState, bgBitmap: android.graphics.Bitmap) {
        val fmt = DateTimeFormatter.ofPattern("HH:mm")
        val white = ColorProvider(Color.White)
        val whiteSoft = ColorProvider(Color(0xCCFFFFFF))
        val accent = ColorProvider(Color(state.palette.accentText))
        val cardBg = ColorProvider(Color(state.palette.cardBg))

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(actionStartActivity<MainActivity>())
        ) {
            Image(
                provider = ImageProvider(bgBitmap),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize()
            )

            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side: Current / Next lesson
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEXT LESSON",
                        style = TextStyle(
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(6.dp))

                    if (state.lessons.isNotEmpty() && state.activeIndex >= 0) {
                        val current = state.lessons[state.activeIndex]
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = GlanceModifier
                                    .size(36.dp)
                                    .cornerRadius(10.dp)
                                    .background(ColorProvider(Color(0x26FFFFFF))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = current.icon,
                                    style = TextStyle(fontSize = 18.sp)
                                )
                            }
                            Spacer(GlanceModifier.width(8.dp))
                            Column {
                                Text(
                                    text = current.subject,
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = white,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = current.room,
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = whiteSoft,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        Spacer(GlanceModifier.height(8.dp))

                        Text(
                            text = "${current.start.format(fmt)} – ${current.end.format(fmt)}",
                            style = TextStyle(
                                color = accent,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = state.dayLabel,
                            style = TextStyle(
                                color = whiteSoft,
                                fontSize = 11.sp
                            )
                        )

                        Spacer(GlanceModifier.height(6.dp))

                        Row {
                            state.lessons.forEachIndexed { i, _ ->
                                val dotColor = when {
                                    i == state.activeIndex -> Color.White
                                    i < state.activeIndex -> Color(0x40FFFFFF)
                                    else -> Color(0x80FFFFFF)
                                }
                                Box(
                                    modifier = GlanceModifier
                                        .size(6.dp)
                                        .cornerRadius(3.dp)
                                        .background(ColorProvider(dotColor))
                                ) {}
                                if (i < state.lessons.lastIndex) {
                                    Spacer(GlanceModifier.width(4.dp))
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "No lessons",
                            style = TextStyle(
                                color = white,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(GlanceModifier.width(10.dp))

                // Right card: UP NEXT
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .cornerRadius(14.dp)
                        .background(cardBg)
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "UP NEXT",
                        style = TextStyle(
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(6.dp))

                    val upcoming = if (state.activeIndex >= 0) {
                        state.lessons.drop(state.activeIndex + 1).take(3)
                    } else {
                        emptyList()
                    }

                    if (upcoming.isNotEmpty()) {
                        upcoming.forEachIndexed { idx, item ->
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = item.icon, style = TextStyle(fontSize = 12.sp))
                                Spacer(GlanceModifier.width(6.dp))
                                Column {
                                    Text(
                                        text = item.subject,
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = white,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "${item.start.format(fmt)} • ${item.room}",
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = whiteSoft,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                            if (idx < upcoming.lastIndex) {
                                Spacer(GlanceModifier.height(5.dp))
                            }
                        }
                    } else {
                        Text(
                            text = "Last lesson of the day",
                            style = TextStyle(
                                color = whiteSoft,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

class TimetableWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TimetableWidget()
}
