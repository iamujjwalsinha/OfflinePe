package com.offlinepe.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val LANGUAGE_KEY = stringPreferencesKey("language")
        val SIM_SLOT_KEY = intPreferencesKey("sim_slot")
        val UPI_ID_KEY = stringPreferencesKey("upi_id")
        val BANK_NAME_KEY = stringPreferencesKey("bank_name")
        val IS_SETUP_DONE = booleanPreferencesKey("setup_done")
    }

    val language = context.dataStore.data.map { it[LANGUAGE_KEY] ?: "Hindi" }
    val simSlot = context.dataStore.data.map { it[SIM_SLOT_KEY] ?: 0 }
    val upiId = context.dataStore.data.map { it[UPI_ID_KEY] ?: "" }
    val bankName = context.dataStore.data.map { it[BANK_NAME_KEY] ?: "" }
    val isSetupDone = context.dataStore.data.map { it[IS_SETUP_DONE] ?: false }

    suspend fun saveLanguage(lang: String) {
        context.dataStore.edit { it[LANGUAGE_KEY] = lang }
    }

    suspend fun saveSimSlot(slot: Int) {
        context.dataStore.edit { it[SIM_SLOT_KEY] = slot }
    }

    suspend fun saveUpiId(upiId: String) {
        context.dataStore.edit { it[UPI_ID_KEY] = upiId }
    }

    suspend fun saveBankName(name: String) {
        context.dataStore.edit { it[BANK_NAME_KEY] = name }
    }

    suspend fun markSetupDone() {
        context.dataStore.edit { it[IS_SETUP_DONE] = true }
    }
}
