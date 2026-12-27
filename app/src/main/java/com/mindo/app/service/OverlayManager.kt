package com.mindo.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.mindo.app.R
import com.mindo.app.data.AppRuleState
import com.mindo.app.data.AppStage
import com.mindo.app.data.LockMode
import kotlin.math.abs

/**
 * Manages three native WindowManager overlays safely on the main thread:
 * 1. Draggable edge-snapping Floating Counter Pill (shows count / limit + mood dot)
 * 2. Calm Soft-Veil dim fallback when True System Grayscale is unavailable or chosen
 * 3. Full-screen Soft Lock (breathing countdown -> +5) / Hard Lock overlay with 3D Brain
 */
class OverlayManager(private val context: Context) {

    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var pillView: LinearLayout? = null
    private var pillParams: WindowManager.LayoutParams? = null
    private var pillEmojiText: TextView? = null
    private var pillCountText: TextView? = null

    private var veilView: View? = null

    private var lockView: LinearLayout? = null
    private var lockCountdownTimer: CountDownTimer? = null
    private var lockActive = false

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics,
    ).toInt()

    private fun canDraw(): Boolean = Settings.canDrawOverlays(context)

    @SuppressLint("ClickableViewAccessibility")
    fun showOrUpdatePill(state: AppRuleState) {
        mainHandler.post {
            if (!canDraw()) return@post
            if (pillView == null) {
                val container = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(14), dp(8), dp(14), dp(8))
                    elevation = dp(8).toFloat()
                }
                val emoji = TextView(context).apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                    setPadding(0, 0, dp(6), 0)
                }
                val label = TextView(context).apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                }
                container.addView(emoji)
                container.addView(label)

                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT,
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = context.resources.displayMetrics.widthPixels - dp(128)
                    y = dp(92)
                }

                var initX = 0
                var initY = 0
                var downX = 0f
                var downY = 0f
                container.setOnTouchListener { v, event ->
                    val lp = pillParams ?: return@setOnTouchListener false
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            initX = lp.x
                            initY = lp.y
                            downX = event.rawX
                            downY = event.rawY
                            true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = (event.rawX - downX).toInt()
                            val dy = (event.rawY - downY).toInt()
                            lp.x = (initX + dx).coerceIn(dp(8), context.resources.displayMetrics.widthPixels - v.width - dp(8))
                            lp.y = (initY + dy).coerceIn(dp(44), context.resources.displayMetrics.heightPixels - v.height - dp(60))
                            runCatching { wm.updateViewLayout(v, lp) }
                            true
                        }
                        MotionEvent.ACTION_UP -> {
                            if (abs(event.rawX - downX) > dp(4) || abs(event.rawY - downY) > dp(4)) {
                                val screenW = context.resources.displayMetrics.widthPixels
                                val snapLeft = (lp.x + v.width / 2) < (screenW / 2)
                                lp.x = if (snapLeft) dp(12) else (screenW - v.width - dp(12))
                                runCatching { wm.updateViewLayout(v, lp) }
                            }
                            true
                        }
                        else -> false
                    }
                }

                pillView = container
                pillParams = params
                pillEmojiText = emoji
                pillCountText = label
                runCatching { wm.addView(container, params) }
            }

            val (bgHex, fgHex, emojiText) = when (state.stage) {
                AppStage.LOCKED -> Triple("#E52D27", "#FFFFFF", "💤")
                AppStage.GRAYSCALE_BREAK -> Triple("#E8EAEE", "#2A2E38", "🌫")
                AppStage.OFF_TODAY -> Triple("#262630", "#F6F6F9", "⏸")
                AppStage.HEALTHY -> Triple("#10B981", "#FFFFFF", "⚡")
            }

            pillView?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(999).toFloat()
                setColor(Color.parseColor(bgHex))
                setStroke(dp(2), Color.WHITE)
            }
            pillEmojiText?.text = emojiText
            pillCountText?.apply {
                setTextColor(Color.parseColor(fgHex))
                text = if (state.offToday) {
                    "${state.key.shortName} off"
                } else {
                    "${state.countToday} / ${state.effectiveLimit}"
                }
            }
        }
    }

    fun hidePill() {
        mainHandler.post {
            pillView?.let { v -> runCatching { wm.removeView(v) } }
            pillView = null
            pillParams = null
            pillEmojiText = null
            pillCountText = null
        }
    }

    fun showDimVeil() {
        mainHandler.post {
            if (!canDraw() || veilView != null) return@post
            val v = View(context).apply {
                setBackgroundColor(Color.argb(115, 72, 76, 86))
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT,
            )
            veilView = v
            runCatching { wm.addView(v, lp) }
        }
    }

    fun hideDimVeil() {
        mainHandler.post {
            veilView?.let { v -> runCatching { wm.removeView(v) } }
            veilView = null
        }
    }

    fun isLockShowing(): Boolean = lockActive

    fun showLockOverlay(
        state: AppRuleState,
        lockMode: LockMode,
        lockNote: String,
        softCountdownSeconds: Int,
        softExtraVideos: Int,
        onCloseApp: () -> Unit,
        onGrantExtra: () -> Unit,
    ) {
        mainHandler.post {
            if (!canDraw() || lockView != null) return@post
            lockActive = true

            val root = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(28), dp(48), dp(28), dp(48))
                setBackgroundColor(Color.parseColor("#F6F5F2"))
            }

            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(24), dp(28), dp(24), dp(24))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(32).toFloat()
                    setColor(Color.WHITE)
                    setStroke(dp(1), Color.parseColor("#EAE7E0"))
                }
                elevation = dp(10).toFloat()
            }

            val brainImg = ImageView(context).apply {
                setImageResource(R.drawable.brain_sad)
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(28).toFloat()
                    setColor(Color.parseColor("#EDEDF9"))
                }
                clipToOutline = true
            }
            card.addView(brainImg, LinearLayout.LayoutParams(dp(132), dp(132)))

            val chip = TextView(context).apply {
                text = if (lockMode == LockMode.HARD) "🛡 Hard Lock" else "🫧 Soft Lock"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor(if (lockMode == LockMode.HARD) "#B81D18" else "#4B4799"))
                setPadding(dp(12), dp(5), dp(12), dp(5))
                background = GradientDrawable().apply {
                    cornerRadius = dp(999).toFloat()
                    setColor(Color.parseColor(if (lockMode == LockMode.HARD) "#FDECEC" else "#EDEDF9"))
                }
            }
            card.addView(chip, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(18)
            })

            val countTitle = TextView(context).apply {
                text = "${state.key.displayName} · ${state.countToday} / ${state.effectiveLimit}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#15151B"))
                gravity = Gravity.CENTER
            }
            card.addView(countTitle, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(10)
            })

            val noteTv = TextView(context).apply {
                text = lockNote.ifBlank { "Give your brain a rest." }
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setTextColor(Color.parseColor("#666674"))
                gravity = Gravity.CENTER
            }
            card.addView(noteTv, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(6)
            })

            val closeBtn = Button(context).apply {
                text = "Close App"
                isAllCaps = false
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                typeface = Typeface.DEFAULT_BOLD
                background = GradientDrawable().apply {
                    cornerRadius = dp(18).toFloat()
                    setColor(Color.parseColor("#15151B"))
                }
                setOnClickListener {
                    hideLockOverlay()
                    onCloseApp()
                }
            }
            card.addView(closeBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(52)).apply {
                topMargin = dp(22)
            })

            if (lockMode == LockMode.SOFT) {
                val extraBtn = Button(context).apply {
                    isEnabled = false
                    isAllCaps = false
                    text = "Wait ${softCountdownSeconds}s for +$softExtraVideos"
                    setTextColor(Color.parseColor("#15151B"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                    typeface = Typeface.DEFAULT_BOLD
                    alpha = 0.45f
                    background = GradientDrawable().apply {
                        cornerRadius = dp(18).toFloat()
                        setColor(Color.parseColor("#F0EEE9"))
                    }
                    setOnClickListener {
                        hideLockOverlay()
                        onGrantExtra()
                    }
                }
                card.addView(extraBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)).apply {
                    topMargin = dp(10)
                })

                lockCountdownTimer?.cancel()
                lockCountdownTimer = object : CountDownTimer(softCountdownSeconds * 1_000L, 1_000L) {
                    override fun onTick(msLeft: Long) {
                        val s = ((msLeft + 999L) / 1_000L).toInt()
                        extraBtn.text = "Wait ${s}s for +$softExtraVideos"
                    }
                    override fun onFinish() {
                        extraBtn.isEnabled = true
                        extraBtn.alpha = 1f
                        extraBtn.text = "+$softExtraVideos more"
                    }
                }.start()
            }

            root.addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT,
            )
            lockView = root
            runCatching { wm.addView(root, lp) }
        }
    }

    fun hideLockOverlay() {
        mainHandler.post {
            lockCountdownTimer?.cancel()
            lockCountdownTimer = null
            lockView?.let { v -> runCatching { wm.removeView(v) } }
            lockView = null
            lockActive = false
        }
    }

    fun hideAll() {
        hideLockOverlay()
        hideDimVeil()
        hidePill()
    }
}
