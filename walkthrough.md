# Project Walkthrough: The TerminalApp

Welcome to the team! This document will serve as a walkthrough of the TerminalApp project. The goal is to give you a clear understanding of the architecture and data flow so you can start contributing effectively.

---

## 1. The Big Picture: What is This App?

At its core, this is a simple terminal application that allows a user to deposit and withdraw funds and view their transaction history.

However, the main purpose of this codebase is to serve as a showcase of **modern, scalable, and testable Android architecture**. We've taken a simple concept and built it using a professional, multi-module Clean Architecture approach.

### Our Architecture: The Three Layers

- **`:app` (Presentation Layer):** This is the user-facing layer. It contains our Activities (the screens), our XML layouts, and our ViewModels. Its only job is to display data and forward user events to the business logic layer.
- **`:domain` (Business Logic Layer):** This is the heart of our application. It is a pure Kotlin module with **no Android dependencies**. It contains the core business rules, models, and Use Cases (e.g., `DepositUseCase`).
- **`:data` (Data Layer):** This layer implements the rules defined in the domain. It's responsible for managing where data actually comes from. Right now, it simulates a database using an in-memory list, but in the future, it could be replaced with a real database (Room) or a network API (Retrofit) without changing the domain or app layers.

![Architecture Diagram](https://i.imgur.com/5g2pT0p.png) (*Image for illustrative purposes*)

---

## 2. The Entry Point: How the App Starts

To understand how the app works, let's trace its startup sequence.

1.  **`AndroidManifest.xml`:** The first thing Android reads is our manifest. You'll notice the `<application>` tag has an `android:name=".di.KoinApp"` attribute. This tells Android *not* to use the default `Application` class, but to use our custom one instead.

2.  **`KoinApp.kt`:** This is the true entry point of our app. Its `onCreate()` method is called once when the application process starts. Inside, we have one critical line: `startKoin { ... }`. This initializes our **Dependency Injection** framework (Koin).

3.  **`AppModule.kt`:** This is where the magic happens. The `startKoin` block loads our Koin modules, which are defined in `di/AppModule.kt`. This file is the blueprint for our entire application. It tells Koin how to build everything:
    *   `single<TransactionRepository> { TransactionRepositoryImpl() }` -> "Hey Koin, if anyone ever asks for a `TransactionRepository`, build one `TransactionRepositoryImpl` and give them the same instance every time (a singleton)."
    *   `factory { GetBalanceUseCase(get()) }` -> "If anyone asks for a `GetBalanceUseCase`, build a new one and automatically find (`get()`) the `TransactionRepository` it needs."
    *   `viewModel { MainViewModel(...) }` -> "If a UI component asks for a `MainViewModel`, build one and provide it with all the use cases it needs."

By the time the first activity launches, Koin is ready to provide any dependency that any class needs.

---

## 3. The Main Screen Flow: Making a Deposit

Now, let's trace a user making a deposit.

1.  **`MainActivity.kt`:** This is our launcher activity. At the top, you see `private val mainViewModel: MainViewModel by viewModel()`. This is Koin's magic at work. It automatically builds the `MainViewModel` for us, along with its entire dependency chain (`UseCases` -> `Repository`).

2.  **User Interaction:** The user types an amount and clicks the "Deposit" button. The `onClickListener` calls `mainViewModel.deposit("100.00")`.

3.  **`MainViewModel.kt`:** The `deposit` function in the ViewModel does **not** do the work itself. It performs basic UI validation (is the amount a positive number?) and then delegates the work to the business layer by calling `depositUseCase(amount)` inside a `viewModelScope` coroutine.

4.  **`DepositUseCase.kt`:** This class has one job. It takes the amount and calls `repository.performDeposit(amount)`.

5.  **`TransactionRepositoryImpl.kt`:** This is our **Single Source of Truth**. The `performDeposit` method updates its internal `_balance` `StateFlow` and adds a new `TransactionDomainModel` to its internal `_transactions` list.

6.  **The Data Flows Back:** Because `MainViewModel`'s `balance` `LiveData` is connected to the repository's `Flow` (`getBalanceUseCase().asLiveData()`), as soon as the value in the repository changes, the `LiveData` in the ViewModel is automatically updated. The `Activity`'s observer sees this change and updates the balance `TextView` on the screen.

This is the complete, unidirectional data flow that makes the architecture so robust.

---

## 4. The Transaction History Flow

This flow works exactly the same way, demonstrating the power of our unified architecture.

1.  **`MainActivity`** starts `TransactionsActivity` with a simple `Intent`.
2.  **`TransactionsActivity.kt`** uses Koin to inject its own `TransactionListViewModel`.
3.  **`TransactionListViewModel.kt`** gets its data from `GetTransactionsUseCase` and `GetBalanceUseCase`. These use cases are talking to the **exact same singleton repository instance** that `MainActivity` was using.
4.  The activity observes the `transactions` and `balance` `LiveData` and updates the UI (`TransactionsAdapter` and the balance `CardView`).

Because both screens get their data from the same source of truth, the balance and transaction history are **always consistent**.

---

## 5. Getting Started & How to Contribute

*   **Explore the DI Graph:** The best way to understand the project is to start in `di/AppModule.kt`. See how everything is wired together.
*   **Follow the Data:** Pick a user action (like "Withdraw") and trace the call stack from the `Activity` all the way down to the `Repository` and back, just like we did above.
*   **Run the Tests:** The project has a full suite of unit and UI tests. Run them to see how we verify the behavior of each layer in isolation.

Welcome aboard, and don't hesitate to ask questions!
