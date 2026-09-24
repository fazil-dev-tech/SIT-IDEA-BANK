package com.fazilpay.app.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fazilpay.app.data.*
import com.fazilpay.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.ui.draw.scale

import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

// ══════════════════════════════════════════════════════════════
//  REUSABLE GLASS COMPONENTS
// ══════════════════════════════════════════════════════════════

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed && onClick != null) 0.97f else 1f, label = "scale", animationSpec = tween(100))
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(isPressed) {
        if (isPressed && onClick != null) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .scale(scale)
            .shadow(16.dp, shape, ambientColor = AccentBlue.copy(0.04f), spotColor = AccentBlue.copy(0.08f))
            .then(if (onClick != null) Modifier.clickable(interactionSource = interactionSource, indication = rememberRipple(color = AccentBlue), onClick = onClick) else Modifier),
        shape = shape,
        color = Color.White.copy(alpha = 0.65f),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Brush.linearGradient(listOf(Color.White, Color.White.copy(0.3f)))),
    ) {
        Box(modifier = Modifier.background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.8f), Color.White.copy(alpha = 0.4f))))) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun GlassSolidCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed && onClick != null) 0.97f else 1f, label = "scale", animationSpec = tween(100))
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(isPressed) {
        if (isPressed && onClick != null) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .scale(scale)
            .shadow(24.dp, shape, ambientColor = AccentPurple.copy(0.05f), spotColor = AccentBlue.copy(0.12f))
            .then(if (onClick != null) Modifier.clickable(interactionSource = interactionSource, indication = rememberRipple(color = AccentBlue), onClick = onClick) else Modifier),
        shape = shape,
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(Color.White, GlassBorderSubtle))),
    ) {
        Box(modifier = Modifier.background(Brush.radialGradient(listOf(Color.White, Color(0xFFF8FAFC))))) {
            Column(modifier = Modifier.padding(18.dp), content = content)
        }
    }
}

@Composable
fun AnimatedBalanceText(balance: Double, style: androidx.compose.ui.text.TextStyle, color: Color) {
    val animatedBalance by animateFloatAsState(
        targetValue = balance.toFloat(),
        animationSpec = tween(durationMillis = 1000),
        label = "balanceAnim"
    )
    Text("₹${animatedBalance.toDouble().fmtFull()}", style = style, color = color)
}

// ── Avatar ──
@Composable
fun ContactAvatar(
    name: String,
    color: Color,
    size: Dp = 48.dp,
    fontSize: Int = 18
) {
    val initials = name.split(" ").take(2).joinToString("") { it.take(1) }.uppercase()
    Box(
        modifier = Modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize.sp)
    }
}

@Composable
fun EmojiAvatar(emoji: String, bgColor: Color, size: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (size.value * 0.45).sp)
    }
}

// ── Transaction Item ──
@Composable
fun TransactionItem(txn: Transaction, onClick: () -> Unit) {
    val isCredit = txn.type == TxnType.RECEIVE || txn.type == TxnType.ADD
    val name = if (isCredit) {
        if (txn.type == TxnType.ADD) "Wallet Top-up" else txn.sender.name
    } else txn.receiver.name
    val icon = if (isCredit) { if (txn.type == TxnType.ADD) "💰" else "↙️" } else { if (txn.type == TxnType.BILL) "📄" else "↗️" }
    val avatarColor = if (isCredit) {
        if (txn.type == TxnType.ADD) SuccessGreen else AccentBlue
    } else TextSecondary

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(icon, avatarColor.copy(alpha = 0.15f), 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${txn.category.icon} ${txn.method.name}", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                    Text(" • ", color = TextTertiary, fontSize = 10.sp)
                    Text(timeAgo(txn.timestamp), style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${if (isCredit) "+" else "-"}₹${txn.amount.fmt()}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isCredit) SuccessGreen else TextPrimary
                )
                Text(
                    txn.status.name.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall,
                    color = when (txn.status) {
                        TxnStatus.SUCCESS -> SuccessGreen
                        TxnStatus.PENDING, TxnStatus.PROCESSING, TxnStatus.VERIFYING, TxnStatus.INITIATED -> WarningAmber
                        TxnStatus.FAILED -> DangerRed
                        TxnStatus.CANCELLED -> TextTertiary
                        TxnStatus.REFUNDED -> AccentBlue
                    }
                )
            }
        }
    }
}

// ── Quick Action Button ──
@Composable
fun QuickActionButton(
    emoji: String,
    label: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            EmojiAvatar(emoji, bgColor.copy(alpha = 0.2f), 44.dp)
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, textAlign = TextAlign.Center)
        }
    }
}

// ── Filter Chip ──
@Composable
fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val bgColor = if (selected) AccentBlue else GlassBg
    val textColor = if (selected) Color.White else TextSecondary
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = if (!selected) androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle) else null,
        shadowElevation = if (selected) 4.dp else 0.dp
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium, color = textColor)
    }
}

// ── Section Header ──
@Composable
fun SectionHeader(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        if (actionLabel != null && onAction != null) {
            Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = AccentBlue,
                modifier = Modifier.clickable(onClick = onAction))
        }
    }
}

// ── Method Card ──
@Composable
fun MethodCard(emoji: String, bgColor: Color, title: String, desc: String, onClick: () -> Unit) {
    GlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(emoji, bgColor.copy(alpha = 0.2f))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.Default.ChevronRight, null, tint = TextTertiary)
        }
    }
}

// ── Contact Item ──
@Composable
fun ContactItem(contact: Contact, onClick: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    GlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ContactAvatar(contact.name, Color(contact.avatarColor))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                Text(contact.phone, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            }
            trailing?.invoke()
            if (contact.favorite) {
                Text("★", color = WarningAmber, fontSize = 18.sp)
            }
        }
    }
}

// ── Bank Card ──
@Composable
fun BankCard(bank: BankAccount, selected: Boolean = false, onClick: () -> Unit) {
    val borderColor = if (selected) AccentBlue else GlassBorder
    val borderWidth = if (selected) 2.dp else 1.dp
    GlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth().border(borderWidth, borderColor, RoundedCornerShape(18.dp)), contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(bank.bankIcon, AccentLight, 48.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(bank.bankName, style = MaterialTheme.typography.titleMedium)
                Text("${bank.accountNumber} • ${bank.type}", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
            }
            if (bank.isPrimary) {
                Surface(shape = RoundedCornerShape(12.dp), color = AccentLight) {
                    Text("PRIMARY", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall, color = AccentBlue)
                }
            }
        }
    }
}

// ── Primary Button ──
@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, GlassBorderSubtle)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
    }
}

@Composable
fun DangerButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

// ── Receipt Row ──
@Composable
fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
        Text(value, style = MaterialTheme.typography.titleSmall, modifier = Modifier.widthIn(max = 200.dp), textAlign = TextAlign.End)
    }
    Divider(color = Color.Black.copy(0.04f), thickness = 0.5.dp)
}

// ── Notification Item ──
@Composable
fun NotificationItem(notif: Notification, onClick: () -> Unit) {
    val bgColor = if (notif.read) GlassBg else GlassHeavy
    GlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            if (!notif.read) {
                Box(Modifier.padding(end = 2.dp, top = 6.dp).size(6.dp).clip(CircleShape).background(AccentBlue))
            }
            EmojiAvatar(
                notif.icon,
                when (notif.type) { "warning" -> WarningLight; "error" -> DangerLight; else -> AccentLight },
                40.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(notif.title, style = MaterialTheme.typography.titleMedium)
                Text(notif.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text(timeAgo(notif.timestamp), style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            }
        }
    }
}

// ── Empty State ──
@Composable
fun EmptyState(emoji: String, title: String, desc: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 48.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
    }
}

// ── Dev Mode Button ──
@Composable
fun DevButton(label: String, isDanger: Boolean = false, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(42.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isDanger) DangerLight else GlassBorderSubtle)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = if (isDanger) DangerRed else TextPrimary)
    }
}

// ── Utility ──
fun timeAgo(ts: Long): String {
    val diff = System.currentTimeMillis() - ts
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        diff < 172_800_000 -> "Yesterday"
        diff < 604_800_000 -> "${diff / 86_400_000}d ago"
        else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(ts))
    }
}

fun formatDateTime(ts: Long): String =
    SimpleDateFormat("d MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ts))
