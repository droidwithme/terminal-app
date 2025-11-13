package com.zeller.terminalapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import com.zeller.terminalapp.domain.repositories.TransactionRepository
import com.zeller.terminalapp.domain.usecases.DepositUseCase
import com.zeller.terminalapp.domain.usecases.GetBalanceUseCase
import com.zeller.terminalapp.domain.usecases.WithdrawUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

@ExperimentalCoroutinesApi
class MainViewModelTest {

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
    fun `deposit with valid amount SHOULD emit Success`() = runTest {
        // Given
        val fakeRepository = FakeTransactionRepository()
        val viewModel = createViewModel(fakeRepository)
        viewModel.uiState.observeForever { }

        // When
        viewModel.deposit("100.00")

        // Then
        assertTrue(viewModel.uiState.value is UiState.Success)
    }

    @Test
    fun `deposit with invalid amount SHOULD emit Error`() {
        // Given
        val fakeRepository = FakeTransactionRepository()
        val viewModel = createViewModel(fakeRepository)
        viewModel.uiState.observeForever { }

        // When
        viewModel.deposit("-50")

        // Then
        val expectedError = UiState.Error(R.string.err_msg_invalid_amt)
        assertEquals(expectedError, viewModel.uiState.value)
    }

    @Test
    fun `withdraw with sufficient balance SHOULD emit Success`() = runTest {
        // Given
        val fakeRepository = FakeTransactionRepository().apply {
            setWithdrawalResult(Result.success(Unit))
        }
        val viewModel = createViewModel(fakeRepository)
        viewModel.uiState.observeForever { }

        // When
        viewModel.withdraw("50.00")

        // Then
        assertTrue(viewModel.uiState.value is UiState.Success)
    }

    @Test
    fun `withdraw with insufficient balance SHOULD emit Error`() = runTest {
        // Given
        val fakeRepository = FakeTransactionRepository().apply {
            setWithdrawalResult(Result.failure(Exception("Insufficient funds")))
        }
        val viewModel = createViewModel(fakeRepository)
        viewModel.uiState.observeForever { }

        // When
        viewModel.withdraw("200.00")

        // Then
        val expectedError = UiState.Error(R.string.err_not_enough_balance)
        assertEquals(expectedError, viewModel.uiState.value)
    }

    private fun createViewModel(repository: TransactionRepository): MainViewModel {
        return MainViewModel(
            getBalanceUseCase = GetBalanceUseCase(repository),
            depositUseCase = DepositUseCase(repository),
            withdrawUseCase = WithdrawUseCase(repository)
        )
    }
}

private class FakeTransactionRepository : TransactionRepository {

    private var withdrawalResult: Result<Unit> = Result.success(Unit)

    fun setWithdrawalResult(result: Result<Unit>) {
        withdrawalResult = result
    }

    override fun getTransactions(): Flow<TransactionListDomainModel> = flowOf(TransactionListDomainModel(emptyList()))
    override fun getBalance(): Flow<BigDecimal> = flowOf(BigDecimal.ZERO)
    override suspend fun performDeposit(amount: BigDecimal) { /* No-op */ }
    override suspend fun performWithdrawal(amount: BigDecimal): Result<Unit> = withdrawalResult
}
