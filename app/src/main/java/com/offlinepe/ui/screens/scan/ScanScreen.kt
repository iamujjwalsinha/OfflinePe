package com.offlinepe.ui.screens.scan

import android.Manifest
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.offlinepe.ui.components.AppButtonGhost
import com.offlinepe.ui.components.AppButtonPrimary
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanScreen(
    onBack: () -> Unit,
    onPaymentDataReady: (upiId: String, merchantName: String, amount: String?) -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val scannedData by viewModel.scannedData.collectAsState()
    val upiIdInput by viewModel.upiIdInput.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    LaunchedEffect(cameraPermissionState.status) {
        viewModel.checkCameraPermission(context)
    }

    LaunchedEffect(Unit) {
        viewModel.invalidQrEvents.collect {
            snackbarHostState.showSnackbar("Not a valid UPI QR code")
        }
    }

    val cameraGranted = cameraPermissionState.status.isGranted

    LaunchedEffect(scannedData) {
        scannedData?.let { data ->
            onPaymentDataReady(data.upiId, data.merchantName, data.amount?.toString())
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanLine"
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = AppColors.Black
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Black)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "←",
                style = AppType.H2,
                modifier = Modifier.clickable { onBack() }
            )
            Text(text = "Scan QR", style = AppType.H2)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 108×108 scanner viewfinder with corner brackets
        Box(
            modifier = Modifier
                .size(108.dp)
                .align(Alignment.CenterHorizontally)
                .background(AppColors.Scanner, RoundedCornerShape(2.dp))
                .drawBehind {
                    val sw = 1.5.dp.toPx()
                    val cl = 16.dp.toPx()
                    val w = size.width; val h = size.height
                    val white = Color.White
                    drawLine(white, Offset(0f, 0f), Offset(cl, 0f), sw)
                    drawLine(white, Offset(0f, 0f), Offset(0f, cl), sw)
                    drawLine(white, Offset(w - cl, 0f), Offset(w, 0f), sw)
                    drawLine(white, Offset(w, 0f), Offset(w, cl), sw)
                    drawLine(white, Offset(0f, h - cl), Offset(0f, h), sw)
                    drawLine(white, Offset(0f, h), Offset(cl, h), sw)
                    drawLine(white, Offset(w, h - cl), Offset(w, h), sw)
                    drawLine(white, Offset(w - cl, h), Offset(w, h), sw)
                }
        ) {
            if (cameraGranted) {
                // Live CameraX + ML Kit QR scanning
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        val executor = Executors.newSingleThreadExecutor()

                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val barcodeScanner = BarcodeScanning.getClient()
                            val imageAnalysis = ImageAnalysis.Builder()
                                .setTargetResolution(Size(640, 480))
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build().also { analysis ->
                                    analysis.setAnalyzer(executor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val image = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees
                                            )
                                            barcodeScanner.process(image)
                                                .addOnSuccessListener { barcodes ->
                                                    barcodes.firstOrNull {
                                                        it.format == Barcode.FORMAT_QR_CODE
                                                    }?.rawValue?.let { raw ->
                                                        viewModel.onQrScanned(raw)
                                                    }
                                                }
                                                .addOnCompleteListener { imageProxy.close() }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                }
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageAnalysis
                                )
                            } catch (e: Exception) { e.printStackTrace() }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Camera\nPermission\nRequired",
                        style = AppType.Dim,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Animated blue scan line overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .offset(y = (scanLineY * 108).dp)
                    .background(AppColors.Blue)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Point at merchant QR code",
            style = AppType.Dim,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(20.dp))
        Divider(color = AppColors.Surface3, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Or type UPI ID", style = AppType.Dim)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = upiIdInput,
            onValueChange = { viewModel.updateUpiIdInput(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "name@bank",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = AppColors.Dim2
                )
            },
            shape = RoundedCornerShape(5.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = AppColors.Surface,
                focusedContainerColor = AppColors.Surface,
                unfocusedBorderColor = AppColors.Surface3,
                focusedBorderColor = AppColors.Border2,
                cursorColor = AppColors.White,
                focusedTextColor = AppColors.White,
                unfocusedTextColor = AppColors.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        AppButtonGhost(
            text = "Paste from clipboard",
            onClick = {
                clipboardManager.getText()?.text?.let { viewModel.updateUpiIdInput(it) }
            }
        )

        if (upiIdInput.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            AppButtonPrimary(
                text = "Continue",
                onClick = {
                    viewModel.submitManualUpiId()?.let { data ->
                        onPaymentDataReady(data.upiId, data.merchantName, data.amount?.toString())
                    }
                },
                enabled = upiIdInput.contains("@")
            )
        }
        }
    }
}
