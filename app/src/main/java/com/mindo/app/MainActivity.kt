package com.mindo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindo.app.data.ThemeMode
import com.mindo.app.ui.MindoViewModel
import com.mindo.app.ui.screens.DashboardScreen
import com.mindo.app.ui.screens.HomeScreen
import com.mindo.app.ui.screens.LimitsScreen
import com.mindo.app.ui.screens.SettingsScreen
import com.mindo.app.ui.theme.LocalMindoPalette
import com.mindo.app.ui.theme.MindoTheme

private enum class MindoTab(val emoji: String, val label: String) {
    HOME("🧠", "Home"),
    LIMITS("🎯", "Limits"),
    DASHBOARD("📊", "Stats"),
    SETTINGS("⚙️", "Settings"),
}

class MainActivity : ComponentActivity() {
    private val vm: MindoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dashboard by vm.dashboard.collectAsStateWithLifecycle()
            val permissions by vm.permissions.collectAsStateWithLifecycle()

            MindoTheme(themeMode = dashboard.settings.themeMode) {
                MindoRoot(
                    vm = vm,
                    dashboard = dashboard,
                    permissions = permissions,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshPermissions()
    }
}

@Composable
private fun MindoRoot(
    vm: MindoViewModel,
    dashboard: com.mindo.app.data.MindoDashboardState,
    permissions: com.mindo.app.service.PermissionStatus,
) {
    val p = LocalMindoPalette.current
    var activeTab by remember { mutableStateOf(MindoTab.HOME) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(p.bg)
            .statusBarsPadding(),
    ) {
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
            },
            label = "tabTransition",
        ) { tab ->
            when (tab) {
                MindoTab.HOME -> HomeScreen(
                    state = dashboard,
                    permissions = permissions,
                    onToggleTheme = {
                        val next = if (dashboard.settings.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                        vm.setThemeMode(next)
                    },
                    onOpenAppTest = { key -> vm.simulateIncrement(key) },
                    onOpenSetup = { activeTab = MindoTab.SETTINGS },
                )
                MindoTab.LIMITS -> LimitsScreen(
                    state = dashboard,
                    onUpdateLimits = vm::updateLimits,
                    onSetOffToday = vm::setOffToday,
                )
                MindoTab.DASHBOARD -> DashboardScreen(state = dashboard)
                MindoTab.SETTINGS -> SettingsScreen(
                    state = dashboard,
                    permissions = permissions,
                    onSetTheme = vm::setThemeMode,
                    onSetLockMode = vm::setLockMode,
                    onSetGrayscaleStyle = vm::setGrayscaleStyle,
                    onSetLockNote = vm::setLockNote,
                    onResetToday = vm::resetToday,
                )
            }
        }

        // Floating Capsule Bottom Dock
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 352.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.25f),
                        spotColor = Color.Black.copy(alpha = 0.25f),
                    )
                    .clip(CircleShape)
                    .background(p.surface.copy(alpha = 0.94f))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MindoTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) p.btnDark else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(text = tab.emoji, fontSize = 17.sp)
                        Text(
                            text = tab.label,
                            color = if (selected) p.btnDarkFg else p.ink2,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
