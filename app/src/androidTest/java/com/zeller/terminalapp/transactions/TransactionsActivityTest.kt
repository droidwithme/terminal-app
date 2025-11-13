package com.zeller.terminalapp.transactions

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zeller.terminalapp.R
import org.hamcrest.CoreMatchers.allOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionsActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(TransactionsActivity::class.java)

    @Test
    fun transactionsActivity_displaysInitialBalance() {
        // Check that the initial balance from our dummy repository is displayed correctly.
        onView(withId(R.id.balanceTextView)).check(matches(withText("$0.00")))
    }

    @Test
    fun transactionsActivity_displaysTransactionList() {
        // 1. Check that the RecyclerView is visible
        onView(withId(R.id.transactionsRecyclerView)).check(matches(isDisplayed()))

        // 2. Check for a specific transaction row.
        // We find a unique view (the amount) and then verify its sibling's text.
        // This avoids the ambiguity of matching multiple "Deposit" or "Withdrawal" texts.
        onView(withText("+$100.00")).check(matches(hasSibling(withText("Deposit"))))

        // 3. Check for another transaction row to be thorough.
        onView(withText("-$25.50")).check(matches(hasSibling(withText("Withdrawal"))))
    }
}
