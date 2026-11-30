package com.denalal.expensevision.core.ocr.crop

import android.graphics.Bitmap

interface ReceiptQuadDetector {
    fun suggest(bitmap: Bitmap): CropQuad?
}
interface ReceiptCropper {
    fun crop(bitmap: Bitmap, quad: CropQuad): Bitmap
}