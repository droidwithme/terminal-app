
package com.zeller.terminalapp

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.not
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testDeposit() {
        onView(withId(R.id.amountInput)).perform(replaceText("100"))
        onView(withId(R.id.depositButton)).perform(click())
        onView(withId(R.id.balance)).check(matches(withText("100.00")))
        onView(withId(R.id.errorText)).check(matches(not(isDisplayed())))
    }

    @Test
    fun testWithdrawal() {
        // First deposit some money
        onView(withId(R.id.amountInput)).perform(replaceText("200"))
        onView(withId(R.id.depositButton)).perform(click())

        // Now withdraw
        onView(withId(R.id.amountInput)).perform(replaceText("50"))
        onView(withId(R.id.withdrawButton)).perform(click())

        onView(withId(R.id.balance)).check(matches(withText("150.00")))
        onView(withId(R.id.errorText)).check(matches(not(isDisplayed())))
    }

    @Test
    fun testInsufficientBalance() {
        onView(withId(R.id.amountInput)).perform(replaceText("100"))
        onView(withId(R.id.withdrawButton)).perform(click())
        onView(withId(R.id.errorText)).check(matches(withText("Not enough balance")))
        onView(withId(R.id.errorText)).check(matches(isDisplayed()))
    }


    @Test
    fun testInputFilter_rejectsMoreThanTwoDecimalPlaces() {
        onView(withId(R.id.amountInput)).perform(typeText("123.456")) // Use typeText to simulate user typing
        onView(withId(R.id.amountInput)).check(matches(withText("123.45")))
    }
}
