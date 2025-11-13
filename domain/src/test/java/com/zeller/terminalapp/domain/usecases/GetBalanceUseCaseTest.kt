package com.zeller.terminalapp.domain.usecases

import com.zeller.terminalapp.domain.fakes.FakeTransactionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class GetBalanceUseCaseTest {

    @Test
    fun `invoke SHOULD return balance from repository`() = runTest {
        // Given
        val expectedBalance = BigDecimal("123.45")
        val fakeRepository = FakeTransactionRepository().apply {
            setBalance(expectedBalance)
        }
        val useCase = GetBalanceUseCase(fakeRepository)

        // When
        val result = useCase.invoke().first()

        // Then
        assertEquals(expectedBalance, result)
    }
}
