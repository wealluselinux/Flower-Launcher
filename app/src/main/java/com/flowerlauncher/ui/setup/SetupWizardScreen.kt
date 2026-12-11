package com.flowerlauncher.ui.setup

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.data.LauncherSettings
import com.flowerlauncher.theme.IosEra
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosGlassSurface
import com.flowerlauncher.theme.tokensForEra
import kotlinx.coroutines.delay

private val HELLO_GREETINGS = listOf(
    "Hello",
    "Hola",
    "Bonjour",
    "Ciao",
    "こんにちは",
    "Hallo",
    "안녕하세요",
    "Olá"
)

private val LANGUAGES = listOf(
    "English (United States)",
    "English (United Kingdom)",
    "Español",
    "Français",
    "Deutsch",
    "Italiano",
    "日本語",
    "한국어",
    "Português"
)

private val REGIONS = listOf(
    "United States",
    "Canada",
    "United Kingdom",
    "Australia",
    "Germany",
    "France",
    "Japan",
    "South Korea",
    "Brazil"
)

@Composable
fun SetupWizardScreen(
    settings: LauncherSettings,
    onSelectLanguage: (String) -> Unit,
    onSelectRegion: (String) -> Unit,
    onSelectEra: (IosEra) -> Unit,
    onFinishSetup: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val tokens = LocalIosTokens.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        // Top navigation bar (steps 1..4)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (step > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { step -= 1 }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Back",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(64.dp))
            }

            // Step progress dots
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0..4) {
                    Box(
                        modifier = Modifier
                            .size(width = if (i == step) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (i <= step) Color.White else Color.White.copy(alpha = 0.30f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.width(64.dp))
        }

        Box(modifier = Modifier.weight(1f)) {
            when (step) {
                0 -> HelloStep(onNext = { step = 1 })
                1 -> SelectionListStep(
                    icon = Icons.Rounded.Language,
                    title = "Language",
                    subtitle = "Choose your preferred language for Flower Launcher.",
                    options = LANGUAGES,
                    selected = settings.selectedLanguage,
                    onSelect = {
                        onSelectLanguage(it)
                        step = 2
                    }
                )
                2 -> SelectionListStep(
                    icon = Icons.Rounded.Public,
                    title = "Select Your Country or Region",
                    subtitle = "Used for date, time, and SpringBoard formatting.",
                    options = REGIONS,
                    selected = settings.selectedRegion,
                    onSelect = {
                        onSelectRegion(it)
                        step = 3
                    }
                )
                3 -> ChooseYourLookStep(
                    selectedEra = settings.era,
                    onSelectEra = onSelectEra,
                    onContinue = { step = 4 }
                )
                else -> WelcomeCompleteStep(
                    settings = settings,
                    onFinish = onFinishSetup
                )
            }
        }
    }
}

@Composable
private fun HelloStep(onNext: () -> Unit) {
    val tokens = LocalIosTokens.current
    var greetingIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2000L)
            greetingIndex = (greetingIndex + 1) % HELLO_GREETINGS.size
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedContent(
                targetState = HELLO_GREETINGS[greetingIndex],
                transitionSpec = {
                    fadeIn(tween(550)) togetherWith fadeOut(tween(450))
                },
                label = "helloGreeting"
            ) { greeting ->
                Text(
                    text = greeting,
                    color = Color.White,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1).sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Welcome to Flower Launcher",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 18.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        tokens = tokens,
                        elevated = true
                    )
                    .clickable(onClick = onNext)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Get Started",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SelectionListStep(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val tokens = LocalIosTokens.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(54.dp)
                .iosGlassSurface(shape = CircleShape, tokens = tokens, elevated = true),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.76f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .iosGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    tokens = tokens,
                    elevated = true
                ),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            items(options) { item ->
                val isSelected = item == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(item) }
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = tokens.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ChooseYourLookStep(
    selectedEra: IosEra,
    onSelectEra: (IosEra) -> Unit,
    onContinue: () -> Unit
) {
    val tokens = LocalIosTokens.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose Your Look",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pick any iOS style from iOS 10 through iOS 26 (Liquid Glass).",
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(IosEra.entries, key = { it.id }) { era ->
                EraPreviewCard(
                    era = era,
                    isSelected = era == selectedEra,
                    onClick = { onSelectEra(era) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(tokens.accentColor)
                .clickable(onClick = onContinue)
                .padding(vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Continue with ${selectedEra.displayName}",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun EraPreviewCard(
    era: IosEra,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val eraTokens = remember(era) { tokensForEra(era) }
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Color.Black.copy(alpha = 0.25f))
            .border(
                width = if (isSelected) 2.2.dp else 1.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.22f),
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mini iOS Home Screen Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(brush = Brush.verticalGradient(eraTokens.wallpaperStops))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Mini app icons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val iconColors = listOf(
                        Color(0xFF34D399),
                        Color(0xFF60A5FA),
                        Color(0xFFF472B6),
                        Color(0xFFFBBF24)
                    )
                    iconColors.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(c)
                                .border(
                                    width = if (eraTokens.isLiquidGlass) 0.8.dp else 0.3.dp,
                                    color = Color.White.copy(alpha = if (eraTokens.isLiquidGlass) 0.8f else 0.3f),
                                    shape = RoundedCornerShape(5.dp)
                                )
                        )
                    }
                }

                // Mini glass dock
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .iosGlassSurface(
                            shape = RoundedCornerShape(if (eraTokens.isLiquidGlass) 11.dp else 7.dp),
                            tokens = eraTokens,
                            elevated = true
                        )
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = era.displayName,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (era == IosEra.IOS_26) "Liquid Glass" else era.releaseYear,
                color = if (era == IosEra.IOS_26) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.65f),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun WelcomeCompleteStep(
    settings: LauncherSettings,
    onFinish: () -> Unit
) {
    val tokens = LocalIosTokens.current
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .iosGlassSurface(shape = CircleShape, tokens = tokens, elevated = true),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "You're All Set",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${settings.era.displayName} is ready on your Home Screen.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosGlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        tokens = tokens,
                        elevated = true
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryRow("Language", settings.selectedLanguage)
                SummaryRow("Region", settings.selectedRegion)
                SummaryRow("iOS Style", "${settings.era.displayName} (${settings.era.releaseYear})")
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        tokens = tokens,
                        elevated = false
                    )
                    .clickable {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                        }
                    }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Set as Default Home App",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(tokens.accentColor)
                    .clickable(onClick = onFinish)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Enter SpringBoard",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.68f),
            fontSize = 14.sp
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
