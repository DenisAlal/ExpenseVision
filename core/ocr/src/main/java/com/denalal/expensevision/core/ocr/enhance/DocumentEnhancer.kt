package com.denalal.expensevision.core.ocr.enhance

import android.graphics.Bitmap
import androidx.core.graphics.createBitmap
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.min

class DocumentEnhancer {
    init {
        runCatching { OpenCVLoader.initLocal() }
    }

    /**
     * @param binarize true — чистый ч/б «как скан»; false — серое с выбеленной бумагой (для OCR).
     */
    fun enhance(bitmap: Bitmap, binarize: Boolean = true): Bitmap {
        val rgba = Mat()
        Utils.bitmapToMat(bitmap, rgba)
        val gray = Mat()
        Imgproc.cvtColor(rgba, gray, Imgproc.COLOR_RGBA2GRAY)

        val k = oddKernel(min(gray.cols(), gray.rows()) / 12, 15, 101)
        val background = Mat()
        Imgproc.blur(gray, background, Size(k.toDouble(), k.toDouble()))
        Core.max(background, Scalar(1.0), background)   // защита от деления на 0

        val flattened = Mat()
        Core.divide(gray, background, flattened, 255.0)

        val clahe = Imgproc.createCLAHE(2.0, Size(8.0, 8.0))
        val contrasted = Mat()
        clahe.apply(flattened, contrasted)

        val blurred = Mat()
        Imgproc.GaussianBlur(contrasted, blurred, Size(0.0, 0.0), 2.0)
        val sharpened = Mat()
        Core.addWeighted(contrasted, 1.5, blurred, -0.5, 0.0, sharpened)

        val result = if (binarize) {
            val bw = Mat()
            Imgproc.threshold(sharpened, bw, 0.0, 255.0, Imgproc.THRESH_BINARY + Imgproc.THRESH_OTSU)
            bw
        } else {
            sharpened
        }

        val outRgba = Mat()
        Imgproc.cvtColor(result, outRgba, Imgproc.COLOR_GRAY2RGBA)
        val out = createBitmap(outRgba.cols(), outRgba.rows())
        Utils.matToBitmap(outRgba, out)
        return out
    }

    private fun oddKernel(value: Int, minK: Int, maxK: Int): Int {
        var k = value.coerceIn(minK, maxK)
        if (k % 2 == 0) k++
        return k
    }

}