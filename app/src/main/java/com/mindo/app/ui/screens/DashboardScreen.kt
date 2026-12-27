package com.mindo.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindo.app.data.AppKey
import com.mindo.app.data.AppStage
import com.mindo.app.data.DashboardRange
import com.mindo.app.data.MindoDashboardState
import com.mindo.app.ui.components.AppBrandIcon
import com.mindo.app.ui.components.PaperCard
import com.mindo.app.ui.components.SegmentedPill
import com.mindo.app.ui.components.StreakBadge
import com.mindo.app.ui.theme.LocalMindoPalette

@Composable
fun DashboardScreen(state: MindoDashboardState) {
    val p = LocalMindoPalette.current
    var range by remember { mutableStateOf(DashboardRange.WEEK) }

    val bars = when (range) {
        DashboardRange.DAY -> state.dayBars
        DashboardRange.WEEK -> state.weekBars
        DashboardRange.MONTH -> state.monthBars
    }
    var selectedIdx by remember(range, bars.size) {
        mutableIntStateOf((bars.size - 1).coerceAtLeast(0))
    }

    val totalDisplay = when (range) {
        DashboardRange.DAY -> bars.sumOf { it.total }
        DashboardRange.WEEK -> if (bars.isEmpty()) 0 else bars.sumOf { it.total } / bars.size
        DashboardRange.MONTH -> if (bars.isEmpty()) 0 else bars.sumOf { it.total } / bars.size
    }
    val totalLabel = when (range) {
        DashboardRange.DAY -> "today"
        DashboardRange.WEEK -> "avg / day"
        DashboardRange.MONTH -> "avg / wk"
    }
    val activeCount = state.apps.count { !it.offToday }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Dashboard",
                    color = p.ink,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(p.energyBg)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "$activeCount active",
                        color = p.energyInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        item {
            SegmentedPill(
                options = DashboardRange.entries.map { it to it.label },
                selected = range,
                onSelect = { range = it },
            )
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KpiCard(value = "$totalDisplay", label = totalLabel, labelColor = p.ink2, modifier = Modifier.weight(1f))
                KpiCard(value = "${state.estimatedMinutesSavedToday}m", label = "saved", labelColor = p.energyInk, modifier = Modifier.weight(1f))
                KpiCard(value = "${state.bestStreakDays}d", label = "🔥 best", labelColor = p.streakInk, modifier = Modifier.weight(1f))
            }
        }

        // Interactive Tappable Stacked Bar Chart
        item {
            val maxSum = (bars.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)
            val chosenBar = bars.getOrNull(selectedIdx)
            PaperCard(cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = when (range) {
                                DashboardRange.DAY -> "Today by hour"
                                DashboardRange.WEEK -> "Last 7 days"
                                DashboardRange.MONTH -> "Last 30 days"
                            },
                            color = p.ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("● YT", color = p.ytLong, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("● Sh", color = p.ytShorts, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("● IG", color = p.instagram, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("● TT", color = p.tiktok, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        bars.forEachIndexed { idx, point ->
                            val isSel = idx == selectedIdx
                            val targetFrac = if (point.total == 0) 0.04f else (point.total.toFloat() / maxSum).coerceIn(0.12f, 1f)
                            val frac by animateFloatAsState(
                                targetValue = targetFrac,
                                animationSpec = spring(stiffness = 260f),
                                label = "barHeight",
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedIdx = idx },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Text(
                                    text = "${point.total}",
                                    color = if (isSel) p.ink else p.ink3,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp, bottom = 6.dp)
                                        .width(24.dp)
                                        .weight(1f),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(frac)
                                            .alpha(if (isSel) 1f else 0.72f)
                                            .clip(RoundedCornerShape(10.dp)),
                                    ) {
                                        val tot = point.total.coerceAtLeast(1).toFloat()
                                        listOf(AppKey.TIKTOK, AppKey.INSTAGRAM, AppKey.YT_SHORTS, AppKey.YT_LONG).forEach { k ->
                                            val v = point.counts[k] ?: 0
                                            if (v > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .weight(v / tot)
                                                        .background(p.appColor(k)),
                                                )
                                            }
                                        }
                                        if (point.total == 0) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(p.track),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = point.label,
                                    color = if (isSel) p.ink else p.ink2,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Bold,
                                )
                            }
                        }
                    }

                    if (chosenBar != null) {
                        val c = chosenBar.counts
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.surfaceSoft)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (chosenBar.label == "Now") "Today (live)" else chosenBar.label,
                                color = p.ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "YT ${c[AppKey.YT_LONG] ?: 0} · Sh ${c[AppKey.YT_SHORTS] ?: 0} · IG ${c[AppKey.INSTAGRAM] ?: 0} · TT ${c[AppKey.TIKTOK] ?: 0}",
                                color = p.ink2,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "APP STREAKS & TODAY",
                color = p.ink2,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }

        items(state.apps, key = { it.key.id }) { app ->
            val statusTxt = when (app.stage) {
                AppStage.OFF_TODAY -> "⏸ Off today"
                AppStage.LOCKED -> "🔒 Locked"
                AppStage.GRAYSCALE_BREAK -> "🌗 Grayscale"
                AppStage.HEALTHY -> "✨ Healthy"
            }
            PaperCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppBrandIcon(key = app.key, size = 34.dp)
                        Column {
                            Text(app.key.displayName, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Text(statusTxt, color = p.ink2, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StreakBadge(streakDays = app.streakDays, offToday = app.offToday)
                        Text(
                            text = "${app.countToday}/${app.effectiveLimit}",
                            color = p.ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    value: String,
    label: String,
    labelColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val p = LocalMindoPalette.current
    PaperCard(modifier = modifier, cornerRadius = 22.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, color = p.ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = labelColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
