package com.youssef.naghma.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youssef.naghma.ui.theme.NadaColors
import com.youssef.naghma.ui.theme.NadaFonts

enum class NaghmaTab(val label: String) {
    HOME("الرئيسية"),
    HISTORY("السجل")
}

/**
 * nada's .tabbar: glass pill, 26dp radius, 6dp padding, icon 22dp +
 * 10.5sp label per tab; active tab gets accent-d text on a chip bg.
 */
@Composable
fun BottomTabBar(
    current: NaghmaTab,
    onTabSelected: (NaghmaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val bg = if (dark) NadaColors.GlassDark else NadaColors.GlassLight
    val line = if (dark) NadaColors.LineDark else NadaColors.LineLight
    val shape = RoundedCornerShape(26.dp)
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(10.dp, shape, spotColor = Color(0x125A3C28))
                .clip(shape)
                .background(bg)
                .border(1.dp, line, shape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabItem(
                selected = current == NaghmaTab.HOME,
                icon = Icons.Filled.Home,
                label = NaghmaTab.HOME.label,
                onClick = { onTabSelected(NaghmaTab.HOME) }
            )
            TabItem(
                selected = current == NaghmaTab.HISTORY,
                icon = Icons.Filled.History,
                label = NaghmaTab.HISTORY.label,
                onClick = { onTabSelected(NaghmaTab.HISTORY) }
            )
        }
    }
}

@Composable
private fun RowScope.TabItem(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "tabScale"
    )
    val soft = if (dark) NadaColors.SoftDark else NadaColors.SoftLight
    val accentD = if (dark) NadaColors.AccentDarkDark else NadaColors.AccentDarkLight
    val chip = if (dark) NadaColors.ChipDark else NadaColors.ChipLight
    val contentColor = if (selected) accentD else soft
    Column(
        modifier = Modifier
            .weight(1f)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) chip else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = contentColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = NadaFonts,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}
