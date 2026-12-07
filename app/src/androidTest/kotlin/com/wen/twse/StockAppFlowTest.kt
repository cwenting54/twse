package com.wen.twse

import android.widget.TextView
import androidx.annotation.StringRes
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.ViewAssertion
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wen.twse.testing.FakeStockRepository
import com.wen.twse.testing.waitUntil
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class StockAppFlowTest {

    @get:Rule(order = 0) val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1) val composeRule = createEmptyComposeRule()

    @Inject lateinit var repository: FakeStockRepository

    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @After
    fun tearDown() {
        if (::scenario.isInitialized) scenario.close()
    }

    @Test
    fun launch_showsStocksSortedByTradeValue() {
        launch()

        onView(withId(R.id.countText)).check(matches(withText(string(R.string.stock_count, 4))))
        onView(stockRow("2330")).check(matches(isDisplayed()))
        onView(withId(R.id.stockList)).check(firstStockCodeIs("2330"))
    }

    @Test
    fun search_keepsOnlyMatchingCodeOrName() {
        launch()
        onView(withId(R.id.action_search)).perform(click())

        search("2330")
        waitUntil {
            onView(stockRow("2330")).check(matches(isDisplayed()))
            onView(stockRow("2317")).check(doesNotExist())
        }

        search("鴻海")
        waitUntil {
            onView(stockRow("2317")).check(matches(isDisplayed()))
            onView(stockRow("2330")).check(doesNotExist())
        }
    }

    @Test
    fun search_withoutMatch_showsNoResult() {
        launch()
        onView(withId(R.id.action_search)).perform(click())

        search("9999")

        onView(withId(R.id.statusTitle)).check(matches(withText(string(R.string.search_no_result_title, "9999"))))
        onView(withId(R.id.retryButton)).check(matches(not(isDisplayed())))
    }

    @Test
    fun clickStock_opensDetail_andBackReturnsToList() {
        launch()

        onView(allOf(withId(R.id.nameText), withText("鴻海"))).perform(click())

        onView(withId(R.id.scrollView)).check(matches(isDisplayed()))
        onView(detailText(R.id.nameText, "鴻海")).check(matches(isDisplayed()))
        onView(detailText(R.id.codeText, "2317")).check(matches(isDisplayed()))

        pressBack()

        onView(withId(R.id.stockList)).check(matches(isDisplayed()))
        onView(stockRow("2317")).check(matches(isDisplayed()))
    }

    @Test
    fun loadError_retry_showsList() {
        repository.failuresBeforeSuccess = 1
        launch()

        onView(withId(R.id.statusTitle)).check(matches(withText(R.string.error_network_title)))
        onView(withId(R.id.retryButton)).check(matches(isDisplayed())).perform(click())

        onView(withId(R.id.statusView)).check(matches(not(isDisplayed())))
        onView(stockRow("2330")).check(matches(isDisplayed()))
    }

    @Test
    fun selectSortField_reordersList() {
        launch()
        onView(withId(R.id.stockList)).check(firstStockCodeIs("2330"))

        onView(withId(R.id.sortFieldButton)).perform(click())
        composeRule.onNodeWithText(string(R.string.sort_field_code)).performClick()

        onView(withId(R.id.sortFieldButton)).check(matches(withText(R.string.sort_field_code)))
        waitUntil { onView(withId(R.id.stockList)).check(firstStockCodeIs("2454")) }
    }

    private fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun search(query: String) {
        onView(withId(R.id.searchInput)).perform(replaceText(query))
        closeSoftKeyboard()
    }

    private fun stockRow(code: String) =
        allOf(withId(R.id.codeText), withText(code), isDescendantOfA(withId(R.id.stockList)))

    private fun detailText(id: Int, text: String) =
        allOf(withId(id), withText(text), not(isDescendantOfA(withId(R.id.stockList))))

    private fun firstStockCodeIs(code: String) = ViewAssertion { view, noViewFoundException ->
        if (view == null) throw noViewFoundException
        val firstRow = (view as RecyclerView).findViewHolderForAdapterPosition(0)?.itemView
        assertEquals(code, firstRow?.findViewById<TextView>(R.id.codeText)?.text?.toString())
    }

    private fun string(@StringRes id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)
}