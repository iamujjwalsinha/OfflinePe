package com.offlinepe.ui.screens.simsetup

import android.content.Context
import android.os.Build
import android.telephony.SubscriptionManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offlinepe.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SimInfo(
    val slot: Int,
    val carrier: String,
    val bankName: String?,
    val subscriptionId: Int = -1
)

@HiltViewModel
class SimSetupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _simCards = MutableStateFlow<List<SimInfo>>(emptyList())
    val simCards: StateFlow<List<SimInfo>> = _simCards

    private val _selectedSlot = MutableStateFlow(0)
    val selectedSlot: StateFlow<Int> = _selectedSlot

    init {
        loadSimCards()
    }

    private fun loadSimCards() {
        val sims = mutableListOf<SimInfo>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            try {
                val subscriptionManager =
                    context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                val subscriptions = subscriptionManager?.activeSubscriptionInfoList

                subscriptions?.forEachIndexed { index, info ->
                    sims.add(
                        SimInfo(
                            slot = info.simSlotIndex,
                            carrier = info.carrierName?.toString() ?: "SIM ${index + 1}",
                            bankName = null,   // User will select their bank in a future onboarding step
                            subscriptionId = info.subscriptionId
                        )
                    )
                }
            } catch (e: Exception) {
                // SecurityException if READ_PHONE_STATE not granted yet — fall back to defaults
            }
        }

        // Fallback if we couldn't read real SIM info
        if (sims.isEmpty()) {
            sims.add(SimInfo(0, "SIM 1", null))
            sims.add(SimInfo(1, "SIM 2", null))
        }

        _simCards.value = sims
    }

    fun selectSim(slot: Int) {
        _selectedSlot.value = slot
    }

    fun confirmAndContinue(onDone: () -> Unit) {
        viewModelScope.launch {
            userPreferences.saveSimSlot(_selectedSlot.value)
            val selectedSim = _simCards.value.find { it.slot == _selectedSlot.value }
            selectedSim?.bankName?.let { userPreferences.saveBankName(it) }
            userPreferences.markSetupDone()
            onDone()
        }
    }
}
