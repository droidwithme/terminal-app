package com.zeller.terminalapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.zeller.terminalapp.domain.usecases.DepositUseCase
import com.zeller.terminalapp.domain.usecases.GetBalanceUseCase
import com.zeller.terminalapp.domain.usecases.WithdrawUseCase
import kotlinx.coroutines.launch
import java.math.BigDecimal

class MainViewModel(
    getBalanceUseCase: GetBalanceUseCase,
    private val depositUseCase: DepositUseCase,
    private val withdrawUseCase: WithdrawUseCase
) : ViewModel() {

    val balance: LiveData<BigDecimal> = getBalanceUseCase().asLiveData()

    private val _uiState = MutableLiveData<UiState>()
    val uiState: LiveData<UiState> = _uiState

    fun deposit(amountString: String) {
        val amount = amountString.toBigDecimalOrNull()
        if (amount == null || amount <= BigDecimal.ZERO) {
            _uiState.value = UiState.Error(R.string.err_msg_invalid_amt)
            return
        }
        viewModelScope.launch {
            depositUseCase(amount)
            _uiState.value = UiState.Success
        }
    }

    fun withdraw(amountString: String) {
        val amount = amountString.toBigDecimalOrNull()
        if (amount == null || amount <= BigDecimal.ZERO) {
            _uiState.value = UiState.Error(R.string.err_msg_invalid_amt)
            return
        }
        viewModelScope.launch {
            withdrawUseCase(amount)
                .onSuccess { _uiState.value = UiState.Success }
                .onFailure { _uiState.value = UiState.Error(R.string.err_not_enough_balance) }
        }
    }

    /**
     * Resets the UI state, for example, to hide an error message after the user starts typing again.
     */
    fun clearUiState() {
        _uiState.value = UiState.Success
    }
}
