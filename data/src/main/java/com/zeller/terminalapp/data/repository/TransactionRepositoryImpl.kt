package com.zeller.terminalapp.data.repository

import com.zeller.terminalapp.domain.models.TransactionDomainModel
import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import com.zeller.terminalapp.domain.repositories.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.util.UUID

/**
 * The concrete implementation of the TransactionRepository interface.
 * This is the Single Source of Truth for all balance and transaction data in the app.
 */
class TransactionRepositoryImpl : TransactionRepository {

    private val _balance = MutableStateFlow(BigDecimal.ZERO)
    private val _transactions = MutableStateFlow<List<TransactionDomainModel>>(emptyList())

    override fun getTransactions(): Flow<TransactionListDomainModel> {
        // Map the internal list to the domain model expected by the use case
        return _transactions.asStateFlow().map { TransactionListDomainModel(it) }
    }

    override fun getBalance(): Flow<BigDecimal> {
        return _balance.asStateFlow()
    }

    override suspend fun performDeposit(amount: BigDecimal) {
        // Update balance
        _balance.value = _balance.value.add(amount)

        // Add transaction to history
        val newTransaction = TransactionDomainModel(
            id = UUID.randomUUID().toString(),
            amount = amount,
            isDeposit = true,
            timestamp = System.currentTimeMillis(),
            description = "Deposit"
        )
        _transactions.value = _transactions.value + newTransaction
    }

    override suspend fun performWithdrawal(amount: BigDecimal): Result<Unit> {
        // Check for sufficient funds
        if (_balance.value < amount) {
            return Result.failure(Exception("Insufficient funds"))
        }

        // Update balance
        _balance.value = _balance.value.subtract(amount)

        // Add transaction to history
        val newTransaction = TransactionDomainModel(
            id = UUID.randomUUID().toString(),
            amount = amount,
            isDeposit = false,
            timestamp = System.currentTimeMillis(),
            description = "Withdrawal"
        )
        _transactions.value = _transactions.value + newTransaction
        return Result.success(Unit)
    }
}
