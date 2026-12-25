package com.pinder.login.util

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.assertion.ViewAssertions
import androidx.test.espresso.matcher.ViewMatchers
import com.pinder.app.R
import com.pinder.app.StartActivity

fun logout(compose: ComposeTestRule) {
    val activityScenario = ActivityScenario.launch(StartActivity::class.java)
    Thread.sleep(5000);
    //check if settings nav button displayed
    Espresso.onView(ViewMatchers.withId(R.id.nav_settings)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
    Espresso.onView(ViewMatchers.withId(R.id.nav_settings)).perform(ViewActions.click())
    Thread.sleep(1000);

    compose.onNodeWithText("Sign out").performScrollTo().performClick()
    Thread.sleep(3000);
}