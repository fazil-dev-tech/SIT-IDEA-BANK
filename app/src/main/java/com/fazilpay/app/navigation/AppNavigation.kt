package com.fazilpay.app.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.fazilpay.app.ui.components.*
import com.fazilpay.app.ui.screens.*
import com.fazilpay.app.ui.theme.*
import com.fazilpay.app.viewmodel.AppViewModel

// ══════════════════════════════════════════════════════════════
//  APP NAVIGATION HOST
// ══════════════════════════════════════════════════════════════

data class BottomNavItem(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
    BottomNavItem("activity_tab", "Activity", Icons.Outlined.History, Icons.Filled.History),
    BottomNavItem("send", "Pay", Icons.Outlined.Send, Icons.Filled.Send),
    BottomNavItem("analytics_tab", "Analytics", Icons.Outlined.PieChart, Icons.Filled.PieChart),
    BottomNavItem("profile_tab", "Profile", Icons.Outlined.Person, Icons.Filled.Person),
)

private val mainTabs = setOf("home", "activity_tab", "analytics_tab", "profile_tab", "send")

@Composable
fun AppNavigation(vm: AppViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"
    val showBottomBar = currentRoute in mainTabs
    val state by vm.state.collectAsState()

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                GlassBottomBar(navController, currentRoute, vm)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFFF8FAFC))))
                .padding(padding)
        ) {
            // Ambient glow
            Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(AccentBlue.copy(alpha=0.08f), Color.Transparent), radius = 1000f)))
            NavHost(
                navController = navController,
                startDestination = if (vm.isLoggedIn) "home" else "login",
                enterTransition = { slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 3 }) + fadeIn() },
                popExitTransition = { fadeOut() }
            ) {
                // ── Login ──
                composable("login") {
                    com.fazilpay.app.ui.screens.LoginScreen(vm = vm, onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    })
                }

                // ── Main Tabs ──
                composable("home") {
                    HomeScreen(vm) { route -> navController.navigate(route) }
                }
                composable("activity_tab") {
                    Column {
                        ScreenHeader("Activity")
                        ActivityScreen(vm) { route -> navController.navigate(route) }
                    }
                }
                composable("analytics_tab") {
                    Column {
                        ScreenHeader("Analytics")
                        AnalyticsScreen(vm)
                    }
                }
                composable("profile_tab") {
                    Column {
                        ScreenHeader("Profile")
                        ProfileScreen(vm) { route -> navController.navigate(route) }
                    }
                }
                
                composable("loans") {
                    com.fazilpay.app.ui.screens.LoansScreen(vm) {
                        navController.popBackStack()
                    }
                }

                // ── Send Flow ──
                composable("send") {
                    Column {
                        ScreenHeader("Send Money", true) { navController.popBackStack() }
                        SendMethodScreen(vm) { route -> navController.navigate(route) }
                    }
                }
                composable("send/phone") {
                    Column {
                        ScreenHeader("Send to Phone", true) { navController.popBackStack() }
                        SendPhoneScreen(vm) { route -> navController.navigate(route) }
                    }
                }
                composable("send/upi") {
                    Column {
                        ScreenHeader("Send to UPI", true) { navController.popBackStack() }
                        SendUPIScreen(vm) { route -> navController.navigate(route) }
                    }
                }
                composable("send/bank") {
                    Column {
                        ScreenHeader("Bank Transfer", true) { navController.popBackStack() }
                        SendBankScreen(vm) { route -> navController.navigate(route) }
                    }
                }
                composable("send/amount") {
                    Column {
                        ScreenHeader("Enter Amount", true) { navController.popBackStack() }
                        SendAmountScreen(vm) { route -> navController.navigate(route) }
                    }
                }
                composable("send/review") {
                    Column {
                        ScreenHeader("Review", true) { navController.popBackStack() }
                        SendReviewScreen(vm, onBack = { navController.popBackStack() }) { route -> navController.navigate(route) }
                    }
                }
                composable("send/processing") {
                    ProcessingScreen(vm) { route ->
                        navController.navigate(route) {
                            popUpTo("home") { inclusive = false }
                        }
                    }
                }
                composable("send/result") {
                    ResultScreen(vm) { route ->
                        if (route == "home") {
                            navController.navigate("home") { popUpTo("home") { inclusive = true } }
                        } else navController.navigate(route)
                    }
                }

                // ── Add Money ──
                composable("add-money") {
                    Column {
                        ScreenHeader("Add Money", true) { navController.popBackStack() }
                        AddMoneyScreen(vm) { route -> navController.navigate(route) }
                    }
                }

                // ── Request ──
                composable("request") {
                    Column {
                        ScreenHeader("Request Money", true) { navController.popBackStack() }
                        RequestMoneyScreen(vm) { navController.popBackStack() }
                    }
                }

                // ── Receipt ──
                composable("receipt/{txnId}") { backStackEntry ->
                    val txnId = backStackEntry.arguments?.getString("txnId") ?: ""
                    Column {
                        ScreenHeader("Receipt", true) { navController.popBackStack() }
                        ReceiptScreen(vm, txnId) { navController.popBackStack() }
                    }
                }

                // ── Notifications ──
                composable("notifications") {
                    Column {
                        ScreenHeader("Notifications", true) { navController.popBackStack() }
                        NotificationsScreen(vm) { route -> navController.navigate(route) }
                    }
                }

                // ── Bank Accounts ──
                composable("bank-accounts") {
                    Column {
                        ScreenHeader("Bank Accounts", true) { navController.popBackStack() }
                        BankAccountsScreen(vm)
                    }
                }

                // ── Contacts ──
                composable("contacts") {
                    Column {
                        ScreenHeader("Contacts", true) { navController.popBackStack() }
                        ContactsScreen(vm) { route -> navController.navigate(route) }
                    }
                }

                // ── Scan ──
                composable("scan") {
                    Column {
                        ScreenHeader("Scan & Pay", true) { navController.popBackStack() }
                        ScanScreen(vm) { route -> navController.navigate(route) }
                    }
                }

                // ── Bills ──
                composable("bills") {
                    Column {
                        ScreenHeader("Bills & Recharges", true) { navController.popBackStack() }
                        BillsScreen(vm) { route -> navController.navigate(route) }
                    }
                }

                // ── Dev Mode ──
                composable("dev-mode") {
                    Column {
                        ScreenHeader("Developer Controls", true) { navController.popBackStack() }
                        DevModeScreen(vm)
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  GLASS BOTTOM NAV BAR
// ══════════════════════════════════════════════════════════════

@Composable
private fun GlassBottomBar(navController: NavHostController, currentRoute: String, vm: AppViewModel) {
    val unread by vm.unreadCount.collectAsState()

    Surface(
        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = GlassHeavy,
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { item ->
                val selected = currentRoute == item.route
                val isPay = item.route == "send"

                if (isPay) {
                    // Pay button — circular gradient
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(AccentBlue, AccentPurple)))
                            .clickable { navController.navigate(item.route) { launchSingleTop = true } },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.selectedIcon, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                navController.navigate(item.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            .padding(vertical = 6.dp)
                    ) {
                        BadgedBox(badge = {
                            if (item.route == "home" && unread > 0) {
                                Badge { Text("$unread", fontSize = 9.sp) }
                            }
                        }) {
                            Icon(
                                if (selected) item.selectedIcon else item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(22.dp),
                                tint = if (selected) AccentBlue else TextTertiary
                            )
                        }
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (selected) AccentBlue else TextTertiary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  SCREEN HEADER
// ══════════════════════════════════════════════════════════════

@Composable
fun ScreenHeader(title: String, showBack: Boolean = false, onBack: (() -> Unit)? = null) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = GlassHeavy,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, GlassBorderSubtle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack && onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary)
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
        }
    }
}
