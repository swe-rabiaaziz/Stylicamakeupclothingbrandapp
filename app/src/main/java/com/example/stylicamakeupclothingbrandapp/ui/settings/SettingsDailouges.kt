package com.example.stylicamakeupclothingbrandapp.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

@Composable
fun SettingsPickerSheet(
    title: String,
    options: List<String>,
    selectedValue: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(AppWhite)
    ) {
        // Handle
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp)
                .size(width = 40.dp, height = 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(AppBlack.copy(alpha = 0.15f))
        )

        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AppBlack,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        HorizontalDivider(color = AppBlack.copy(alpha = 0.07f))

        options.forEach { option ->
            val isSelected = option == selectedValue
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSelect(option)
                        onDismiss()
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = option,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = AppBlack
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = YellowAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (option != options.last()) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    color = AppBlack.copy(alpha = 0.05f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// About Dialog

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = AppWhite,
        title = {
            Text(
                text = "About Stylica",
                fontWeight = FontWeight.Bold,
                color = AppBlack
            )
        },
        text = {
            Column {
                Text(text = "Version: 1.0.0", color = AppBlack)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "A modern shopping experience designed for you.",
                    color = AppBlack
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Made with ❤️ by the Stylica team",
                    fontSize = 12.sp,
                    color = AppBlack.copy(alpha = 0.5f)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    color = YellowAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

// Sign Out Confirmation Dialog

@Composable
fun SignOutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = AppWhite,
        title = {
            Text(
                text = "Sign Out",
                fontWeight = FontWeight.Bold,
                color = AppBlack
            )
        },
        text = {
            Text(
                text = "Are you sure you want to sign out of your account?",
                color = AppBlack.copy(alpha = 0.7f)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = AppBlack.copy(alpha = 0.6f))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Sign Out",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}