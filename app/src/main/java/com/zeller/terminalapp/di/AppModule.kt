package com.zeller.terminalapp.di

import com.zeller.terminalapp.MainViewModel
import com.zeller.terminalapp.data.repository.TransactionRepositoryImpl
import com.zeller.terminalapp.domain.repositories.TransactionRepository
import com.zeller.terminalapp.domain.usecases.DepositUseCase
import com.zeller.terminalapp.domain.usecases.GetBalanceUseCase
import com.zeller.terminalapp.domain.usecases.GetTransactionsUseCase
import com.zeller.terminalapp.domain.usecases.WithdrawUseCase
import com.zeller.terminalapp.transactions.TransactionListViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module { 
    // App-level singletons can be defined here if needed in the future
}

val dataModule = module {
    // Define a singleton for our TransactionRepository so the same instance is used everywhere
    single<TransactionRepository> { TransactionRepositoryImpl() }
}

val useCaseModule = module {
    // Defines how to build our Use Cases
    factory { GetTransactionsUseCase(get()) }
    factory { GetBalanceUseCase(get()) }
    factory { DepositUseCase(get()) }
    factory { WithdrawUseCase(get()) }
}

val viewModelModule = module {
    // Defines how to build our ViewModels
    viewModel { TransactionListViewModel(get(), get()) }
    // Updated MainViewModel to use the new use cases
    viewModel { MainViewModel(get(), get(), get()) }
}
