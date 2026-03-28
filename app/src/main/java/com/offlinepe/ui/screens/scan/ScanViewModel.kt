package com.offlinepe.ui.screens.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import com.offlinepe.qr.QRParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor() : ViewModel() {

    private val _upiIdInput = MutableStateFlow("")
    val upiIdInput: StateFlow<String> = _upiIdInput

    private val _scannedData = MutableStateFlow<QRParser.UpiPaymentData?>(null)
    val scannedData: StateFlow<QRParser.UpiPaymentData?> = _scannedData

    private val _hasCameraPermission = MutableStateFlow(false)
    val hasCameraPermission: StateFlow<Boolean> = _hasCameraPermission

    private val _invalidQrEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val invalidQrEvents: SharedFlow<Unit> = _invalidQrEvents

    fun checkCameraPermission(context: Context) {
        _hasCameraPermission.value = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun onQrScanned(rawValue: String) {
        if (_scannedData.value != null) return
        val parsed = QRParser.parse(rawValue)
        if (parsed == null) {
            _invalidQrEvents.tryEmit(Unit)
        } else {
            _scannedData.value = parsed
        }
    }

    fun updateUpiIdInput(value: String) {
        _upiIdInput.value = value
    }

    fun submitManualUpiId(): QRParser.UpiPaymentData? {
        val upiId = _upiIdInput.value.trim()
        if (upiId.contains("@") && upiId.length > 3) {
            return QRParser.UpiPaymentData(
                upiId = upiId,
                merchantName = upiId.substringBefore("@"),
                amount = null
            )
        }
        return null
    }
}
