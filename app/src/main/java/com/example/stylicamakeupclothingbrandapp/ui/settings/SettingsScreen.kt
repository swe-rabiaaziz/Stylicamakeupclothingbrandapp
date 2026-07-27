package com.example.stylicamakeupclothingbrandapp.ui.settings

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    // State
    var pushNotifications by remember { mutableStateOf(true) }
    var emailNotifications by remember { mutableStateOf(true) }
    var biometricsEnabled by remember { mutableStateOf(true) }
    var locationEnabled by remember { mutableStateOf(false) }
    var darkModeEnabled by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedCurrency by remember { mutableStateOf("USD") }

    // Dialog / Sheet visibility
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    // Entrance animation
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val languages = listOf("English", "Spanish", "French", "German", "Arabic")
    val currencies = listOf("USD", "EUR", "GBP", "CAD", "AUD")

    val scope = rememberCoroutineScope()
    suspend fun showSnack(msg: String) = snackbarHostState.showSnackbar(msg)

    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AppBlack
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Settings",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppBlack
                    )
                }

                // Animated Content
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(400)) + slideInVertically(
                        animationSpec = tween(500, easing = FastOutSlowInEasing),
                        initialOffsetY = { it / 8 }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        AccountSection(
                            onEditProfile = {
                                kotlinx.coroutines.runBlocking { /* no-op; use coroutine below */ }
                            },
                            onEmailPreferences = {},
                            onAddressBook = {}
                        )

                        NotificationsSection(
                            pushEnabled = pushNotifications,
                            emailEnabled = emailNotifications,
                            onPushChange = { pushNotifications = it },
                            onEmailChange = { emailNotifications = it }
                        )

                        SecuritySection(
                            biometricsEnabled = biometricsEnabled,
                            locationEnabled = locationEnabled,
                            onBiometricsChange = { biometricsEnabled = it },
                            onLocationChange = { locationEnabled = it },
                            onChangePassword = {},
                            onPrivacyPolicy = {}
                        )

                        PreferencesSection(
                            selectedLanguage = selectedLanguage,
                            selectedCurrency = selectedCurrency,
                            darkModeEnabled = darkModeEnabled,
                            onLanguageClick = { showLanguagePicker = true },
                            onCurrencyClick = { showCurrencyPicker = true },
                            onDarkModeChange = { darkModeEnabled = it }
                        )

                        SupportSection(
                            onHelpCenter = {},
                            onContactUs = {},
                            onRateApp = {},
                            onAbout = { showAboutDialog = true },
                            onSignOut = { showSignOutDialog = true }
                        )

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // Language Picker
    if (showLanguagePicker) {
        ModalBottomSheet(
            onDismissRequest = { showLanguagePicker = false },
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            dragHandle = null
        ) {
            SettingsPickerSheet(
                title = "Select Language",
                options = languages,
                selectedValue = selectedLanguage,
                onSelect = { selectedLanguage = it },
                onDismiss = { showLanguagePicker = false }
            )
        }
    }

    // Currency Picker
    if (showCurrencyPicker) {
        ModalBottomSheet(
            onDismissRequest = { showCurrencyPicker = false },
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            dragHandle = null
        ) {
            SettingsPickerSheet(
                title = "Select Currency",
                options = currencies,
                selectedValue = selectedCurrency,
                onSelect = { selectedCurrency = it },
                onDismiss = { showCurrencyPicker = false }
            )
        }
    }

    // About Dialog
    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }

    // Sign Out Dialog
    if (showSignOutDialog) {
        SignOutDialog(
            onConfirm = {
                showSignOutDialog = false
                onSignOut()
            },
            onDismiss = { showSignOutDialog = false }
        )
    }
}