package com.youssef.naghma.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youssef.naghma.ui.theme.NadaColors
import com.youssef.naghma.ui.theme.NadaFonts

/**
 * nada's .primary button: terracotta vertical gradient (#c88468 -> accent ->
 * accent-d), cream text, 16dp radius, press scale 0.97 + haptic buzz.
 */
@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val dark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "goldButtonScale"
    )
    val gradient = if (dark) {
        Brush.linearGradient(
            listOf(Color(0xFFC88468), NadaColors.AccentDark, NadaColors.AccentDarkDark)
        )
    } else {
        Brush.linearGradient(
            listOf(NadaColors.AccentTopLight, NadaColors.AccentLight, NadaColors.AccentDarkLight)
        )
    }
    val shape = RoundedCornerShape(16.dp)
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(10.dp, shape, spotColor = Color(0x47B56A4E))
            .graphicsLayer(scaleX = scale, scaleY = scale),
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = NadaColors.PrimaryTextOnAccent,
            disabledContainerColor = Color(0xFF3A3320),
            disabledContentColor = Color(0xFF8A7A5A)
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = text,
                    color = NadaColors.PrimaryTextOnAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = NadaFonts,
                    textAlign = TextAlign.Center
                )
                if (icon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NadaColors.PrimaryTextOnAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * nada's .ghost button: translucent white bg, accent-d text, 14dp radius.
 * Used for small inline actions (e.g. "لصق" inside the field).
 */
@Composable
fun NadaGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val dark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "ghostScale"
    )
    val bg = if (dark) NadaColors.GhostDark else NadaColors.GhostLight
    val textColor = if (dark) NadaColors.AccentDarkDark else NadaColors.AccentDarkLight
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        enabled = enabled,
        modifier = modifier.graphicsLayer(scaleX = scale, scaleY = scale),
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = textColor,
            disabledContainerColor = bg,
            disabledContentColor = textColor.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = NadaFonts
        )
    }
}

/**
 * nada's .secondary button: translucent white bg, ink text, 14dp radius,
 * thin inset line border. Full width.
 */
@Composable
fun NadaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val dark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "secondaryScale"
    )
    val bg = if (dark) NadaColors.SecondaryDark else NadaColors.SecondaryLight
    val line = if (dark) NadaColors.LineDark else NadaColors.LineLight
    val ink = if (dark) NadaColors.InkDark else NadaColors.InkLight
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale),
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = ink,
            disabledContainerColor = bg,
            disabledContentColor = ink.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, line),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = NadaFonts
        )
    }
}

/**
 * nada's .glass card: translucent white surface, light line border,
 * soft warm shadow. Default radius 22dp (nada .card); pass 26dp for the
 * composer, 28dp for profile-style cards.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable (PaddingValues) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val bg = if (dark) NadaColors.GlassDark else NadaColors.GlassLight
    val line = if (dark) NadaColors.LineDark else NadaColors.LineLight
    Box(
        modifier = modifier
            .shadow(8.dp, shape, spotColor = Color(0x125A3C28))
            .clip(shape)
            .background(bg)
            .border(1.dp, line, shape),
        contentAlignment = Alignment.TopStart
    ) {
        content(PaddingValues(16.dp))
    }
}
