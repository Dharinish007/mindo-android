package com.mindo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindo.app.data.GrayscaleStyle
import com.mindo.app.data.LockMode
import com.mindo.app.data.MindoDashboardState
import com.mindo.app.data.ThemeMode
import com.mindo.app.service.PermissionHelper
import com.mindo.app.service.PermissionStatus
import com.mindo.app.ui.components.PaperCard
import com.mindo.app.ui.components.SegmentedPill
import com.mindo.app.ui.theme.LocalMindoPalette

@Composable
fun SettingsScreen(
    state: MindoDashboardState,
    permissions: PermissionStatus,
    onSetTheme: (ThemeMode) -> Unit,
    onSetLockMode: (LockMode) -> Unit,
    onSetGrayscaleStyle: (GrayscaleStyle) -> Unit,
    onSetLockNote: (String) -> Unit,
    onResetToday: () -> Unit,
) {
    val p = LocalMindoPalette.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Settings",
                color = p.ink,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
            )
        }

        // Core clean preferences card
        item {
            PaperCard(cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    SettingSection("THEME") {
                        SegmentedPill(
                            options = listOf(ThemeMode.LIGHT to "☀️ Light", ThemeMode.DARK to "🌙 Dark"),
                            selected = state.settings.themeMode,
                            onSelect = onSetTheme,
                        )
                    }
                    SettingSection("LOCK MODE") {
                        SegmentedPill(
                            options = listOf(LockMode.SOFT to "🫧 Soft", LockMode.HARD to "🛡 Hard"),
                            selected = state.settings.lockMode,
                            onSelect = onSetLockMode,
                        )
                    }
                    SettingSection("BREAK 1 GRAYSCALE") {
                        SegmentedPill(
                            options = listOf(GrayscaleStyle.TRUE_BW to "⬛ B&W", GrayscaleStyle.DIM_VEIL to "🌫 Dim"),
                            selected = state.settings.grayscaleStyle,
                            onSelect = onSetGrayscaleStyle,
                        )
                    }
                    SettingSection("LOCK NOTE") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(p.surfaceSoft)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            BasicTextField(
                                value = state.settings.lockNote,
                                onValueChange = onSetLockNote,
                                singleLine = true,
                                cursorBrush = SolidColor(p.ink),
                                textStyle = TextStyle(
                                    color = p.ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        // Permissions health card
        item {
            PaperCard(cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("PERMISSIONS", color = p.ink2, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    PermissionRow("Video Counter (Accessibility)", permissions.accessibilityEnabled) {
                        PermissionHelper.openAccessibilitySettings(context)
                    }
                    PermissionRow("Floating Popup & Lock", permissions.overlayEnabled) {
                        PermissionHelper.openOverlaySettings(context)
                    }
                    PermissionRow("Battery Guard", permissions.batteryIgnored) {
                        PermissionHelper.openBatteryOptimizationSettings(context)
                    }
                    PermissionRow("True B&W Grayscale (Optional)", permissions.trueGrayscaleGranted) {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Mindo Grayscale", PermissionHelper.ADB_GRAYSCALE_COMMAND))
                        Toast.makeText(context, "Copied Shizuku / ADB grant command", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Reset Today action
        item {
            PaperCard(
                containerColor = p.ytLongSoft,
                borderColor = p.ytLongSoft,
                cornerRadius = 22.dp,
                onClick = onResetToday,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "🔄 Reset Today",
                        color = p.ytLongInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val p = LocalMindoPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = p.ink2, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        content()
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onClick: () -> Unit,
) {
    val p = LocalMindoPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(p.surfaceSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (granted) p.energyBg else p.streakBg)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = if (granted) "On ✓" else "Fix",
                color = if (granted) p.energyInk else p.streakInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
