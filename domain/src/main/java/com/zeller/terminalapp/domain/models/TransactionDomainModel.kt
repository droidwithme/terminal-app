package com.zeller.terminalapp.domain.models

import java.math.BigDecimal

/**
 * Represents a single transaction in the system. This is a core business entity for the new transactional list feature.
 * It is kept separate from the app module's Transaction class during development.
 */
data class TransactionDomainModel(
    val id: String,
    val amount: BigDecimal,
    val isDeposit: Boolean,
    val timestamp: Long,
    val description: String
)
