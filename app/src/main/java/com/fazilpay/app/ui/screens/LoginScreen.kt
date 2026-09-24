package com.fazilpay.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fazilpay.app.ui.components.ContactAvatar
import com.fazilpay.app.ui.components.GlassSolidCard
import com.fazilpay.app.ui.theme.*
import com.fazilpay.app.viewmodel.AppViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(vm: AppViewModel, onLoginSuccess: () -> Unit) {
    var selectedUser by remember { mutableStateOf(vm.availableUsers.first()) }
    var pin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isAuthenticated by remember { mutableStateOf(false) }

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            delay(800)
            vm.login(selectedUser)
            onLoginSuccess()
        }
    }

    LaunchedEffect(pin) {
        if (pin.length == 4) {
            if (pin == "1234") {
                isAuthenticated = true
            } else {
                isError = true
                delay(500)
                pin = ""
                isError = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFFF8FAFC))))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().statusBarsPadding()
        ) {
            Text("Welcome to", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            Text(
                "FazilPay",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                color = AccentDark,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // User Selector
            GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .clickable { expanded = true }
                            .padding(8.dp)
                    ) {
                        ContactAvatar(selectedUser, AccentPurple, 48.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Logging in as", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                            Text(selectedUser, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        vm.availableUsers.forEach { user ->
                            DropdownMenuItem(
                                text = { Text(user, style = MaterialTheme.typography.titleMedium) },
                                onClick = {
                                    selectedUser = user
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // PIN Dots
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                for (i in 0 until 4) {
                    val isActive = i < pin.length
                    val color = when {
                        isAuthenticated -> SuccessGreen
                        isError -> DangerRed
                        isActive -> AccentBlue
                        else -> GlassBorderSubtle
                    }
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
            Text(
                if (isError) "Incorrect PIN" else if (isAuthenticated) "Welcome back!" else "Enter PIN (1234)",
                color = if (isError) DangerRed else if (isAuthenticated) SuccessGreen else TextSecondary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Biometric button simulation
            Surface(
                shape = CircleShape,
                color = AccentLight,
                modifier = Modifier
                    .size(64.dp)
                    .clickable { isAuthenticated = true }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isAuthenticated) {
                        Icon(Icons.Default.CheckCircle, "Success", tint = SuccessGreen, modifier = Modifier.size(32.dp))
                    } else {
                        Icon(Icons.Default.Fingerprint, "Fingerprint", tint = AccentBlue, modifier = Modifier.size(32.dp))
                    }
                }
            }
            Text("Tap fingerprint to unlock", style = MaterialTheme.typography.labelSmall, color = TextTertiary, modifier = Modifier.padding(top = 12.dp))

            Spacer(modifier = Modifier.height(48.dp))

            // Pin Pad
            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.navigationBarsPadding()) {
                listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { num ->
                            PinButton(num, modifier = Modifier.weight(1f)) {
                                if (pin.length < 4 && !isAuthenticated) pin += num
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.weight(1f))
                    PinButton("0", modifier = Modifier.weight(1f)) {
                        if (pin.length < 4 && !isAuthenticated) pin += "0"
                    }
                    PinButton("⌫", modifier = Modifier.weight(1f)) {
                        if (pin.isNotEmpty() && !isAuthenticated) pin = pin.dropLast(1)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PinButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.headlineMedium, fontSize = 24.sp, color = TextPrimary)
        }
    }
}
