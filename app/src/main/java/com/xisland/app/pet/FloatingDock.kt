package com.xisland.app.pet

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun FloatingDock(
    current: PetDestination, go: (PetDestination) -> Unit, vertical: Boolean, modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.then(if (vertical) Modifier.width(90.dp) else Modifier.widthIn(max = 560.dp).fillMaxWidth()),
        shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp, shadowElevation = 4.dp
    ) {
        if (vertical) {
            Column(Modifier.selectableGroup().verticalScroll(rememberScrollState()).padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (tab in PetDestination.entries) DockEntry(tab, current == tab, { go(tab) }, Modifier.fillMaxWidth())
            }
        } else {
            BoxWithConstraints {
                val narrow = maxWidth < 312.dp
                Row(
                    (if (narrow) Modifier.horizontalScroll(rememberScrollState()) else Modifier.fillMaxWidth())
                        .selectableGroup().padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (tab in PetDestination.entries) {
                        DockEntry(tab, current == tab, { go(tab) },
                            if (narrow) Modifier.width(66.dp) else Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DockEntry(tab: PetDestination, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val palette = MaterialTheme.colorScheme
    val tone = if (selected) palette.onPrimaryContainer else palette.onSurfaceVariant
    Column(
        modifier.heightIn(min = 54.dp).clip(RoundedCornerShape(18.dp))
            .background(if (selected) palette.primaryContainer else Color.Transparent)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        DockGlyph(tab, tone)
        Text(tab.label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
            color = tone, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DockGlyph(tab: PetDestination, color: Color) {
    val cutout = MaterialTheme.colorScheme.surface
    Canvas(Modifier.size(22.dp)) {
        val s = size.minDimension / 24f
        fun point(x: Float, y: Float) = Offset(x * s, y * s)
        fun tile(x: Float, y: Float, w: Float, h: Float, radius: Float = 2f) {
            drawRoundRect(color, point(x, y), Size(w * s, h * s), CornerRadius(radius * s))
        }
        fun polygon(vararg points: Pair<Float, Float>) = Path().apply {
            moveTo(points.first().first * s, points.first().second * s)
            for ((x, y) in points.drop(1)) lineTo(x * s, y * s)
            close()
        }
        when (tab) {
            PetDestination.HOME -> {
                drawPath(polygon(2f to 11f, 11f to 3f, 13f to 3f, 22f to 11f, 20f to 13f,
                    19f to 13f, 19f to 21f, 14f to 21f, 14f to 16f, 10f to 16f, 10f to 21f,
                    5f to 21f, 5f to 13f, 4f to 13f), color)
            }
            PetDestination.CUSTOMIZE -> {
                drawPath(polygon(12f to 2f, 14.7f to 8.4f, 21f to 11f, 14.7f to 13.6f, 12f to 20f,
                    9.3f to 13.6f, 3f to 11f, 9.3f to 8.4f), color)
                drawCircle(color, 1.65f * s, point(20f, 18.5f))
                drawCircle(color, 1.1f * s, point(5.4f, 5.8f))
            }
            PetDestination.ACTIVITIES -> {
                tile(3f, 13f, 4.5f, 7f)
                tile(9.75f, 5f, 4.5f, 15f)
                tile(16.5f, 9f, 4.5f, 11f)
            }
            PetDestination.LIBRARY -> {
                tile(3f, 5f, 4.5f, 15f, 1.6f)
                tile(9f, 4f, 4.5f, 16f, 1.6f)
                drawPath(polygon(15.3f to 6f, 19.6f to 5f, 22.7f to 19f, 18.4f to 20f), color)
            }
            PetDestination.SETTINGS -> {
                tile(4f, 5f, 16f, 2.7f, 1.3f)
                tile(4f, 11f, 16f, 2.7f, 1.3f)
                tile(4f, 17f, 16f, 2.7f, 1.3f)
                for ((x, y) in listOf(9f to 6.35f, 15.4f to 12.35f, 10.5f to 18.35f)) {
                    drawCircle(color, 2.85f * s, point(x, y))
                    drawCircle(cutout, .75f * s, point(x, y))
                }
            }
        }
    }
}
