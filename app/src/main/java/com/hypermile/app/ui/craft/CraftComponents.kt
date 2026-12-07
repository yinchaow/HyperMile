package com.hypermile.app.ui.craft

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.hypermile.app.ui.components.GlassDockTab
import com.hypermile.app.ui.theme.LocalAppDarkTheme
import com.hypermile.app.ui.theme.LocalAppPalette

/**
 * Exact surface & accent tokens for Craft mode (极简座舱):
 * - Light: Ramp Ledger (white #FFFFFF, warm stone #F4F2F0, charcoal #1A1919, acid lime #E4F222)
 * - Dark: Linear Cockpit (canvas #010102, 4-step dark ladder #0F1011/#141516/#18191A, lavender #5E6AD2)
 * WCAG-verified contrast: linSubtle upgraded to #848A96 (> 5.2:1 on #0F1011/#141516).
 */
object CraftPalette {
    val rampWhite = Color(0xFFFFFFFF)
    val rampStone = Color(0xFFF4F2F0)
    val rampBorder = Color(0xFFE5E7EB)
    val rampBorderStrong = Color(0xFFD2CECB)
    val rampInk = Color(0xFF0C0A08)
    val rampMuted = Color(0xFF636260)
    val rampCharcoal = Color(0xFF1A1919)
    val rampLime = Color(0xFFE4F222)

    val linCanvas = Color(0xFF010102)
    val linS1 = Color(0xFF0F1011)
    val linS2 = Color(0xFF141516)
    val linS3 = Color(0xFF18191A)
    val linBorder = Color(0xFF23252A)
    val linBorderStrong = Color(0xFF34343A)
    val linInk = Color(0xFFF7F8F8)
    val linMuted = Color(0xFF9AA0AA)
    val linSubtle = Color(0xFF848A96)
    val linAccent = Color(0xFF5E6AD2)
    val linAccentBright = Color(0xFF8B97FF)
}

@Composable
fun CraftTopBar(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    leadingActionLabel: String? = null,
    onLeadingActionClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val dark = LocalAppDarkTheme.current
    val bg = if (dark) CraftPalette.linS1 else CraftPalette.rampWhite
    val border = if (dark) CraftPalette.linBorder else CraftPalette.rampBorder
    val titleColor = if (dark) CraftPalette.linInk else CraftPalette.rampInk
    val subColor = if (dark) CraftPalette.linMuted else CraftPalette.rampMuted

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (leadingActionLabel != null && onLeadingActionClick != null) {
                CraftSecondaryButton(
                    text = leadingActionLabel,
                    onClick = onLeadingActionClick,
                    compact = true
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (dark) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(CraftPalette.linAccent)
                        )
                    }
                    Text(
                        text = title,
                        fontSize = if (dark) 17.sp else 18.sp,
                        fontWeight = if (dark) FontWeight.SemiBold else FontWeight.Normal,
                        color = titleColor,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = subColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (leadingActionLabel != null) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = if (dark) FontWeight.SemiBold else FontWeight.Normal,
                    color = titleColor
                )
            }

            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingContent()
            } else if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.width(8.dp))
                CraftPrimaryButton(
                    text = actionLabel,
                    onClick = onActionClick,
                    compact = true
                )
            } else if (leadingActionLabel != null) {
                Spacer(modifier = Modifier.width(56.dp))
            }
        }
        HorizontalDivider(thickness = 1.dp, color = border)
    }
}

@Composable
fun CraftVehiclePill(
    vehicleName: String,
    onClick: () -> Unit
) {
    val dark = LocalAppDarkTheme.current
    val shape = RoundedCornerShape(if (dark) 8.dp else 6.dp)
    val bg = if (dark) CraftPalette.linS3 else CraftPalette.rampStone
    val border = if (dark) CraftPalette.linBorderStrong else CraftPalette.rampBorderStrong
    val fg = if (dark) CraftPalette.linInk else CraftPalette.rampInk

    Row(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .semantics { role = Role.Button }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = vehicleName,
            fontSize = 13.sp,
            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
            color = fg,
            maxLines = 1
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "切换车辆",
            tint = if (dark) CraftPalette.linMuted else CraftPalette.rampMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun CraftScrollAwareTopAction(
    showAddButton: Boolean,
    vehicleName: String,
    onVehicleClick: () -> Unit,
    onAddClick: () -> Unit
) {
    AnimatedContent(
        targetState = showAddButton,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "top_action_swap"
    ) { isAdd ->
        if (isAdd) {
            CraftPrimaryButton(text = "+ 记一笔", onClick = onAddClick, compact = true)
        } else {
            CraftVehiclePill(vehicleName = vehicleName, onClick = onVehicleClick)
        }
    }
}

@Composable
fun CraftBottomBar(
    tabs: List<GlassDockTab>,
    currentRoute: String?,
    onSelectTab: (GlassDockTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = LocalAppDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val bg = if (dark) CraftPalette.linS1 else CraftPalette.rampWhite
    val border = if (dark) CraftPalette.linBorder else CraftPalette.rampBorder
    // WCAG fix: in Light mode use Charcoal #1A1919 top bar + subtle #F4F2F0 wash (not 1.23:1 lime on white!)
    val indicator = if (dark) CraftPalette.linAccent else CraftPalette.rampCharcoal
    val activeBg = if (dark) Color(0x165E6AD2) else CraftPalette.rampStone
    val activeColor = if (dark) CraftPalette.linInk else CraftPalette.rampInk
    val inactiveColor = if (dark) CraftPalette.linSubtle else CraftPalette.rampMuted

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            tabs.forEach { tab ->
                val selectedTab = currentRoute == tab.route
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .background(if (selectedTab) activeBg else Color.Transparent)
                        .semantics {
                            role = Role.Tab
                            selected = selectedTab
                        }
                        .clickable {
                            if (!selectedTab) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectTab(tab)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedTab) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth(0.56f)
                                .height(2.5.dp)
                                .background(indicator)
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selectedTab) activeColor else inactiveColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedTab) activeColor else inactiveColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CraftPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val dark = LocalAppDarkTheme.current
    val radius = if (dark) 8.dp else if (compact) 6.dp else 8.dp
    val bg = if (dark) CraftPalette.linAccent else CraftPalette.rampLime
    val fg = if (dark) Color.White else CraftPalette.rampInk

    Box(
        modifier = modifier
            .heightIn(min = if (compact) 40.dp else 48.dp)
            .clip(RoundedCornerShape(radius))
            .background(bg)
            .semantics { role = Role.Button }
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 14.dp else 18.dp,
                vertical = if (compact) 8.dp else 12.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (compact) 13.sp else 14.5.sp,
            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun CraftSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    stoneSurface: Boolean = false
) {
    val dark = LocalAppDarkTheme.current
    val radius = if (dark) 8.dp else 6.dp
    val shape = RoundedCornerShape(radius)

    val bg = when {
        dark -> CraftPalette.linS3
        stoneSurface -> CraftPalette.rampStone
        else -> CraftPalette.rampCharcoal
    }
    val fg = when {
        dark -> Color(0xFFD5DBE5)
        stoneSurface -> CraftPalette.rampInk
        else -> Color.White
    }

    Box(
        modifier = modifier
            .heightIn(min = if (compact) 40.dp else 48.dp)
            .clip(shape)
            .background(bg)
            .then(
                if (dark) Modifier.border(1.dp, CraftPalette.linBorderStrong, shape)
                else if (stoneSurface) Modifier.border(1.dp, CraftPalette.rampBorderStrong, shape)
                else Modifier
            )
            .semantics { role = Role.Button }
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 13.dp else 16.dp,
                vertical = if (compact) 8.dp else 12.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (compact) 13.sp else 14.5.sp,
            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun CraftFilterTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = LocalAppDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(6.dp)
    val bg = when {
        dark && selected -> Color(0x2A5E6AD2)
        dark -> CraftPalette.linS3
        selected -> CraftPalette.rampCharcoal
        else -> CraftPalette.rampWhite
    }
    val borderColor = when {
        dark && selected -> CraftPalette.linAccent
        dark -> CraftPalette.linBorder
        selected -> CraftPalette.rampCharcoal
        else -> CraftPalette.rampBorderStrong
    }
    val textColor = when {
        dark && selected -> CraftPalette.linInk
        dark -> CraftPalette.linMuted
        selected -> Color.White
        else -> CraftPalette.rampMuted
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (dark && selected) FontWeight.Medium else FontWeight.Normal,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun CraftBadge(
    text: String,
    highlighted: Boolean = false,
    customBg: Color? = null,
    customFg: Color? = null
) {
    val dark = LocalAppDarkTheme.current
    val shape = RoundedCornerShape(4.dp)
    val bg = customBg ?: when {
        dark && highlighted -> Color(0x2A5E6AD2)
        dark -> CraftPalette.linS3
        highlighted -> CraftPalette.rampLime
        else -> CraftPalette.rampStone
    }
    val fg = customFg ?: when {
        dark && highlighted -> CraftPalette.linAccentBright
        dark -> CraftPalette.linMuted
        else -> CraftPalette.rampInk
    }

    Box(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .then(
                if (dark) Modifier.border(
                    0.8.dp,
                    if (highlighted) CraftPalette.linAccent else CraftPalette.linBorder,
                    shape
                ) else Modifier
            )
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun CraftPanel(
    modifier: Modifier = Modifier,
    featuredOutline: Boolean = false,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val dark = LocalAppDarkTheme.current
    val shape = RoundedCornerShape(if (featuredOutline && !dark) 8.dp else 12.dp)
    val bg = when {
        dark -> CraftPalette.linS1
        featuredOutline -> CraftPalette.rampWhite
        else -> CraftPalette.rampStone
    }
    val borderMod = when {
        dark && featuredOutline -> Modifier.border(1.dp, CraftPalette.linAccent, shape)
        dark -> Modifier.border(1.dp, CraftPalette.linBorder, shape)
        featuredOutline -> Modifier.border(2.5.dp, CraftPalette.rampLime, shape)
        else -> Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .then(borderMod)
            .padding(padding),
        content = content
    )
}

@Composable
fun CraftInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    errorText: String? = null,
    prefix: String = "",
    suffix: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null
) {
    val dark = LocalAppDarkTheme.current
    val p = LocalAppPalette.current
    val hasError = !errorText.isNullOrBlank()
    val shape = RoundedCornerShape(if (dark) 8.dp else 6.dp)
    val bg = if (dark) CraftPalette.linS3 else CraftPalette.rampWhite
    val borderColor = when {
        hasError -> p.dangerAccent
        dark -> CraftPalette.linBorderStrong
        else -> CraftPalette.rampBorderStrong
    }
    val labelColor = if (hasError) p.dangerAccent else if (dark) CraftPalette.linMuted else CraftPalette.rampMuted
    val textColor = if (dark) CraftPalette.linInk else CraftPalette.rampInk
    val placeholderColor = if (dark) CraftPalette.linSubtle else Color(0xFF8C8A87)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(bg)
                .border(if (hasError) 1.5.dp else 1.dp, borderColor, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    fontWeight = FontWeight.Normal,
                    color = labelColor
                )
                if (required) {
                    Text(
                        text = "*",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasError) p.dangerAccent else if (dark) CraftPalette.linAccentBright else CraftPalette.rampInk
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
                        color = textColor,
                        fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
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
                            fontSize = 13.5.sp,
                            color = placeholderColor,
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
                            fontWeight = if (dark) FontWeight.Medium else FontWeight.Normal,
                            color = textColor,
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
                        cursorBrush = SolidColor(if (dark) CraftPalette.linAccentBright else p.textPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (suffix.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = suffix,
                        fontSize = 12.5.sp,
                        color = if (dark) CraftPalette.linMuted else CraftPalette.rampMuted
                    )
                }
            }
        }
        if (hasError) {
            Text(
                text = errorText!!,
                fontSize = 12.sp,
                color = p.dangerAccent,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}
