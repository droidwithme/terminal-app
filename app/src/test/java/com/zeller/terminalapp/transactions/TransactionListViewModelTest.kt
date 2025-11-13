package com.zeller.terminalapp.transactions

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.zeller.terminalapp.domain.models.TransactionDomainModel
import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import com.zeller.terminalapp.domain.repositories.TransactionRepository
import com.zeller.terminalapp.domain.usecases.GetBalanceUseCase
import com.zeller.terminalapp.domain.usecases.GetTransactionsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

@ExperimentalCoroutinesApi
class TransactionListViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init SHOULD update transactions and balance LiveData`() {
        // Given
        val expectedBalance = BigDecimal("100.50")
        val expectedTransactions = TransactionListDomainModel(
            transactions = listOf(TransactionDomainModel("1", BigDecimal.TEN, true, 0, "Test"))
        )
        val fakeRepository = FakeTransactionRepository(
            cannedBalance = expectedBalance,
            cannedTransactions = expectedTransactions
        )
        val getTransactionsUseCase = GetTransactionsUseCase(fakeRepository)
        val getBalanceUseCase = GetBalanceUseCase(fakeRepository)

        // When
        val viewModel = TransactionListViewModel(getTransactionsUseCase, getBalanceUseCase)
        // Observe to trigger the flows
        viewModel.transactions.observeForever { }
        viewModel.availableBalance.observeForever { }

        // Then
        assertEquals(expectedTransactions, viewModel.transactions.value)
        assertEquals(expectedBalance, viewModel.availableBalance.value)
    }

    @Test
    fun `init SHOULD handle empty transactions and zero balance`() {
        // Given
        val expectedBalance = BigDecimal.ZERO
        val expectedTransactions = TransactionListDomainModel(transactions = emptyList())
        val fakeRepository = FakeTransactionRepository(
            cannedBalance = expectedBalance,
            cannedTransactions = expectedTransactions
        )
        val getTransactionsUseCase = GetTransactionsUseCase(fakeRepository)
        val getBalanceUseCase = GetBalanceUseCase(fakeRepository)

        // When
        val viewModel = TransactionListViewModel(getTransactionsUseCase, getBalanceUseCase)
        // Observe to trigger the flows
        viewModel.transactions.observeForever { }
        viewModel.availableBalance.observeForever { }

        // Then
        assertEquals(expectedTransactions, viewModel.transactions.value)
        assertEquals(expectedBalance, viewModel.availableBalance.value)
    }
}

/**
 * A fake repository that can be configured to return specific balance and transaction data for testing.
 */
private class FakeTransactionRepository(
    private val cannedBalance: BigDecimal,
    private val cannedTransactions: TransactionListDomainModel
) : TransactionRepository {

    override fun getTransactions(): Flow<TransactionListDomainModel> {
        return flowOf(cannedTransactions)
    }

    override fun getBalance(): Flow<BigDecimal> {
        return flowOf(cannedBalance)
    }

    override suspend fun performDeposit(amount: BigDecimal) {
        // Not needed for this test
    }

    override suspend fun performWithdrawal(amount: BigDecimal): Result<Unit> {
        // Not needed for this test
        return Result.success(Unit)
    }
}
