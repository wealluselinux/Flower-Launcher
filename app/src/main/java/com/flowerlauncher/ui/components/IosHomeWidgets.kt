package com.flowerlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.theme.IosContinuousRoundedShape
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosGlassSurface
import com.flowerlauncher.theme.iosPressable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Authentic iOS 2x2 Home Screen Widget Row (Weather + Calendar), aligned flush with the 4-column grid.
 */
@Composable
fun IosHomeWidgetRow(
    onWidgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    val today = remember { LocalDate.now() }
    val dayOfWeek = remember(today) {
        today.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault())).uppercase()
    }
    val dayNumber = remember(today) { today.dayOfMonth.toString() }
    val widgetShape = remember { IosContinuousRoundedShape(22.dp) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 2x2 Weather Widget
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .iosPressable(pressedScale = 0.96f, onClick = onWidgetClick)
                    .clip(widgetShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xD9455568), Color(0xE62E3B4E))
                        )
                    )
                    .iosGlassSurface(shape = widgetShape, tokens = tokens, elevated = false)
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Local",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp
                        )
                        Text(
                            text = "18°",
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-1.5).sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Column {
                        Icon(
                            imageVector = Icons.Rounded.WbCloudy,
                            contentDescription = "Weather",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Partly Cloudy",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "H:21°  L:12°",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            WidgetCaption("Weather")
        }

        // 2x2 Calendar Widget
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .iosPressable(pressedScale = 0.96f, onClick = onWidgetClick)
                    .clip(widgetShape)
                    .background(
                        if (tokens.isLiquidGlass) Color(0xCCFFFFFF) else Color(0xF5FFFFFF)
                    )
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = dayOfWeek,
                            color = Color(0xFFFF3B30),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        )
                        Text(
                            text = dayNumber,
                            style = TextStyle(
                                color = Color(0xFF1C1C1E),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Normal,
                                letterSpacing = (-1).sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Text(
                        text = "No events today",
                        color = Color(0xFF8E8E93),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            WidgetCaption("Calendar")
        }
    }
}

@Composable
private fun WidgetCaption(text: String) {
    Text(
        text = text,
        style = TextStyle(
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.45f),
                offset = Offset(0f, 1f),
                blurRadius = 3f
            )
        )
    )
}
