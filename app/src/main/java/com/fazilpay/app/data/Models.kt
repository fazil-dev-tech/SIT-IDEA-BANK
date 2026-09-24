package com.fazilpay.app.data

import java.util.UUID

// ══════════════════════════════════════════════════════════════
//  DATA MODELS — Single Source of Truth
// ══════════════════════════════════════════════════════════════

enum class TxnType { SEND, RECEIVE, ADD, BILL }
enum class TxnStatus { INITIATED, PROCESSING, VERIFYING, SUCCESS, PENDING, FAILED, CANCELLED, REFUNDED }
enum class PayMethod { PHONE, UPI, BANK, WALLET }
enum class TxnCategory {
    FOOD, SHOPPING, BILLS, TRANSPORT, ENTERTAINMENT, EDUCATION, OTHER, TRANSFER;

    val label: String get() = when (this) {
        FOOD -> "Food & Dining"; SHOPPING -> "Shopping"; BILLS -> "Bills & Utilities"
        TRANSPORT -> "Transport"; ENTERTAINMENT -> "Entertainment"; EDUCATION -> "Education"
        OTHER -> "Other"; TRANSFER -> "Transfer"
    }
    val icon: String get() = when (this) {
        FOOD -> "🍕"; SHOPPING -> "🛍️"; BILLS -> "📄"; TRANSPORT -> "🚗"
        ENTERTAINMENT -> "🎬"; EDUCATION -> "📚"; OTHER -> "💰"; TRANSFER -> "🔄"
    }
}

data class User(
    val id: String = uid("USR"),
    val name: String = "Fazil",
    val phone: String = "9900112233",
    val email: String = "fazil@demo.app",
    val upiId: String = "fazil@demopay",
    val joined: Long = System.currentTimeMillis() - 180L * 86400000
)

data class Wallet(
    var balance: Double = 50000.0,
    var availableBalance: Double = 50000.0,
    var pendingBalance: Double = 0.0,
    val currency: String = "INR"
)

data class PersonInfo(
    val name: String = "",
    val phone: String = "",
    val upiId: String = ""
)

data class Transaction(
    val id: String = uid("TXN"),
    val type: TxnType,
    val amount: Double,
    var status: TxnStatus = TxnStatus.INITIATED,
    val sender: PersonInfo,
    val receiver: PersonInfo,
    val phoneNumber: String = "",
    val upiId: String = "",
    val bankAccountId: String? = null,
    val category: TxnCategory = TxnCategory.OTHER,
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val referenceId: String = refId(),
    val method: PayMethod = PayMethod.WALLET,
    var completedAt: Long? = null
)

data class Contact(
    val id: String = uid("CON"),
    val name: String,
    val phone: String,
    val avatarColor: Long,
    val upiId: String,
    var favorite: Boolean = false,
    val lastTransaction: Long = System.currentTimeMillis(),
    val totalTransactions: Int = 0
)

data class BankAccount(
    val id: String = uid("BNK"),
    val bankName: String,
    val bankCode: String,
    val bankIcon: String,
    val accountNumber: String,
    val fullAccountNumber: String = "",
    val ifsc: String,
    val type: String = "savings",
    var isPrimary: Boolean = false,
    val balance: Double = 50000.0,
    val addedAt: Long = System.currentTimeMillis()
)

data class Notification(
    val id: String = uid("NOT"),
    val type: String = "info", // info, warning, error
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    var read: Boolean = false,
    val transactionId: String? = null,
    val icon: String = "💰"
)

data class PaymentRequest(
    val id: String = uid("REQ"),
    val from: PersonInfo,
    val amount: Double,
    val message: String = "",
    val status: String = "pending",
    val timestamp: Long = System.currentTimeMillis()
)

data class AppSettings(
    var devMode: Boolean = false,
    val currency: String = "INR",
    var biometric: Boolean = true
)

data class Loan(
    val id: String = uid("LOAN"),
    val friendName: String,
    val amount: Double,
    val givenByMe: Boolean,
    var settled: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

// The entire app state as a single serializable object
data class AppState(
    val user: User = User(),
    val wallet: Wallet = Wallet(),
    val bankAccounts: MutableList<BankAccount> = mutableListOf(),
    val transactions: MutableList<Transaction> = mutableListOf(),
    val contacts: MutableList<Contact> = mutableListOf(),
    val beneficiaries: MutableList<Contact> = mutableListOf(),
    val paymentRequests: MutableList<PaymentRequest> = mutableListOf(),
    val notifications: MutableList<Notification> = mutableListOf(),
    val loans: MutableList<Loan> = mutableListOf(),
    val settings: AppSettings = AppSettings()
)

// State for in-progress payment flow
data class SendFlowState(
    val method: PayMethod = PayMethod.PHONE,
    val phone: String = "",
    val upiId: String = "",
    val bankAccountId: String = "",
    val recipientName: String = "",
    val amount: Double = 0.0,
    val message: String = "",
    val category: TxnCategory = TxnCategory.OTHER,
    val contactId: String? = null,
    val txnId: String? = null,
    val outcome: TxnStatus? = null
)

data class AnalyticsData(
    val totalSpent: Double = 0.0,
    val totalReceived: Double = 0.0,
    val totalAdded: Double = 0.0,
    val transactionCount: Int = 0,
    val averageTransaction: Double = 0.0,
    val largestTransaction: Double = 0.0,
    val monthlySent: Double = 0.0,
    val monthlyReceived: Double = 0.0,
    val thisMonthNet: Double = 0.0,
    val categorySpend: Map<TxnCategory, Double> = emptyMap(),
    val dailySpend: List<DailySpend> = emptyList(),
    val monthlyData: List<MonthlyData> = emptyList()
)

data class DailySpend(val label: String, val amount: Double)
data class MonthlyData(val label: String, val spent: Double, val received: Double)

// ── Utility ──
fun uid(prefix: String = "ID"): String =
    prefix + System.currentTimeMillis().toString(36).uppercase() +
            UUID.randomUUID().toString().take(6).uppercase()

fun refId(): String = "REF" + UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
