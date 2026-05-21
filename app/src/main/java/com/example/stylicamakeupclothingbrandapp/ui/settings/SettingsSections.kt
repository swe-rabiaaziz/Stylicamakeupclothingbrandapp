package com.example.stylicamakeupclothingbrandapp.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

// Section Container

@Composable
fun SettingsSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Section header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(YellowAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = YellowAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppBlack
                )
            }
            content()
        }
    }
}

// Tappable Settings Tile

@Composable
fun SettingsTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val iconBg = if (isDestructive) Color.Red.copy(alpha = 0.1f) else LightBrown.copy(alpha = 0.5f)
    val iconTint = if (isDestructive) Color.Red else AppBlack.copy(alpha = 0.7f)
    val titleColor = if (isDestructive) Color.Red else AppBlack

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            thickness = 0.5.dp,
            color = AppBlack.copy(alpha = 0.06f)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = AppBlack.copy(alpha = 0.55f)
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = AppBlack.copy(alpha = 0.35f),
            modifier = Modifier.size(18.dp)
        )
    }
}

// Switch Settings Tile

@Composable
fun SettingsSwitchTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Column {
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 0.5.dp,
            color = AppBlack.copy(alpha = 0.06f)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LightBrown.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppBlack.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppBlack
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = AppBlack.copy(alpha = 0.55f)
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AppBlack,
                    checkedTrackColor = YellowAccent,
                    uncheckedThumbColor = AppWhite,
                    uncheckedTrackColor = AppBlack.copy(alpha = 0.25f),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
fun AccountSection(
    onEditProfile: () -> Unit,
    onEmailPreferences: () -> Unit,
    onAddressBook: () -> Unit
) {
    SettingsSection(title = "Account", icon = Icons.Outlined.AccountCircle) {
        SettingsTile(
            icon = Icons.Outlined.Person,
            title = "Edit Profile",
            subtitle = "Update your personal information",
            onClick = onEditProfile
        )
        SettingsTile(
            icon = Icons.Outlined.Email,
            title = "Email Preferences",
            subtitle = "Manage your email settings",
            onClick = onEmailPreferences
        )
        SettingsTile(
            icon = Icons.Outlined.LocationOn,
            title = "Address Book",
            subtitle = "Manage shipping addresses",
            onClick = onAddressBook
        )
    }
}

@Composable
fun NotificationsSection(
    pushEnabled: Boolean,
    emailEnabled: Boolean,
    onPushChange: (Boolean) -> Unit,
    onEmailChange: (Boolean) -> Unit
) {
    SettingsSection(title = "Notifications", icon = Icons.Outlined.Notifications) {
        SettingsSwitchTile(
            icon = Icons.Default.NotificationsActive,
            title = "Push Notifications",
            subtitle = "Receive app notifications",
            checked = pushEnabled,
            onCheckedChange = onPushChange
        )
        SettingsSwitchTile(
            icon = Icons.Default.Email,
            title = "Email Notifications",
            subtitle = "Receive order updates via email",
            checked = emailEnabled,
            onCheckedChange = onEmailChange
        )
    }
}

@Composable
fun SecuritySection(
    biometricsEnabled: Boolean,
    locationEnabled: Boolean,
    onBiometricsChange: (Boolean) -> Unit,
    onLocationChange: (Boolean) -> Unit,
    onChangePassword: () -> Unit,
    onPrivacyPolicy: () -> Unit
) {
    SettingsSection(title = "Security & Privacy", icon = Icons.Outlined.Security) {
        SettingsSwitchTile(
            icon = Icons.Default.Fingerprint,
            title = "Biometric Login",
            subtitle = "Use fingerprint or face ID",
            checked = biometricsEnabled,
            onCheckedChange = onBiometricsChange
        )
        SettingsSwitchTile(
            icon = Icons.Default.LocationOn,
            title = "Location Services",
            subtitle = "Help us find nearby stores",
            checked = locationEnabled,
            onCheckedChange = onLocationChange
        )
        SettingsTile(
            icon = Icons.Outlined.Lock,
            title = "Change Password",
            subtitle = "Update your account password",
            onClick = onChangePassword
        )
        SettingsTile(
            icon = Icons.Outlined.PrivacyTip,
            title = "Privacy Policy",
            subtitle = "Read our privacy policy",
            onClick = onPrivacyPolicy
        )
    }
}

@Composable
fun PreferencesSection(
    selectedLanguage: String,
    selectedCurrency: String,
    darkModeEnabled: Boolean,
    onLanguageClick: () -> Unit,
    onCurrencyClick: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit
) {
    SettingsSection(title = "Preferences", icon = Icons.Outlined.Tune) {
        SettingsTile(
            icon = Icons.Default.Language,
            title = "Language",
            subtitle = selectedLanguage,
            onClick = onLanguageClick
        )
        SettingsTile(
            icon = Icons.Default.AttachMoney,
            title = "Currency",
            subtitle = selectedCurrency,
            onClick = onCurrencyClick
        )
        SettingsSwitchTile(
            icon = Icons.Outlined.DarkMode,
            title = "Dark Mode",
            subtitle = "Enable dark theme",
            checked = darkModeEnabled,
            onCheckedChange = onDarkModeChange
        )
    }
}

@Composable
fun SupportSection(
    onHelpCenter: () -> Unit,
    onContactUs: () -> Unit,
    onRateApp: () -> Unit,
    onAbout: () -> Unit,
    onSignOut: () -> Unit
) {
    SettingsSection(title = "Support & About", icon = Icons.Outlined.HelpOutline) {
        SettingsTile(
            icon = Icons.Outlined.HelpCenter,
            title = "Help Center",
            subtitle = "Get help and support",
            onClick = onHelpCenter
        )
        SettingsTile(
            icon = Icons.Outlined.ChatBubbleOutline,
            title = "Contact Us",
            subtitle = "Get in touch with our team",
            onClick = onContactUs
        )
        SettingsTile(
            icon = Icons.Outlined.RateReview,
            title = "Rate App",
            subtitle = "Rate us on the app store",
            onClick = onRateApp
        )
        SettingsTile(
            icon = Icons.Outlined.Info,
            title = "About",
            subtitle = "Version 1.0.0",
            onClick = onAbout
        )
        SettingsTile(
            icon = Icons.Default.Logout,
            title = "Sign Out",
            subtitle = "Sign out of your account",
            onClick = onSignOut,
            isDestructive = true
        )
    }
}