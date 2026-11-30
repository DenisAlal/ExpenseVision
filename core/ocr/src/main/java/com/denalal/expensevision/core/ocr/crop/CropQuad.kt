package com.denalal.expensevision.core.ocr.crop

import android.graphics.PointF

data class CropQuad(
    val topLeft: PointF,
    val topRight: PointF,
    val bottomRight: PointF,
    val bottomLeft: PointF,
) {
    fun points(): List<PointF> = listOf(topLeft, topRight, bottomRight, bottomLeft)
}

fun defaultQuad(width: Int, height: Int, inset: Float = 0.05f): CropQuad {
    val dx = width * inset
    val dy = height * inset
    return CropQuad(
        topLeft = PointF(dx, dy),
        topRight = PointF(width - dx, dy),
        bottomRight = PointF(width - dx, height - dy),
        bottomLeft = PointF(dx, height - dy),
    )
}