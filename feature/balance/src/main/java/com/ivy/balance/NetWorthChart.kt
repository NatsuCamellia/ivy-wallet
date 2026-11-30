package com.ivy.balance

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.floor
import kotlin.math.roundToInt

private val HorizontalPadding = 24.dp
private val TopPadding = 24.dp
private val BottomPadding = 16.dp
private const val ValuePadding = 0.1f
private const val AreaAlpha = 0.12f
private const val HaloAlpha = 0.18f
private const val CursorAlpha = 0.6f

/** Where a line with no change sits, normalized. */
private const val FlatLineLevel = 0.5f
private val GridLines = listOf(0.15f, 0.5f, 0.85f)

/**
 * An area chart of [values] (oldest first). Long-press and drag to scrub: [onScrub] receives the
 * index under the finger, then null on release. A new [values] list morphs from the old line.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun NetWorthChart(
    values: ImmutableList<Double>,
    scrubIndex: Int?,
    onScrub: (Int?) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val haptics = LocalHapticFeedback.current
    val currentOnScrub by rememberUpdatedState(onScrub)

    val target = remember(values) { normalize(values) }
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (target != to) {
            from = blend(from, to, progress.value)
            to = target
            progress.snapTo(0f)
            progress.animateTo(1f, spatial)
        }
    }

    val lastIndex = values.lastIndex.coerceAtLeast(0)
    val cursor = remember(values.size) { Animatable(lastIndex.toFloat()) }
    LaunchedEffect(scrubIndex, values.size) {
        if (scrubIndex != null) {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            cursor.snapTo(scrubIndex.toFloat())
        } else {
            cursor.animateTo(lastIndex.toFloat(), spatial)
        }
    }

    Canvas(
        modifier = modifier
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(values.size) {
                val padX = HorizontalPadding.toPx()
                fun indexAt(x: Float): Int = if (values.size < 2) {
                    0
                } else {
                    ((x - padX) / (size.width - 2 * padX) * values.lastIndex).roundToInt()
                        .coerceIn(0, values.lastIndex)
                }
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentOnScrub(indexAt(it.x))
                    },
                    onDrag = { change, _ -> currentOnScrub(indexAt(change.position.x)) },
                    onDragEnd = { currentOnScrub(null) },
                    onDragCancel = { currentOnScrub(null) },
                )
            }
    ) {
        val ys = blend(from, to, progress.value)
        if (ys.isEmpty()) return@Canvas
        val geometry = ChartGeometry(this, ys.size)
        val gridEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        GridLines.forEach { k ->
            val y = geometry.top + geometry.height * k
            drawLine(
                color = colors.outlineVariant,
                start = Offset(geometry.left, y),
                end = Offset(geometry.right, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = gridEffect,
            )
        }

        // A single point is drawn as a flat line ending at it.
        val linePoints = ys.mapIndexed { i, v -> geometry.point(i, v) }.let {
            if (it.size == 1) listOf(Offset(geometry.left, it[0].y), it[0]) else it
        }
        val line = Path().apply {
            linePoints.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        }
        val area = Path().apply {
            moveTo(linePoints.first().x, size.height)
            linePoints.forEach { lineTo(it.x, it.y) }
            lineTo(linePoints.last().x, size.height)
            close()
        }
        drawPath(area, color = colors.primary.copy(alpha = AreaAlpha))
        drawPath(
            line,
            color = colors.primary,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val c = cursor.value.coerceIn(0f, ys.lastIndex.toFloat())
        val i0 = floor(c).toInt()
        val i1 = (i0 + 1).coerceAtMost(ys.lastIndex)
        val p0 = geometry.point(i0, ys[i0])
        val p1 = geometry.point(i1, ys[i1])
        val dot = Offset(lerp(p0.x, p1.x, c - i0), lerp(p0.y, p1.y, c - i0))
        if (scrubIndex != null) {
            drawLine(
                color = colors.onSurface.copy(alpha = CursorAlpha),
                start = Offset(dot.x, geometry.top / 2),
                end = Offset(dot.x, size.height),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        drawCircle(colors.primary.copy(alpha = HaloAlpha), radius = 14.dp.toPx(), center = dot)
        drawCircle(colors.surface, radius = 10.dp.toPx(), center = dot)
        drawCircle(colors.primary, radius = 7.dp.toPx(), center = dot)
    }
}

private class ChartGeometry(scope: DrawScope, private val count: Int) {
    val left = with(scope) { HorizontalPadding.toPx() }
    val right = scope.size.width - left
    val top = with(scope) { TopPadding.toPx() }
    val height = scope.size.height - top - with(scope) { BottomPadding.toPx() }

    /** [value] is normalized to 0..1. A single point sits at the right edge. */
    fun point(index: Int, value: Float): Offset {
        val x = if (count < 2) right else left + index * (right - left) / (count - 1)
        val y = top + (1f - (ValuePadding + (1f - ValuePadding - ValuePadding) * value)) * height
        return Offset(x, y)
    }
}

private fun normalize(values: List<Double>): List<Float> {
    val lo = values.minOrNull() ?: return emptyList()
    val hi = values.max()
    val span = hi - lo
    return values.map { if (span == 0.0) FlatLineLevel else ((it - lo) / span).toFloat() }
}

/** [from] resampled to [to]'s length, then interpolated toward [to] by [fraction]. */
private fun blend(from: List<Float>, to: List<Float>, fraction: Float): List<Float> {
    if (from.isEmpty() || fraction >= 1f) return to
    return to.mapIndexed { i, target ->
        val pos = if (to.size < 2) 0f else i * (from.lastIndex).toFloat() / to.lastIndex
        val j = floor(pos).toInt()
        val k = (j + 1).coerceAtMost(from.lastIndex)
        lerp(lerp(from[j], from[k], pos - j), target, fraction)
    }
}
