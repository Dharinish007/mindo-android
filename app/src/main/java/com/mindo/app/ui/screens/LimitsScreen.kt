package com.mindo.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindo.app.data.AppKey
import com.mindo.app.data.MindoDashboardState
import com.mindo.app.ui.components.AppBrandIcon
import com.mindo.app.ui.components.NumericStepper
import com.mindo.app.ui.components.PaperCard
import com.mindo.app.ui.theme.LocalMindoPalette

@Composable
fun LimitsScreen(
    state: MindoDashboardState,
    onUpdateLimits: (AppKey, Int, Int) -> Unit,
    onSetOffToday: (AppKey, Boolean) -> Unit,
) {
    val p = LocalMindoPalette.current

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
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "Limits",
                    color = p.ink,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Tap # to edit",
                    color = p.ink2,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        items(state.apps, key = { it.key.id }) { app ->
            PaperCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (app.offToday) 0.72f else 1f),
                cornerRadius = 26.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Header with icon, streak, and Off Today switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AppBrandIcon(key = app.key, size = 38.dp)
                            Column {
                                Text(
                                    text = app.key.displayName,
                                    color = p.ink,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = if (app.offToday) "Paused today" else "🔥 ${app.streakDays} day streak",
                                    color = if (app.offToday) p.ink2 else p.streakInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (app.offToday) "Off" else "On",
                                color = p.ink2,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Switch(
                                checked = !app.offToday,
                                onCheckedChange = { enabled -> onSetOffToday(app.key, !enabled) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = p.mint,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = p.track,
                                    uncheckedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }

                    // Numeric Break 1 & Limit controls
                    Column(
                        modifier = Modifier.alpha(if (app.offToday) 0.45f else 1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "🌗 Grayscale Break",
                                color = p.ink2,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            NumericStepper(
                                value = app.breakAt,
                                enabled = !app.offToday,
                                onValueChange = { nextBreak ->
                                    val newLimit = if (nextBreak > app.baseLimit) nextBreak else app.baseLimit
                                    onUpdateLimits(app.key, nextBreak, newLimit)
                                },
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "🔒 Daily Limit",
                                color = p.ink2,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            NumericStepper(
                                value = app.baseLimit,
                                enabled = !app.offToday,
                                onValueChange = { nextLimit ->
                                    val newBreak = app.breakAt.coerceAtMost(nextLimit)
                                    onUpdateLimits(app.key, newBreak, nextLimit)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
