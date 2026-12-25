package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalHandheldPalette
import com.example.ui.theme.PixelDanger

@Composable
fun RetroStatBar(
    label: String,
    value: Float,
    icon: ImageVector,
    barColor: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = LocalHandheldPalette.current
    val pct = value.toInt().coerceIn(0, 100)
    val effectiveColor = if (pct <= 22) PixelDanger else barColor
    val segments = if (compact) 8 else 10
    val filled = ((pct / 100f) * segments).toInt().coerceIn(if (pct > 0) 1 else 0, segments)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = effectiveColor,
                    modifier = Modifier.size(if (compact) 14.dp else 16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = label,
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                    color = palette.ink
                )
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelSmall,
                color = if (pct <= 22) PixelDanger else palette.inkMuted,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 10.dp else 12.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(palette.bezelInner.copy(alpha = 0.14f))
                .border(1.dp, palette.cardBorder, RoundedCornerShape(4.dp))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (i in 0 until segments) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compact) 6.dp else 8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (i < filled) effectiveColor else Color.Transparent
                        )
                )
            }
        }
    }
}

@Composable
fun TactileRoundButton(
    label: String,
    contentDesc: String,
    fillColor: Color,
    shadowColor: Color,
    onClick: () -> Unit,
    vibrate: Boolean,
    testTag: String,
    size: Dp = 58.dp,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val offsetY by animateDpAsState(
        targetValue = if (pressed) 4.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "btn_press"
    )

    Box(
        modifier = modifier
            .size(width = size, height = size + 6.dp)
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                if (vibrate) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.TopCenter
    ) {
        // Button base shadow
        Box(
            modifier = Modifier
                .offset(y = 5.dp)
                .size(size)
                .clip(CircleShape)
                .background(shadowColor)
        )
        // Tactile convex cap
        Box(
            modifier = Modifier
                .offset(y = offsetY)
                .size(size)
                .clip(CircleShape)
                .background(fillColor)
                .border(2.dp, shadowColor.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Subtle specular highlight
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .size(width = size * 0.45f, height = 6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.35f))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
fun RetroCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalHandheldPalette.current
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = palette.cardSurface,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, palette.cardBorder),
        shadowElevation = 2.dp
    ) {
        content()
    }
}
