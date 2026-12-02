package com.denalal.expensevision.feature.scan.component

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.denalal.expensevision.feature.scan.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


@Composable
fun CameraCapture(onCaptured: (Bitmap) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build()
    }
    val executor = remember { ContextCompat.getMainExecutor(context) }
    val providerState = remember { mutableStateOf<ProcessCameraProvider?>(null) }

    LaunchedEffect(lifecycleOwner) {
        val p =
            withContext(Dispatchers.IO) { ProcessCameraProvider.getInstance(context).get() }
        providerState.value = p
        val preview =
            Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
        providerState.value?.unbindAll()
        providerState.value?.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            imageCapture
        )
    }

    DisposableEffect(Unit) {
        onDispose { providerState.value?.unbindAll() }
    }
    Box(Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        Button(
            onClick = {
                imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        val bmp = image.toBitmap()
                        val deg = image.imageInfo.rotationDegrees.toFloat()
                        image.close()
                        onCaptured(rotate(bmp, deg))
                    }

                    override fun onError(exc: ImageCaptureException) {
                        Log.e("CAMERA ERROR", exc.toString())
                    }
                })
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp),
        ) { Text(stringResource(R.string.scan_take_photo)) }
    }
}

private fun rotate(bmp: Bitmap, deg: Float): Bitmap =
    if (deg == 0f) bmp else Bitmap.createBitmap(
        bmp, 0, 0, bmp.width, bmp.height,
        Matrix().apply { postRotate(deg) }, true
    )