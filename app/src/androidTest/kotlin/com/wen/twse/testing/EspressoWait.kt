package com.wen.twse.testing

import android.os.SystemClock
import android.view.View
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import org.hamcrest.Matcher

fun waitUntil(timeoutMillis: Long = 5_000, assertion: () -> Unit) {
    val deadline = SystemClock.uptimeMillis() + timeoutMillis
    while (true) {
        try {
            assertion()
            return
        } catch (e: AssertionError) {
            if (SystemClock.uptimeMillis() > deadline) throw e
        } catch (e: NoMatchingViewException) {
            if (SystemClock.uptimeMillis() > deadline) throw e
        }
        onView(isRoot()).perform(loopMainThreadFor(50))
    }
}

private fun loopMainThreadFor(millis: Long) = object : ViewAction {
    override fun getConstraints(): Matcher<View> = isRoot()

    override fun getDescription() = "wait $millis ms"

    override fun perform(uiController: UiController, view: View) {
        uiController.loopMainThreadForAtLeast(millis)
    }
}