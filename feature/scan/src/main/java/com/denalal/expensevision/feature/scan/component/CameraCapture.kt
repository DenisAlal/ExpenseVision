package com.denalal.expensevision.feature.scan.component

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.ZoomState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt
import com.denalal.expensevision.feature.scan.R
enum class CameraFlashMode(val cameraXMode: Int) {
    OFF(ImageCapture.FLASH_MODE_OFF),
    AUTO(ImageCapture.FLASH_MODE_AUTO),
    ON(ImageCapture.FLASH_MODE_ON);

    fun next(): CameraFlashMode = when (this) {
        OFF -> AUTO
        AUTO -> ON
        ON -> OFF
    }
}

@Composable
fun CameraCapture(onCaptured: (Bitmap) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }
    val executor = remember { ContextCompat.getMainExecutor(context) }

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableStateOf(CameraFlashMode.OFF) }

    var currentZoom by remember { mutableFloatStateOf(1f) }
    var minZoom by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(4f) }
    val latestZoom by rememberUpdatedState(currentZoom)

    LaunchedEffect(flashMode) {
        imageCapture.flashMode = flashMode.cameraXMode
    }

    LaunchedEffect(lifecycleOwner, lensFacing) {
        val provider = cameraProvider ?: withContext(Dispatchers.IO) {
            ProcessCameraProvider.getInstance(context).get()
        }.also { cameraProvider = it }

        val preview = Preview.Builder().build().also {
            it.surfaceProvider = previewView.surfaceProvider
        }
        val selector = CameraSelector.Builder()
            .requireLensFacing(lensFacing)
            .build()

        try {
            provider.unbindAll()
            camera = provider.bindToLifecycle(
                lifecycleOwner,
                selector,
                preview,
                imageCapture
            )
        } catch (e: Exception) {
            Log.e("CAMERA_BIND", "Error camera bind", e)
        }
    }

    DisposableEffect(camera, lifecycleOwner) {
        val zoomLiveData = camera?.cameraInfo?.zoomState
        val observer = Observer<ZoomState> { state ->
            currentZoom = state.zoomRatio
            minZoom = state.minZoomRatio
            maxZoom = state.maxZoomRatio
        }
        zoomLiveData?.observe(lifecycleOwner, observer)
        onDispose {
            zoomLiveData?.removeObserver(observer)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraProvider?.unbindAll()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(camera, minZoom, maxZoom) {
                detectTransformGestures { _, _, zoomChange, _ ->
                    val newZoom = (latestZoom * zoomChange).coerceIn(minZoom, maxZoom)
                    camera?.cameraControl?.setZoomRatio(newZoom)
                }
            }
    ) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ZoomPresetsPill(
                currentZoom = currentZoom,
                minZoom = minZoom,
                maxZoom = maxZoom,
                onSelectZoom = { targetZoom ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    camera?.cameraControl?.setZoomRatio(targetZoom)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = stringResource(R.string.scan_camera_rotate),
                        tint = Color.White
                    )
                }

                ShutterButton(
                    onClick = {
                        imageCapture.takePicture(
                            executor,
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bmp = image.toBitmap()
                                    val deg = image.imageInfo.rotationDegrees.toFloat()
                                    val isFront = lensFacing == CameraSelector.LENS_FACING_FRONT
                                    image.close()
                                    onCaptured(rotateAndMirror(bmp, deg, isFront))
                                }

                                override fun onError(exc: ImageCaptureException) {
                                    Log.e("CAMERA ERROR", exc.toString())
                                }
                            })
                    }
                )

                val hasFlash = camera?.cameraInfo?.hasFlashUnit() == true
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        flashMode = flashMode.next()
                    },
                    enabled = hasFlash,
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                ) {
                    val (icon, tint) = when (flashMode) {
                        CameraFlashMode.OFF -> Icons.Rounded.FlashOff to Color.White
                        CameraFlashMode.AUTO -> Icons.Rounded.FlashAuto to Color.Yellow
                        CameraFlashMode.ON -> Icons.Rounded.FlashOn to Color.Yellow
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(R.string.scan_flashlight_mode),
                        tint = if (hasFlash) tint else Color.White.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomPresetsPill(
    currentZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onSelectZoom: (Float) -> Unit,
) {
    val presets = remember(minZoom, maxZoom) {
        buildList {
            if (minZoom < 0.9f) add(minZoom)
            add(1f)
            if (maxZoom >= 2f) add(2f)
            if (maxZoom >= 3f) add(3f)
            if (size == 1) add(2f)
        }
    }

    val activePreset = presets.minByOrNull { abs(it - currentZoom) } ?: 1f

    Row(
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        presets.forEach { preset ->
            val isSelected = preset == activePreset
            val isSupported = preset <= maxZoom || preset == 1f
            val displayValue = if (isSelected) currentZoom else preset
            val label = if (displayValue < 1f) {
                ".${(displayValue * 10).roundToInt()}x"
            } else {
                "${"%.1f".format(displayValue).removeSuffix(".0")}x"
            }
            Box(
                modifier = Modifier
                    .size(if (isSelected) 38.dp else 34.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White else Color.Transparent)
                    .clickable(enabled = isSupported) {
                        onSelectZoom(preset)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = when {
                        isSelected -> Color.Black
                        isSupported -> Color.White
                        else -> Color.White.copy(alpha = 0.35f)
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

private fun rotateAndMirror(bmp: Bitmap, deg: Float, isFront: Boolean): Bitmap {
    if (deg == 0f && !isFront) return bmp
    val matrix = Matrix().apply {
        if (deg != 0f) postRotate(deg)
        if (isFront) postScale(-1f, 1f, bmp.width / 2f, bmp.height / 2f)
    }
    return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
}