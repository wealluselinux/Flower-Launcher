package com.flowerlauncher.ui.apps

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.theme.iosPressable

@Composable
fun IosCalculatorApp(onClose: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    fun formatResult(value: Double): String {
        val asLong = value.toLong()
        return if (value == asLong.toDouble()) asLong.toString() else "%.6g".format(value)
    }

    fun onKey(key: String) {
        when (key) {
            "AC" -> {
                display = "0"
                storedValue = null
                pendingOp = null
                resetOnNextDigit = false
            }
            "+/-" -> {
                val v = display.toDoubleOrNull() ?: return
                display = formatResult(-v)
            }
            "%" -> {
                val v = display.toDoubleOrNull() ?: return
                display = formatResult(v / 100.0)
            }
            "÷", "×", "−", "+" -> {
                storedValue = display.toDoubleOrNull() ?: 0.0
                pendingOp = key
                resetOnNextDigit = true
            }
            "=" -> {
                val a = storedValue ?: return
                val b = display.toDoubleOrNull() ?: return
                val res = when (pendingOp) {
                    "+" -> a + b
                    "−" -> a - b
                    "×" -> a * b
                    "÷" -> if (b != 0.0) a / b else 0.0
                    else -> b
                }
                display = formatResult(res)
                storedValue = null
                pendingOp = null
                resetOnNextDigit = true
            }
            "." -> {
                if (resetOnNextDigit) {
                    display = "0."
                    resetOnNextDigit = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                if (resetOnNextDigit || display == "0") {
                    display = key
                    resetOnNextDigit = false
                } else if (display.length < 12) {
                    display += key
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1C1C1E))
                    .iosPressable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Close Calculator", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = display,
                maxLines = 1,
                textAlign = TextAlign.End,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Light,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            )

            val rows = listOf(
                listOf("AC", "+/-", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "=")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in setOf("÷", "×", "−", "+", "=")
                        val isFunc = key in setOf("AC", "+/-", "%")
                        val bg = when {
                            isOp -> Color(0xFFFF9F0A)
                            isFunc -> Color(0xFFA5A5A5)
                            else -> Color(0xFF333333)
                        }
                        val fg = if (isFunc) Color.Black else Color.White
                        val weight = if (key == "0") 2f else 1f

                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .then(if (key == "0") Modifier.height(78.dp) else Modifier.aspectRatio(1f))
                                .clip(CircleShape)
                                .background(bg)
                                .iosPressable(pressedScale = 0.92f) { onKey(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                color = fg,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
