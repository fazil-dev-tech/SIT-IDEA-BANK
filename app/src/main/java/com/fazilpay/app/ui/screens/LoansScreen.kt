package com.fazilpay.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.fazilpay.app.data.Loan
import com.fazilpay.app.ui.components.EmojiAvatar
import com.fazilpay.app.ui.components.GlassCard
import com.fazilpay.app.ui.components.PrimaryButton
import com.fazilpay.app.ui.theme.*
import com.fazilpay.app.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoansScreen(vm: AppViewModel, onBack: () -> Unit) {
    val state by vm.state.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                "Friend Loans & IOUs",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            if (state.loans.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    EmojiAvatar("🤝", AccentLight, 80.dp)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("No active loans", style = MaterialTheme.typography.titleLarge)
                    Text("Track money you lent to friends or borrowed from them.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.loans, key = { it.id }) { loan ->
                        Column {
                            LoanItem(loan) {
                                vm.settleLoan(loan.id)
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp).navigationBarsPadding(),
                containerColor = AccentBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Loan")
            }
        }
    }

    if (showAddDialog) {
        AddLoanDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, amount, givenByMe ->
                vm.addLoan(name, amount, givenByMe)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun LoanItem(loan: Loan, onSettle: () -> Unit) {
    val isOwedToMe = loan.givenByMe
    val color = if (loan.settled) TextTertiary else if (isOwedToMe) SuccessGreen else DangerRed
    val icon = if (isOwedToMe) "↗️" else "↙️"
    
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(
                if (loan.settled) "✅" else icon,
                if (loan.settled) GlassBorderSubtle else if (isOwedToMe) SuccessLight else DangerLight,
                48.dp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(loan.friendName, style = MaterialTheme.typography.titleMedium, color = if (loan.settled) TextTertiary else TextPrimary)
                Text(
                    if (loan.settled) "Settled" else if (isOwedToMe) "Owes you" else "You owe",
                    style = MaterialTheme.typography.bodySmall,
                    color = color
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "₹${loan.amount}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (loan.settled) TextTertiary else TextPrimary
                )
                if (!loan.settled) {
                    TextButton(onClick = onSettle) {
                        Text("Settle", color = AccentBlue)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanDialog(onDismiss: () -> Unit, onAdd: (String, Double, Boolean) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var givenByMe by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Record a Loan", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 16.dp))
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Friend's Name") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
                
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (₹)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    FilterChip(
                        selected = givenByMe,
                        onClick = { givenByMe = true },
                        label = { Text("I lent money") }
                    )
                    FilterChip(
                        selected = !givenByMe,
                        onClick = { givenByMe = false },
                        label = { Text("I borrowed money") }
                    )
                }

                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) {
                        Text("Cancel", color = TextSecondary)
                    }
                    PrimaryButton(
                        text = "Save",
                        modifier = Modifier.width(100.dp),
                        enabled = name.isNotBlank() && amountStr.toDoubleOrNull() != null
                    ) {
                        amountStr.toDoubleOrNull()?.let { onAdd(name, it, givenByMe) }
                    }
                }
            }
        }
    }
}
