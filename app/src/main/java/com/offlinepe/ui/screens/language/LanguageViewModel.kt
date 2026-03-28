package com.offlinepe.ui.screens.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offlinepe.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LanguageOption(
    val name: String,
    val nativeName: String
)

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    val languages = listOf(
        LanguageOption("Hindi", "हिन्दी"),
        LanguageOption("English", "English"),
        LanguageOption("Bengali", "বাংলা")
    )

    private val _selectedLanguage = MutableStateFlow("Hindi")
    val selectedLanguage: StateFlow<String> = _selectedLanguage

    fun selectLanguage(language: String) {
        _selectedLanguage.value = language
    }

    fun saveAndContinue(onToSimSetup: () -> Unit, onToHome: () -> Unit) {
        viewModelScope.launch {
            userPreferences.saveLanguage(_selectedLanguage.value)
            val setupDone = userPreferences.isSetupDone.first()
            if (setupDone) onToHome() else onToSimSetup()
        }
    }
}
