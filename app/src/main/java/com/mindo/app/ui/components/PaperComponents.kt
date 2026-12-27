package com.mindo.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindo.app.R
import com.mindo.app.data.MoodState
import com.mindo.app.ui.theme.LocalMindoPalette

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    cornerRadius: Dp = 26.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalMindoPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(
                elevation = if (p.isDark) 6.dp else 4.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (p.isDark) 0.45f else 0.08f),
                spotColor = Color.Black.copy(alpha = if (p.isDark) 0.45f else 0.09f),
            )
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = shape,
        color = containerColor ?: p.surface,
        border = BorderStroke(1.dp, borderColor ?: p.border),
    ) {
        Column(content = content)
    }
}

@Composable
fun MoodBrainImage(
    mood: MoodState,
    size: Dp = 148.dp,
    cornerRadius: Dp = 36.dp,
) {
    val p = LocalMindoPalette.current
    val resId = when (mood) {
        MoodState.ENERGETIC -> R.drawable.brain_energetic
        MoodState.HEALTHY -> R.drawable.brain_healthy
        MoodState.DULL -> R.drawable.brain_dull
        MoodState.SAD -> R.drawable.brain_sad
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(p.brainCardBg(mood)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "Brain mood: ${mood.label}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
fun NumericStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    enabled: Boolean = true,
) {
    val p = LocalMindoPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(15.dp))
            .background(p.surfaceSoft)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        StepIconBtn(label = "−", enabled = enabled) {
            onValueChange((value - 1).coerceIn(1, 500))
        }
        BasicTextField(
            value = value.toString(),
            enabled = enabled,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }
                val parsed = digits.toIntOrNull()
                if (parsed != null) onValueChange(parsed.coerceIn(1, 500))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(p.ink),
            textStyle = TextStyle(
                color = p.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum",
            ),
            modifier = Modifier
                .width(44.dp)
                .padding(vertical = 4.dp),
        )
        StepIconBtn(label = "+", enabled = enabled) {
            onValueChange((value + 1).coerceIn(1, 500))
        }
    }
}

@Composable
private fun StepIconBtn(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val p = LocalMindoPalette.current
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(p.surface)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = p.ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun <T> SegmentedPill(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalMindoPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(p.surfaceSoft)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (isSelected) p.surface else Color.Transparent)
                    .clickable { onSelect(value) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (isSelected) p.ink else p.ink2,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun StreakBadge(
    streakDays: Int,
    offToday: Boolean,
) {
    val p = LocalMindoPalette.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (offToday) p.surfaceSoft else p.streakBg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = if (offToday) "⏸ Off" else "🔥 ${streakDays}d",
            color = if (offToday) p.ink2 else p.streakInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
