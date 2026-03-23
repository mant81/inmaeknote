package com.sschoi.inmaeknote.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.sschoi.inmaeknote.data.model.BusinessCard
import com.sschoi.inmaeknote.util.OcrProcessor
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onCaptureCard: (BusinessCard) -> Unit,
    onCaptureEvent: (Map<String, String>) -> Unit,
    mode: String = "card"
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val ocrProcessor = remember { OcrProcessor() }

    var isProcessing by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture
                        )
                    } catch (e: Exception) {
                        Log.e("CameraScreen", "Camera binding failed", e)
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay with Hole (Scanning Area)
        CameraOverlay(mode = mode)

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            
            Text(
                text = if (mode == "card") "명함 스캔" else "문서 스캔",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            // Placeholder for balance
            Spacer(modifier = Modifier.size(44.dp))
        }

        // Bottom Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("정보를 분석 중입니다...", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    text = if (mode == "card") "가이드 라인에 맞춰 명함을 놓아주세요" else "문서를 사각형 안에 맞춰주세요",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                // Modern Shutter Button
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .border(4.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            isProcessing = true
                            captureImage(context, imageCapture, cameraExecutor) { bitmap ->
                                ocrProcessor.extractText(bitmap) { results ->
                                    val imagePath = saveBitmapToLocal(context, bitmap)
                                    if (mode == "card") {
                                        val card = BusinessCard(
                                            name = results["name"] ?: "이름 없음",
                                            company = results["company"],
                                            phoneNumber = results["phone"],
                                            email = results["email"],
                                            imagePath = imagePath
                                        )
                                        onCaptureCard(card)
                                    } else {
                                        val eventData = results.toMutableMap()
                                        eventData["imagePath"] = imagePath
                                        onCaptureEvent(eventData)
                                    }
                                    isProcessing = false
                                }
                            }
                        }
                )
            }
        }
    }
}

@Composable
fun CameraOverlay(mode: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val boxWidth = canvasWidth * 0.85f
        val boxHeight = if (mode == "card") boxWidth * 0.6f else boxWidth * 1.2f
        
        val left = (canvasWidth - boxWidth) / 2
        val top = (canvasHeight - boxHeight) / 2
        val rect = Rect(Offset(left, top), Size(boxWidth, boxHeight))

        // Draw the dark background with a transparent hole
        val path = Path().apply {
            addRect(Rect(Offset.Zero, size))
            addRoundRect(RoundRect(rect, CornerRadius(24f, 24f)))
        }
        
        clipPath(path, clipOp = ClipOp.Intersect) {
            drawRect(color = Color.Black.copy(alpha = 0.7f))
        }

        // Animated border for scanning effect
        drawRoundRect(
            color = Color.White.copy(alpha = alpha),
            topLeft = Offset(left, top),
            size = Size(boxWidth, boxHeight),
            cornerRadius = CornerRadius(24f, 24f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )
        
        // Corner Accents
        val lineLen = 30.dp.toPx()
        val strokeWidth = 4.dp.toPx()
        val color = Color.White

        // Top Left
        drawLine(color, Offset(left, top + lineLen), Offset(left, top), strokeWidth)
        drawLine(color, Offset(left, top), Offset(left + lineLen, top), strokeWidth)
        
        // Top Right
        drawLine(color, Offset(left + boxWidth - lineLen, top), Offset(left + boxWidth, top), strokeWidth)
        drawLine(color, Offset(left + boxWidth, top), Offset(left + boxWidth, top + lineLen), strokeWidth)
        
        // Bottom Left
        drawLine(color, Offset(left, top + boxHeight - lineLen), Offset(left, top + boxHeight), strokeWidth)
        drawLine(color, Offset(left, top + boxHeight), Offset(left + lineLen, top + boxHeight), strokeWidth)
        
        // Bottom Right
        drawLine(color, Offset(left + boxWidth - lineLen, top + boxHeight), Offset(left + boxWidth, top + boxHeight), strokeWidth)
        drawLine(color, Offset(left + boxWidth, top + boxHeight), Offset(left + boxWidth, top + boxHeight - lineLen), strokeWidth)
    }
}

private fun captureImage(
    context: Context,
    imageCapture: ImageCapture,
    executor: ExecutorService,
    onCaptured: (Bitmap) -> Unit
) {
    imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            val buffer = image.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            image.close()
            onCaptured(bitmap)
        }

        override fun onError(exception: ImageCaptureException) {
            Log.e("CameraScreen", "Capture failed", exception)
        }
    })
}

private fun saveBitmapToLocal(context: Context, bitmap: Bitmap): String {
    val filename = "scan_${System.currentTimeMillis()}.jpg"
    val file = File(context.filesDir, filename)
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }
    return file.absolutePath
}
