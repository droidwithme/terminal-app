# Interview Q&A: TerminalApp Refactoring

This document contains potential interview questions and detailed answers regarding the architectural and technical decisions made during the refactoring of the TerminalApp project.

---

### Question 1: Architectural Strategy

**Q: The instructions said not to rewrite the app, but you made significant architectural changes by adding new modules. How do you justify this as an "improvement" and not a "rewrite"?**

**A:** That's an excellent question. My entire strategy was centered on **incremental refactoring**, not rewriting. A rewrite implies discarding the old code and starting from a blank slate, which would have broken the application for the entire development period. I did the opposite:

1.  **The App Was Always Releasable:** At every single commit, the application was in a working state. The initial improvements, 
like adding input validation and switching `Float` to `BigDecimal`, were done on the existing structure.

2.  **Isolated Feature Development:** When it was time to build the `transaction-list` feature, I made a conscious architectural decision to build it in complete isolation. 
By creating the `:domain` and `:data` modules, I was able to build the new feature's entire stack—from its UI (`TransactionsActivity`) to its data layer—without touching the original, working `MainActivity`.

3.  **Final Unification:** Only after the new feature was complete and tested did I perform the final step: refactoring the original `MainActivity` and `MainViewModel` to use the new, robust, and tested architecture. 
This was a surgical change, not a rewrite.

This approach demonstrates a professional refactoring strategy that respects the integrity of a live application while paving the way for a more scalable and testable future.

---

### Question 2: Clean Architecture & Module Separation

**Q: You separated the app into `:app`, `:data`, and `:domain` modules. Can you explain the purpose of each module and the benefit of this separation?**

**A:** I implemented a multi-module approach based on the principles of **Clean Architecture**. The goal is to separate concerns and create a more maintainable and testable codebase.

*   **`:domain` Module:** This is the core of the application. It is a pure Kotlin module with **zero Android dependencies**. 
    It contains our core business models (`TransactionDomainModel`), the rules and contracts (the `TransactionRepository` interface), 
    and the business logic itself (the Use Cases like `GetTransactionsUseCase`). By keeping it pure, 
    I can test the entire business logic on any machine using fast, local unit tests.

  *   **`:data` Module:** This module contains the concrete **implementation** of the rules defined in the domain layer. 
  Its job is to manage where the data comes from. Currently, it contains `TransactionRepositoryImpl`, 
  which uses an in-memory `StateFlow` as its data source. The key benefit is that in the future, 
  I could easily swap this implementation to use a Room database or a Retrofit API call without changing a single line of code in the `:domain` or `:app` modules.

    *   **`:app` Module:** This is the presentation layer. It contains the Android-specific code: Activities, Views, and ViewModels. 
    It's responsible for displaying the UI and handling user input. 
    Crucially, it only depends on the `:domain` layer for its logic, keeping it decoupled from the data implementation details.

This separation gives us a highly scalable, loosely-coupled, and supremely testable architecture.

---

### Question 3: Data Types (`BigDecimal`)

**Q: You used `BigDecimal` for currency, which can be slower than `Double` or `Float`. Why did you accept this potential performance trade-off?**

**A:** That's a crucial point. For financial applications, **accuracy is non-negotiable**. `Float` and `Double` are binary floating-point types that cannot accurately represent all decimal fractions. This leads to small rounding errors that can compound over time, which is completely unacceptable when dealing with money. `BigDecimal`, on the other hand, is a decimal-based type that can represent any decimal number with perfect precision.

While `BigDecimal` operations are indeed slower, the performance difference is negligible for this type of client-side application where calculations are infrequent and not in performance-critical loops. The **cost of a potential calculation error far outweighs the minuscule performance gain** from using an imprecise type. For any application involving currency, choosing `BigDecimal` is a deliberate decision in favor of correctness and reliability.

---

### Question 4: Asynchronous Programming (Coroutines)

**Q: You used Kotlin Coroutines and `Flow` for data handling. Why did you choose this over traditional threads or another library like RxJava?**

**A:** I chose Coroutines because they are the modern, standard, and most efficient way to handle asynchronous operations on Android. Here's why they are superior to the alternatives:

*   **Coroutines vs. Threads:** Traditional threads are expensive. Coroutines are extremely lightweight "virtual threads" that run on a shared pool of real threads. They also provide **structured concurrency**, which automatically cancels long-running work when its scope (like a `viewModelScope`) is destroyed, preventing memory leaks—a common and difficult problem with raw threads.

*   **Flow vs. RxJava:** `Flow` is Kotlin's native solution for handling streams of data. While RxJava is powerful, `Flow` offers a simpler, more modern API that is built with `suspend` functions in mind. For this project, `Flow` provided all the necessary power (like the ability to `collect` a stream of balance updates) without the steeper learning curve of RxJava.

---

### Question 5: State Management (`Sealed Class`)

**Q: For your error handling in `MainViewModel`, you used a `UiState` sealed class. Why not just use an `Enum` or a nullable `String`?**

**A:** A `sealed class` provides significantly more power, safety, and clarity over an `Enum` or a simple `String`.

1.  **Type Safety and Exhaustiveness:** When I use a `when` statement in my `MainActivity` to handle the `UiState`, the Kotlin compiler forces me to handle every possible case (`Success`, `Error`). This prevents me from forgetting to handle a state, which is a common source of bugs.

2.  **State with Associated Data:** This is the key advantage. An `Enum` can only represent a constant state (e.g., `SUCCESS`, `ERROR`). A `sealed class` allows each state to carry its own, specific data. In my implementation, `UiState.Error` holds a string resource ID (`Int`), while `UiState.Success` holds nothing. This is far more expressive and extensible than an `Enum`.

---

### Question 6: Dependency Injection (Koin)

**Q: You chose to integrate Koin. What was the motivation, and why Koin over Hilt?**

**A:** As I built out the clean architecture, I needed a way to provide dependencies like the `Repository` and `UseCases` to my `ViewModels` without having them construct the objects themselves. Manually creating `ViewModelProvider.Factory` classes is a lot of boilerplate.

*   **Why Koin?** I chose Koin because it's a pragmatic, lightweight DI framework. It's pure Kotlin, uses a simple DSL, and doesn't rely on code generation, which made it very fast and easy to integrate for this refactoring task.

*   **Why Not Hilt?** Hilt is Google's recommended framework and is excellent. However, it requires more setup and relies on annotation processing. For the scope of this project, Koin provided all the necessary functionality with less complexity, making it a more pragmatic choice to get the job done cleanly and efficiently.

---

### Question 7: Testing Strategy (Fakes vs. Mocks)

**Q: Your unit tests use hand-written "fakes" (like `FakeTransactionRepository`) instead of a library like Mockito. Can you explain this choice?**

**A:** That was a deliberate decision. While mocking libraries like Mockito are powerful, they can sometimes make tests more brittle and harder to read due to their complex setup (`when(...).thenReturn(...)`).

For this project, our data layer dependency was defined by a single, clean interface (`TransactionRepository`). It was very simple to create a hand-written `FakeTransactionRepository` class that implemented this interface. This approach has several advantages:

1.  **Clarity and Readability:** The fake implementation is very explicit. Anyone reading the test can immediately see what the fake does and how to configure its output.
2.  **Stability:** The tests are coupled to the interface contract, not to a specific implementation or a mocking library's API. This makes the tests less likely to break if the implementation details change.
3.  **Control:** I could easily add properties to the fake (like `wasDepositCalled`) to verify that methods were being invoked, giving me full control over the test doubles without needing a complex library.

For a small, well-defined interface, fakes are often a cleaner and more straightforward solution than full-blown mocks.

---

### Question 8: UI Validation (`InputFilter`)

**Q: You have validation in the `ViewModel`, but you also added an `InputFilter` to the `EditText`. Why the duplication? Isn't that redundant?**

**A:** This isn't redundancy; it's a **defense-in-depth** strategy that serves two different purposes:

1.  **`InputFilter` for User Experience (UX):** The `InputFilter` provides immediate, real-time feedback to the user. By preventing them from even typing more than two decimal places, I make the UI feel more responsive and prevent them from making a mistake in the first place. This is a purely UX enhancement.

2.  **`ViewModel` for Business Logic Integrity:** The `ViewModel` (and by extension, the Use Cases) must *always* be the ultimate authority on what constitutes valid data. I cannot trust the UI to be the only line of defense. What if the data came from a different source in the future, like a deep link or an API call? The business layer must be able to protect itself. 

By having both, I get the best of both worlds: a great user experience and a robust, secure business logic layer.

---

### Question 9: UI Toolkit (Views vs. Compose)

**Q: I see this project is built using the traditional Android View system with XML layouts and `RecyclerView`. Why did you choose this over the more modern Jetpack Compose?**

**A:** That is a key strategic question. The decision to stick with the View system was a direct consequence of the "no rewrite" constraint and the goal of performing a realistic refactoring.

1.  **Starting Point:** The original application was built with Views. A true refactoring respects the existing technology stack while improving its architecture. Switching the entire UI toolkit to Compose would have been a rewrite, not a refactoring.

2.  **Pragmatism:** My primary goal was to fix the architectural flaws first: separating the business logic from the UI, unifying the state management, and adding tests. This provides the biggest and most immediate value. Now that this is done, the application is in a state where a migration to Compose would be much safer and easier.

3.  **Demonstrating the Architecture's Strength:** The fact that I can now migrate the `MainActivity` or `TransactionsActivity` to Compose **without changing a single line of code in my ViewModels, Use Cases, or Repository** proves the strength and flexibility of the new architecture. The UI layer is now truly decoupled.

In short, I focused on the most critical architectural improvements first. A migration to Compose would be the logical next step, and the work I've done has made that step significantly less risky.

---

### Question 10: UI State Observation (`LiveData` vs. `StateFlow`)

**Q: You are using `LiveData` to pass data from the ViewModel to the Activity. How does this work, and would you consider `StateFlow` as an alternative?**

**A:** `LiveData` is a lifecycle-aware observable data holder. It's ideal for the View system because it only sends updates to the UI when the UI is in an active state (e.g., started or resumed), which prevents common crashes. It also automatically handles un-subscribing when the `Activity` is destroyed, preventing memory leaks.

`StateFlow` is the more modern equivalent from the Kotlin Coroutines library. For a new project, especially one built with Jetpack Compose, I would likely use `StateFlow` directly in the ViewModel. It offers more flexibility and fits more naturally into an all-Kotlin, coroutine-based world.

For this project, however, using `asLiveData()` was the perfect bridge. It allowed me to use the modern, coroutine-based `Flow` from my repository all the way up to my ViewModel, and then expose it to the View-based UI in a safe, lifecycle-aware manner. It's a pragmatic choice that leverages the best of both worlds during a transitional period in an application's lifecycle.

---

### Question 11: Self-Critique & Next Steps

**Q: The project is in a good state. If you had another week, what would be the very next thing you would improve?**

**A:** That's a great question. While the architecture is solid, the next step would be to replace the in-memory data source with a persistent one. My immediate next step would be to **integrate a Room database**.

The beauty of the current architecture is that this would be a very clean change. I would:

1.  Add the Room dependencies and create a `TransactionEntity` and `TransactionDao`.
2.  Modify **only** the `TransactionRepositoryImpl` in the `:data` module. Instead of writing to an in-memory `StateFlow`, it would now write to and read from the Room database.

**Crucially, not a single line of code in the `:domain` or `:app` modules would need to change.** This would demonstrate the true power and flexibility of the architecture we've built. It would give the app a persistent state that survives restarts, making it feel like a complete, real-world application.
