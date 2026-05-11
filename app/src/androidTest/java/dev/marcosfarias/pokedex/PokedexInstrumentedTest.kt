package dev.marcosfarias.pokedex

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.PerformException
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.ViewAssertion
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.kaspersky.components.alluresupport.withForcedAllureSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.google.android.material.tabs.TabLayout

class PokedexInstrumentedTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withForcedAllureSupport()
) {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun checkHomeScreen() = run {
        step("Check home screen") {
            waitUntilDisplayed(R.id.container)
            waitUntilDisplayed(R.id.search_title)
            waitUntilDisplayed(R.id.search_text)
            waitUntilDisplayed(R.id.recyclerViewMenu)

            onView(withId(R.id.container)).check(matches(isDisplayed()))
            onView(withId(R.id.search_title)).check(matches(isDisplayed()))
            onView(withId(R.id.search_text)).check(matches(isDisplayed()))
            onView(withId(R.id.recyclerViewMenu)).check(matches(isDisplayed()))
            onView(withId(R.id.recyclerViewMenu)).check(hasItems())
        }
    }

    @Test
    fun checkPokemonList() = run {
        step("Open pokedex") {
            openPokedex()
        }

        step("Check pokemon list") {
            waitUntilDisplayed(R.id.toolbar)
            waitUntilDisplayed(R.id.recyclerView)
            waitUntilRecyclerHasItems(R.id.recyclerView)

            onView(withId(R.id.toolbar)).check(matches(isDisplayed()))
            onView(withId(R.id.recyclerView)).check(matches(isDisplayed()))
            onView(withId(R.id.recyclerView)).check(hasItems())
        }
    }

    @Test
    fun checkPokemonDetails() = run {
        step("Open pokedex") {
            openPokedex()
        }

        step("Open first pokemon") {
            waitUntilRecyclerHasItems(R.id.recyclerView)

            onView(withId(R.id.recyclerView))
                .perform(
                    RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                        0,
                        click()
                    )
                )
        }

        step("Check pokemon details") {
            waitUntilDisplayed(R.id.textViewName)
            waitUntilDisplayed(R.id.textViewID)
            waitUntilDisplayed(R.id.tabs)
            waitUntilDisplayed(R.id.viewPager)

            onView(withId(R.id.textViewName)).check(matches(isDisplayed()))
            onView(withId(R.id.textViewName)).check(matches(not(withText(""))))

            onView(withId(R.id.textViewID)).check(matches(isDisplayed()))
            onView(withId(R.id.textViewID)).check(matches(not(withText(""))))

            onView(withId(R.id.tabs)).check(matches(isDisplayed()))
            onView(withId(R.id.viewPager)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun checkBackNavigation() = run {
        step("Open pokedex") {
            openPokedex()
        }

        step("Go back to home screen") {
            waitUntilDisplayed(R.id.recyclerView)

            pressBack()

            waitUntilDisplayed(R.id.search_title)
            waitUntilDisplayed(R.id.recyclerViewMenu)

            onView(withId(R.id.search_title)).check(matches(isDisplayed()))
            onView(withId(R.id.recyclerViewMenu)).check(matches(isDisplayed()))
            onView(withId(R.id.recyclerViewMenu)).check(hasItems())
        }
    }

    @Test
    fun checkNewsList() = run {
        step("Check news list") {
            waitUntilDisplayed(R.id.recyclerViewNews)
            waitUntilRecyclerHasItems(R.id.recyclerViewNews)

            onView(withId(R.id.recyclerViewNews))
                .check(matches(isDisplayed()))

            onView(withId(R.id.recyclerViewNews))
                .check(hasItems())
        }
    }

    @Test
    fun checkOpenNewsDetails() = run {
        step("Open first news") {
            waitUntilDisplayed(R.id.recyclerViewNews)
            waitUntilRecyclerHasItems(R.id.recyclerViewNews)

            onView(withId(R.id.recyclerViewNews))
                .perform(
                    RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                        0,
                        click()
                    )
                )
        }

        step("Check app is still opened") {
            waitUntilDisplayed(R.id.container)

            onView(withId(R.id.container))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun checkPokemonTabs() = run {
        step("Open pokemon details") {
            openPokedex()

            waitUntilRecyclerHasItems(R.id.recyclerView)

            onView(withId(R.id.recyclerView))
                .perform(
                    RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                        0,
                        click()
                    )
                )

            waitUntilDisplayed(R.id.tabs)
            waitUntilDisplayed(R.id.viewPager)
        }

        step("Switch tabs") {
            onView(withId(R.id.tabs))
                .perform(selectTabAtPosition(1))

            onView(withId(R.id.viewPager))
                .check(matches(isDisplayed()))

            onView(withId(R.id.tabs))
                .perform(selectTabAtPosition(2))

            onView(withId(R.id.viewPager))
                .check(matches(isDisplayed()))
        }
    }

    private fun openPokedex() {
        waitUntilDisplayed(R.id.recyclerViewMenu)
        waitUntilRecyclerHasItems(R.id.recyclerViewMenu)

        onView(withId(R.id.recyclerViewMenu))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                    0,
                    click()
                )
            )
    }

    private fun waitUntilDisplayed(
        viewId: Int,
        timeoutMs: Long = 7000L
    ) {
        onView(isRoot())
            .perform(waitForView(withId(viewId), timeoutMs))
    }

    private fun waitUntilRecyclerHasItems(
        viewId: Int,
        timeoutMs: Long = 10000L
    ) {
        onView(isRoot())
            .perform(waitForRecyclerItems(viewId, timeoutMs))
    }

    private fun waitForView(
        viewMatcher: Matcher<View>,
        timeoutMs: Long
    ): ViewAction {
        return object : ViewAction {

            override fun getConstraints(): Matcher<View> {
                return isAssignableFrom(View::class.java)
            }

            override fun getDescription(): String {
                return "Wait for view"
            }

            override fun perform(
                uiController: UiController,
                view: View
            ) {
                val endTime = System.currentTimeMillis() + timeoutMs

                do {
                    val matchedView = findView(view.rootView, viewMatcher)

                    if (matchedView != null && matchedView.isShown) {
                        return
                    }

                    uiController.loopMainThreadForAtLeast(100)
                } while (System.currentTimeMillis() < endTime)

                throw PerformException.Builder()
                    .withActionDescription(description)
                    .withViewDescription(viewMatcher.toString())
                    .build()
            }
        }
    }

    private fun waitForRecyclerItems(
        viewId: Int,
        timeoutMs: Long
    ): ViewAction {
        return object : ViewAction {

            override fun getConstraints(): Matcher<View> {
                return isAssignableFrom(View::class.java)
            }

            override fun getDescription(): String {
                return "Wait for RecyclerView items"
            }

            override fun perform(
                uiController: UiController,
                view: View
            ) {
                val endTime = System.currentTimeMillis() + timeoutMs

                do {
                    val recyclerView = findView(
                        view.rootView,
                        allOf(
                            withId(viewId),
                            isAssignableFrom(RecyclerView::class.java)
                        )
                    ) as? RecyclerView

                    if ((recyclerView?.adapter?.itemCount ?: 0) > 0) {
                        return
                    }

                    uiController.loopMainThreadForAtLeast(100)
                } while (System.currentTimeMillis() < endTime)

                throw PerformException.Builder()
                    .withActionDescription(description)
                    .withViewDescription("RecyclerView has no items")
                    .build()
            }
        }
    }

    private fun hasItems(): ViewAssertion {
        return ViewAssertion { view, noViewFoundException ->
            if (noViewFoundException != null) {
                throw noViewFoundException
            }

            val recyclerView = view as RecyclerView
            val itemCount = recyclerView.adapter?.itemCount ?: 0

            assertTrue(
                "RecyclerView is empty",
                itemCount > 0
            )
        }
    }

    private fun selectTabAtPosition(position: Int): ViewAction {
        return object : ViewAction {

            override fun getConstraints(): Matcher<View> {
                return isAssignableFrom(TabLayout::class.java)
            }

            override fun getDescription(): String {
                return "Select tab at position $position"
            }

            override fun perform(
                uiController: UiController,
                view: View
            ) {
                val tabLayout = view as TabLayout
                val tab = tabLayout.getTabAt(position)

                assertTrue(
                    "Tab with position $position was not found",
                    tab != null
                )

                tab?.select()

                uiController.loopMainThreadUntilIdle()
            }
        }
    }
    private fun findView(
        root: View,
        matcher: Matcher<View>
    ): View? {
        if (matcher.matches(root)) {
            return root
        }

        if (root !is ViewGroup) {
            return null
        }

        for (index in 0 until root.childCount) {
            val result = findView(root.getChildAt(index), matcher)

            if (result != null) {
                return result
            }
        }

        return null
    }
}