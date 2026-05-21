package com.example.stylicamakeupclothingbrandapp.ui.address

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

data class Country(
    val name: String,
    val dialCode: String,
    val code: String,
    val flag: String
)

val defaultCountries = listOf(
    Country("United States", "+1", "US", "🇺🇸"),
    Country("United Kingdom", "+44", "GB", "🇬🇧"),
    Country("Pakistan", "+92", "PK", "🇵🇰"),
    Country("India", "+91", "IN", "🇮🇳"),
    Country("Canada", "+1", "CA", "🇨🇦"),
    Country("Australia", "+61", "AU", "🇦🇺"),
    Country("Germany", "+49", "DE", "🇩🇪"),
    Country("France", "+33", "FR", "🇫🇷"),
    Country("Japan", "+81", "JP", "🇯🇵"),
    Country("Brazil", "+55", "BR", "🇧🇷")
)

@Composable
fun CountryPickerModal(
    onDismiss: () -> Unit,
    onSelect: (Country) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) defaultCountries
        else defaultCountries.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.dialCode.contains(query) ||
                    it.code.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.75f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search country or code (e.g. United, +92, IN)", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = YellowAccent) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = YellowAccent,
                    unfocusedBorderColor = AppBlack.copy(alpha = 0.2f),
                    cursorColor = AppBlack,
                    focusedContainerColor = AppBlack.copy(alpha = 0.05f),
                    unfocusedContainerColor = AppBlack.copy(alpha = 0.05f)
                )
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, null, tint = AppBlack)
            }
        }

        Divider()

        LazyColumn {
            items(filtered) { country ->
                ListTile(country = country, onSelect = { onSelect(it); onDismiss() })
            }
        }
    }
}

@Composable
private fun ListTile(country: Country, onSelect: (Country) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(country) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(country.flag, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(country.name, fontSize = 14.sp, color = AppBlack)
            Text(country.code, fontSize = 12.sp, color = AppBlack.copy(alpha = 0.5f))
        }
        Text(country.dialCode, fontSize = 14.sp, color = AppBlack.copy(alpha = 0.6f))
    }
}