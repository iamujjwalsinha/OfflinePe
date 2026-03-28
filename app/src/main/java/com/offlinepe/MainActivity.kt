package com.offlinepe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.offlinepe.data.preferences.UserPreferences
import com.offlinepe.ui.navigation.AppNavigation
import com.offlinepe.ui.navigation.Screen
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.OfflinePeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            OfflinePeTheme {
                val isSetupDone by userPreferences.isSetupDone.collectAsState(initial = null)
                val navController = rememberNavController()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppColors.Black
                ) {
                    when (isSetupDone) {
                        null -> { /* Loading — show nothing */ }
                        true -> AppNavigation(
                            navController = navController,
                            startDestination = Screen.Home.route
                        )
                        false -> AppNavigation(
                            navController = navController,
                            startDestination = Screen.Language.route
                        )
                    }
                }
            }
        }
    }
}
