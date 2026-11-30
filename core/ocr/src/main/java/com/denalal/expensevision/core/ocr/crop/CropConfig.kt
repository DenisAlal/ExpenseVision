package com.denalal.expensevision.core.ocr.crop

data class CropConfig(
    val minAreaRatio: Double = 0.05,
    val maxAreaRatio: Double = 0.97,
    val u2netInputSize: Int = 320,
)