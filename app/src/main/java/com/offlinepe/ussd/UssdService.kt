package com.offlinepe.ussd

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UssdService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private fun subscriptionIdForSimSlot(simSlot: Int): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP_MR1) {
            return SubscriptionManager.INVALID_SUBSCRIPTION_ID
        }
        val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
            ?: return SubscriptionManager.INVALID_SUBSCRIPTION_ID
        val list = sm.activeSubscriptionInfoList ?: return SubscriptionManager.INVALID_SUBSCRIPTION_ID
        return list.find { it.simSlotIndex == simSlot }?.subscriptionId
            ?: SubscriptionManager.INVALID_SUBSCRIPTION_ID
    }

    private fun telephonyManagerForSim(simSlot: Int): TelephonyManager {
        val base = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val subId = subscriptionIdForSimSlot(simSlot)
            if (subId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
                return base.createForSubscriptionId(subId)
            }
        }
        return base
    }

    fun dialUssd(simSlot: Int) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            UssdMenuNavigator.instance?.notifyFailed("Phone permission not granted")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val telephonyManager = telephonyManagerForSim(simSlot)
            val callback = object : TelephonyManager.UssdResponseCallback() {
                override fun onReceiveUssdResponse(
                    telephonyManager: TelephonyManager,
                    request: String,
                    response: CharSequence
                ) {
                    // USSD response is handled by AccessibilityService reading the dialog
                }

                override fun onReceiveUssdResponseFailed(
                    telephonyManager: TelephonyManager,
                    request: String,
                    failureCode: Int
                ) {
                    val reason = when (failureCode) {
                        TelephonyManager.USSD_RETURN_FAILURE -> "USSD request failed. Check your signal."
                        TelephonyManager.USSD_ERROR_SERVICE_UNAVAIL -> "USSD service unavailable on this network."
                        else -> "USSD connection failed (code: $failureCode)"
                    }
                    UssdMenuNavigator.instance?.notifyFailed(reason)
                }
            }
            telephonyManager.sendUssdRequest(
                "*99#",
                callback,
                Handler(Looper.getMainLooper())
            )
        } else {
            // Fallback for Android 5.0–7.1 — dial via ACTION_CALL, user sees USSD dialog
            val uri = Uri.parse("tel:*99%23")
            val intent = Intent(Intent.ACTION_CALL, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
