package com.example.stratagem_pad

import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.stratagem_pad.navigation.AppNavigation
import com.example.stratagem_pad.ui.theme.StratagemPadTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        /*
         * ====================================================
         * IMMERSIVE FULLSCREEN
         * ====================================================
         *
         * Hide:
         *
         * - Samsung status bar
         * - Samsung navigation bar
         * - Navigation gesture area
         *
         * The app can therefore use the entire S22 display.
         */
        hideSystemUI()


        /*
         * Keep fullscreen if Android recreates the activity.
         */
        window.decorView.setOnSystemUiVisibilityChangeListener {

            hideSystemUI()
        }


        setContent {

            StratagemPadTheme {

                StratagemPadApp()
            }
        }
    }


    /*
     * ========================================================
     * HIDE ANDROID SYSTEM UI
     * ========================================================
     */
    private fun hideSystemUI() {

        window.decorView.systemUiVisibility = (

                /*
                 * Hide status bar.
                 */
                View.SYSTEM_UI_FLAG_FULLSCREEN

                        /*
                         * Hide navigation bar.
                         */
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION

                        /*
                         * Immersive mode.
                         */
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

                        /*
                         * Allow layout to occupy the area behind
                         * the system bars.
                         */
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
    }


    /*
     * Re-hide the system UI whenever the activity resumes.
     */
    override fun onWindowFocusChanged(
        hasFocus: Boolean
    ) {

        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {

            hideSystemUI()
        }
    }
}


/*
 * ============================================================
 * APPLICATION ENTRY POINT
 * ============================================================
 */
@androidx.compose.runtime.Composable
fun StratagemPadApp() {

    AppNavigation()
}