package com.example.stylicamakeupclothingbrandapp.ui.address

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

val countriesWithStates = listOf("US", "CA", "AU", "IN", "BR", "MX", "ZA", "CN", "RU", "GB")

@Composable
fun PersonalInfoCard(
    fullName: String, onFullNameChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit,
    selectedCountry: Country,
    onCountryPickerOpen: () -> Unit,
    fullNameFocus: FocusRequester,
    phoneFocus: FocusRequester,
    nextFocus: FocusRequester
) {
    AddressCard(title = "Personal Information", icon = Icons.Outlined.Person) {
        AddressTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = "Full Name",
            placeholder = "Enter your full name",
            leadingIcon = Icons.Outlined.Person,
            focusRequester = fullNameFocus,
            nextFocusRequester = phoneFocus,
            capitalization = KeyboardCapitalization.Words
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Phone with dial code
        Text("Phone Number", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .background(AppWhite, RoundedCornerShape(12.dp))
                    .border(1.dp, AppBlack.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .clickable { onCountryPickerOpen() }
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selectedCountry.flag, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(selectedCountry.dialCode, fontWeight = FontWeight.SemiBold, color = AppBlack)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Outlined.ArrowDropDown, null, tint = AppBlack.copy(alpha = 0.6f))
            }
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                placeholder = { Text("Enter number", fontSize = 14.sp) },
                modifier = Modifier.weight(1f).focusRequester(phoneFocus),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Phone, null, tint = YellowAccent, modifier = Modifier.size(20.dp)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = YellowAccent,
                    unfocusedBorderColor = AppBlack.copy(alpha = 0.2f),
                    cursorColor = AppBlack,
                    focusedContainerColor = AppWhite,
                    unfocusedContainerColor = AppWhite
                )
            )
        }
    }
}

@Composable
fun AddressDetailsCard(
    addressLine1: String, onLine1Change: (String) -> Unit,
    addressLine2: String, onLine2Change: (String) -> Unit,
    line1Focus: FocusRequester,
    line2Focus: FocusRequester,
    nextFocus: FocusRequester
) {
    AddressCard(title = "Address Details", icon = Icons.Outlined.LocationOn) {
        AddressTextField(
            value = addressLine1,
            onValueChange = onLine1Change,
            label = "Address Line 1",
            placeholder = "Street address, house number",
            leadingIcon = Icons.Outlined.Home,
            focusRequester = line1Focus,
            nextFocusRequester = line2Focus,
            isRequired = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        AddressTextField(
            value = addressLine2,
            onValueChange = onLine2Change,
            label = "Address Line 2 (Optional)",
            placeholder = "Apartment, suite, building",
            leadingIcon = Icons.Outlined.Apartment,
            focusRequester = line2Focus,
            nextFocusRequester = nextFocus
        )
    }
}

@Composable
fun LocationDetailsCard(
    city: String, onCityChange: (String) -> Unit,
    state: String, onStateChange: (String) -> Unit,
    postalCode: String, onPostalCodeChange: (String) -> Unit,
    country: String,
    selectedCountryIso: String,
    onCountryPickerOpen: () -> Unit,
    cityFocus: FocusRequester,
    stateFocus: FocusRequester,
    postalFocus: FocusRequester
) {
    val hasStates = countriesWithStates.contains(selectedCountryIso.uppercase())

    AddressCard(title = "Location Details", icon = Icons.Outlined.Map) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AddressTextField(
                value = city,
                onValueChange = onCityChange,
                label = "City",
                placeholder = "e.g. New York",
                leadingIcon = Icons.Outlined.LocationCity,
                focusRequester = cityFocus,
                nextFocusRequester = stateFocus,
                modifier = Modifier.weight(2f),
                isRequired = true
            )
            if (hasStates) {
                AddressTextField(
                    value = state,
                    onValueChange = onStateChange,
                    label = "State",
                    placeholder = "State",
                    leadingIcon = Icons.Outlined.Map,
                    focusRequester = stateFocus,
                    nextFocusRequester = postalFocus,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AddressTextField(
                value = postalCode,
                onValueChange = onPostalCodeChange,
                label = "Postal Code",
                placeholder = "Code",
                leadingIcon = Icons.Outlined.MarkunreadMailbox,
                focusRequester = postalFocus,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.weight(2f)) {
                AddressTextField(
                    value = country,
                    onValueChange = {},
                    label = "Country",
                    placeholder = "United States",
                    leadingIcon = Icons.Outlined.Public,
                    readOnly = true
                )
                Box(modifier = Modifier.matchParentSize().clickable { onCountryPickerOpen() })
            }
        }
    }
}

@Composable
fun AddressTypeCard(
    selectedType: String,
    onTypeSelect: (String) -> Unit
) {
    val types = listOf(
        Pair("Home", Icons.Outlined.Home),
        Pair("Work", Icons.Outlined.Work),
        Pair("Other", Icons.Outlined.LocationOn)
    )

    AddressCard(title = "Address Type", icon = Icons.Outlined.Label) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            types.forEach { (label, icon) ->
                val isSelected = selectedType == label
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) YellowAccent.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.05f),
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) YellowAccent else Color.Gray.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onTypeSelect(label) }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(icon, null, tint = if (isSelected) YellowAccent else Color.Gray, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold, color = if (isSelected) AppBlack else Color.Gray)
                }
            }
        }
    }
}