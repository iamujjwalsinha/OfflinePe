package com.offlinepe.ussd

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class UssdAccessibilityService : AccessibilityService() {

    private val navigator get() = UssdMenuNavigator.instance

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (!isUssdDialog(event)) return

        val text = event.text?.joinToString("\n") ?: return
        navigator?.onUssdScreenDetected(text, rootInActiveWindow)
    }

    private fun isUssdDialog(event: AccessibilityEvent): Boolean {
        val pkg = event.packageName?.toString() ?: return false
        val cls = event.className?.toString() ?: return false
        val ussdPackages = listOf(
            "com.android.phone",
            "com.google.android.dialer",
            "com.samsung.android.dialer",
            "com.miui.securitycenter",
            "com.coloros.phonemanager"
        )
        return pkg in ussdPackages && cls.contains("AlertDialog", ignoreCase = true)
    }

    override fun onInterrupt() {}

    companion object {
        fun isServiceEnabled(context: android.content.Context): Boolean {
            val enabledServices = android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabledServices.contains(context.packageName)
        }
    }
}
