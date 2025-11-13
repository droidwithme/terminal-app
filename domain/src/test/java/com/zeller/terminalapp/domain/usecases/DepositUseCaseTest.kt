package com.zeller.terminalapp.domain.usecases

import com.zeller.terminalapp.domain.fakes.FakeTransactionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class DepositUseCaseTest {

    @Test
    fun `invoke SHOULD call performDeposit on repository`() = runTest {
        // Given
        val fakeRepository = FakeTransactionRepository()
        val useCase = DepositUseCase(fakeRepository)
        val amountToDeposit = BigDecimal("123.45")

        // When
        useCase.invoke(amountToDeposit)

        // Then
        assertTrue(fakeRepository.wasDepositCalled)
        assertEquals(amountToDeposit, fakeRepository.lastAmount)
    }
}
