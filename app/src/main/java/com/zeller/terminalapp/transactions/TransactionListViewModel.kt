package com.zeller.terminalapp.transactions

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeller.terminalapp.domain.models.TransactionListDomainModel
import com.zeller.terminalapp.domain.usecases.GetBalanceUseCase
import com.zeller.terminalapp.domain.usecases.GetTransactionsUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.math.BigDecimal

class TransactionListViewModel(private val getTransactionsUseCase: GetTransactionsUseCase, private val getBalanceUseCase: GetBalanceUseCase) : ViewModel() {

    private val _transactions = MutableLiveData<TransactionListDomainModel>()
    val transactions: LiveData<TransactionListDomainModel> = _transactions

    private val _availableBalance = MutableLiveData<BigDecimal>()
    val availableBalance: LiveData<BigDecimal> = _availableBalance

    init {
        loadTransactions()
        getAvailableBalance()
    }

    private fun getAvailableBalance() {
        viewModelScope.launch {
            _availableBalance.value = getBalanceUseCase().first()
        }

    }

    private fun loadTransactions() {
        viewModelScope.launch {
            _transactions.value = getTransactionsUseCase().first()
        }
    }
}
