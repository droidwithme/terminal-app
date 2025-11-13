# Project Walkthrough: A Deep Dive for Developers

Welcome to the team! This document is a detailed, class-by-class walkthrough of the TerminalApp project. We'll trace the execution flow from the moment the user launches the app to see how all the pieces of our architecture fit together.

---

## Part 1: The Setup - App Launch & Dependency Injection

Everything starts before the first screen is even visible. Our setup ensures that all necessary components are ready to be used when needed.

### 1. `AndroidManifest.xml` (The Blueprint)

*   **Class:** `AndroidManifest.xml`
*   **What it does:** This is the entry point for the Android OS. The most important line for our architecture is `android:name=".di.KoinApp"` inside the `<application>` tag.
*   **Why it's important:** This line tells the Android OS, "Don't use the default Application class. Use my custom `KoinApp` class instead." This is how we get control at the very beginning of the app's lifecycle.

### 2. `di/KoinApp.kt` (The Ignition Switch)

*   **Class:** `KoinApp` which extends `android.app.Application`
*   **What it does:** This class has one, single, critical responsibility: to initialize our Dependency Injection (DI) framework, Koin.
*   **`onCreate()` function:** This function is called by the OS only once, when the application process is created. We call `startKoin` here. This function call does two things:
    1.  `androidContext(this@KoinApp)`: Gives Koin access to the application context, which can be useful for certain Android-specific services.
    2.  `modules(appComponent)`: This tells Koin to load all the module definitions we've prepared in our `appComponent` list.

### 3. `di/AppComponent.kt` & `di/AppModule.kt` (The Factory Assembly Line)

*   **File:** `AppComponent.kt` simply gathers all our individual module definitions (`appModule`, `dataModule`, etc.) into a single list for Koin.
*   **File:** `AppModule.kt` is the heart of our DI setup. It's a set of instructions telling Koin how to build our classes.
    *   **`dataModule`:** Contains `single<TransactionRepository> { TransactionRepositoryImpl() }`. This tells Koin: "If any class needs a `TransactionRepository`, create a `TransactionRepositoryImpl` instance. Use the `single` keyword, which means you should create it only once (a singleton) and reuse that same instance for every subsequent request."
    *   **`useCaseModule`:** Contains `factory { GetBalanceUseCase(get()) }`. This tells Koin: "If any class needs a `GetBalanceUseCase`, create a **new instance** every time (a `factory`). To build it, you'll need a `TransactionRepository`. Just `get()` the one I already taught you how to build."
    *   **`viewModelModule`:** Contains `viewModel { MainViewModel(...) }`. This is special syntax from Koin. It tells Koin how to build our `MainViewModel` and automatically scopes its lifecycle to the UI component that requests it (e.g., an Activity or Fragment).

**Outcome of Part 1:** The app has started, Koin is initialized, and it now knows how to build and provide every major component of our architecture.

---

## Part 2: The Main Screen - A Deposit Transaction Flow

Now let's trace what happens when the user performs a deposit.

### 1. `MainActivity.kt` (The User Interface)

*   **Class:** `MainActivity`
*   **`mainViewModel` property:** `private val mainViewModel: MainViewModel by viewModel()` is Koin's delegate property. When `MainActivity` is created, this line asks Koin for a `MainViewModel`. Koin looks at its modules, builds the `MainViewModel` and all its dependencies (`UseCases` -> `Repository`), and provides the ready-to-use instance.
*   **`onCreate()`:** This is standard Android. It inflates the layout (`ActivityMainBinding`) and calls our setup functions.
*   **`setupClickListeners()`:** We set an `onClickListener` on the deposit button. When clicked, it takes the text from the `amountInput` and calls `mainViewModel.deposit(...)`.
*   **`setupObservers()`:** Here, we observe the `LiveData` from the ViewModel. The `mainViewModel.balance.observe(...)` block will be executed *every time* the balance value changes in the ViewModel, updating the `balance` `TextView` on the screen. The `mainViewModel.uiState.observe(...)` block does the same for error messages.

### 2. `MainViewModel.kt` (The UI Logic Controller)

*   **Class:** `MainViewModel`
*   **`constructor`:** It receives its dependencies (the Use Cases) from Koin. It does not know *how* they are built, only that it will be given them.
*   **`balance` property:** `val balance: LiveData<BigDecimal> = getBalanceUseCase().asLiveData()`. This line is key. It calls the `GetBalanceUseCase`, which returns a `Flow<BigDecimal>`, and immediately converts it into a `LiveData` object that the `Activity` can observe.
*   **`deposit(amountString: String)`:** This function contains UI-related logic. It parses the string, checks if the input is valid (not null, greater than zero), and then—this is crucial—it **delegates the business logic** to the domain layer by calling `depositUseCase(amount)` inside a `viewModelScope.launch { ... }`. After the use case completes, it updates the `_uiState` LiveData to signal success.

### 3. `domain/usecases/DepositUseCase.kt` (The Business Rule)

*   **Class:** `DepositUseCase`
*   **`invoke()` operator function:** This makes the class callable like a function. Its only responsibility is to execute a single business rule: performing a deposit. It does this by calling `repository.performDeposit(amount)`.

### 4. `data/repository/TransactionRepositoryImpl.kt` (The Single Source of Truth)

*   **Class:** `TransactionRepositoryImpl` which implements the `TransactionRepository` interface.
*   **`_balance` and `_transactions` properties:** These are `MutableStateFlow`s. They are the actual, in-memory storage for our app's state.
*   **`performDeposit(amount: BigDecimal)`:** This `suspend` function is where the state is actually modified. It adds the amount to the `_balance.value` and adds a new `TransactionDomainModel` to the `_transactions` list.

### 5. The Flow Back to the UI

1.  When `_balance.value` is updated in the `TransactionRepositoryImpl`, the `StateFlow` emits a new value.
2.  The `GetBalanceUseCase` is collecting this `Flow`.
3.  The `MainViewModel`'s `balance` `LiveData` is collecting from the use case's `Flow`.
4.  The `LiveData` in the `ViewModel` gets the new value.
5.  The `observe` block in `MainActivity` is triggered, and the `balance` `TextView` on the screen updates.

This is a complete, unidirectional data flow, which makes the app predictable and easy to debug.

---

## Part 3: The Transaction History Screen

This screen follows the exact same architectural pattern, proving its reusability.

### 1. `TransactionsActivity.kt`

*   Similar to `MainActivity`, it uses `by viewModel()` to get an instance of `TransactionListViewModel` from Koin.
*   In `onCreate()`, it sets up its `RecyclerView` and calls `observeViewModel()`.
*   `observeViewModel()` observes two `LiveData` objects: `transactions` and `balance`. When either emits new data, the corresponding UI element (`TransactionsAdapter` or `balanceTextView`) is updated.

### 2. `transactions/TransactionListViewModel.kt`

*   Its constructor receives `GetTransactionsUseCase` and `GetBalanceUseCase` from Koin.
*   It exposes `transactions` and `balance` as `LiveData` by calling the use cases and converting their `Flow`s to `LiveData`.

### 3. `transactions/TransactionsAdapter.kt`

*   **Class:** `TransactionsAdapter` extends `ListAdapter`, which is the modern and efficient way to use a `RecyclerView`.
*   **`TransactionDiffCallback`:** This is a crucial performance optimization. Instead of re-drawing the entire list every time it changes, `DiffUtil` calculates the minimal set of changes (what was added, removed, or changed) and tells the adapter to perform only those small updates. It checks for differences using the `areItemsTheSame` (checks ID) and `areContentsTheSame` (checks object equality) methods.
*   **`TransactionViewHolder`:** This is a standard ViewHolder. Its `bind()` method receives a `TransactionDomainModel` object and uses its data to populate the views in the `item_transaction.xml` layout (setting the description text, the amount text, and choosing the correct green/red arrow icon).
