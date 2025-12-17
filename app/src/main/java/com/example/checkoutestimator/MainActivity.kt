package com.example.checkoutestimator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.checkoutestimator.ui.theme.CheckoutEstimatorTheme
import com.example.checkoutestimator.FenScreen
import com.example.checkoutestimator.GameState
import com.example.checkoutestimator.FenUtils

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CheckoutEstimatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChessApp()
                }
            }
        }
    }
}

@Composable
fun ChessApp() {
    val navController = rememberNavController()
    val gameState = remember { mutableStateOf(GameState()) }

    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") {
            MenuScreen(
                navController = navController,
                onNewGame = {
                    gameState.value = GameState() // Reset to a new game state
                    navController.navigate("game")
                }
            )
        }
        composable("fen") {
            FenScreen(
                navController = navController,
                onFenLoaded = { fen ->
                    gameState.value = FenUtils.fenToGameState(fen)
                    navController.navigate("game")
                }
            )
        }
        composable("game") {
            GameScreen(navController, gameState.value)
        }
        composable("about") {
            AboutScreen(navController)
        }
    }
}