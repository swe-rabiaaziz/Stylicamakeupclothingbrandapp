package com.example.stylicamakeupclothingbrandapp.ui.address

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.Note
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.data.models.Address
import com.example.stylicamakeupclothingbrandapp.data.repository.AddressRepository
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.components.AppSnackbar
import com.example.stylicamakeupclothingbrandapp.ui.components.rememberSnackbarState
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressEditorScreen(
    navController: NavController,
    existingAddress: Address? = null
) {
    val context = LocalContext.current
    val repo = remember { AddressRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbar = rememberSnackbarState()

    var fullName by remember { mutableStateOf(existingAddress?.fullName ?: "") }
    var phone by remember { mutableStateOf("") }
    var addressLine1 by remember { mutableStateOf(existingAddress?.addressLine1 ?: "") }
    var addressLine2 by remember { mutableStateOf(existingAddress?.addressLine2 ?: "") }
    var city by remember { mutableStateOf(existingAddress?.city ?: "") }
    var state by remember { mutableStateOf(existingAddress?.state ?: "") }
    var postalCode by remember { mutableStateOf(existingAddress?.postalCode ?: "") }
    var selectedType by remember { mutableStateOf(existingAddress?.type ?: "Home") }
    var isDefault by remember { mutableStateOf(existingAddress?.isDefault ?: false) }
    var instructions by remember { mutableStateOf(existingAddress?.deliveryInstructions ?: "") }
    var isSaving by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }

    var selectedCountry by remember {
        mutableStateOf(
            existingAddress?.country?.let { countryName ->
                defaultCountries.firstOrNull { it.name.equals(countryName, ignoreCase = true) }
            } ?: defaultCountries.first()
        )
    }

    // Parse existing phone
    LaunchedEffect(existingAddress) {
        if (existingAddress != null) {
            val p = existingAddress.phone
            phone = if (p.startsWith("+")) p.substringAfter(" ") else p
        }
    }

    val fullNameFocus = remember { FocusRequester() }
    val phoneFocus = remember { FocusRequester() }
    val line1Focus = remember { FocusRequester() }
    val line2Focus = remember { FocusRequester() }
    val cityFocus = remember { FocusRequester() }
    val stateFocus = remember { FocusRequester() }
    val postalFocus = remember { FocusRequester() }

    fun validate(): Boolean {
        if (fullName.isBlank()) { snackbar.show("Full name is required"); return false }
        if (phone.isBlank()) { snackbar.show("Phone number is required"); return false }
        if (addressLine1.isBlank()) { snackbar.show("Address is required"); return false }
        if (city.isBlank()) { snackbar.show("City is required"); return false }
        if (postalCode.isBlank()) { snackbar.show("Postal code is required"); return false }
        return true
    }

    fun saveAddress() {
        if (!validate()) return
        isSaving = true
        val address = Address(
            id = existingAddress?.id ?: System.currentTimeMillis().toString(),
            fullName = fullName.trim(),
            phone = "${selectedCountry.dialCode} ${phone.trim()}",
            addressLine1 = addressLine1.trim(),
            addressLine2 = addressLine2.trim().ifBlank { null },
            city = city.trim(),
            state = state.trim(),
            postalCode = postalCode.trim(),
            country = selectedCountry.name,
            type = selectedType,
            isDefault = isDefault,
            deliveryInstructions = instructions.trim().ifBlank { null }
        )
        scope.launch(Dispatchers.IO) {
            repo.saveAddress(address)
            withContext(Dispatchers.Main) {
                isSaving = false
                navController.popBackStack()
            }
        }
    }

    fun deleteAddress() {
        scope.launch(Dispatchers.IO) {
            existingAddress?.let { repo.deleteAddress(it.id) }
            withContext(Dispatchers.Main) {
                navController.popBackStack()
            }
        }
    }

    // Delete confirmation
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = AppWhite,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Are you sure?", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppBlack) },
            text = { Text("This will delete this address. This action cannot be undone.", color = AppBlack.copy(alpha = 0.6f)) },
            confirmButton = {
                Button(
                    onClick = { showDeleteDialog = false; deleteAddress() },
                    colors = ButtonDefaults.buttonColors(containerColor = RedAccent)
                ) { Text("Delete", color = AppWhite) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = AppBlack)
                }
            }
        )
    }

    // Country picker
    if (showCountryPicker) {
        ModalBottomSheet(onDismissRequest = { showCountryPicker = false }) {
            CountryPickerModal(
                onDismiss = { showCountryPicker = false },
                onSelect = { selectedCountry = it; showCountryPicker = false }
            )
        }
    }

    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = AppBlack)
                    }
                    Text(
                        if (existingAddress != null) "Edit Address" else "Add Address",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppBlack,
                        modifier = Modifier.weight(1f)
                    )
                    if (existingAddress != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.DeleteOutline, null, tint = RedAccent)
                        }
                    }
                }

                // Form content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))

                    PersonalInfoCard(
                        fullName = fullName, onFullNameChange = { fullName = it },
                        phone = phone, onPhoneChange = { phone = it },
                        selectedCountry = selectedCountry,
                        onCountryPickerOpen = { showCountryPicker = true },
                        fullNameFocus = fullNameFocus,
                        phoneFocus = phoneFocus,
                        nextFocus = line1Focus
                    )

                    AddressDetailsCard(
                        addressLine1 = addressLine1, onLine1Change = { addressLine1 = it },
                        addressLine2 = addressLine2, onLine2Change = { addressLine2 = it },
                        line1Focus = line1Focus,
                        line2Focus = line2Focus,
                        nextFocus = cityFocus
                    )

                    LocationDetailsCard(
                        city = city, onCityChange = { city = it },
                        state = state, onStateChange = { state = it },
                        postalCode = postalCode, onPostalCodeChange = { postalCode = it },
                        country = selectedCountry.name,
                        selectedCountryIso = selectedCountry.code,
                        onCountryPickerOpen = { showCountryPicker = true },
                        cityFocus = cityFocus,
                        stateFocus = stateFocus,
                        postalFocus = postalFocus
                    )

                    AddressTypeCard(
                        selectedType = selectedType,
                        onTypeSelect = { selectedType = it }
                    )

                    // Additional options
                    AddressCard(title = "Additional Options", icon = Icons.Outlined.Note) {
                        AddressTextField(
                            value = instructions,
                            onValueChange = { instructions = it },
                            label = "Delivery Instructions (Optional)",
                            placeholder = "Ring the bell, leave at door, gate code, etc.",
                            leadingIcon = Icons.Outlined.Note,
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        AddressSwitchTile(
                            title = "Set as Default Address",
                            subtitle = "Use this address as your primary shipping address",
                            checked = isDefault,
                            onCheckedChange = { isDefault = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(100.dp))
                }

                // Save button
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppWhite),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Button(
                        onClick = { saveAddress() },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = AppBlack, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Saving...", fontWeight = FontWeight.Bold)
                        } else {
                            Text(
                                if (existingAddress != null) "Update Address" else "Save Address",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            if (snackbar.isVisible) {
                AppSnackbar(message = snackbar.message, onDismiss = { snackbar.dismiss() })
            }
        }
    }
}