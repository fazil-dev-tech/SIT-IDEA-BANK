package com.fazilpay.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fazilpay.app.data.*
import com.fazilpay.app.ui.components.*
import com.fazilpay.app.ui.theme.*
import com.fazilpay.app.viewmodel.AppViewModel

// ══════════════════════════════════════════════════════════════
//  SEND METHOD SELECT
// ══════════════════════════════════════════════════════════════

@Composable
fun SendMethodScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            MethodCard("📱", AccentLight, "Send to Phone", "Pay using mobile number") {
                vm.updateSendFlow { copy(method = PayMethod.PHONE) }
                onNavigate("send/phone")
            }
        }
        item {
            MethodCard("🔗", TealBg, "Send to UPI ID", "Pay using UPI address") {
                vm.updateSendFlow { copy(method = PayMethod.UPI) }
                onNavigate("send/upi")
            }
        }
        item {
            MethodCard("🏦", WarningLight, "Bank Transfer", "Send directly to bank account") {
                vm.updateSendFlow { copy(method = PayMethod.BANK) }
                onNavigate("send/bank")
            }
        }

        item { SectionHeader("Recent Recipients") }
        items(state.contacts.take(5)) { c ->
            ContactItem(c, onClick = {
                vm.updateSendFlow { copy(method = PayMethod.PHONE, phone = c.phone, recipientName = c.name, contactId = c.id) }
                onNavigate("send/amount")
            })
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  SEND TO PHONE
// ══════════════════════════════════════════════════════════════

@Composable
fun SendPhoneScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    var search by remember { mutableStateOf("") }
    val filtered = remember(state, search) {
        if (search.isBlank()) state.contacts
        else state.contacts.filter { it.name.contains(search, true) || it.phone.contains(search) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = TextTertiary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    TextField(
                        value = search, onValueChange = { search = it },
                        placeholder = { Text("Search or enter phone number", color = TextTertiary) },
                        modifier = Modifier.weight(1f), singleLine = true,
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { c ->
            ContactItem(c, onClick = {
                vm.updateSendFlow { copy(phone = c.phone, recipientName = c.name, contactId = c.id) }
                onNavigate("send/amount")
            })
        }
        item {
            PrimaryButton("Enter Phone Manually") {
                if (search.length >= 10) {
                    vm.updateSendFlow { copy(phone = search, recipientName = search) }
                    onNavigate("send/amount")
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  SEND TO UPI
// ══════════════════════════════════════════════════════════════

@Composable
fun SendUPIScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    var upiInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("UPI ID", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = upiInput, onValueChange = { upiInput = it },
                placeholder = { Text("e.g. name@demopay") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true
            )
            Text("Enter the recipient's UPI ID", style = MaterialTheme.typography.bodySmall, color = TextTertiary, modifier = Modifier.padding(top = 6.dp))
        }
        item { SectionHeader("Saved UPI IDs") }
        items(state.contacts.filter { it.upiId.isNotBlank() }.take(6)) { c ->
            ContactItem(c, onClick = {
                vm.updateSendFlow { copy(upiId = c.upiId, recipientName = c.name) }
                onNavigate("send/amount")
            })
        }
        item {
            PrimaryButton("Proceed") {
                if (upiInput.contains("@")) {
                    vm.updateSendFlow { copy(upiId = upiInput, recipientName = upiInput.substringBefore("@")) }
                    onNavigate("send/amount")
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  SEND TO BANK
// ══════════════════════════════════════════════════════════════

@Composable
fun SendBankScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    var recipientName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Recipient Name", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = recipientName, onValueChange = { recipientName = it },
                placeholder = { Text("Enter name") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true
            )
        }
        item { SectionHeader("Select Bank Account") }
        items(state.bankAccounts, key = { it.id }) { bank ->
            BankCard(bank, selected = false) {
                if (recipientName.isNotBlank()) {
                    vm.updateSendFlow { copy(bankAccountId = bank.id, recipientName = recipientName) }
                    onNavigate("send/amount")
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  ENTER AMOUNT
// ══════════════════════════════════════════════════════════════

@Composable
fun SendAmountScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    var amountText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TxnCategory.OTHER) }
    val sendFlow = vm.sendFlow

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        // Recipient header
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
            Text("Sending to", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(sendFlow.recipientName.ifEmpty { "Recipient" }, style = MaterialTheme.typography.headlineMedium)
        }

        // Amount input
        OutlinedTextField(
            value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
            placeholder = { Text("0", style = MaterialTheme.typography.displayLarge.copy(color = TextTertiary), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.displayLarge.copy(textAlign = TextAlign.Center),
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(0.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent)
        )
        Text("Available: ₹${state.wallet.availableBalance.fmtFull()}", style = MaterialTheme.typography.bodySmall, color = TextTertiary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))

        Spacer(Modifier.height(20.dp))

        // Message
        Text("Message (optional)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = message, onValueChange = { message = it },
            placeholder = { Text("What's this for?") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        // Category
        Text("Category", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TxnCategory.entries.filter { it != TxnCategory.TRANSFER }) { cat ->
                FilterChipItem("${cat.icon} ${cat.label}", selectedCategory == cat) { selectedCategory = cat }
            }
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(20.dp))

        PrimaryButton("Review Payment") {
            val amount = amountText.toDoubleOrNull() ?: 0.0
            if (amount > 0 && amount <= state.wallet.availableBalance) {
                vm.updateSendFlow { copy(amount = amount, message = message, category = selectedCategory) }
                onNavigate("send/review")
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  REVIEW SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun SendReviewScreen(vm: AppViewModel, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    val f = vm.sendFlow

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
            // Header
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Text("You're paying", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                Text("₹${f.amount.fmtFull()}", style = MaterialTheme.typography.displayLarge)
                Text(f.recipientName, style = MaterialTheme.typography.titleMedium)
            }
            Divider(color = Color.Black.copy(0.04f))
            Spacer(Modifier.height(8.dp))
            ReceiptRow("Method", f.method.name)
            if (f.phone.isNotBlank()) ReceiptRow("Phone", f.phone)
            if (f.upiId.isNotBlank()) ReceiptRow("UPI ID", f.upiId)
            ReceiptRow("Category", "${f.category.icon} ${f.category.label}")
            if (f.message.isNotBlank()) ReceiptRow("Message", f.message)
            ReceiptRow("Balance After", "₹${(state.wallet.availableBalance - f.amount).fmtFull()}")
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton("Cancel", modifier = Modifier.weight(1f)) { onBack() }
            PrimaryButton("Confirm & Pay", modifier = Modifier.weight(1f)) {
                onNavigate("send/processing")
                vm.sendMoney { outcome, txnId ->
                    // ViewModel handles navigation via processingStatus
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  PROCESSING SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun ProcessingScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val status = vm.processingStatus
    val f = vm.sendFlow

    // Auto-navigate to result when done
    LaunchedEffect(status) {
        if (status == TxnStatus.SUCCESS || status == TxnStatus.PENDING || status == TxnStatus.FAILED) {
            kotlinx.coroutines.delay(400)
            onNavigate("send/result")
        }
    }

    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.2f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1000),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val isVerifying = status == TxnStatus.VERIFYING
        val accentColor = if (isVerifying) SuccessGreen else AccentBlue

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f))
            )
            CircularProgressIndicator(
                modifier = Modifier.size(80.dp),
                strokeWidth = 4.dp,
                color = accentColor,
                trackColor = Color.Black.copy(0.06f)
            )
        }
        Spacer(Modifier.height(32.dp))

        Text(
            when (status) {
                TxnStatus.PROCESSING -> "Processing payment..."
                TxnStatus.VERIFYING -> "Verifying transaction..."
                else -> "Initiating payment..."
            },
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        Text("₹${f.amount.fmtFull()} to ${f.recipientName}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

// ══════════════════════════════════════════════════════════════
//  RESULT SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun ResultScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val f = vm.sendFlow
    val outcome = f.outcome ?: vm.processingStatus ?: TxnStatus.SUCCESS
    val statusIcon = when (outcome) { TxnStatus.SUCCESS -> "✓"; TxnStatus.PENDING -> "⏳"; else -> "✗" }
    val statusLabel = when (outcome) { TxnStatus.SUCCESS -> "Payment Successful"; TxnStatus.PENDING -> "Payment Pending"; else -> "Payment Failed" }
    val statusColor = when (outcome) { TxnStatus.SUCCESS -> SuccessGreen; TxnStatus.PENDING -> WarningAmber; else -> DangerRed }
    val statusBg = when (outcome) { TxnStatus.SUCCESS -> SuccessLight; TxnStatus.PENDING -> WarningLight; else -> DangerLight }

    var visible by remember { mutableStateOf(false) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        visible = true
        if (outcome == TxnStatus.SUCCESS) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Status icon
        androidx.compose.animation.AnimatedVisibility(
            visible = visible,
            enter = androidx.compose.animation.scaleIn(initialScale = 0.3f) + androidx.compose.animation.fadeIn()
        ) {
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(statusBg),
                contentAlignment = Alignment.Center
            ) {
                Text(statusIcon, fontSize = 48.sp, color = statusColor)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(statusLabel, style = MaterialTheme.typography.headlineMedium, color = statusColor)
        Spacer(Modifier.height(8.dp))
        Text("₹${f.amount.fmtFull()}", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            "${when (outcome) { TxnStatus.SUCCESS -> "Sent to"; TxnStatus.PENDING -> "Pending to"; else -> "Failed to send to" }} ${f.recipientName}",
            style = MaterialTheme.typography.bodyMedium, color = TextSecondary
        )

        Spacer(Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            if (f.txnId != null) {
                SecondaryButton("View Receipt", modifier = Modifier.weight(1f)) { onNavigate("receipt/${f.txnId}") }
            }
            PrimaryButton("Done", modifier = Modifier.weight(1f)) {
                vm.resetSendFlow()
                vm.processingStatus = null
                onNavigate("home")
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  ADD MONEY SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun AddMoneyScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    var amountText by remember { mutableStateOf("") }
    var selectedBankId by remember { mutableStateOf(state.bankAccounts.firstOrNull()?.id ?: "") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        // Current balance
        GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Current Balance", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text("₹${state.wallet.availableBalance.fmtFull()}", style = MaterialTheme.typography.displayMedium)
            }
        }

        Spacer(Modifier.height(20.dp))

        // Amount
        Text("Amount to Add", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
            placeholder = { Text("0", style = MaterialTheme.typography.displayLarge.copy(color = TextTertiary), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.displayLarge.copy(textAlign = TextAlign.Center),
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(0.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent)
        )

        // Quick amounts
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 12.dp)) {
            listOf(500, 1000, 2000, 5000).forEach { amt ->
                FilterChipItem("+₹${amt}", false) { amountText = amt.toString() }
            }
        }

        Spacer(Modifier.height(12.dp))
        SectionHeader("Select Bank Account")
        Spacer(Modifier.height(8.dp))

        state.bankAccounts.forEach { bank ->
            BankCard(bank, selected = selectedBankId == bank.id) { selectedBankId = bank.id }
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(20.dp))

        PrimaryButton("Add Money") {
            val amount = amountText.toDoubleOrNull() ?: 0.0
            if (amount > 0 && selectedBankId.isNotBlank()) {
                vm.updateSendFlow { copy(amount = amount, recipientName = "Your Wallet") }
                onNavigate("send/processing")
                vm.addMoney(amount, selectedBankId) { _, _ -> }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  REQUEST MONEY SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun RequestMoneyScreen(vm: AppViewModel, onBack: () -> Unit) {
    val state by vm.state.collectAsState()
    var amountText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Amount", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                placeholder = { Text("0", style = MaterialTheme.typography.displayLarge.copy(color = TextTertiary), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.displayLarge.copy(textAlign = TextAlign.Center),
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(0.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent)
            )
        }
        item {
            Text("Message (optional)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = message, onValueChange = { message = it },
                placeholder = { Text("Reason for request") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true
            )
        }
        item { SectionHeader("Request From") }
        items(state.contacts) { c ->
            ContactItem(c, onClick = {
                val amount = amountText.toDoubleOrNull() ?: 0.0
                if (amount > 0) {
                    vm.requestMoney(c.id, amount, message)
                    onBack()
                }
            })
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  RECEIPT SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun ReceiptScreen(vm: AppViewModel, txnId: String, onBack: () -> Unit) {
    val state by vm.state.collectAsState()
    val txn = remember(state) { state.transactions.find { it.id == txnId } }

    if (txn == null) {
        EmptyState("📄", "Transaction not found", "This transaction may have been removed")
        return
    }

    val isCredit = txn.type == TxnType.RECEIVE || txn.type == TxnType.ADD
    val statusIcon = when (txn.status) {
        TxnStatus.SUCCESS -> "✓"; TxnStatus.PENDING, TxnStatus.PROCESSING, TxnStatus.VERIFYING, TxnStatus.INITIATED -> "⏳"
        TxnStatus.FAILED -> "✗"; TxnStatus.CANCELLED -> "🚫"; TxnStatus.REFUNDED -> "↩️"
    }
    val statusColor = when (txn.status) {
        TxnStatus.SUCCESS, TxnStatus.REFUNDED -> SuccessGreen
        TxnStatus.FAILED, TxnStatus.CANCELLED -> DangerRed
        else -> WarningAmber
    }
    val statusBg = when (txn.status) {
        TxnStatus.SUCCESS, TxnStatus.REFUNDED -> SuccessLight
        TxnStatus.FAILED, TxnStatus.CANCELLED -> DangerLight
        else -> WarningLight
    }
    val canRefund = txn.type == TxnType.SEND && txn.status == TxnStatus.SUCCESS
    val canCancel = txn.status == TxnStatus.PENDING || txn.status == TxnStatus.INITIATED

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
            // Status header
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(statusBg),
                    contentAlignment = Alignment.Center
                ) { Text(statusIcon, fontSize = 32.sp, color = statusColor) }
                Spacer(Modifier.height(16.dp))
                Text("${if (isCredit) "+" else "-"}₹${txn.amount.fmtFull()}", style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    txn.status.name.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium, color = statusColor
                )
            }

            Divider(color = Color.Black.copy(0.04f))
            Spacer(Modifier.height(8.dp))

            ReceiptRow("Type", txn.type.name.lowercase().replaceFirstChar { it.uppercase() })
            ReceiptRow("From", txn.sender.name)
            ReceiptRow("To", txn.receiver.name)
            if (txn.phoneNumber.isNotBlank()) ReceiptRow("Phone", txn.phoneNumber)
            if (txn.upiId.isNotBlank()) ReceiptRow("UPI ID", txn.upiId)
            ReceiptRow("Method", txn.method.name)
            ReceiptRow("Category", "${txn.category.icon} ${txn.category.label}")
            if (txn.message.isNotBlank()) ReceiptRow("Message", txn.message)
            ReceiptRow("Transaction ID", txn.id)
            ReceiptRow("Reference ID", txn.referenceId)
            ReceiptRow("Date & Time", formatDateTime(txn.timestamp))
            if (txn.completedAt != null) ReceiptRow("Completed At", formatDateTime(txn.completedAt!!))
        }

        Spacer(Modifier.height(16.dp))

        if (canRefund) {
            SecondaryButton("↩️ Refund") {
                vm.refundTransaction(txn.id)
                onBack()
            }
            Spacer(Modifier.height(8.dp))
        }
        if (canCancel) {
            DangerButton("Cancel Payment") {
                vm.cancelPayment(txn.id)
                onBack()
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  SCAN SCREEN (Simulated)
// ══════════════════════════════════════════════════════════════

@Composable
fun ScanScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        Box(
            modifier = Modifier.size(200.dp).border(3.dp, AccentBlue.copy(0.5f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) { Text("📷", fontSize = 48.sp, modifier = Modifier.graphicsLayer(alpha = 0.4f)) }

        Spacer(Modifier.height(16.dp))
        Text("Scan QR Code", style = MaterialTheme.typography.headlineMedium)
        Text("Point camera at a QR code to pay", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

        Surface(
            modifier = Modifier.padding(top = 16.dp), shape = RoundedCornerShape(12.dp), color = WarningLight
        ) {
            Text("⚠️ Simulated — tap a contact to pay", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, color = WarningAmber)
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader("Quick Pay")
        state.contacts.take(4).forEach { c ->
            ContactItem(c, onClick = {
                vm.updateSendFlow { copy(method = PayMethod.UPI, upiId = c.upiId, recipientName = c.name) }
                onNavigate("send/amount")
            })
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  BILLS SCREEN (Simulated)
// ══════════════════════════════════════════════════════════════

@Composable
fun BillsScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    data class BillInfo(val icon: String, val label: String, val cat: TxnCategory)
    val bills = listOf(
        BillInfo("💡", "Electricity", TxnCategory.BILLS), BillInfo("📱", "Mobile", TxnCategory.BILLS),
        BillInfo("🌐", "Internet", TxnCategory.BILLS), BillInfo("💧", "Water", TxnCategory.BILLS),
        BillInfo("📺", "DTH / TV", TxnCategory.ENTERTAINMENT), BillInfo("⛽", "Gas", TxnCategory.BILLS),
        BillInfo("🏠", "Rent", TxnCategory.BILLS), BillInfo("🛡️", "Insurance", TxnCategory.BILLS),
        BillInfo("🎓", "Education", TxnCategory.EDUCATION)
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(bills) { bill ->
            GlassCard(onClick = {
                vm.updateSendFlow { copy(method = PayMethod.UPI, recipientName = "${bill.label} Bill", category = bill.cat) }
                onNavigate("send/amount")
            }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(bill.icon, fontSize = 28.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(bill.label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
