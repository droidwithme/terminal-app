package com.zeller.terminalapp.domain.fakes

import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import com.zeller.terminalapp.domain.repositories.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.math.BigDecimal

/**
 * A shared, configurable fake repository for all domain-layer tests.
 * This avoids conflicting definitions and makes tests cleaner.
 */
class FakeTransactionRepository : TransactionRepository {

    // --- Configurable Responses ---
    private var balanceToReturn: BigDecimal = BigDecimal.ZERO
    private var transactionsToReturn: TransactionListDomainModel = TransactionListDomainModel(emptyList())
    private var withdrawalResultToReturn: Result<Unit> = Result.success(Unit)

    fun setBalance(balance: BigDecimal) {
        balanceToReturn = balance
    }

    fun setTransactions(transactions: TransactionListDomainModel) {
        transactionsToReturn = transactions
    }

    fun setWithdrawalResult(result: Result<Unit>) {
        withdrawalResultToReturn = result
    }

    // --- Verification Properties ---
    var wasDepositCalled = false
    var wasWithdrawalCalled = false
    var lastAmount: BigDecimal? = null

    // --- Interface Implementation ---
    override fun getTransactions(): Flow<TransactionListDomainModel> {
        return flowOf(transactionsToReturn)
    }

    override fun getBalance(): Flow<BigDecimal> {
        return flowOf(balanceToReturn)
    }

    override suspend fun performDeposit(amount: BigDecimal) {
        wasDepositCalled = true
        lastAmount = amount
    }

    override suspend fun performWithdrawal(amount: BigDecimal): Result<Unit> {
        wasWithdrawalCalled = true
        lastAmount = amount
        return withdrawalResultToReturn
    }
}
