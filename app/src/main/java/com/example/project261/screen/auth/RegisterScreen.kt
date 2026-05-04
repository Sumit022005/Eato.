package com.example.project261.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: (role: String) -> Unit
) {
    val authState by authViewModel.authState.observeAsState()

    var name            by remember { mutableStateOf("") }
    var phone           by remember { mutableStateOf("") }
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole    by remember { mutableStateOf("user") }
    var errorMsg        by remember { mutableStateOf("") }

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Authenticated -> onRegisterSuccess(state.role)
            is AuthState.Error -> errorMsg = state.message
            else -> {}
        }
    }

    val orange = Color(0xFFFFA500)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor   = orange,
        unfocusedBorderColor = Color.Gray,
        focusedTextColor     = Color.White,
        unfocusedTextColor   = Color.White,
        cursorColor          = orange
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1C))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Create Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Register to get started", fontSize = 14.sp, color = Color.Gray)

        Spacer(Modifier.height(32.dp))

        // ── Full Name ──────────────────────────────────────
        OutlinedTextField(
            value         = name,
            onValueChange = { name = it },
            label         = { Text("Full Name", color = Color.Gray) },
            singleLine    = true,
            modifier      = Modifier.fillMaxWidth(),
            colors        = fieldColors
        )

        Spacer(Modifier.height(12.dp))

        // ── Phone Number ───────────────────────────────────
        OutlinedTextField(
            value         = phone,
            onValueChange = { phone = it },
            label         = { Text("Phone Number", color = Color.Gray) },
            singleLine    = true,
            modifier      = Modifier.fillMaxWidth(),
            colors        = fieldColors
        )

        Spacer(Modifier.height(12.dp))

        // ── Email ──────────────────────────────────────────
        OutlinedTextField(
            value         = email,
            onValueChange = { email = it },
            label         = { Text("Email", color = Color.Gray) },
            singleLine    = true,
            modifier      = Modifier.fillMaxWidth(),
            colors        = fieldColors
        )

        Spacer(Modifier.height(12.dp))

        // ── Password ───────────────────────────────────────
        OutlinedTextField(
            value                  = password,
            onValueChange          = { password = it },
            label                  = { Text("Password", color = Color.Gray) },
            visualTransformation   = PasswordVisualTransformation(),
            singleLine             = true,
            modifier               = Modifier.fillMaxWidth(),
            colors                 = fieldColors
        )

        Spacer(Modifier.height(12.dp))

        // ── Confirm Password ───────────────────────────────
        OutlinedTextField(
            value                  = confirmPassword,
            onValueChange          = { confirmPassword = it },
            label                  = { Text("Confirm Password", color = Color.Gray) },
            visualTransformation   = PasswordVisualTransformation(),
            singleLine             = true,
            modifier               = Modifier.fillMaxWidth(),
            colors                 = fieldColors
        )

        Spacer(Modifier.height(16.dp))

        // ── Role Selector ──────────────────────────────────
        Text("Select Role", color = Color.Gray, fontSize = 14.sp,
            modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(8.dp))
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoleChip(label = "User",               selected = selectedRole == "user",  onClick = { selectedRole = "user" })
            RoleChip(label = "Restaurant Owner",   selected = selectedRole == "owner", onClick = { selectedRole = "owner" })
        }

        Spacer(Modifier.height(8.dp))

        if (errorMsg.isNotEmpty()) {
            Text(errorMsg, color = Color.Red, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        if (authState == AuthState.Loading) {
            CircularProgressIndicator(color = orange)
        } else {
            Button(
                onClick = {
                    when {
                        name.isBlank()             -> errorMsg = "Please enter your full name"
                        phone.isBlank()            -> errorMsg = "Please enter your phone number"
                        email.isBlank()            -> errorMsg = "Please enter your email"
                        password != confirmPassword -> errorMsg = "Passwords do not match"
                        password.length < 6        -> errorMsg = "Password must be at least 6 characters"
                        else -> authViewModel.register(
                            email    = email,
                            password = password,
                            role     = selectedRole,
                            name     = name.trim(),
                            phone    = phone.trim()
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = orange)
            ) {
                Text("Register", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(Modifier.height(16.dp))
        Row {
            Text("Already have an account? ", color = Color.Gray)
            Text("Login", color = orange, modifier = Modifier.clickable { onNavigateToLogin() })
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun RoleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .border(
                width = 2.dp,
                color = if (selected) Color(0xFFFFA500) else Color.Gray,
                shape = RoundedCornerShape(8.dp)
            )
            .background(
                color = if (selected) Color(0xFFFFA500).copy(alpha = 0.15f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text  = label,
            color = if (selected) Color(0xFFFFA500) else Color.Gray,
            fontSize = 14.sp
        )
    }
}