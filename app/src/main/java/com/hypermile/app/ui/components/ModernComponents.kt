package com.hypermile.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hypermile.app.BuildConfig
import com.hypermile.app.ui.theme.LocalAppDarkTheme
import com.hypermile.app.ui.theme.LocalAppPalette

const val DEVELOPER_GITHUB_URL = "https://github.com/yinchaow/HyperMile"

/**
 * Airy borderless elevated card (Apple / Copilot Money / Flighty style).
 * Soft diffused ambient shadow in light mode; ultra-subtle 0.5dp rim in dark mode.
 */
@Composable
fun AiryCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val shape = RoundedCornerShape(cornerRadius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!isDark) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = Color(0x12000000),
                        spotColor = Color(0x0D000000)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(p.surface)
            .then(
                if (isDark) Modifier.border(0.5.dp, p.hairline, shape) else Modifier
            )
            .padding(padding),
        content = content
    )
}

/**
 * Grouped inset sheet (no padding inside so hairline-divided rows go edge-to-edge cleanly).
 */
@Composable
fun InsetSheet(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val shape = RoundedCornerShape(cornerRadius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!isDark) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = shape,
                        ambientColor = Color(0x0E000000),
                        spotColor = Color(0x0A000000)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(p.surface)
            .then(
                if (isDark) Modifier.border(0.5.dp, p.hairline, shape) else Modifier
            ),
        content = content
    )
}

@Composable
fun InsetDivider(startIndent: Dp = 16.dp) {
    val p = LocalAppPalette.current
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = 0.6.dp,
        color = p.hairline
    )
}

/**
 * Ultra-clean pill-in-pill toggle (iOS 26 / Copilot style, zero heavy outlines).
 */
@Composable
fun <T> CapsuleToggleRow(
    items: List<T>,
    selectedItem: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(p.surfaceSoft)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = item == selectedItem
            val bg by animateColorAsState(
                targetValue = if (selected) p.surface else Color.Transparent,
                label = "capBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) p.textPrimary else p.textSecondary,
                label = "capFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .then(
                        if (selected && !isDark) {
                            Modifier.shadow(
                                elevation = 3.dp,
                                shape = RoundedCornerShape(999.dp),
                                ambientColor = Color(0x14000000),
                                spotColor = Color(0x10000000)
                            )
                        } else Modifier
                    )
                    .clip(RoundedCornerShape(999.dp))
                    .background(bg)
                    .semantics {
                        role = Role.Tab
                        this.selected = selected
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelect(item)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelProvider(item),
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Whisper-light filter or quick-location pill.
 */
@Composable
fun MinimalPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current
    val bg by animateColorAsState(
        targetValue = if (selected) p.accentSoft else p.surface,
        label = "mpBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) p.accentText else p.textSecondary,
        label = "mpFg"
    )
    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 15.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            softWrap = false
        )
    }
}

data class GlassDockTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * 2026 Floating Frosted-Glass Pill Dock + Detached Circular '+' Action Button.
 * Replaces legacy bottom bars & clunky Material FABs cleanly.
 */
@Composable
fun FloatingGlassDock(
    tabs: List<GlassDockTab>,
    currentRoute: String?,
    showAddButton: Boolean,
    onSelectTab: (GlassDockTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Floating Translucent Capsule Navigation
        Row(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .shadow(
                    elevation = if (isDark) 10.dp else 18.dp,
                    shape = RoundedCornerShape(999.dp),
                    ambientColor = Color(0x20000000),
                    spotColor = Color(0x1A000000)
                )
                .clip(RoundedCornerShape(999.dp))
                .background(p.glassSurface)
                .border(0.75.dp, p.glassBorder, RoundedCornerShape(999.dp))
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val pillBg by animateColorAsState(
                    targetValue = if (selected) p.accentSoft else Color.Transparent,
                    label = "dockBg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) p.accentText else p.textSecondary,
                    label = "dockFg"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillBg)
                        .semantics {
                            role = Role.Tab
                            this.selected = selected
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onSelectTab(tab)
                            }
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = tab.label,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }
        }

        // Detached Sleek Circular '+' Button (Zero ugly text pill!)
        if (showAddButton) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        ambientColor = p.accent.copy(alpha = 0.50f),
                        spotColor = p.accent.copy(alpha = 0.55f)
                    )
                    .clip(CircleShape)
                    .background(p.accent)
                    .semantics { role = Role.Button }
                    .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "记充电",
                    tint = p.accentOn,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

/**
 * Clean iOS / Copilot-style inline inset row field: label on left, right-aligned crisp input on right.
 */
@Composable
fun InlineInsetInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    required: Boolean = false,
    errorText: String? = null,
    accentValue: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null
) {
    val p = LocalAppPalette.current
    val hasError = !errorText.isNullOrBlank()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    color = if (hasError) p.dangerAccent else p.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                if (required) {
                    Text(
                        text = "*",
                        fontSize = 13.sp,
                        color = if (hasError) p.dangerAccent else p.accentText.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (prefix.isNotEmpty() && value.isNotEmpty()) {
                    Text(
                        text = prefix,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (accentValue) p.accentText else p.textPrimary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Box(
                    modifier = Modifier.weight(1f, fill = false),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 14.sp,
                            color = p.textSecondary.copy(alpha = 0.50f),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (accentValue) p.accentText else p.textPrimary,
                            textAlign = TextAlign.End,
                            fontFeatureSettings = "tnum"
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = keyboardType,
                            imeAction = imeAction
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onImeAction?.invoke() },
                            onNext = { onImeAction?.invoke() }
                        ),
                        cursorBrush = SolidColor(p.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (suffix.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = suffix,
                        fontSize = 12.5.sp,
                        color = p.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        if (hasError) {
            Text(
                text = errorText!!,
                fontSize = 12.sp,
                color = p.dangerAccent,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
    }
}

/**
 * Compact dialog input field for Settings modal dialogs.
 */
@Composable
fun SoftDialogField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    required: Boolean = false,
    suffixText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val p = LocalAppPalette.current
    Column(modifier = modifier) {
        if (!label.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = p.textSecondary
                )
                if (required) {
                    Text(
                        text = "*",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.accentText.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(p.surfaceSoft)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = p.textSecondary.copy(alpha = 0.5f)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = p.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    cursorBrush = SolidColor(p.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (value.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(p.textSecondary.copy(alpha = 0.16f))
                        .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "清空",
                        modifier = Modifier.size(11.dp),
                        tint = p.textSecondary
                    )
                }
            }
            if (!suffixText.isNullOrEmpty()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = suffixText,
                    style = MaterialTheme.typography.labelMedium,
                    color = p.textSecondary
                )
            }
        }
    }
}

/**
 * Waypost-inspired minimal footer colophon with app version & developer link (no underline).
 */
@Composable
fun DeveloperColophon(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val p = LocalAppPalette.current
    val mutedColor = p.textSecondary.copy(alpha = 0.72f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "曜程  HyperMile  v${BuildConfig.VERSION_NAME}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = mutedColor,
            letterSpacing = 1.0.sp
        )
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(DEVELOPER_GITHUB_URL))
                            )
                        }
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "yinchaow",
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedColor
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = "打开 yinchaow 的 HyperMile 仓库",
                    modifier = Modifier.size(10.dp),
                    tint = mutedColor
                )
            }
            Text(
                text = " × Gemini",
                style = MaterialTheme.typography.labelSmall,
                color = mutedColor
            )
        }
    }
}
