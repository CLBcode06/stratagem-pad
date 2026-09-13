package com.example.stratagem_pad.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.stratagem_pad.screens.StratagemHeroScreen
import com.example.stratagem_pad.screens.StratagemPadScreen
import com.example.stratagem_pad.screens.VoiceCommsScreen

object Routes {
    const val STRATAGEM_PAD = "stratagem_pad"
    const val VOICE_COMMS = "voice_comms"
    const val STRATAGEM_HERO = "stratagem_hero"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.STRATAGEM_PAD
    ) {

        composable(Routes.STRATAGEM_PAD) {
            StratagemPadScreen()
        }

        composable(Routes.VOICE_COMMS) {
            VoiceCommsScreen()
        }

        composable(Routes.STRATAGEM_HERO) {
            StratagemHeroScreen()
        }
    }
}