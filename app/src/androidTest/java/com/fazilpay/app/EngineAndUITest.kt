package com.fazilpay.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fazilpay.app.data.MockFinancialEngine
import com.fazilpay.app.data.TxnCategory
import com.fazilpay.app.data.TxnStatus
import com.fazilpay.app.data.TxnType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class EngineAndUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var engine: MockFinancialEngine

    @Before
    fun setup() {
        // Clear prefs before each test to ensure a clean state
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("fazilpay_state", android.content.Context.MODE_PRIVATE).edit().clear().apply()
        
        // Initialize fresh engine
        engine = MockFinancialEngine(context)
    }

    @Test
    fun testInitialWalletState() {
        val state = engine.currentState
        assertTrue("Wallet should have initial balance >= 5000.0", state.wallet.balance >= 5000.0)
        assertNotNull("User should be initialized", state.user.name)
        assertTrue("Transactions should be generated", state.transactions.isNotEmpty())
    }

    @Test
    fun testSendMoneyFlow() = runTest {
        val initialState = engine.currentState
        val initialBalance = initialState.wallet.balance
        
        // Contact phone
        val phone = initialState.contacts.first().phone
        val sendAmount = 100.0

        val (txn, processFn) = engine.sendToPhone(phone, sendAmount, "Test Payment", TxnCategory.OTHER)
        
        // State should reflect the new transaction as initiated
        val stateAfterSend = engine.currentState
        val createdTxn = stateAfterSend.transactions.first()
        assertEquals(TxnType.SEND, createdTxn.type)
        assertEquals(sendAmount, createdTxn.amount, 0.0)
        
        // Process it as SUCCESS
        val outcome = processFn(TxnStatus.SUCCESS)
        
        assertEquals(TxnStatus.SUCCESS, outcome)
        
        val finalState = engine.currentState
        val expectedBalance = initialBalance - sendAmount
        assertEquals("Balance should be deducted by 100", expectedBalance, finalState.wallet.balance, 0.0)
        assertEquals("Pending balance should not include successful txn", finalState.wallet.availableBalance, finalState.wallet.balance, 0.0)
    }

    @Test
    fun testReceiveMoneyFlow() = runTest {
        val initialBalance = engine.currentState.wallet.balance
        val receiveAmount = 500.0

        val (txn, processFn) = engine.receiveMoney("Test Sender", "9988776655", receiveAmount)
        val outcome = processFn(TxnStatus.SUCCESS)
        
        assertEquals(TxnStatus.SUCCESS, outcome)
        
        val finalState = engine.currentState
        assertEquals("Balance should increase by 500", initialBalance + receiveAmount, finalState.wallet.balance, 0.0)
    }

    @Test
    fun testRefundLogic() = runTest {
        // First send some money successfully
        val sendAmount = 250.0
        val (txn, processFn) = engine.sendToPhone("9988776655", sendAmount, "To Refund", TxnCategory.OTHER)
        processFn(TxnStatus.SUCCESS)
        
        val balanceAfterSend = engine.currentState.wallet.balance
        
        // Refund the transaction
        engine.refundTransaction(txn.id)
        
        val finalState = engine.currentState
        val refundedTxn = finalState.transactions.find { it.id == txn.id }
        assertEquals(TxnStatus.REFUNDED, refundedTxn?.status)
        
        val refundCreditTxn = finalState.transactions.first()
        assertEquals(TxnType.RECEIVE, refundCreditTxn.type)
        assertEquals(sendAmount, refundCreditTxn.amount, 0.0)
        
        assertEquals("Balance should be restored", balanceAfterSend + sendAmount, finalState.wallet.balance, 0.0)
    }

    @Test
    fun testPendingBalanceCalculation() = runTest {
        val initialBalance = engine.currentState.wallet.balance
        val pendingAmount = 300.0
        
        // Process as PENDING
        val (txn, processFn) = engine.sendToPhone("9988776655", pendingAmount, "Pending Test", TxnCategory.OTHER)
        processFn(TxnStatus.PENDING)
        
        val state = engine.currentState
        assertEquals("Total balance should not drop until success", initialBalance, state.wallet.balance, 0.0)
        assertTrue("Pending balance should be > 0", state.wallet.pendingBalance >= pendingAmount)
        assertEquals("Available balance should drop", initialBalance - state.wallet.pendingBalance, state.wallet.availableBalance, 0.0)
    }
}
