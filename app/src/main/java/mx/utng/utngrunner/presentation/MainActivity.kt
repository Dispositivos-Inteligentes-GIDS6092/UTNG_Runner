package mx.utng.utngrunner.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.utng.utngrunner.presentation.presentation.MenuScreen
import mx.utng.utngrunner.presentation.presentation.game.GameScreen
import mx.utng.utngrunner.presentation.presentation.game.GameViewModel
import mx.utng.utngrunner.presentation.presentation.game.GameViewModelFactory
import mx.utng.utngrunner.presentation.theme.UTNGRunnerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UTNGRunnerApp()
        }
    }
}

@Composable
fun UTNGRunnerApp() {
    var currentScreen by remember { mutableStateOf("menu") }

    UTNGRunnerTheme {
        when (currentScreen) {
            "menu" -> MenuScreen(onPlayClick = { currentScreen = "game" })
            "game" -> {
                val viewModel: GameViewModel = viewModel(
                    factory = GameViewModelFactory(androidx.compose.ui.platform.LocalContext.current)
                )
                GameScreen(viewModel = viewModel)
            }
        }
    }
}
