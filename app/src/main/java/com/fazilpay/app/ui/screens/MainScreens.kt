package com.fazilpay.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fazilpay.app.data.*
import com.fazilpay.app.ui.components.*
import com.fazilpay.app.ui.theme.*
import com.fazilpay.app.viewmodel.AppViewModel
import java.util.Calendar

// ══════════════════════════════════════════════════════════════
//  HOME SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onNavigate: (String) -> Unit
) {
    val state by vm.state.collectAsState()
    val analytics = remember(state) { vm.getAnalytics() }
    val greeting = remember {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when { h < 12 -> "Good morning"; h < 17 -> "Good afternoon"; else -> "Good evening" }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 24.dp, bottom = 8.dp).statusBarsPadding()) {
                Box(
                    modifier = Modifier.size(48.dp).shadow(4.dp, CircleShape).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(AccentBlue, AccentPurple))),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = vm.currentUser.split(" ").take(2).joinToString("") { it.take(1) }.uppercase()
                    Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(greeting, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(vm.currentUser, style = MaterialTheme.typography.headlineLarge)
                }
                BadgedBox(badge = {
                    val count = state.notifications.count { !it.read }
                    if (count > 0) Badge { Text("$count") }
                }) {
                    IconButton(onClick = { onNavigate("notifications") }) {
                        Icon(Icons.Outlined.Notifications, null, tint = TextSecondary)
                    }
                }
            }
        }

        // Balance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(AccentBlue, AccentPurple)))
                        .padding(24.dp)
                ) {
                    Column {
                        Text("AVAILABLE BALANCE", style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.5.sp, color = Color.White.copy(0.8f)
                        ))
                        Spacer(Modifier.height(8.dp))
                        com.fazilpay.app.ui.components.AnimatedBalanceText(
                            balance = state.wallet.availableBalance, 
                            style = MaterialTheme.typography.displayLarge, 
                            color = Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(0.2f)
                        ) {
                            Text(
                                "${if (analytics.thisMonthNet >= 0) "↑" else "↓"} ₹${kotlin.math.abs(analytics.thisMonthNet).fmt()} this month",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium, color = Color.White
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                            BalanceStat("INCOME", "₹${analytics.monthlyReceived.fmt()}")
                            BalanceStat("SPENT", "₹${analytics.monthlySent.fmt()}")
                            BalanceStat("PENDING", "₹${state.wallet.pendingBalance.fmt()}")
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { QuickActionButton("💰", "Add Money", SuccessGreen) { onNavigate("add-money") } }
                Box(Modifier.weight(1f)) { QuickActionButton("↗️", "Send", AccentBlue) { onNavigate("send") } }
                Box(Modifier.weight(1f)) { QuickActionButton("↙️", "Request", Color(0xFF7C3AED)) { onNavigate("request") } }
                Box(Modifier.weight(1f)) { QuickActionButton("🏦", "Bank", WarningAmber) { onNavigate("bank-accounts") } }
            }
        }

        // Services
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { QuickActionButton("📱", "Mobile", Color(0xFFDB2777)) { onNavigate("send/phone") } }
                Box(Modifier.weight(1f)) { QuickActionButton("🔗", "UPI", Color(0xFF0D9488)) { onNavigate("send/upi") } }
                Box(Modifier.weight(1f)) { QuickActionButton("📷", "Scan", Color(0xFFEA580C)) { onNavigate("scan") } }
                Box(Modifier.weight(1f)) { QuickActionButton("📄", "Bills", Color(0xFF0284C7)) { onNavigate("bills") } }
            }
        }

        // People
        item {
            SectionHeader("People", "See All") { onNavigate("contacts") }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.contacts.filter { it.favorite }.take(6)) { c ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(72.dp).clickable {
                        vm.updateSendFlow { copy(method = PayMethod.PHONE, phone = c.phone, recipientName = c.name, contactId = c.id) }
                        onNavigate("send/amount")
                    }) {
                        ContactAvatar(c.name, Color(c.avatarColor), 44.dp, 14)
                        Spacer(Modifier.height(6.dp))
                        Text(c.name.split(" ").first(), style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Recent Activity
        item { SectionHeader("Recent Activity", "View All") { onNavigate("activity_tab") } }

        if (state.transactions.isEmpty()) {
            item { EmptyState("📭", "No transactions yet", "Your recent activity will appear here") }
        } else {
            items(state.transactions.take(8)) { txn ->
                TransactionItem(txn) { onNavigate("receipt/${txn.id}") }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BalanceStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.sp, color = Color.White.copy(0.65f), fontSize = 10.sp
        ))
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

// ══════════════════════════════════════════════════════════════
//  ACTIVITY SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun ActivityScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    val txns = remember(state, vm.activityTypeFilter, vm.activityStatusFilter, vm.activitySearch, vm.activitySort) {
        vm.getFilteredTxns()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search
        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, null, tint = TextTertiary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                TextField(
                    value = vm.activitySearch, onValueChange = { vm.activitySearch = it },
                    placeholder = { Text("Search transactions...", color = TextTertiary) },
                    modifier = Modifier.weight(1f), singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
        }

        // Filters
        LazyRow(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val types = listOf(null to "All", "in" to "Money In", "out" to "Money Out")
            items(types) { (key, label) ->
                FilterChipItem(label, vm.activityTypeFilter == key) {
                    vm.activityTypeFilter = key; vm.activityStatusFilter = null
                }
            }
            val statuses = listOf("success" to "Success", "pending" to "Pending", "failed" to "Failed")
            items(statuses) { (key, label) ->
                FilterChipItem(label, vm.activityStatusFilter == key) {
                    vm.activityStatusFilter = if (vm.activityStatusFilter == key) null else key
                    vm.activityTypeFilter = null
                }
            }
        }

        // Sort + count
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${txns.size} transactions", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("newest" to "New", "oldest" to "Old", "highest" to "High", "lowest" to "Low").forEach { (key, label) ->
                    FilterChipItem(label, vm.activitySort == key) { vm.activitySort = key }
                }
            }
        }

        // List
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (txns.isEmpty()) {
                item { EmptyState("🔍", "No transactions found", "Try different filters") }
            }
            items(txns, key = { it.id }) { txn ->
                TransactionItem(txn) { onNavigate("receipt/${txn.id}") }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  ANALYTICS SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun AnalyticsScreen(vm: AppViewModel) {
    val state by vm.state.collectAsState()
    val analytics = remember(state) { vm.getAnalytics() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Grid
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsStat("TOTAL SPENT", "₹${analytics.totalSpent.fmt()}", DangerRed, Modifier.weight(1f))
                AnalyticsStat("TOTAL RECEIVED", "₹${analytics.totalReceived.fmt()}", SuccessGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsStat("TRANSACTIONS", "${analytics.transactionCount}", TextPrimary, Modifier.weight(1f))
                AnalyticsStat("AVERAGE", "₹${analytics.averageTransaction.fmt()}", TextPrimary, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsStat("MONTH SENT", "₹${analytics.monthlySent.fmt()}", DangerRed, Modifier.weight(1f))
                AnalyticsStat("LARGEST", "₹${analytics.largestTransaction.fmt()}", TextPrimary, Modifier.weight(1f))
            }
        }

        // Weekly Chart
        item {
            GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
                Text("Weekly Spending", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 16.dp))
                val maxAmt = analytics.dailySpend.maxOfOrNull { it.amount } ?: 1.0
                Row(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    analytics.dailySpend.forEach { day ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val h = if (maxAmt > 0) (day.amount / maxAmt * 80).dp else 0.dp
                            Box(
                                modifier = Modifier.width(24.dp).height(h)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(Brush.verticalGradient(listOf(AccentBlue, AccentPurple)))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(day.label, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                        }
                    }
                }
            }
        }

        // Monthly Chart
        item {
            GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
                Text("Monthly Overview", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(DangerRed)); Text("Spent", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                    Box(Modifier.size(10.dp).clip(CircleShape).background(SuccessGreen)); Text("Income", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                val maxM = analytics.monthlyData.maxOfOrNull { maxOf(it.spent, it.received) } ?: 1.0
                Row(modifier = Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                    analytics.monthlyData.forEach { m ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                val hs = if (maxM > 0) (m.spent / maxM * 80).dp else 0.dp
                                Box(Modifier.width(12.dp).height(hs).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(DangerRed))
                                val hr = if (maxM > 0) (m.received / maxM * 80).dp else 0.dp
                                Box(Modifier.width(12.dp).height(hr).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(SuccessGreen))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(m.label, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                        }
                    }
                }
            }
        }

        // Category Breakdown
        item {
            GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
                Text("Spending by Category", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 16.dp))
                val sorted = analytics.categorySpend.entries.sortedByDescending { it.value }
                val maxCat = sorted.firstOrNull()?.value ?: 1.0
                val catColors = mapOf(
                    TxnCategory.FOOD to CategoryFood, TxnCategory.SHOPPING to CategoryShopping,
                    TxnCategory.BILLS to CategoryBills, TxnCategory.TRANSPORT to CategoryTransport,
                    TxnCategory.ENTERTAINMENT to CategoryEntertainment, TxnCategory.EDUCATION to CategoryEducation,
                    TxnCategory.OTHER to CategoryOther, TxnCategory.TRANSFER to CategoryTransfer
                )
                sorted.forEach { (cat, amount) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                        Text(cat.icon, fontSize = 18.sp, modifier = Modifier.width(28.dp))
                        Text(cat.label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(90.dp))
                        Box(modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.Black.copy(0.04f))) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth((amount / maxCat).toFloat()).clip(RoundedCornerShape(4.dp)).background(catColors[cat] ?: AccentBlue))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("₹${amount.fmt()}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(64.dp), textAlign = TextAlign.End)
                    }
                }
                if (sorted.isEmpty()) {
                    Text("No spending data yet", style = MaterialTheme.typography.bodySmall, color = TextTertiary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun AnalyticsStat(label: String, value: String, valueColor: Color, modifier: Modifier) {
    GlassCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = TextTertiary)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 20.sp), color = valueColor)
    }
}

// ══════════════════════════════════════════════════════════════
//  PROFILE SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun ProfileScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Avatar & Info
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp).statusBarsPadding()) {
                Box(
                    modifier = Modifier.size(80.dp).shadow(8.dp, CircleShape).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(AccentBlue, AccentPurple)))
                        .border(3.dp, Color.White.copy(0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = vm.currentUser.split(" ").take(2).joinToString("") { it.take(1) }.uppercase()
                    Text(initials, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(14.dp))
                Text(vm.currentUser, style = MaterialTheme.typography.displayMedium.copy(fontSize = 22.sp))
                Text(state.user.phone, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text(state.user.upiId, style = MaterialTheme.typography.titleSmall, color = AccentBlue)
            }
        }

        // Menu items
        item { MenuItem("🏦", AccentLight, "Bank Accounts") { onNavigate("bank-accounts") } }
        item { MenuItem("👥", PurpleBg, "Contacts") { onNavigate("contacts") } }
        item { MenuItem("🤝", WarningLight, "Loans & IOUs") { onNavigate("loans") } }
        item { MenuItem("📈", SkyBg, "Accountability & Analytics") { onNavigate("analytics_tab") } }
        item { MenuItem("🔔", WarningLight, "Notifications") { onNavigate("notifications") } }
        item {
            GlassCard(onClick = { vm.toggleDev() }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiAvatar("🛠️", PinkBg, 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Text("Developer Mode", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Switch(checked = state.settings.devMode, onCheckedChange = { vm.toggleDev() }, colors = SwitchDefaults.colors(checkedTrackColor = AccentBlue))
                }
            }
        }
        if (state.settings.devMode) {
            item { MenuItem("⚙️", WarningLight, "Simulation Controls") { onNavigate("dev-mode") } }
        }
        item { Spacer(Modifier.height(8.dp)) }
        item {
            GlassCard(onClick = {
                vm.logout()
            }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiAvatar("🚪", DangerLight, 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Text("Log Out", style = MaterialTheme.typography.titleMedium, color = DangerRed)
                }
            }
        }
        item {
            GlassCard(onClick = { vm.devReset() }, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiAvatar("🗑️", DangerLight, 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Text("Reset All Data", style = MaterialTheme.typography.titleMedium, color = DangerRed)
                }
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(24.dp).navigationBarsPadding()) {
                Text("FazilPay Ultra v2.0", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                Text("Mock application — no real money moves.", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun MenuItem(emoji: String, bgColor: Color, label: String, onClick: () -> Unit) {
    GlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(emoji, bgColor, 40.dp)
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = TextTertiary, modifier = Modifier.size(20.dp))
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  NOTIFICATIONS SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun NotificationsScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
    val state by vm.state.collectAsState()
    val unread = state.notifications.count { !it.read }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (unread > 0) {
            item {
                TextButton(onClick = { vm.markAllRead() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark all as read", color = AccentBlue)
                }
            }
        }
        if (state.notifications.isEmpty()) {
            item { EmptyState("🔔", "No notifications", "You're all caught up!") }
        }
        items(state.notifications, key = { it.id }) { notif ->
            NotificationItem(notif) {
                vm.markRead(notif.id)
                if (notif.transactionId != null && state.transactions.any { it.id == notif.transactionId }) {
                    onNavigate("receipt/${notif.transactionId}")
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

// ══════════════════════════════════════════════════════════════
//  BANK ACCOUNTS SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun BankAccountsScreen(vm: AppViewModel) {
    val state by vm.state.collectAsState()
    var newName by remember { mutableStateOf("") }
    var newAcct by remember { mutableStateOf("") }
    var newIfsc by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(state.bankAccounts, key = { it.id }) { bank ->
            GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiAvatar(bank.bankIcon, AccentLight, 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bank.bankName, style = MaterialTheme.typography.titleMedium)
                        Text("${bank.accountNumber} • ${bank.type} • ${bank.ifsc}", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                    }
                    if (bank.isPrimary) {
                        Surface(shape = RoundedCornerShape(12.dp), color = AccentLight) {
                            Text("PRIMARY", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = AccentBlue)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!bank.isPrimary) {
                        TextButton(onClick = { vm.setPrimaryBank(bank.id) }) { Text("Set Primary", color = AccentBlue) }
                    }
                    TextButton(onClick = { vm.removeBank(bank.id) }) { Text("Remove", color = DangerRed) }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Add New Account", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 12.dp))
                OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Bank Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = newAcct, onValueChange = { newAcct = it }, label = { Text("Account Number") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = newIfsc, onValueChange = { newIfsc = it }, label = { Text("IFSC Code") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true)
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Add Account") {
                    if (newName.isNotBlank() && newAcct.isNotBlank()) {
                        vm.addBank(newName, newAcct, newIfsc)
                        newName = ""; newAcct = ""; newIfsc = ""
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

// ══════════════════════════════════════════════════════════════
//  CONTACTS SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun ContactsScreen(vm: AppViewModel, onNavigate: (String) -> Unit) {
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
                        placeholder = { Text("Search contacts...", color = TextTertiary) },
                        modifier = Modifier.weight(1f), singleLine = true,
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { c ->
            ContactItem(c, onClick = {
                vm.updateSendFlow { copy(method = PayMethod.PHONE, phone = c.phone, recipientName = c.name, contactId = c.id) }
                onNavigate("send/amount")
            }, trailing = {
                IconButton(onClick = { vm.toggleFavorite(c.id) }) {
                    Text(if (c.favorite) "★" else "☆", color = WarningAmber, fontSize = 20.sp)
                }
            })
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

// ══════════════════════════════════════════════════════════════
//  DEV MODE SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun DevModeScreen(vm: AppViewModel) {
    val state by vm.state.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = WarningAmber.copy(0.06f), border = BorderStroke(1.5.dp, WarningAmber.copy(0.4f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("⚙️ Payment Simulation", style = MaterialTheme.typography.headlineSmall, color = WarningAmber, modifier = Modifier.padding(bottom = 12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { DevButton("✅ Success") { vm.devSuccess() } }
                        Box(Modifier.weight(1f)) { DevButton("⏳ Pending") { vm.devPending() } }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { DevButton("❌ Failure") { vm.devFailure() } }
                        Box(Modifier.weight(1f)) { DevButton("↙️ Incoming") { vm.devIncoming() } }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { DevButton("↩️ Refund") { vm.devRefund() } }
                        Box(Modifier.weight(1f)) { DevButton("🔔 Notification") { vm.devGenNotif() } }
                    }
                }
            }
        }

        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = WarningAmber.copy(0.06f), border = BorderStroke(1.5.dp, WarningAmber.copy(0.4f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📊 Data Controls", style = MaterialTheme.typography.headlineSmall, color = WarningAmber, modifier = Modifier.padding(bottom = 12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { DevButton("📝 Gen 10 Txns") { vm.devGenTxns() } }
                        Box(Modifier.weight(1f)) { DevButton("🏦 Add Bank") { vm.devAddBank() } }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { DevButton("🗑️ Clear Txns", true) { vm.devClearTxns() } }
                        Box(Modifier.weight(1f)) { DevButton("🔄 Reset All", true) { vm.devReset() } }
                    }
                }
            }
        }

        // Current State
        item {
            GlassSolidCard(modifier = Modifier.fillMaxWidth()) {
                Text("Current State", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 12.dp))
                ReceiptRow("Balance", "₹${state.wallet.balance.fmtFull()}")
                ReceiptRow("Available", "₹${state.wallet.availableBalance.fmtFull()}")
                ReceiptRow("Pending", "₹${state.wallet.pendingBalance.fmtFull()}")
                ReceiptRow("Transactions", "${state.transactions.size}")
                ReceiptRow("Contacts", "${state.contacts.size}")
                ReceiptRow("Bank Accounts", "${state.bankAccounts.size}")
                ReceiptRow("Notifications", "${state.notifications.size} (${state.notifications.count { !it.read }} unread)")
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
