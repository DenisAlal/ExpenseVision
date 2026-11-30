package com.denalal.expensevision.core.ocr.crop

import android.graphics.Bitmap
import android.util.Log
import androidx.core.graphics.createBitmap
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.geometry.Geometry
import org.opencv.imgproc.Imgproc
import kotlin.math.max
import kotlin.math.sqrt

class PerspectiveCropper : ReceiptCropper {
    init {
        runCatching { OpenCVLoader.initLocal() }
            .onFailure { Log.w("PerspectiveCropper", "OpenCV init failed", it) }
    }

    override fun crop(bitmap: Bitmap, quad: CropQuad): Bitmap {
        val src = Mat()
        Utils.bitmapToMat(bitmap, src)

        val tl = quad.topLeft
        val tr = quad.topRight
        val br = quad.bottomRight
        val bl = quad.bottomLeft

        val width = max(
            dist(tl.x, tl.y, tr.x, tr.y),
            dist(bl.x, bl.y, br.x, br.y),
        ).toInt().coerceAtLeast(1)
        val height = max(
            dist(tl.x, tl.y, bl.x, bl.y),
            dist(tr.x, tr.y, br.x, br.y),
        ).toInt().coerceAtLeast(1)

        val srcQuad = MatOfPoint2f(
            Point(tl.x.toDouble(), tl.y.toDouble()),
            Point(tr.x.toDouble(), tr.y.toDouble()),
            Point(br.x.toDouble(), br.y.toDouble()),
            Point(bl.x.toDouble(), bl.y.toDouble()),
        )
        val dstQuad = MatOfPoint2f(
            Point(0.0, 0.0),
            Point(width - 1.0, 0.0),
            Point(width - 1.0, height - 1.0),
            Point(0.0, height - 1.0),
        )
        val transform = Geometry.getPerspectiveTransform(srcQuad, dstQuad)
        val out = Mat()
        Imgproc.warpPerspective(
            src, out, transform,
            Size(width.toDouble(), height.toDouble()),
            Imgproc.INTER_CUBIC, Core.BORDER_REPLICATE,
        )

        val result = createBitmap(out.cols(), out.rows())
        Utils.matToBitmap(out, result)
        return result
    }

    private fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Double =
        sqrt(((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2)).toDouble())
}