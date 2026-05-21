package com.example.stylicamakeupclothingbrandapp.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.data.models.User
import com.example.stylicamakeupclothingbrandapp.data.repository.UserRepository
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SignupForm(
    onSwitch: () -> Unit,
    userRepo: UserRepository,
    navController: NavController
) {
    val context = LocalContext.current
    val sessionManager = remember { com.example.stylicamakeupclothingbrandapp.utils.SessionManager(context) }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("user") }
    var domain by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    var passwordVisible by remember { mutableStateOf(false) }
    
    var firstNameError by remember { mutableStateOf("") }
    var lastNameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf("") }
    var addressError by remember { mutableStateOf("") }
    var domainError by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun handleSignup() {
        firstNameError = ""; lastNameError = ""; emailError = ""; passwordError = ""
        phoneError = ""; addressError = ""; domainError = ""
        var valid = true

        if (firstName.isBlank()) { firstNameError = "Required"; valid = false }
        if (lastName.isBlank()) { lastNameError = "Required"; valid = false }

        if (email.isBlank()) { emailError = "Please enter your email."; valid = false }
        else if (!Regex("^[A-Za-z0-9._%+\\-]+@gmail\\.com\$").matches(email)) {
            emailError = "Please enter a valid Gmail address."; valid = false
        }

        if (password.isBlank()) { passwordError = "Please enter a password."; valid = false }
        else if (password.length < 6) { passwordError = "Password must be at least 6 characters."; valid = false }

        if (phone.isBlank()) { phoneError = "Required"; valid = false }
        if (address.isBlank()) { addressError = "Required"; valid = false }
        
        if (role == "moderator" && domain.isBlank()) {
            domainError = "Required for moderators"; valid = false
        }

        if (!valid) return

        scope.launch(Dispatchers.IO) {
            isLoading = true
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val user = User(
                username = email.trim(),
                password = password,
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                gender = gender,
                phone = phone,
                address = address,
                domain = domain,
                dateOfRegistration = date,
                role = role
            )
            val success = userRepo.registerUser(user)
            if (success) {
                val registeredUser = userRepo.getUserByUsername(email.trim())
                withContext(Dispatchers.Main) {
                    isLoading = false
                    if (registeredUser != null) {
                        sessionManager.saveSession(registeredUser.id ?: -1, registeredUser.username, registeredUser.role)
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    isLoading = false
                    emailError = "Email already registered."
                }
            }
        }
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Create Account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AppBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it; firstNameError = "" },
                label = { Text("First Name", fontSize = 12.sp) },
                isError = firstNameError.isNotEmpty(),
                modifier = Modifier.weight(1f),
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
            )
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it; lastNameError = "" },
                label = { Text("Last Name", fontSize = 12.sp) },
                isError = lastNameError.isNotEmpty(),
                modifier = Modifier.weight(1f),
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; emailError = "" },
            label = { Text("Email (Gmail)", fontSize = 12.sp) },
            isError = emailError.isNotEmpty(),
            supportingText = { if (emailError.isNotEmpty()) Text(emailError, color = RedAccent, fontSize = 11.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; passwordError = "" },
            label = { Text("Password", fontSize = 12.sp) },
            isError = passwordError.isNotEmpty(),
            supportingText = { if (passwordError.isNotEmpty()) Text(passwordError, color = RedAccent, fontSize = 11.sp) },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = gender,
                onValueChange = { gender = it },
                label = { Text("Gender", fontSize = 12.sp) },
                modifier = Modifier.weight(0.8f),
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; phoneError = "" },
                label = { Text("Contact No", fontSize = 12.sp) },
                isError = phoneError.isNotEmpty(),
                modifier = Modifier.weight(1.2f),
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
            )
        }

        OutlinedTextField(
            value = address,
            onValueChange = { address = it; addressError = "" },
            label = { Text("Address", fontSize = 12.sp) },
            isError = addressError.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text("Select Role:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = role == "user", onClick = { role = "user" }, modifier = Modifier.size(32.dp))
                Text("User", fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = role == "moderator", onClick = { role = "moderator" }, modifier = Modifier.size(32.dp))
                Text("Moderator", fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = role == "admin", onClick = { role = "admin" }, modifier = Modifier.size(32.dp))
                Text("Admin", fontSize = 13.sp)
            }
        }

        if (role == "moderator") {
            OutlinedTextField(
                value = domain,
                onValueChange = { domain = it; domainError = "" },
                label = { Text("Moderator Domain", fontSize = 12.sp) },
                isError = domainError.isNotEmpty(),
                supportingText = { if (domainError.isNotEmpty()) Text(domainError, color = RedAccent, fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { handleSignup() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = AppBlack, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        TextButton(
            onClick = onSwitch,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Already have an account? Log in", color = AppBlack, textDecoration = TextDecoration.Underline, fontSize = 13.sp)
        }
    }
}
