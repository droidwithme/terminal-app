package com.zeller.terminalapp.domain.usecases

import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import com.zeller.terminalapp.domain.repositories.TransactionRepository
import kotlinx.coroutines.flow.Flow

/**
 * A use case that retrieves the list of all transactions.
 * It encapsulates the business logic for this specific action.
 */
class GetTransactionsUseCase(private val repository: TransactionRepository) {

    /**
     * Invokes the use case.
     */
    operator fun invoke(): Flow<TransactionListDomainModel> {
        return repository.getTransactions()
    }
}
