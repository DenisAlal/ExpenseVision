package com.denalal.expensevision.core.ocr.crop

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import android.content.Context
import android.graphics.Bitmap
import android.graphics.PointF
import android.util.Log
import com.denalal.expensevision.core.ocr.substractMeanNormalize
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.geometry.Geometry
import org.opencv.imgproc.Imgproc
import java.util.Collections
import kotlin.math.abs

class U2NetQuadDetector(
    context: Context,
    private val config: CropConfig = CropConfig(),
) : ReceiptQuadDetector {

    private val assets = context.applicationContext.assets
    private val ortEnv: OrtEnvironment by lazy { OrtEnvironment.getEnvironment() }
    private val session: OrtSession by lazy {
        ortEnv.createSession(assets.open(MODEL_NAME).readBytes())
    }

    init {
        runCatching { OpenCVLoader.initLocal() }
            .onFailure { Log.w(TAG, "OpenCV init failed", it) }
    }

    override fun suggest(bitmap: Bitmap): CropQuad? = runCatching {
        detect(bitmap)
    }.onFailure {
        Log.w(TAG, "detect failed", it)
    }.getOrNull()

    private fun detect(bitmap: Bitmap): CropQuad? {
        val size = config.u2netInputSize

        val rgba = Mat()
        Utils.bitmapToMat(bitmap, rgba)
        val rgb = Mat()
        Imgproc.cvtColor(rgba, rgb, Imgproc.COLOR_RGBA2RGB)
        val resized = Mat()
        Imgproc.resize(
            rgb, resized,
            Size(size.toDouble(), size.toDouble()), 0.0, 0.0, Imgproc.INTER_AREA,
        )

        val inputBuffer = substractMeanNormalize(resized, MEAN, NORM)
        val inputShape = longArrayOf(1, 3, size.toLong(), size.toLong())

        val (h, w, raw) = OnnxTensor.createTensor(ortEnv, inputBuffer, inputShape).use { input ->
            session.run(Collections.singletonMap(session.inputNames.first(), input)).use { output ->
                val tensor = output.get(0) as OnnxTensor
                val info = tensor.info as TensorInfo
                val shape = info.shape
                val oh = shape[shape.size - 2].toInt()
                val ow = shape[shape.size - 1].toInt()
                val total = tensor.floatBuffer.remaining()
                val all = FloatArray(total)
                tensor.floatBuffer.get(all)
                val data = if (total == oh * ow) all else all.copyOfRange(total - oh * ow, total)
                Triple(oh, ow, data)
            }
        }

        var min = Float.MAX_VALUE
        var max = -Float.MAX_VALUE
        for (v in raw) { if (v < min) min = v; if (v > max) max = v }
        val k = if (max - min < 1e-6f) 1f else 255f / (max - min)
        val bytes = ByteArray(raw.size) {
            ((raw[it] - min) * k).toInt().coerceIn(0, 255).toByte()
        }

        val mask = Mat(h, w, CvType.CV_8UC1)
        mask.put(0, 0, bytes)

        val bin = Mat()
        Imgproc.threshold(mask, bin, 127.0, 255.0, Imgproc.THRESH_BINARY)
        val kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(5.0, 5.0))
        Imgproc.morphologyEx(bin, bin, Imgproc.MORPH_CLOSE, kernel)

        val contours = mutableListOf<MatOfPoint>()
        Imgproc.findContours(bin, contours, Mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)
        val best = contours.maxByOrNull { Geometry.contourArea(it) } ?: return null

        val c2f = MatOfPoint2f(*best.toArray())
        val approx = MatOfPoint2f()
        Geometry.approxPolyDP(c2f, approx, 0.02 * Geometry.arcLength(c2f, true), true)
        val quad = if (approx.total() == 4L) {
            approx.toArray()
        } else {
            Array(4) { Point() }.also { Geometry.minAreaRect(c2f).points(it) }
        }

        val sx = bitmap.width.toDouble() / w
        val sy = bitmap.height.toDouble() / h
        val pts = orderPoints(quad.map { Point(it.x * sx, it.y * sy) })

        val imageArea = bitmap.width.toDouble() * bitmap.height.toDouble()
        val ratio = polygonArea(pts) / imageArea
        Log.d(TAG, "quad area ratio=%.3f".format(ratio))
        if (ratio < config.minAreaRatio || ratio > config.maxAreaRatio) return null

        return CropQuad(
            topLeft = PointF(pts[0].x.toFloat(), pts[0].y.toFloat()),
            topRight = PointF(pts[1].x.toFloat(), pts[1].y.toFloat()),
            bottomRight = PointF(pts[2].x.toFloat(), pts[2].y.toFloat()),
            bottomLeft = PointF(pts[3].x.toFloat(), pts[3].y.toFloat()),
        )
    }

    private fun orderPoints(p: List<Point>): List<Point> {
        val bySum = p.sortedBy { it.x + it.y }
        val byDiff = p.sortedBy { it.y - it.x }
        return listOf(bySum.first(), byDiff.first(), bySum.last(), byDiff.last())
    }

    private fun polygonArea(p: List<Point>): Double {
        var a = 0.0
        for (i in p.indices) {
            val j = (i + 1) % p.size
            a += p[i].x * p[j].y - p[j].x * p[i].y
        }
        return abs(a) / 2.0
    }

    companion object {
        private const val TAG = "U2NetQuadDetector"
        private const val MODEL_NAME = "u2netp.onnx"
        private val MEAN = floatArrayOf(0.485f * 255f, 0.456f * 255f, 0.406f * 255f)
        private val NORM = floatArrayOf(
            1.0f / 0.229f / 255.0f,
            1.0f / 0.224f / 255.0f,
            1.0f / 0.225f / 255.0f,
        )
    }
}