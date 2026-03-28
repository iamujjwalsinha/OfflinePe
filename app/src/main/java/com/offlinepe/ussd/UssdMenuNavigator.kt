package com.offlinepe.ussd

import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import com.offlinepe.model.PaymentData
import com.offlinepe.model.PaymentState
import com.offlinepe.model.UssdScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UssdMenuNavigator(
    private val onBankConnected: (String) -> Unit = {}
) {
    companion object {
        @Volatile
        var instance: UssdMenuNavigator? = null
    }

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var timeoutJob: Job? = null
    private var noUssdDialogJob: Job? = null
    private var ussdDialogSeen: Boolean = false

    private var paymentData: PaymentData? = null
    private var detectedBank: BankFlowMap.BankFlow? = null
    private var bankFlowStep = 0
    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState

    fun startNavigation(data: PaymentData) {
        paymentData = data
        bankFlowStep = 0
        ussdDialogSeen = false
        _paymentState.value = PaymentState.Dialing
        instance = this

        noUssdDialogJob?.cancel()
        noUssdDialogJob = scope.launch {
            delay(20_000L)
            if (!ussdDialogSeen &&
                _paymentState.value !is PaymentState.Success &&
                _paymentState.value !is PaymentState.Failed
            ) {
                _paymentState.value = PaymentState.Failed("No USSD dialog detected. Check signal and try again.")
                cleanup()
            }
        }

        // 60-second timeout guard
        timeoutJob?.cancel()
        timeoutJob = scope.launch {
            delay(60_000L)
            if (_paymentState.value !is PaymentState.Success &&
                _paymentState.value !is PaymentState.Failed
            ) {
                _paymentState.value = PaymentState.Failed("Payment timed out. Please try again.")
                cleanup()
            }
        }
    }

    fun onUssdScreenDetected(text: String, root: AccessibilityNodeInfo?) {
        if (!ussdDialogSeen) {
            ussdDialogSeen = true
            noUssdDialogJob?.cancel()
            noUssdDialogJob = null
        }

        val screen = parseScreen(text)

        when (screen) {
            UssdScreen.MAIN_MENU -> {
                detectedBank = BankFlowMap.detectBank(text)
                val bankName = detectedBank!!.bankName
                onBankConnected(bankName)
                _paymentState.value = PaymentState.Connected(bankName)
                sendReply(detectedBank!!.sendMoneyPath[bankFlowStep], root)
                bankFlowStep++
            }
            UssdScreen.BANK_SUBMENU -> {
                val path = detectedBank?.sendMoneyPath ?: return
                if (bankFlowStep < path.size) {
                    sendReply(path[bankFlowStep], root)
                    bankFlowStep++
                }
            }
            UssdScreen.ENTER_UPI_ID -> {
                _paymentState.value = PaymentState.SendingPayment
                sendReply(paymentData!!.upiId, root)
            }
            UssdScreen.ENTER_AMOUNT -> {
                sendReply(paymentData!!.amount.toInt().toString(), root)
            }
            UssdScreen.ENTER_REMARK -> {
                sendReply("Pay", root)
            }
            UssdScreen.CONFIRM -> {
                sendReply("1", root)
            }
            UssdScreen.ENTER_MPIN -> {
                sendReply(paymentData!!.mpin, root)
                paymentData!!.clearMpin()     // clear from memory immediately
            }
            UssdScreen.SUCCESS -> {
                val txnId = extractTxnId(text)
                _paymentState.value = PaymentState.Success(txnId)
                cleanup()
            }
            UssdScreen.FAILED -> {
                val reason = extractFailureReason(text)
                _paymentState.value = PaymentState.Failed(reason)
                cleanup()
            }
            UssdScreen.UNKNOWN -> { /* wait for next USSD event */ }
        }
    }

    private fun sendReply(text: String, root: AccessibilityNodeInfo?) {
        if (root == null) return
        val inputNode = root.findAccessibilityNodeInfosByViewId("android:id/input")
            ?.firstOrNull()
        if (inputNode != null) {
            val args = Bundle().apply {
                putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text
                )
            }
            inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        }
        // Try Send → OK → button1 (manufacturer fallback)
        val clicked = root.findAccessibilityNodeInfosByText("Send")?.firstOrNull()
            ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            ?: root.findAccessibilityNodeInfosByText("OK")?.firstOrNull()
                ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            ?: root.findAccessibilityNodeInfosByViewId("android:id/button1")?.firstOrNull()
                ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun parseScreen(text: String): UssdScreen = when {
        // Main menu detection — English + Hindi
        text.contains("Send Money", ignoreCase = true) ||
        text.contains("पैसे भेजें", ignoreCase = true) ||
        text.contains("भेजें", ignoreCase = true) ||
        (text.contains("UPI", ignoreCase = true) && text.contains("1.")) -> UssdScreen.MAIN_MENU

        // UPI ID entry — English + Hindi
        text.contains("Enter UPI ID", ignoreCase = true) ||
        text.contains("VPA", ignoreCase = true) ||
        text.contains("यूपीआई आईडी", ignoreCase = true) ||
        text.contains("यूपीआई", ignoreCase = true) -> UssdScreen.ENTER_UPI_ID

        // Amount entry — English + Hindi
        text.contains("Enter Amount", ignoreCase = true) ||
        (text.contains("amount", ignoreCase = true) && !text.contains("UPI", ignoreCase = true)) ||
        text.contains("राशि", ignoreCase = true) ||
        text.contains("रकम", ignoreCase = true) -> UssdScreen.ENTER_AMOUNT

        // MPIN entry — English + Hindi
        text.contains("MPIN", ignoreCase = true) ||
        text.contains("PIN", ignoreCase = true) ||
        text.contains("एमपिन", ignoreCase = true) -> UssdScreen.ENTER_MPIN

        // Success — English + Hindi
        text.contains("successfully", ignoreCase = true) ||
        text.contains("Success", ignoreCase = true) ||
        text.contains("सफल", ignoreCase = true) ||
        text.contains("सफलता", ignoreCase = true) -> UssdScreen.SUCCESS

        // Failed — English + Hindi
        text.contains("failed", ignoreCase = true) ||
        text.contains("Failed", ignoreCase = true) ||
        text.contains("विफल", ignoreCase = true) ||
        text.contains("असफल", ignoreCase = true) -> UssdScreen.FAILED

        // Remark — English + Hindi
        text.contains("Remark", ignoreCase = true) ||
        text.contains("टिप्पणी", ignoreCase = true) -> UssdScreen.ENTER_REMARK

        // Confirm — English + Hindi
        text.contains("Confirm", ignoreCase = true) ||
        text.contains("पुष्टि", ignoreCase = true) -> UssdScreen.CONFIRM

        // Bank sub-menu navigation
        detectedBank != null && bankFlowStep < (detectedBank?.sendMoneyPath?.size ?: 0) -> UssdScreen.BANK_SUBMENU

        else -> UssdScreen.UNKNOWN
    }

    private fun extractTxnId(text: String): String {
        val regex = Regex("\\d{10,}")
        return regex.find(text)?.value ?: "N/A"
    }

    private fun extractFailureReason(text: String): String {
        return when {
            text.contains("incorrect", ignoreCase = true) ||
            text.contains("wrong", ignoreCase = true) -> "Incorrect MPIN"
            text.contains("insufficient", ignoreCase = true) ||
            text.contains("balance", ignoreCase = true) -> "Insufficient balance"
            text.contains("limit", ignoreCase = true) -> "Transaction limit exceeded"
            text.contains("timeout", ignoreCase = true) -> "Bank server timeout"
            else -> text.take(80).trim()    // return first 80 chars of raw USSD text
        }
    }

    fun notifyFailed(reason: String) {
        _paymentState.value = PaymentState.Failed(reason)
        cleanup()
    }

    private fun cleanup() {
        timeoutJob?.cancel()
        timeoutJob = null
        noUssdDialogJob?.cancel()
        noUssdDialogJob = null
        paymentData = null
        bankFlowStep = 0
        detectedBank = null
        instance = null
        // NOTE: do NOT cancel `scope` here — the navigator is a singleton inside
        // PaymentRepository and must remain usable across multiple payments.
        // A cancelled CoroutineScope cannot be reused.
    }
}
