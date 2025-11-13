package com.zeller.terminalapp.domain.repositories

import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * An interface defining the contract for accessing and modifying all transaction-related data.
 * This will be the single source of truth for the entire application.
 */
interface TransactionRepository {

    /**
     * Returns a Flow that emits the latest list of all transactions.
     */
    fun getTransactions(): Flow<TransactionListDomainModel>

    /**
     * Returns a Flow that emits the current balance.
     */
    fun getBalance(): Flow<BigDecimal>

    /**
     * Adds the given amount to the balance and records the transaction.
     */
    suspend fun performDeposit(amount: BigDecimal)

    /**
     * Attempts to subtract the given amount from the balance and record the transaction.
     * @return A [Result] indicating success or failure (e.g., for insufficient funds).
     */
    suspend fun performWithdrawal(amount: BigDecimal): Result<Unit>
}
