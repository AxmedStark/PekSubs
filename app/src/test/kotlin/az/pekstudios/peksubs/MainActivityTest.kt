package az.pekstudios.peksubs

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** With the real application and manifest, so it also covers Hilt and the theme. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MainActivityTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun `the app starts and says its name`() {
        compose.onNodeWithText("PekSubs").assertIsDisplayed()
        compose.onNodeWithText("Your subscriptions are coming soon.").assertIsDisplayed()
    }

    /** Samsung phones can stop drawing for good when an app is opened about four seconds after it was left. */
    @Test
    fun `a window that gets the focus asks for a new frame`() {
        compose.runOnUiThread {
            val window = shadowOf(compose.activity.window.decorView)
            window.clearWasInvalidated()

            compose.activity.onWindowFocusChanged(true)

            assertThat(window.wasInvalidated()).isTrue()
        }
    }
}
