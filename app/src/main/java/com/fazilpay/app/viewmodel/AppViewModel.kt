package com.fazilpay.app.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fazilpay.app.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ══════════════════════════════════════════════════════════════
//  APP VIEWMODEL — Bridge between Engine & UI
// ══════════════════════════════════════════════════════════════

class AppViewModel(application: Application) : AndroidViewModel(application) {

    val engine = MockFinancialEngine(application)
    val state = engine.state

    // ── UI State ──
    var isLoggedIn by mutableStateOf(false)
        private set

    var currentUser by mutableStateOf("John Doe")
        private set

    val availableUsers = listOf("John Doe", "Jane Smith", "Alex Johnson", "Guest Mode")

    var sendFlow by mutableStateOf(SendFlowState())
        private set

    var activityTypeFilter by mutableStateOf<String?>(null)
    var activityStatusFilter by mutableStateOf<String?>(null)
    var activitySearch by mutableStateOf("")
    var activitySort by mutableStateOf("newest")

    var processingStatus by mutableStateOf<TxnStatus?>(null)

    // ── Derived State ──
    val unreadCount = state.map { it.notifications.count { n -> !n.read } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    // ── Auth ──
    fun login(userName: String) {
        currentUser = userName
        isLoggedIn = true
        engine.switchUser(userName)
    }

    fun logout() {
        isLoggedIn = false
    }

    // ── Send Flow ──
    fun updateSendFlow(update: SendFlowState.() -> SendFlowState) {
        sendFlow = sendFlow.update()
    }

    fun resetSendFlow() { sendFlow = SendFlowState() }

    // ── Payment Operations ──
    fun addMoney(amount: Double, bankId: String, onResult: (TxnStatus, String) -> Unit) {
        viewModelScope.launch {
            try {
                val (txn, process) = engine.addMoney(amount, bankId)
                processingStatus = TxnStatus.PROCESSING
                val outcome = process(TxnStatus.SUCCESS)
                processingStatus = outcome
                onResult(outcome, txn.id)
            } catch (e: Exception) {
                onResult(TxnStatus.FAILED, "")
            }
        }
    }

    fun sendMoney(onResult: (TxnStatus, String) -> Unit) {
        viewModelScope.launch {
            try {
                val f = sendFlow
                val result = when (f.method) {
                    PayMethod.PHONE -> engine.sendToPhone(f.phone, f.amount, f.message, f.category)
                    PayMethod.UPI -> engine.sendToUPI(f.upiId, f.amount, f.message, f.category)
                    PayMethod.BANK -> engine.bankTransfer(f.bankAccountId, f.recipientName, f.amount, f.message, f.category)
                    else -> engine.sendToPhone(f.phone, f.amount, f.message, f.category)
                }
                val (txn, process) = result
                sendFlow = sendFlow.copy(txnId = txn.id)
                processingStatus = TxnStatus.PROCESSING
                val outcome = process(null) // random outcome
                processingStatus = outcome
                sendFlow = sendFlow.copy(outcome = outcome)
                onResult(outcome, txn.id)
            } catch (e: Exception) {
                processingStatus = TxnStatus.FAILED
                onResult(TxnStatus.FAILED, "")
            }
        }
    }

    fun requestMoney(contactId: String, amount: Double, message: String) {
        engine.requestMoney(contactId, amount, message)
    }

    fun refundTransaction(txnId: String) {
        viewModelScope.launch { engine.refundTransaction(txnId) }
    }

    fun cancelPayment(txnId: String) { engine.cancelPayment(txnId) }

    // ── Bank Accounts ──
    fun addBank(name: String, acct: String, ifsc: String) = engine.addBankAccount(name, acct, ifsc)
    fun removeBank(id: String) = engine.removeBankAccount(id)
    fun setPrimaryBank(id: String) = engine.setPrimaryBank(id)

    // ── Contacts ──
    fun toggleFavorite(id: String) = engine.toggleFavorite(id)

    // ── Notifications ──
    fun markRead(id: String) = engine.markNotificationRead(id)
    fun markAllRead() = engine.markAllNotificationsRead()

    // ── Analytics ──
    fun getAnalytics() = engine.getAnalytics()

    // ── Filtered list ──
    fun getFilteredTxns() = engine.getFiltered(activityTypeFilter, activityStatusFilter, activitySearch, activitySort)

    // ── Loans ──
    fun addLoan(friendName: String, amount: Double, givenByMe: Boolean) = engine.addLoan(friendName, amount, givenByMe)
    fun settleLoan(id: String) = engine.settleLoan(id)

    // ── Dev Controls ──
    fun devSuccess() = viewModelScope.launch { engine.devSimulateSuccess() }
    fun devPending() = viewModelScope.launch { engine.devSimulatePending() }
    fun devFailure() = viewModelScope.launch { engine.devSimulateFailure() }
    fun devIncoming() = viewModelScope.launch { engine.devSimulateIncoming() }
    fun devRefund() = viewModelScope.launch { try { engine.devSimulateRefund() } catch (_: Exception) {} }
    fun devGenTxns() = engine.devGenerateTransactions()
    fun devClearTxns() = engine.devClearTransactions()
    fun devReset() = engine.devResetAll()
    fun devAddBank() = engine.devAddMockBank()
    fun devGenNotif() = engine.devGenerateNotification()
    fun toggleDev() = engine.toggleDevMode()
}
