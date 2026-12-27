package com.mindo.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindo.app.R
import com.mindo.app.data.AppKey
import com.mindo.app.data.AppRuleState
import com.mindo.app.data.AppStage
import com.mindo.app.data.MindoDashboardState
import com.mindo.app.data.MoodState
import com.mindo.app.data.ThemeMode
import com.mindo.app.service.PermissionStatus
import com.mindo.app.ui.components.AppBrandIcon
import com.mindo.app.ui.components.MoodBrainImage
import com.mindo.app.ui.components.PaperCard
import com.mindo.app.ui.components.StreakBadge
import com.mindo.app.ui.theme.LocalMindoPalette

@Composable
fun HomeScreen(
    state: MindoDashboardState,
    permissions: PermissionStatus,
    onToggleTheme: () -> Unit,
    onOpenAppTest: (AppKey) -> Unit,
    onOpenSetup: () -> Unit,
) {
    val p = LocalMindoPalette.current
    val floatTransition = rememberInfiniteTransition(label = "brain_float")
    val floatY by floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatY",
    )

    val needsSetup = !permissions.accessibilityEnabled || !permissions.overlayEnabled

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Serene top header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(p.energyBg),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.brain_energetic),
                            contentDescription = "Mindo logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    Text(
                        text = "Mindo",
                        color = p.ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(p.surface)
                        .clickable(onClick = onToggleTheme),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (state.settings.themeMode == ThemeMode.DARK) "☀️" else "🌙",
                        fontSize = 18.sp,
                    )
                }
            }
        }

        // Setup prompt pill only when Accessibility or Overlay is off
        if (needsSetup) {
            item {
                PaperCard(
                    containerColor = p.streakBg,
                    borderColor = Color.Transparent,
                    cornerRadius = 22.dp,
                    onClick = onOpenSetup,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "🔐 Enable tracking & popup",
                            color = p.streakInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Setup →",
                            color = p.streakInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Hero 3D Brain Card
        item {
            val moodEmoji = when (state.overallMood) {
                MoodState.ENERGETIC -> "⚡"
                MoodState.HEALTHY -> "✨"
                MoodState.DULL -> "🌫️"
                MoodState.SAD -> "💤"
            }
            PaperCard(
                containerColor = p.moodBg(state.overallMood),
                borderColor = Color.Transparent,
                cornerRadius = 30.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(p.surface)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "$moodEmoji ${state.overallMood.label}",
                                color = p.moodInk(state.overallMood),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Text(
                            text = "${state.activeCountToday} / ${state.activeLimitToday}",
                            color = p.ink2,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Box(modifier = Modifier.offset(y = floatY.dp)) {
                        MoodBrainImage(mood = state.overallMood, size = 148.dp, cornerRadius = 36.dp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(p.btnDark)
                            .clickable { onOpenAppTest(AppKey.YT_LONG) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "▶️  Quick Test +1",
                            color = p.btnDarkFg,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // 4 Clean Tracked App Cards (YT Long, YT Shorts, Instagram, TikTok)
        items(state.apps, key = { it.key.id }) { app ->
            HomeAppCard(app = app, onClick = { onOpenAppTest(app.key) })
        }
    }
}

@Composable
private fun HomeAppCard(
    app: AppRuleState,
    onClick: () -> Unit,
) {
    val p = LocalMindoPalette.current
    val progress by animateFloatAsState(
        targetValue = (app.countToday.toFloat() / app.effectiveLimit.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 280f),
        label = "appProgress",
    )
    val breakFraction = (app.breakAt.toFloat() / app.effectiveLimit.toFloat()).coerceIn(0.02f, 0.98f)
    val barColor = when (app.stage) {
        AppStage.GRAYSCALE_BREAK -> Color(0xFF858C99)
        AppStage.OFF_TODAY -> p.ink3
        else -> p.appColor(app.key)
    }
    val statusIcon = when (app.stage) {
        AppStage.LOCKED -> " 🔒"
        AppStage.GRAYSCALE_BREAK -> " 🌗"
        AppStage.OFF_TODAY -> " ⏸"
        AppStage.HEALTHY -> ""
    }

    PaperCard(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (app.offToday) 0.68f else 1f),
        cornerRadius = 24.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppBrandIcon(key = app.key, size = 40.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${app.key.displayName}$statusIcon",
                        color = p.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StreakBadge(streakDays = app.streakDays, offToday = app.offToday)
                        Text(
                            text = "${app.countToday}/${app.effectiveLimit}",
                            color = p.ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                // Clean progress bar with Grayscale Break 1 tick
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(p.track),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .clip(CircleShape)
                            .background(barColor),
                    )
                    Row(modifier = Modifier.fillMaxSize()) {
                        Spacer(modifier = Modifier.weight(breakFraction))
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .fillMaxHeight()
                                .background(p.surface),
                        )
                        Spacer(modifier = Modifier.weight((1f - breakFraction).coerceAtLeast(0.01f)))
                    }
                }
            }
        }
    }
}
