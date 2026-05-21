package com.example.stylicamakeupclothingbrandapp.ui.auth

import androidx.compose.animation.AnimatedVisibility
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
import com.example.stylicamakeupclothingbrandapp.data.repository.UserRepository
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LoginForm(
    onSwitch: () -> Unit,
    userRepo: UserRepository,
    navController: NavController
) {
    val context = LocalContext.current
    val sessionManager = remember { com.example.stylicamakeupclothingbrandapp.utils.SessionManager(context) }
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun handleLogin() {
        emailError = ""
        passwordError = ""
        var valid = true

        if (email.isBlank()) { emailError = "Please enter your email."; valid = false }
        if (password.isBlank()) { passwordError = "Please enter your password."; valid = false }
        if (!valid) return

        scope.launch(Dispatchers.IO) {
            isLoading = true
            val user = userRepo.getUserByUsername(email.trim())
            withContext(Dispatchers.Main) {
                isLoading = false
                if (user == null) { emailError = "No account found."; return@withContext }
                if (user.password != password) { passwordError = "Incorrect password."; return@withContext }
                if (user.role != selectedRole) { emailError = "Role mismatch for this account."; return@withContext }
                
                // Save Session
                sessionManager.saveSession(user.id ?: -1, user.username, user.role)
                
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
        }
    }

    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Welcome Back 👋",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AppBlack,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; emailError = "" },
            label = { Text("Email", fontSize = 14.sp) },
            isError = emailError.isNotEmpty(),
            supportingText = { if (emailError.isNotEmpty()) Text(emailError, color = RedAccent, fontSize = 12.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; passwordError = "" },
            label = { Text("Password", fontSize = 14.sp) },
            isError = passwordError.isNotEmpty(),
            supportingText = { if (passwordError.isNotEmpty()) Text(passwordError, color = RedAccent, fontSize = 12.sp) },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text("Login as:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedRole == "user", onClick = { selectedRole = "user" }, modifier = Modifier.size(36.dp))
                Text("User", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedRole == "moderator", onClick = { selectedRole = "moderator" }, modifier = Modifier.size(36.dp))
                Text("Moderator", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedRole == "admin", onClick = { selectedRole = "admin" }, modifier = Modifier.size(36.dp))
                Text("Admin", fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { handleLogin() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = AppBlack, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text("Login", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onSwitch,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Don't have an account? Sign up", color = AppBlack, textDecoration = TextDecoration.Underline, fontSize = 14.sp)
        }
    }
}
