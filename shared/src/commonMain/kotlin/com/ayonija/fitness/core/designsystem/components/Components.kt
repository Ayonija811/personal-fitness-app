package com.ayonija.fitness.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.PillShape
import com.ayonija.fitness.core.designsystem.Spacing

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = PillShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun FitCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val base = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(
        modifier = base.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Column(Modifier.padding(Spacing.lg), content = content)
    }
}

@Composable
fun FitTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    emoji: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Text(emoji, fontSize = 18.sp) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

/** Circular progress; [progress] is 0f..1f. Content is drawn in the middle. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    strokeWidth: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primaryContainer,
    content: @Composable () -> Unit = {},
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = strokeWidth.toPx() / 2
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(trackColor, 0f, 360f, false, topLeft, arcSize, style = stroke)
            drawArc(color, -90f, 360f * progress.coerceIn(0f, 1f), false, topLeft, arcSize, style = stroke)
        }
        content()
    }
}

@Composable
fun FitLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Box(modifier.fillMaxWidth().height(8.dp).clip(PillShape).background(MaterialTheme.colorScheme.primaryContainer)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(8.dp).clip(PillShape).background(color))
    }
}

@Composable
fun FilterChipRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEachIndexed { i, label ->
            val isSelected = i == selected
            Box(
                Modifier
                    .clip(PillShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onSelect(i) }
                    .padding(horizontal = 14.dp, vertical = Spacing.sm),
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    maxLines = 1,
                    softWrap = false,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

data class BottomNavItem(val label: String, val emoji: String)

@Composable
fun FitBottomBar(items: List<BottomNavItem>, selected: Int, onSelect: (Int) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        // Each tab gets an equal share of the width, so five tabs always fit on one line.
        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.xs, vertical = Spacing.sm)) {
            items.forEachIndexed { i, item ->
                val active = i == selected
                Column(
                    Modifier.weight(1f).clip(MaterialTheme.shapes.small).clickable { onSelect(i) }.padding(vertical = Spacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.clip(PillShape)
                            .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                    ) { Text(item.emoji, fontSize = 20.sp, modifier = Modifier.then(if (active) Modifier else Modifier.alpha(0.55f))) }
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Rounded tinted square with an emoji; stands in for illustrations/photos for now. */
@Composable
fun EmojiBadge(emoji: String, modifier: Modifier = Modifier, size: Dp = 56.dp, background: Color = MaterialTheme.colorScheme.primaryContainer) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(14.dp)).background(background),
        contentAlignment = Alignment.Center,
    ) { Text(emoji, fontSize = (size.value * 0.5f).sp, textAlign = TextAlign.Center) }
}

@Composable
fun ScreenHeader(title: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null, trailing: String? = null, onTrailing: () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(vertical = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            if (onBack != null) {
                Text("←", fontSize = 24.sp, modifier = Modifier.clip(CircleShape).clickable(onClick = onBack).padding(Spacing.sm))
            }
        }
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            if (trailing != null) {
                Text(trailing, fontSize = 20.sp, modifier = Modifier.clip(CircleShape).clickable(onClick = onTrailing).padding(Spacing.sm))
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(action, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable(onClick = onAction))
        }
    }
}

/** Light lavender filled button (e.g. "Skip"). */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
        ),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** Drawn dumbbell logo so we do not depend on image assets. */
@Composable
fun FitMateLogo(modifier: Modifier = Modifier, size: Dp = 110.dp, color: Color = MaterialTheme.colorScheme.primary) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        rotate(-30f) {
            val barH = h * 0.12f
            drawRoundRect(color.copy(alpha = 0.75f), androidx.compose.ui.geometry.Offset(w * 0.2f, h / 2 - barH / 2), Size(w * 0.6f, barH), androidx.compose.ui.geometry.CornerRadius(barH / 2))
            fun plate(x: Float, ph: Float, shade: Float) = drawRoundRect(
                color.copy(alpha = shade), androidx.compose.ui.geometry.Offset(x, h / 2 - ph / 2), Size(w * 0.13f, ph), androidx.compose.ui.geometry.CornerRadius(w * 0.05f),
            )
            plate(w * 0.06f, h * 0.58f, 1f)
            plate(w * 0.21f, h * 0.42f, 0.85f)
            plate(w * 0.66f, h * 0.42f, 0.85f)
            plate(w * 0.81f, h * 0.58f, 1f)
        }
    }
}

/** Soft wave used at the bottom of the splash screen. */
@Composable
fun WaveBackground(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primaryContainer) {
    Canvas(modifier.fillMaxWidth().height(140.dp)) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, h * 0.45f)
            cubicTo(w * 0.25f, h * 0.1f, w * 0.5f, h * 0.9f, w * 0.75f, h * 0.45f)
            cubicTo(w * 0.88f, h * 0.25f, w, h * 0.35f, w, h * 0.4f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path, color)
    }
}
