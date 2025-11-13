package com.zeller.terminalapp.domain.usecases

import com.zeller.terminalapp.domain.fakes.FakeTransactionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class WithdrawUseCaseTest {

    @Test
    fun `invoke SHOULD return success WHEN repository withdrawal is successful`() = runTest {
        // Given
        val fakeRepository = FakeTransactionRepository().apply {
            setWithdrawalResult(Result.success(Unit))
        }
        val useCase = WithdrawUseCase(fakeRepository)

        // When
        val result = useCase.invoke(BigDecimal.TEN)

        // Then
        assertTrue(result.isSuccess)
    }

    @Test
    fun `invoke SHOULD return failure WHEN repository withdrawal fails`() = runTest {
        // Given
        val fakeRepository = FakeTransactionRepository().apply {
            setWithdrawalResult(Result.failure(Exception("Test Error")))
        }
        val useCase = WithdrawUseCase(fakeRepository)

        // When
        val result = useCase.invoke(BigDecimal.TEN)

        // Then
        assertTrue(result.isFailure)
    }
}
