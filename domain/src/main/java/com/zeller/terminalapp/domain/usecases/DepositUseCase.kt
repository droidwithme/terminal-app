package com.zeller.terminalapp.domain.usecases

import com.zeller.terminalapp.domain.repositories.TransactionRepository
import java.math.BigDecimal

/**
 * A use case for performing a deposit.
 */
class DepositUseCase(private val repository: TransactionRepository) {

    suspend operator fun invoke(amount: BigDecimal) {
        repository.performDeposit(amount)
    }
}
