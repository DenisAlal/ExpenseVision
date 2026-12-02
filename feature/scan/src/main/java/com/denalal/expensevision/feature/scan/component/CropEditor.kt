package com.denalal.expensevision.feature.scan.component

import android.graphics.Bitmap
import android.graphics.PointF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.denalal.expensevision.core.ocr.crop.CropQuad
import com.denalal.expensevision.feature.scan.R
import kotlin.math.min

private val ACCENT = Color(0xFF4CAF50)

@Composable
fun CropEditor(
    source: Bitmap,
    initialQuad: CropQuad,
    onConfirm: (CropQuad) -> Unit,
    onRotate: () -> Unit,
    onRetake: () -> Unit,
) {
    val imageBitmap = remember(source) { source.asImageBitmap() }
    var quad by remember(source) {
        mutableStateOf(initialQuad.points().map { Offset(it.x, it.y) })
    }
    var activeCorner by remember { mutableStateOf(-1) }

    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val canvasW = constraints.maxWidth.toFloat()
        val canvasH = constraints.maxHeight.toFloat()
        val fit = fitRect(canvasW, canvasH, source.width, source.height)
        val scale = if (source.width > 0) fit.width / source.width else 1f

        fun toScreen(p: Offset) = Offset(fit.left + p.x * scale, fit.top + p.y * scale)
        fun toBitmap(p: Offset) = Offset(
            ((p.x - fit.left) / scale).coerceIn(0f, source.width - 1f),
            ((p.y - fit.top) / scale).coerceIn(0f, source.height - 1f),
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(source) {
                    detectDragGestures(
                        onDragStart = { pos ->
                            activeCorner = nearestCorner(pos, quad.map { toScreen(it) }, 48f * density)
                        },
                        onDrag = { change, drag ->
                            change.consume()
                            val idx = activeCorner
                            if (idx in quad.indices) {
                                val moved = toBitmap(toScreen(quad[idx]) + drag)
                                quad = quad.toMutableList().also { it[idx] = moved }
                            }
                        },
                        onDragEnd = { activeCorner = -1 },
                        onDragCancel = { activeCorner = -1 },
                    )
                },
        ) {
            drawImage(
                image = imageBitmap,
                dstOffset = IntOffset(fit.left.toInt(), fit.top.toInt()),
                dstSize = IntSize(fit.width.toInt(), fit.height.toInt()),
            )

            val pts = quad.map { toScreen(it) }

            val outer = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(0f, 0f, size.width, size.height))
                moveTo(pts[0].x, pts[0].y)
                lineTo(pts[1].x, pts[1].y)
                lineTo(pts[2].x, pts[2].y)
                lineTo(pts[3].x, pts[3].y)
                close()
            }
            drawPath(outer, color = Color.Black.copy(alpha = 0.55f))

            val outline = Path().apply {
                moveTo(pts[0].x, pts[0].y)
                lineTo(pts[1].x, pts[1].y)
                lineTo(pts[2].x, pts[2].y)
                lineTo(pts[3].x, pts[3].y)
                close()
            }
            drawPath(outline, color = ACCENT, style = Stroke(width = 2.dp.toPx()))

            pts.forEach { p ->
                drawCircle(Color.White, radius = 10.dp.toPx(), center = p)
                drawCircle(ACCENT, radius = 10.dp.toPx(), center = p, style = Stroke(width = 2.dp.toPx()))
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = onRotate, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.scan_crop_rotate))
            }
            OutlinedButton(onClick = onRetake, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.scan_crop_retake))
            }
            Button(onClick = { onConfirm(quad.toCropQuad()) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.scan_crop_done))
            }
        }
    }
}

private fun fitRect(canvasW: Float, canvasH: Float, imgW: Int, imgH: Int): Rect {
    if (imgW <= 0 || imgH <= 0) return Rect(0f, 0f, canvasW, canvasH)
    val s = min(canvasW / imgW, canvasH / imgH)
    val w = imgW * s
    val h = imgH * s
    val left = (canvasW - w) / 2f
    val top = (canvasH - h) / 2f
    return Rect(left, top, left + w, top + h)
}

private fun nearestCorner(pos: Offset, corners: List<Offset>, maxDist: Float): Int {
    var best = -1
    var bestDist = maxDist
    corners.forEachIndexed { i, c ->
        val d = (c - pos).getDistance()
        if (d < bestDist) { bestDist = d; best = i }
    }
    return best
}

private fun List<Offset>.toCropQuad(): CropQuad = CropQuad(
    topLeft = PointF(this[0].x, this[0].y),
    topRight = PointF(this[1].x, this[1].y),
    bottomRight = PointF(this[2].x, this[2].y),
    bottomLeft = PointF(this[3].x, this[3].y),
)