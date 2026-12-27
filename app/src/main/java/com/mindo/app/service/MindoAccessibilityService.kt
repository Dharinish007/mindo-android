package com.mindo.app.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.mindo.app.MindoApp
import com.mindo.app.data.AppKey
import com.mindo.app.data.AppStage
import com.mindo.app.data.GrayscaleStyle
import com.mindo.app.data.MindoRepository
import com.mindo.app.data.MindoSettings
import com.mindo.app.data.SelectorConfig
import com.mindo.app.domain.CountingEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * AccessibilityService that monitors ONLY YouTube, Instagram, and TikTok:
 * - Splits YouTube into YouTube Long vs YouTube Shorts separately
 * - Keeps Instagram DMs safe (ignores direct_inbox/direct_thread screens)
 * - Debounces & deduplicates videos so pausing/wobbling never double-counts
 * - Applies Grayscale Break (True B&W or Soft Veil) at Break 1 and restores color on exit
 * - Triggers Soft or Hard Lock overlay at Daily Limit
 * - Respects per-app "Off Today" toggle
 */
class MindoAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val engine = CountingEngine()

    private lateinit var repository: MindoRepository
    private lateinit var overlayManager: OverlayManager
    private lateinit var grayscaleController: GrayscaleController

    @Volatile
    private var latestSettings = MindoSettings()
    private var lastActiveApp: AppKey? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        val app = application as MindoApp
        repository = app.repository
        overlayManager = OverlayManager(this)
        grayscaleController = GrayscaleController(this)
        _isConnected.value = true

        scope.launch {
            repository.observeSettings().collect { latestSettings = it }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !::repository.isInitialized) return
        val pkg = event.packageName?.toString() ?: return

        // Leaving tracked apps -> cleanly restore color & hide overlays!
        if (pkg !in SelectorConfig.ALL_TRACKED_PACKAGES) {
            if (pkg != packageName && event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                exitTrackedApp()
            }
            return
        }

        val root = rootInActiveWindow ?: return
        val detected = classifyActiveContent(pkg, root)

        if (detected == null) {
            // User is in YouTube Home/Search or Instagram DMs (DM-Safe!)
            exitTrackedApp()
            return
        }

        val (appKey, signature) = detected
        lastActiveApp = appKey

        scope.launch {
            val state = repository.getAppRuleState(appKey)

            // Per-app "Off Today" bypasses counting, grayscale & lock completely
            if (state.offToday) {
                grayscaleController.restoreIfNeeded()
                overlayManager.hideDimVeil()
                overlayManager.hideLockOverlay()
                overlayManager.showOrUpdatePill(state)
                return@launch
            }

            // Evaluate count increment with dwell debounce & duplicate guard
            val shouldIncrement = engine.shouldCountVideo(
                appKey = appKey,
                signature = signature,
                nowMs = System.currentTimeMillis(),
                debounceMs = latestSettings.debounceMillis,
            )

            val currentState = if (shouldIncrement) repository.incrementCount(appKey) else state

            // Update floating counter pill
            overlayManager.showOrUpdatePill(currentState)

            // Two-stage Grayscale Break
            when (currentState.stage) {
                AppStage.GRAYSCALE_BREAK, AppStage.LOCKED -> {
                    if (latestSettings.grayscaleStyle == GrayscaleStyle.TRUE_BW &&
                        grayscaleController.canUseTrueGrayscale()
                    ) {
                        overlayManager.hideDimVeil()
                        grayscaleController.setSystemGrayscale(true)
                    } else {
                        grayscaleController.restoreIfNeeded()
                        overlayManager.showDimVeil()
                    }
                }
                AppStage.HEALTHY, AppStage.OFF_TODAY -> {
                    grayscaleController.restoreIfNeeded()
                    overlayManager.hideDimVeil()
                }
            }

            // Trigger Soft or Hard Lock when Limit reached
            if (currentState.stage == AppStage.LOCKED && !overlayManager.isLockShowing()) {
                overlayManager.showLockOverlay(
                    state = currentState,
                    lockMode = latestSettings.lockMode,
                    lockNote = latestSettings.lockNote,
                    softCountdownSeconds = latestSettings.softCountdownSeconds,
                    softExtraVideos = latestSettings.softExtraVideos,
                    onCloseApp = {
                        exitTrackedApp()
                        performGlobalAction(GLOBAL_ACTION_HOME)
                    },
                    onGrantExtra = {
                        scope.launch {
                            repository.grantExtraVideos(appKey, latestSettings.softExtraVideos)
                            val updated = repository.getAppRuleState(appKey)
                            overlayManager.showOrUpdatePill(updated)
                        }
                    },
                )
            }
        }
    }

    private fun exitTrackedApp() {
        lastActiveApp?.let { engine.clearSession(it) }
        lastActiveApp = null
        grayscaleController.restoreIfNeeded()
        overlayManager.hideAll()
    }

    private fun classifyActiveContent(
        pkg: String,
        root: AccessibilityNodeInfo,
    ): Pair<AppKey, String>? {
        return when (pkg) {
            SelectorConfig.PKG_YOUTUBE -> {
                if (hasAnyViewId(root, SelectorConfig.YT_SHORTS_VIEW_IDS)) {
                    AppKey.YT_SHORTS to extractSignature(root, "yt_short")
                } else if (hasAnyViewId(root, SelectorConfig.YT_LONG_VIEW_IDS)) {
                    AppKey.YT_LONG to extractSignature(root, "yt_long")
                } else {
                    null
                }
            }
            SelectorConfig.PKG_INSTAGRAM -> {
                // DM-safe: never intercept Instagram DMs/Chats
                if (hasAnyViewId(root, SelectorConfig.IG_SAFE_VIEW_IDS)) return null
                if (hasAnyViewId(root, SelectorConfig.IG_REELS_VIEW_IDS)) {
                    AppKey.INSTAGRAM to extractSignature(root, "ig_reel")
                } else {
                    null
                }
            }
            in SelectorConfig.PKGS_TIKTOK -> {
                AppKey.TIKTOK to extractSignature(root, "tiktok")
            }
            else -> null
        }
    }

    private fun hasAnyViewId(root: AccessibilityNodeInfo, ids: List<String>): Boolean {
        return ids.any { id ->
            runCatching {
                val found = root.findAccessibilityNodeInfosByViewId(id)
                if (!found.isNullOrEmpty()) return@any true
                // Also try package-qualified ID if unqualified wasn't matched
                val pkg = root.packageName?.toString().orEmpty()
                if (pkg.isNotEmpty()) {
                    val qualified = root.findAccessibilityNodeInfosByViewId("$pkg:id/$id")
                    !qualified.isNullOrEmpty()
                } else false
            }.getOrDefault(false)
        }
    }

    /**
     * Generates a transient in-memory signature hash for duplicate detection.
     * Raw video titles are NEVER persisted to Room or sent anywhere.
     */
    private fun extractSignature(root: AccessibilityNodeInfo, prefix: String): String {
        val sb = StringBuilder(prefix).append(':')
        var collected = 0
        fun walk(node: AccessibilityNodeInfo?, depth: Int) {
            if (node == null || depth > 5 || collected >= 6) return
            val text = node.text?.toString()?.trim()
            if (!text.isNullOrEmpty() && text.length > 3) {
                sb.append(text.hashCode()).append('|')
                collected += 1
            }
            val desc = node.contentDescription?.toString()?.trim()
            if (!desc.isNullOrEmpty() && desc.length > 4 && collected < 6) {
                sb.append(desc.hashCode()).append('|')
                collected += 1
            }
            for (i in 0 until node.childCount.coerceAtMost(10)) {
                walk(node.getChild(i), depth + 1)
            }
        }
        walk(root, 0)
        return sb.toString()
    }

    override fun onInterrupt() {
        exitTrackedApp()
    }

    override fun onDestroy() {
        _isConnected.value = false
        if (::grayscaleController.isInitialized) grayscaleController.restoreIfNeeded()
        if (::overlayManager.isInitialized) overlayManager.hideAll()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    }
}
