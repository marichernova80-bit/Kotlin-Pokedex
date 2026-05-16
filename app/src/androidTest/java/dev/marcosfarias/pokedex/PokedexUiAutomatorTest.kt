package dev.marcosfarias.pokedex

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import io.qameta.allure.kotlin.Allure.step
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import com.kaspersky.components.alluresupport.withForcedAllureSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase

@RunWith(AndroidJUnit4::class)
class PokedexUiAutomatorTest : TestCase(
    kaspressoBuilder = Kaspresso.Builder.withForcedAllureSupport()
) {

    private lateinit var uiDevice: UiDevice

    private val packageName = "dev.marcosfarias.pokedex"
    private val timeout = 10_000L

    @Before
    fun setUp() {
        uiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        uiDevice.pressHome()

        val context = ApplicationProvider.getApplicationContext<Context>()

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(packageName)

        requireNotNull(launchIntent) {
            "App launch intent was not found"
        }

        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                Intent.FLAG_ACTIVITY_NEW_TASK
        )

        context.startActivity(launchIntent)

        assertTrue(
            "App was not opened",
            uiDevice.wait(Until.hasObject(By.pkg(packageName)), timeout)
        )

        waitForHomeScreen()
    }

    @Test
    fun homeScreenIsShown() {

        step("Check home screen") {
            assertTrue("Home title is missing", isViewShown("search_title"))
            assertTrue("Search block is missing", isViewShown("search_text"))
        }

        step("Check menu items") {
            assertTrue("Pokedex menu item is missing", isTextShown("Pokedex"))
            assertTrue("Moves menu item is missing", isTextShown("Moves"))
            assertTrue("Abilities menu item is missing", isTextShown("Abilities"))
            assertTrue("Items menu item is missing", isTextShown("Items"))
        }

        step("Check news block") {
            assertTrue("News block is missing", isTextShown("Pokémon News"))
        }
    }

    @Test
    fun openPokedexFromHome() {

        step("Open pokedex screen") {
            openPokedex()
        }

        step("Check pokemon list") {
            assertTrue("Bulbasaur is missing", isTextShown("Bulbasaur"))
            assertTrue("Ivysaur is missing", isTextShown("Ivysaur"))
            assertTrue("Charmander is missing", isTextShown("Charmander"))
            assertTrue("Squirtle is missing", isTextShown("Squirtle"))
        }
    }

    @Test
    fun openPokemonDetails() {

        step("Open pokedex") {
            openPokedex()
        }

        step("Open Bulbasaur details") {
            tapText("Bulbasaur")
        }

        step("Check pokemon information") {
            assertTrue("Bulbasaur name is missing", isTextShown("Bulbasaur"))
            assertTrue("Pokemon number is missing", isTextShown("#001"))

            assertTrue("About tab is missing", isTextShown("About"))
            assertTrue("Base Stats tab is missing", isTextShown("Base Stats"))
            assertTrue("Evolution tab is missing", isTextShown("Evolution"))
            assertTrue("Moves tab is missing", isTextShown("Moves"))
        }

        step("Check pokemon characteristics") {
            assertTrue("Height is missing", isTextShown("Height"))
            assertTrue("Weight is missing", isTextShown("Weight"))
            assertTrue("Breeding section is missing", isTextShown("Breeding"))
        }
    }

    @Test
    fun fakeMenuItemsAreNotShown() {

        step("Check that fake menu items are absent") {

            assertFalse(
                "Settings menu item is shown",
                uiDevice.hasObject(By.text("Settings"))
            )

            assertFalse(
                "Admin menu item is shown",
                uiDevice.hasObject(By.text("Admin"))
            )

            assertFalse(
                "Profile menu item is shown",
                uiDevice.hasObject(By.text("Profile"))
            )
        }
    }

    private fun waitForHomeScreen() {

        val homeIsReady =
            isViewShown("search_title") &&
                isViewShown("recyclerViewMenu") &&
                isTextShown("Pokedex")

        assertTrue("Home screen was not loaded", homeIsReady)
    }

    private fun openPokedex() {

        tapText("Pokedex")

        assertTrue(
            "Pokedex screen was not opened",
            uiDevice.wait(
                Until.hasObject(By.res(packageName, "recyclerView")),
                timeout
            )
        )
    }

    private fun tapText(text: String) {

        val item =
            uiDevice.wait(
                Until.findObject(By.text(text)),
                timeout
            ) ?: uiDevice.wait(
                Until.findObject(By.textContains(text)),
                timeout
            )

        assertTrue("Text '$text' was not found", item != null)

        tapItemOrParent(item)

        waitForScreenUpdate()
    }

    private fun isTextShown(text: String): Boolean {
        return uiDevice.wait(
            Until.hasObject(By.text(text)),
            timeout
        )
    }

    private fun isViewShown(id: String): Boolean {
        return uiDevice.wait(
            Until.hasObject(By.res(packageName, id)),
            timeout
        )
    }

    private fun waitForScreenUpdate() {
        uiDevice.waitForIdle()
        Thread.sleep(1000)
    }

    private fun tapItemOrParent(item: UiObject2?) {

        var current = item

        while (current != null) {

            if (current.isClickable) {
                current.click()
                return
            }

            current = current.parent
        }

        item?.click()
    }
}