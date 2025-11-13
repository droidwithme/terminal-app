package com.zeller.terminalapp.domain.models

/**
 * A domain model that holds a list of transactions for the new feature.
 */
data class TransactionListDomainModel(
    val transactions: List<TransactionDomainModel>
)
