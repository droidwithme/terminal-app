package com.zeller.terminalapp.domain.usecases

import com.zeller.terminalapp.domain.fakes.FakeTransactionRepository
import com.zeller.terminalapp.domain.models.TransactionDomainModel
import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class GetTransactionsUseCaseTest {

    @Test
    fun `invoke SHOULD return transaction list from repository`() = runTest {
        // Given
        val expectedTransactions = TransactionListDomainModel(
            transactions = listOf(TransactionDomainModel("1", BigDecimal.TEN, true, 0, "Test"))
        )
        val fakeRepository = FakeTransactionRepository().apply {
            setTransactions(expectedTransactions)
        }
        val useCase = GetTransactionsUseCase(fakeRepository)

        // When
        val result = useCase.invoke().first()

        // Then
        assertEquals(expectedTransactions, result)
    }

    @Test
    fun `invoke SHOULD return empty list WHEN repository is empty`() = runTest {
        // Given
        val expectedEmptyList = TransactionListDomainModel(transactions = emptyList())
        val fakeRepository = FakeTransactionRepository().apply {
            setTransactions(expectedEmptyList)
        }
        val useCase = GetTransactionsUseCase(fakeRepository)

        // When
        val result = useCase.invoke().first()

        // Then
        assertEquals(expectedEmptyList, result)
        assertTrue(result.transactions.isEmpty())
    }
}
