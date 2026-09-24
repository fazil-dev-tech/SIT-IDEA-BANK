package com.fazilpay.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

// ══════════════════════════════════════════════════════════════
//  MOCK FINANCIAL ENGINE — Central State Management
// ══════════════════════════════════════════════════════════════

class MockFinancialEngine(private val context: Context) {

    private val prefs = context.getSharedPreferences("fazilpay_state", Context.MODE_PRIVATE)
    private val gson: Gson = GsonBuilder().create()

    private var currentUserKey = "app_state_default"

    private val _state = MutableStateFlow(loadOrInit(currentUserKey))
    val state: StateFlow<AppState> = _state.asStateFlow()

    val currentState: AppState get() = _state.value

    // ── Init ──
    private fun loadOrInit(key: String): AppState {
        val json = prefs.getString(key, null)
        if (json != null) {
            return try { gson.fromJson(json, AppState::class.java) } catch (_: Exception) { generateFresh(key) }
        }
        return generateFresh(key)
    }

    private fun generateFresh(key: String): AppState {
        val userName = key.removePrefix("app_state_").replace("_", " ")
        val contacts = DataGenerator.generateContacts(10)
        val bankAccounts = DataGenerator.generateBankAccounts(3)
        val transactions = DataGenerator.generateTransactions(contacts, bankAccounts, 35)
        val notifications = DataGenerator.generateNotifications(transactions)
        val balance = DataGenerator.calculateBalance(transactions)
        val pendingAmt = transactions
            .filter { it.status == TxnStatus.PENDING && (it.type == TxnType.SEND || it.type == TxnType.BILL) }
            .sumOf { it.amount }

        val state = AppState(
            user = User(name = userName),
            wallet = Wallet(balance = balance, availableBalance = balance - pendingAmt, pendingBalance = pendingAmt),
            bankAccounts = bankAccounts.toMutableList(),
            transactions = transactions.toMutableList(),
            contacts = contacts.toMutableList(),
            beneficiaries = contacts.take(6).toMutableList(),
            notifications = notifications.toMutableList()
        )
        saveStateDirect(key, state)
        return state
    }

    fun switchUser(userName: String) {
        currentUserKey = "app_state_${userName.replace(" ", "_")}"
        _state.value = loadOrInit(currentUserKey)
    }

    // ── Persistence ──
    private fun save(state: AppState = _state.value) {
        saveStateDirect(currentUserKey, state)
    }

    private fun saveStateDirect(key: String, state: AppState) {
        prefs.edit().putString(key, gson.toJson(state)).apply()
    }

    private fun loadStateDirect(userName: String): AppState? {
        val key = "app_state_${userName.replace(" ", "_")}"
        val json = prefs.getString(key, null) ?: return null
        return try { gson.fromJson(json, AppState::class.java) } catch (_: Exception) { null }
    }

    private fun update(block: AppState.() -> Unit) {
        val s = _state.value.copy()
        s.block()
        _state.value = s
        save(s)
    }

    private fun emit(newState: AppState) {
        _state.value = newState
        save(newState)
    }

    // ── Wallet ──
    private fun recalcWallet(state: AppState) {
        val pending = state.transactions
            .filter { it.status == TxnStatus.PENDING && (it.type == TxnType.SEND || it.type == TxnType.BILL) }
            .sumOf { it.amount }
        state.wallet.pendingBalance = pending
        state.wallet.availableBalance = state.wallet.balance - pending
    }

    private fun adjustBalance(state: AppState, amount: Double) {
        state.wallet.balance += amount
        recalcWallet(state)
    }

    // ── Transaction Creation ──
    private fun createTransaction(state: AppState, txn: Transaction): Transaction {
        state.transactions.add(0, txn)
        return txn
    }

    private fun createNotification(state: AppState, title: String, message: String, type: String = "info", icon: String = "💰", txnId: String? = null) {
        state.notifications.add(0, Notification(
            title = title, message = message, type = type, icon = icon, transactionId = txnId
        ))
    }

    // ── Payment Lifecycle ──
    suspend fun processPayment(state: AppState, txnId: String, forceOutcome: TxnStatus? = null): TxnStatus {
        val txn = state.transactions.find { it.id == txnId } ?: return TxnStatus.FAILED

        // Processing
        txn.status = TxnStatus.PROCESSING
        emit(state.copy())
        delay(800 + (Math.random() * 700).toLong())

        // Verifying
        txn.status = TxnStatus.VERIFYING
        emit(state.copy())
        delay(600 + (Math.random() * 600).toLong())

        // Outcome
        val outcome = forceOutcome ?: randomOutcome()
        txn.status = outcome
        txn.completedAt = System.currentTimeMillis()

        // Financial effect
        if (outcome == TxnStatus.SUCCESS) {
            if (txn.type == TxnType.SEND || txn.type == TxnType.BILL) {
                adjustBalance(state, -txn.amount)
                if (txn.type == TxnType.SEND) creditReceiver(txn.receiver.name, txn)
            }
            else if (txn.type == TxnType.RECEIVE || txn.type == TxnType.ADD) adjustBalance(state, txn.amount)
        }

        // Notification
        generatePaymentNotification(state, txn, outcome)
        recalcWallet(state)
        emit(state.copy())
        return outcome
    }

    private fun creditReceiver(receiverName: String, txn: Transaction) {
        val validUsers = listOf("John Doe", "Jane Smith", "Alex Johnson", "Guest Mode")
        if (!validUsers.contains(receiverName)) return
        val receiverState = loadStateDirect(receiverName) ?: return
        val receiveTxn = txn.copy(
            id = uid("TXN"),
            type = TxnType.RECEIVE,
            status = TxnStatus.SUCCESS
        )
        receiverState.transactions.add(0, receiveTxn)
        adjustBalance(receiverState, receiveTxn.amount)
        createNotification(receiverState, "Money Received", "₹${receiveTxn.amount.fmt()} received from ${receiveTxn.sender.name}", "info", "↙️", receiveTxn.id)
        saveStateDirect("app_state_${receiverName.replace(" ", "_")}", receiverState)
    }

    // ── Loans ──
    fun addLoan(friendName: String, amount: Double, givenByMe: Boolean) {
        val s = _state.value.copy()
        s.loans.add(0, Loan(friendName = friendName, amount = amount, givenByMe = givenByMe))
        emit(s)
    }

    fun settleLoan(loanId: String) {
        val s = _state.value.copy()
        s.loans.find { it.id == loanId }?.settled = true
        emit(s)
    }

    private fun randomOutcome(): TxnStatus {
        val r = Math.random()
        return when {
            r < 0.75 -> TxnStatus.SUCCESS
            r < 0.90 -> TxnStatus.PENDING
            else -> TxnStatus.FAILED
        }
    }

    private fun generatePaymentNotification(state: AppState, txn: Transaction, status: TxnStatus) {
        when (status) {
            TxnStatus.SUCCESS -> when (txn.type) {
                TxnType.SEND -> createNotification(state, "Money Sent", "₹${txn.amount.fmt()} sent to ${txn.receiver.name}", "info", "↗️", txn.id)
                TxnType.RECEIVE -> createNotification(state, "Money Received", "₹${txn.amount.fmt()} received from ${txn.sender.name}", "info", "↙️", txn.id)
                TxnType.ADD -> createNotification(state, "Money Added", "₹${txn.amount.fmt()} added to your wallet", "info", "💰", txn.id)
                TxnType.BILL -> createNotification(state, "Bill Paid", "₹${txn.amount.fmt()} bill payment successful", "info", "📄", txn.id)
            }
            TxnStatus.PENDING -> createNotification(state, "Payment Pending", "Your ₹${txn.amount.fmt()} payment is pending", "warning", "⏳", txn.id)
            TxnStatus.FAILED -> createNotification(state, "Payment Failed", "Your payment of ₹${txn.amount.fmt()} failed", "error", "❌", txn.id)
            else -> {}
        }
    }

    // ══════════════════════════════════════════════════════════
    //  PUBLIC OPERATIONS
    // ══════════════════════════════════════════════════════════

    suspend fun addMoney(amount: Double, bankAccountId: String): Pair<Transaction, suspend (TxnStatus?) -> TxnStatus> {
        val s = _state.value.copy()
        val bank = s.bankAccounts.find { it.id == bankAccountId }
        val txn = createTransaction(s, Transaction(
            type = TxnType.ADD, amount = amount,
            sender = PersonInfo(bank?.bankName ?: "Bank"),
            receiver = PersonInfo(s.user.name, s.user.phone, s.user.upiId),
            bankAccountId = bankAccountId, category = TxnCategory.TRANSFER,
            method = PayMethod.BANK, message = "Added to wallet"
        ))
        emit(s)
        return txn to { force -> processPayment(_state.value.copy().also { _state.value = it }, txn.id, force) }
    }

    suspend fun sendToPhone(phone: String, amount: Double, message: String, category: TxnCategory): Pair<Transaction, suspend (TxnStatus?) -> TxnStatus> {
        val s = _state.value.copy()
        if (amount > s.wallet.availableBalance) throw IllegalStateException("Insufficient balance")
        val contact = s.contacts.find { it.phone == phone }
        val txn = createTransaction(s, Transaction(
            type = TxnType.SEND, amount = amount,
            sender = PersonInfo(s.user.name, s.user.phone, s.user.upiId),
            receiver = PersonInfo(contact?.name ?: phone, phone, contact?.upiId ?: ""),
            phoneNumber = phone, category = category, method = PayMethod.PHONE, message = message
        ))
        emit(s)
        return txn to { force -> processPayment(_state.value.copy().also { _state.value = it }, txn.id, force) }
    }

    suspend fun sendToUPI(upiId: String, amount: Double, message: String, category: TxnCategory): Pair<Transaction, suspend (TxnStatus?) -> TxnStatus> {
        val s = _state.value.copy()
        if (amount > s.wallet.availableBalance) throw IllegalStateException("Insufficient balance")
        val contact = s.contacts.find { it.upiId == upiId }
        val txn = createTransaction(s, Transaction(
            type = TxnType.SEND, amount = amount,
            sender = PersonInfo(s.user.name, s.user.phone, s.user.upiId),
            receiver = PersonInfo(contact?.name ?: upiId.substringBefore('@'), "", upiId),
            upiId = upiId, category = category, method = PayMethod.UPI, message = message
        ))
        emit(s)
        return txn to { force -> processPayment(_state.value.copy().also { _state.value = it }, txn.id, force) }
    }

    suspend fun bankTransfer(bankAccountId: String, recipientName: String, amount: Double, message: String, category: TxnCategory): Pair<Transaction, suspend (TxnStatus?) -> TxnStatus> {
        val s = _state.value.copy()
        if (amount > s.wallet.availableBalance) throw IllegalStateException("Insufficient balance")
        val txn = createTransaction(s, Transaction(
            type = TxnType.SEND, amount = amount,
            sender = PersonInfo(s.user.name, s.user.phone, s.user.upiId),
            receiver = PersonInfo(recipientName), bankAccountId = bankAccountId,
            category = category, method = PayMethod.BANK, message = message
        ))
        emit(s)
        return txn to { force -> processPayment(_state.value.copy().also { _state.value = it }, txn.id, force) }
    }

    suspend fun receiveMoney(fromName: String, fromPhone: String, amount: Double): Pair<Transaction, suspend (TxnStatus?) -> TxnStatus> {
        val s = _state.value.copy()
        val txn = createTransaction(s, Transaction(
            type = TxnType.RECEIVE, amount = amount,
            sender = PersonInfo(fromName, fromPhone, fromName.split(" ").first().lowercase() + "@demopay"),
            receiver = PersonInfo(s.user.name, s.user.phone, s.user.upiId),
            phoneNumber = fromPhone, category = TxnCategory.TRANSFER, method = PayMethod.UPI, message = "Received"
        ))
        emit(s)
        return txn to { force -> processPayment(_state.value.copy().also { _state.value = it }, txn.id, force ?: TxnStatus.SUCCESS) }
    }

    fun requestMoney(contactId: String, amount: Double, message: String) {
        val s = _state.value.copy()
        val contact = s.contacts.find { it.id == contactId } ?: return
        s.paymentRequests.add(0, PaymentRequest(
            from = PersonInfo(contact.name, contact.phone, contact.upiId), amount = amount, message = message
        ))
        createNotification(s, "Money Requested", "₹${amount.fmt()} requested from ${contact.name}", "info", "📨")
        emit(s)
    }

    suspend fun refundTransaction(txnId: String) {
        val s = _state.value.copy()
        val original = s.transactions.find { it.id == txnId } ?: return
        if (original.status != TxnStatus.SUCCESS || original.type == TxnType.RECEIVE || original.type == TxnType.ADD) return
        val txn = createTransaction(s, Transaction(
            type = TxnType.RECEIVE, amount = original.amount,
            sender = original.receiver, receiver = PersonInfo(s.user.name, s.user.phone, s.user.upiId),
            category = original.category, method = original.method,
            message = "Refund: ${original.message.ifEmpty { original.id }}"
        ))
        original.status = TxnStatus.REFUNDED
        emit(s)
        processPayment(_state.value.copy().also { _state.value = it }, txn.id, TxnStatus.SUCCESS)
        createNotification(_state.value.copy().also { _state.value = it }, "Refund Processed", "₹${original.amount.fmt()} refunded", "info", "↩️", txn.id)
    }

    fun cancelPayment(txnId: String) {
        val s = _state.value.copy()
        val txn = s.transactions.find { it.id == txnId } ?: return
        if (txn.status != TxnStatus.PENDING && txn.status != TxnStatus.INITIATED) return
        txn.status = TxnStatus.CANCELLED; txn.completedAt = System.currentTimeMillis()
        recalcWallet(s)
        createNotification(s, "Payment Cancelled", "₹${txn.amount.fmt()} payment cancelled", "info", "🚫", txn.id)
        emit(s)
    }

    // ── Bank Account CRUD ──
    fun addBankAccount(name: String, accountNumber: String, ifsc: String): BankAccount {
        val s = _state.value.copy()
        val bankInfo = DataGenerator.BANKS.find { name.contains(it.code, true) } ?: DataGenerator.BANKS.random()
        val acct = BankAccount(
            bankName = name.ifEmpty { bankInfo.name }, bankCode = bankInfo.code, bankIcon = bankInfo.icon,
            accountNumber = "••••" + accountNumber.takeLast(4), fullAccountNumber = accountNumber,
            ifsc = ifsc.ifEmpty { bankInfo.code + "0001234" },
            isPrimary = s.bankAccounts.isEmpty(), balance = (10000..200000).random().toDouble()
        )
        s.bankAccounts.add(acct)
        emit(s)
        return acct
    }

    fun removeBankAccount(id: String) {
        val s = _state.value.copy()
        val idx = s.bankAccounts.indexOfFirst { it.id == id }
        if (idx < 0) return
        val removed = s.bankAccounts.removeAt(idx)
        if (removed.isPrimary && s.bankAccounts.isNotEmpty()) s.bankAccounts[0].isPrimary = true
        emit(s)
    }

    fun setPrimaryBank(id: String) {
        val s = _state.value.copy()
        s.bankAccounts.forEach { it.isPrimary = it.id == id }
        emit(s)
    }

    // ── Contact ──
    fun toggleFavorite(contactId: String) {
        val s = _state.value.copy()
        s.contacts.find { it.id == contactId }?.let { it.favorite = !it.favorite }
        emit(s)
    }

    // ── Notifications ──
    fun markNotificationRead(notifId: String) {
        val s = _state.value.copy()
        s.notifications.find { it.id == notifId }?.read = true
        emit(s)
    }

    fun markAllNotificationsRead() {
        val s = _state.value.copy()
        s.notifications.forEach { it.read = true }
        emit(s)
    }

    fun unreadNotifCount(): Int = _state.value.notifications.count { !it.read }

    // ── Analytics ──
    fun getAnalytics(): AnalyticsData {
        val s = _state.value
        val successful = s.transactions.filter { it.status == TxnStatus.SUCCESS || it.status == TxnStatus.REFUNDED }
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val thisMonth = successful.filter {
            val c = Calendar.getInstance().apply { timeInMillis = it.timestamp }
            c.get(Calendar.MONTH) == cal.get(Calendar.MONTH) && c.get(Calendar.YEAR) == cal.get(Calendar.YEAR)
        }

        val totalSent = successful.filter { it.type == TxnType.SEND || it.type == TxnType.BILL }.sumOf { it.amount }
        val totalReceived = successful.filter { it.type == TxnType.RECEIVE }.sumOf { it.amount }
        val totalAdded = successful.filter { it.type == TxnType.ADD }.sumOf { it.amount }
        val monthlySent = thisMonth.filter { it.type == TxnType.SEND || it.type == TxnType.BILL }.sumOf { it.amount }
        val monthlyReceived = thisMonth.filter { it.type == TxnType.RECEIVE || it.type == TxnType.ADD }.sumOf { it.amount }
        val amounts = successful.map { it.amount }

        val categorySpend = mutableMapOf<TxnCategory, Double>()
        successful.filter { it.type == TxnType.SEND || it.type == TxnType.BILL }.forEach {
            categorySpend[it.category] = (categorySpend[it.category] ?: 0.0) + it.amount
        }

        val dailySpend = (6 downTo 0).map { i ->
            val dayStart = Calendar.getInstance().apply {
                timeInMillis = now - i.toLong() * 86400000
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val dayEnd = dayStart.timeInMillis + 86400000
            val total = successful
                .filter { (it.type == TxnType.SEND || it.type == TxnType.BILL) && it.timestamp in dayStart.timeInMillis until dayEnd }
                .sumOf { it.amount }
            val dayNames = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            DailySpend(dayNames[dayStart.get(Calendar.DAY_OF_WEEK) - 1], total)
        }

        val monthlyData = (5 downTo 0).map { i ->
            val c = Calendar.getInstance().apply { add(Calendar.MONTH, -i) }
            val monthTxns = successful.filter {
                val tc = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                tc.get(Calendar.MONTH) == c.get(Calendar.MONTH) && tc.get(Calendar.YEAR) == c.get(Calendar.YEAR)
            }
            val monthNames = arrayOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
            MonthlyData(
                monthNames[c.get(Calendar.MONTH)],
                monthTxns.filter { it.type == TxnType.SEND || it.type == TxnType.BILL }.sumOf { it.amount },
                monthTxns.filter { it.type == TxnType.RECEIVE || it.type == TxnType.ADD }.sumOf { it.amount }
            )
        }

        return AnalyticsData(
            totalSpent = totalSent, totalReceived = totalReceived, totalAdded = totalAdded,
            transactionCount = successful.size,
            averageTransaction = if (amounts.isNotEmpty()) amounts.average() else 0.0,
            largestTransaction = amounts.maxOrNull() ?: 0.0,
            monthlySent = monthlySent, monthlyReceived = monthlyReceived,
            thisMonthNet = monthlyReceived - monthlySent,
            categorySpend = categorySpend, dailySpend = dailySpend, monthlyData = monthlyData
        )
    }

    // ── Filtered Transactions ──
    fun getFiltered(typeFilter: String?, statusFilter: String?, search: String, sort: String): List<Transaction> {
        var list = _state.value.transactions.toList()
        when (typeFilter) {
            "in" -> list = list.filter { it.type == TxnType.RECEIVE || it.type == TxnType.ADD }
            "out" -> list = list.filter { it.type == TxnType.SEND || it.type == TxnType.BILL }
        }
        when (statusFilter) {
            "success" -> list = list.filter { it.status == TxnStatus.SUCCESS }
            "pending" -> list = list.filter { it.status == TxnStatus.PENDING }
            "failed" -> list = list.filter { it.status == TxnStatus.FAILED }
        }
        if (search.isNotBlank()) {
            val q = search.lowercase()
            list = list.filter {
                it.sender.name.lowercase().contains(q) || it.receiver.name.lowercase().contains(q) ||
                        it.message.lowercase().contains(q) || it.id.lowercase().contains(q) ||
                        it.amount.toString().contains(q)
            }
        }
        list = when (sort) {
            "oldest" -> list.sortedBy { it.timestamp }
            "highest" -> list.sortedByDescending { it.amount }
            "lowest" -> list.sortedBy { it.amount }
            else -> list.sortedByDescending { it.timestamp }
        }
        return list
    }

    // ══════════════════════════════════════════════════════════
    //  DEV / SIMULATION CONTROLS
    // ══════════════════════════════════════════════════════════

    suspend fun devSimulateSuccess() {
        val contact = _state.value.contacts.random()
        val (txn, process) = sendToPhone(contact.phone, (100..5000).random().toDouble(), "Dev test", TxnCategory.OTHER)
        process(TxnStatus.SUCCESS)
    }

    suspend fun devSimulatePending() {
        val contact = _state.value.contacts.random()
        val (txn, process) = sendToPhone(contact.phone, (100..5000).random().toDouble(), "Dev test", TxnCategory.OTHER)
        process(TxnStatus.PENDING)
    }

    suspend fun devSimulateFailure() {
        val contact = _state.value.contacts.random()
        val (txn, process) = sendToPhone(contact.phone, (100..5000).random().toDouble(), "Dev test", TxnCategory.OTHER)
        process(TxnStatus.FAILED)
    }

    suspend fun devSimulateIncoming() {
        val contact = _state.value.contacts.random()
        val (txn, process) = receiveMoney(contact.name, contact.phone, (500..10000).random().toDouble())
        process(TxnStatus.SUCCESS)
    }

    suspend fun devSimulateRefund() {
        val eligible = _state.value.transactions.find { it.type == TxnType.SEND && it.status == TxnStatus.SUCCESS }
            ?: throw IllegalStateException("No eligible transaction to refund")
        refundTransaction(eligible.id)
    }

    fun devGenerateTransactions(count: Int = 10) {
        val s = _state.value.copy()
        val newTxns = DataGenerator.generateTransactions(s.contacts, s.bankAccounts, count)
        newTxns.forEach { t ->
            if (t.status == TxnStatus.SUCCESS) {
                if (t.type == TxnType.RECEIVE || t.type == TxnType.ADD) s.wallet.balance += t.amount
                else if (t.type == TxnType.SEND || t.type == TxnType.BILL) s.wallet.balance -= t.amount
            }
        }
        s.transactions.addAll(0, newTxns)
        s.transactions.sortByDescending { it.timestamp }
        recalcWallet(s)
        val notifs = DataGenerator.generateNotifications(newTxns)
        s.notifications.addAll(0, notifs)
        emit(s)
    }

    fun devClearTransactions() {
        val s = _state.value.copy()
        s.transactions.clear(); s.wallet.balance = 50000.0; recalcWallet(s)
        emit(s)
    }

    fun devResetAll() {
        prefs.edit().clear().apply()
        _state.value = generateFresh(currentUserKey)
    }

    fun devAddMockBank() {
        val bank = DataGenerator.BANKS.random()
        addBankAccount(bank.name, "${(10000000..99999999).random()}${(1000..9999).random()}", bank.code + "0001234")
    }

    fun devGenerateNotification() {
        val s = _state.value.copy()
        val titles = listOf("Cashback!", "Offer Alert", "Security Alert", "Account Update")
        val messages = listOf("You earned ₹50 cashback!", "Get 10% off", "New login detected", "KYC verified")
        val icons = listOf("🎉", "🔔", "🔒", "✅")
        val i = (titles.indices).random()
        createNotification(s, titles[i], messages[i], "info", icons[i])
        emit(s)
    }

    fun toggleDevMode() {
        val s = _state.value.copy()
        s.settings.devMode = !s.settings.devMode
        emit(s)
    }
}

// ── Formatting Extension ──
fun Double.fmt(): String = String.format("%,.0f", this)
fun Double.fmtFull(): String = String.format("%,.2f", this)

// ══════════════════════════════════════════════════════════════
//  MOCK DATA GENERATOR
// ══════════════════════════════════════════════════════════════

object DataGenerator {

    data class BankInfo(val name: String, val code: String, val icon: String)

    private val NAMES = listOf(
        "Rahul Sharma" to 0xFF4FC3F7, "Priya Nair" to 0xFFF06292, "Arjun Kumar" to 0xFF81C784,
        "Ayesha Khan" to 0xFFFFB74D, "Vikram Rao" to 0xFFBA68C8, "Neha Gupta" to 0xFF4DB6AC,
        "Karthik Iyer" to 0xFFFF8A65, "Sneha Patel" to 0xFFA1887F, "Ravi Menon" to 0xFF90A4AE,
        "Divya Singh" to 0xFFAED581, "Amit Joshi" to 0xFF7986CB, "Pooja Reddy" to 0xFFE57373,
        "Sanjay Verma" to 0xFF64B5F6, "Lakshmi Pillai" to 0xFFFFF176, "Deepak Chauhan" to 0xFFCE93D8
    )

    val BANKS = listOf(
        BankInfo("Demo National Bank", "DNB", "🏦"), BankInfo("Demo State Bank", "DSB", "🏛️"),
        BankInfo("Demo Federal Bank", "DFB", "🏧"), BankInfo("Demo Commerce Bank", "DCB", "💳"),
        BankInfo("Demo Savings Bank", "DSVB", "🏗️")
    )

    private val MESSAGES = listOf("Dinner split", "Movie tickets", "Rent payment", "Grocery shopping",
        "Birthday gift", "Electricity bill", "Mobile recharge", "Fuel", "Coffee", "Books",
        "Subscription", "Gym membership", "Travel booking", "Medicine", "Online shopping", "Lunch", "", "")

    private val CATEGORIES = listOf(TxnCategory.FOOD, TxnCategory.SHOPPING, TxnCategory.BILLS,
        TxnCategory.TRANSPORT, TxnCategory.ENTERTAINMENT, TxnCategory.EDUCATION, TxnCategory.OTHER)

    fun generateContacts(count: Int): List<Contact> {
        return NAMES.shuffled().take(count).mapIndexed { i, (name, color) ->
            Contact(
                name = name, phone = "98765432${10 + i}",
                avatarColor = color.toLong(), upiId = name.split(" ").first().lowercase() + "@demopay",
                favorite = i < 3, lastTransaction = System.currentTimeMillis() - (1..30).random() * 86400000L,
                totalTransactions = (1..25).random()
            )
        }
    }

    fun generateBankAccounts(count: Int): List<BankAccount> {
        return BANKS.shuffled().take(count).mapIndexed { i, b ->
            BankAccount(
                bankName = b.name, bankCode = b.code, bankIcon = b.icon,
                accountNumber = "••••${(1000..9999).random()}", ifsc = b.code + "000${(100..999).random()}",
                type = if (i == 0) "savings" else listOf("savings", "current").random(),
                isPrimary = i == 0, balance = (20000..500000).random().toDouble()
            )
        }
    }

    fun generateTransactions(contacts: List<Contact>, banks: List<BankAccount>, count: Int): List<Transaction> {
        val now = System.currentTimeMillis()
        val user = PersonInfo("Fazil", "9900112233", "fazil@demopay")
        val types = listOf(TxnType.SEND, TxnType.RECEIVE, TxnType.ADD, TxnType.BILL)
        val statuses = listOf(TxnStatus.SUCCESS, TxnStatus.SUCCESS, TxnStatus.SUCCESS, TxnStatus.SUCCESS, TxnStatus.SUCCESS, TxnStatus.PENDING, TxnStatus.FAILED)
        val methods = listOf(PayMethod.PHONE, PayMethod.UPI, PayMethod.BANK)

        return (0 until count).map {
            val contact = contacts.random()
            val type = types.random()
            val status = statuses.random()
            val category = if (type == TxnType.BILL) TxnCategory.BILLS else if (type == TxnType.ADD) TxnCategory.TRANSFER else CATEGORIES.random()
            val amount = when (type) {
                TxnType.BILL -> (100..5000).random().toDouble()
                TxnType.ADD -> (1000..20000).random().toDouble()
                else -> (50..15000).random().toDouble()
            }
            val method = if (type == TxnType.ADD) PayMethod.BANK else methods.random()
            val ts = now - (0..45).random() * 86400000L - (0..86400000).random()

            Transaction(
                type = type, amount = amount, status = status,
                sender = if (type == TxnType.SEND || type == TxnType.BILL || type == TxnType.ADD) user
                else PersonInfo(contact.name, contact.phone, contact.upiId),
                receiver = if (type == TxnType.RECEIVE) user
                else if (type == TxnType.ADD) user
                else PersonInfo(contact.name, contact.phone, contact.upiId),
                phoneNumber = contact.phone, upiId = contact.upiId,
                bankAccountId = if (method == PayMethod.BANK && banks.isNotEmpty()) banks.random().id else null,
                category = category, message = MESSAGES.random(),
                timestamp = ts, method = method,
                completedAt = if (status == TxnStatus.SUCCESS) ts + (2000..8000).random() else null
            )
        }.sortedByDescending { it.timestamp }
    }

    fun generateNotifications(transactions: List<Transaction>): List<Notification> {
        return transactions.take(12).map { txn ->
            var title: String; var message: String; var icon: String; var type = "info"
            when {
                txn.status == TxnStatus.PENDING -> { title = "Payment Pending"; message = "Your ₹${txn.amount.fmt()} payment is pending"; icon = "⏳"; type = "warning" }
                txn.status == TxnStatus.FAILED -> { title = "Payment Failed"; message = "Your payment of ₹${txn.amount.fmt()} failed"; icon = "❌"; type = "error" }
                txn.type == TxnType.SEND -> { title = "Money Sent"; message = "₹${txn.amount.fmt()} sent to ${txn.receiver.name}"; icon = "↗️" }
                txn.type == TxnType.RECEIVE -> { title = "Money Received"; message = "₹${txn.amount.fmt()} received from ${txn.sender.name}"; icon = "↙️" }
                txn.type == TxnType.ADD -> { title = "Money Added"; message = "₹${txn.amount.fmt()} added to your wallet"; icon = "💰" }
                else -> { title = "Bill Paid"; message = "₹${txn.amount.fmt()} bill payment ${txn.status.name.lowercase()}"; icon = "📄" }
            }
            Notification(title = title, message = message, icon = icon, type = type,
                timestamp = txn.timestamp + 1000, read = Math.random() > 0.4, transactionId = txn.id)
        }.sortedByDescending { it.timestamp }
    }

    fun calculateBalance(transactions: List<Transaction>): Double {
        var base = 50000.0
        transactions.filter { it.status == TxnStatus.SUCCESS }.forEach { t ->
            if (t.type == TxnType.RECEIVE || t.type == TxnType.ADD) base += t.amount
            else if (t.type == TxnType.SEND || t.type == TxnType.BILL) base -= t.amount
        }
        return maxOf(base, 5000.0)
    }
}
