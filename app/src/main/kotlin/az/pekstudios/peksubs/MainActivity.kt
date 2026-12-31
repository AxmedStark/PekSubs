package az.pekstudios.peksubs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import az.pekstudios.platform.ui.theme.PekTheme
import az.pekstudios.platform.ui.theme.drawBehindSystemBars
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        drawBehindSystemBars()
        setContent {
            PekTheme { PekSubsApp() }
        }
    }

    /**
     * Samsung stops the frames of an app four seconds after it was left. If the app is opened at just that moment,
     * Compose waits forever for a frame that nobody asks for again, and the screen stays empty. So ask for one here.
     */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.decorView.invalidate()
    }
}
