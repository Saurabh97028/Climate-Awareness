package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.example.data.ClimateRepository
import com.example.data.PreferencesManager
import com.example.models.ClimateIndicator
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AnalysisDetailScreen
import com.example.ui.screens.AwarenessScreen
import com.example.ui.screens.ComparisonScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationSettingsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ClimateAwarenessTheme

enum class SubScreen {
    NOTIFICATION_SETTINGS,
    ABOUT,
    PRIVACY
}

data class NavTabItem(
    val title: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = ClimateRepository(this)
        val prefs = PreferencesManager(this)

        setContent {
            var isDarkMode by remember { mutableStateOf(prefs.isDarkMode) }
            var isOnboardingCompleted by remember { mutableStateOf(prefs.isOnboardingCompleted) }

            ClimateAwarenessTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isOnboardingCompleted) {
                        OnboardingScreen(
                            onFinishOnboarding = {
                                prefs.isOnboardingCompleted = true
                                isOnboardingCompleted = true
                            }
                        )
                    } else {
                        MainAppContent(
                            repository = repository,
                            prefs = prefs,
                            isDarkMode = isDarkMode,
                            onDarkModeChanged = { newDark ->
                                isDarkMode = newDark
                                prefs.isDarkMode = newDark
                            },
                            onResetOnboarding = {
                                prefs.resetOnboarding()
                                isOnboardingCompleted = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainAppContent(
    repository: ClimateRepository,
    prefs: PreferencesManager,
    isDarkMode: Boolean,
    onDarkModeChanged: (Boolean) -> Unit,
    onResetOnboarding: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCountry by remember { mutableStateOf(prefs.selectedCountry) }
    var autoRefreshWeather by remember { mutableStateOf(prefs.autoRefreshWeather) }

    var activeMetricDetail by remember { mutableStateOf<ClimateIndicator?>(null) }
    var activeSubScreen by remember { mutableStateOf<SubScreen?>(null) }

    val navTabs = listOf(
        NavTabItem("Home", Icons.Default.Home),
        NavTabItem("Dashboard", Icons.Default.Analytics),
        NavTabItem("Compare", Icons.Default.Compare),
        NavTabItem("Awareness", Icons.Default.MenuBook),
        NavTabItem("Settings", Icons.Default.Settings)
    )

    // Handle System Back Button
    BackHandler(enabled = activeMetricDetail != null || activeSubScreen != null) {
        if (activeMetricDetail != null) {
            activeMetricDetail = null
        } else if (activeSubScreen != null) {
            activeSubScreen = null
        }
    }

    if (activeMetricDetail != null) {
        AnalysisDetailScreen(
            indicator = activeMetricDetail!!,
            repository = repository,
            initialCountry = selectedCountry,
            onBack = { activeMetricDetail = null }
        )
    } else if (activeSubScreen != null) {
        when (activeSubScreen!!) {
            SubScreen.NOTIFICATION_SETTINGS -> NotificationSettingsScreen(
                prefs = prefs,
                onBack = { activeSubScreen = null }
            )
            SubScreen.ABOUT -> AboutScreen(
                onBack = { activeSubScreen = null }
            )
            SubScreen.PRIVACY -> PrivacyScreen(
                onBack = { activeSubScreen = null }
            )
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    navTabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Preserve navigation state by keeping active tab visible in Box
                when (selectedTab) {
                    0 -> HomeScreen(
                        repository = repository,
                        selectedCountry = selectedCountry,
                        autoRefreshEnabled = autoRefreshWeather,
                        onCountryChanged = { c ->
                            selectedCountry = c
                            prefs.selectedCountry = c
                        },
                        onNavigateToMetricDetail = { metric ->
                            activeMetricDetail = metric
                        },
                        onNavigateToTab = { tabIdx ->
                            selectedTab = tabIdx
                        },
                        onNavigateToNotifications = {
                            activeSubScreen = SubScreen.NOTIFICATION_SETTINGS
                        }
                    )
                    1 -> DashboardScreen(
                        repository = repository,
                        initialCountry = selectedCountry
                    )
                    2 -> ComparisonScreen(
                        repository = repository
                    )
                    3 -> AwarenessScreen(
                        repository = repository
                    )
                    4 -> SettingsScreen(
                        prefs = prefs,
                        isDarkMode = isDarkMode,
                        onDarkModeChanged = onDarkModeChanged,
                        autoRefreshWeather = autoRefreshWeather,
                        onAutoRefreshWeatherChanged = { newEnabled ->
                            autoRefreshWeather = newEnabled
                            prefs.autoRefreshWeather = newEnabled
                        },
                        onNavigateToNotifications = { activeSubScreen = SubScreen.NOTIFICATION_SETTINGS },
                        onNavigateToAbout = { activeSubScreen = SubScreen.ABOUT },
                        onNavigateToPrivacy = { activeSubScreen = SubScreen.PRIVACY },
                        onResetOnboarding = onResetOnboarding
                    )
                }
            }
        }
    }
}
