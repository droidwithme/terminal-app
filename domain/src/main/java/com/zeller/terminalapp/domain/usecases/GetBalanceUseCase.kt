package com.zeller.terminalapp.domain.usecases

import com.zeller.terminalapp.domain.repositories.TransactionRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * A use case that retrieves the current balance from the repository.
 */
class GetBalanceUseCase(private val repository: TransactionRepository) {

    operator fun invoke(): Flow<BigDecimal> {
        return repository.getBalance()
    }
}
