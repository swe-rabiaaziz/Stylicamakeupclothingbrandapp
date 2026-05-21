package com.example.stylicamakeupclothingbrandapp.ui.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.components.AppSnackbar
import com.example.stylicamakeupclothingbrandapp.ui.components.rememberSnackbarState
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val sessionManager = remember { com.example.stylicamakeupclothingbrandapp.utils.SessionManager(context) }
    val userRepo = remember { com.example.stylicamakeupclothingbrandapp.data.repository.UserRepository(context) }
    
    var user by remember { mutableStateOf<com.example.stylicamakeupclothingbrandapp.data.models.User?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            val username = sessionManager.getUsername()
            if (username != null) {
                val userData = userRepo.getUserByUsername(username)
                withContext(Dispatchers.Main) {
                    user = userData
                    isLoading = false
                }
            } else {
                withContext(Dispatchers.Main) {
                    isLoading = false
                    navController.navigate(com.example.stylicamakeupclothingbrandapp.navigation.Routes.LOGIN) {
                        popUpTo(0)
                    }
                }
            }
        }
    }

    var showEditDialog by remember { mutableStateOf(false) }
    val snackbar = rememberSnackbarState()

    val slideAnim = remember { Animatable(0.1f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        slideAnim.animateTo(0f, tween(800))
        alphaAnim.animateTo(1f, tween(600))
    }

    if (showEditDialog && user != null) {
        EditProfileDialog(
            user = user!!,
            onSave = { updatedUser ->
                scope.launch(Dispatchers.IO) {
                    val success = userRepo.updateUser(updatedUser)
                    if (success) {
                        withContext(Dispatchers.Main) {
                            user = updatedUser
                            showEditDialog = false
                            snackbar.show("Profile updated successfully!")
                        }
                    }
                }
            },
            onDismiss = { showEditDialog = false }
        )
    }

    AppBackground {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YellowAccent)
            }
        } else if (user != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {

                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, null, tint = AppBlack)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppBlack, modifier = Modifier.weight(1f))
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, null, tint = AppBlack)
                        }
                    }

                    // Content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = (slideAnim.value * 20).dp)
                            .alpha(alphaAnim.value)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        ProfileHeader(
                            userName = "${user!!.firstName} ${user!!.lastName}",
                            userEmail = user!!.username,
                            userBio = when(user!!.role) {
                                "admin" -> "Admin"
                                "moderator" -> if (user!!.domain.isNotEmpty()) "Moderator of ${user!!.domain}" else "Moderator"
                                else -> "Member"
                            },
                            memberSince = user!!.dateOfRegistration
                        )

                        ProfileStatsSection(loyaltyPoints = 100)

                        ProfileActionsSection(
                            userRole = user!!.role,
                            onActionClick = { 
                                when (it) {
                                    "Logout" -> {
                                        sessionManager.logout()
                                        navController.navigate(com.example.stylicamakeupclothingbrandapp.navigation.Routes.LOGIN) {
                                            popUpTo(0)
                                        }
                                    }
                                    "Track Order" -> {
                                        navController.navigate(com.example.stylicamakeupclothingbrandapp.navigation.Routes.trackOrder("ORD103"))
                                    }
                                    else -> {
                                        snackbar.show("$it coming soon!")
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }

                if (snackbar.isVisible) {
                    AppSnackbar(message = snackbar.message, onDismiss = { snackbar.dismiss() })
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    user: com.example.stylicamakeupclothingbrandapp.data.models.User,
    onSave: (com.example.stylicamakeupclothingbrandapp.data.models.User) -> Unit,
    onDismiss: () -> Unit
) {
    var firstName by remember { mutableStateOf(user.firstName) }
    var lastName by remember { mutableStateOf(user.lastName) }
    var address by remember { mutableStateOf(user.address) }
    var phone by remember { mutableStateOf(user.phone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppWhite,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = AppBlack) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = YellowAccent)
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, YellowAccent)
            ) {
                Text("Cancel", color = YellowAccent)
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    onSave(user.copy(firstName = firstName, lastName = lastName, phone = phone, address = address)) 
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
        }
    )
}