package com.maksym.timetable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                ThemePickerScreen()
            }
        }
    }

    @Composable
    private fun ThemePickerScreen() {
        val scope = rememberCoroutineScope()
        var selectedKey by remember { mutableStateOf(ScheduleData.getSelectedThemeKey(this)) }

        fun selectTheme(key: String) {
            selectedKey = key
            ScheduleData.setSelectedThemeKey(this, key)
            scope.launch {
                TimetableWidget().updateAll(this@MainActivity)
            }
        }

        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
            Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Text(
                    text = "Timetable 5A — Widget Theme",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Choose Auto to change colors dynamically for each subject, or lock a custom palette.",
                    fontSize = 13.sp,
                    color = Color(0xFFB0B0B0)
                )
                Spacer(Modifier.height(16.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        ThemeOptionRow(
                            title = "✨ Auto (Changes by Subject)",
                            colors = listOf(Color(0xFF5C3D14), Color(0xFF2E6BB8), Color(0xFF27916B)),
                            selected = selectedKey == "auto",
                            onClick = { selectTheme("auto") }
                        )
                    }
                    items(ScheduleData.PALETTES) { palette ->
                        ThemeOptionRow(
                            title = palette.title,
                            colors = listOf(Color(palette.startColor), Color(palette.endColor)),
                            selected = selectedKey == palette.key,
                            onClick = { selectTheme(palette.key) }
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun ThemeOptionRow(
        title: String,
        colors: List<Color>,
        selected: Boolean,
        onClick: () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) Color(0xFF2A2A2A) else Color(0xFF1C1C1C))
                .clickable { onClick() }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(colors))
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Text("✓", color = Color(0xFFFFD54F), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
