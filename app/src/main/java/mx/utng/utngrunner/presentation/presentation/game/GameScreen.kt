package mx.utng.utngrunner.presentation.presentation.game

@Composable
fun GameScreen(
    viewModel: GameViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    var frame by remember { mutableLongStateOf(0L) }

    // Loop de renderizado vinculado al frame del sistema
    LaunchedEffect(state.phase) {
        while (state.phase == GamePhase.PLAYING) {
            delay(16L)
            frame++
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                // Corona del reloj = saltar (giro hacia arriba)
                if (event.verticalScrollPixels < 0) viewModel.onJump()
                else viewModel.onSlide()
                true
            }
            .clickable { viewModel.onJump() }
    ) {
        // Canvas principal: circular en Wear OS
        Canvas(modifier = Modifier.fillMaxSize()) {
            GameRenderer.draw(drawContext.canvas, size, state, frame)
        }

        // Overlays de estado
        when (state.phase) {
            GamePhase.IDLE -> IdleOverlay(onStart = viewModel::onJump)
            GamePhase.DEAD -> GameOverOverlay(
                score    = state.score,
                highScore= state.highScore,
                onRetry  = viewModel::onJump
            )
            else -> Unit
        }
    }
}

@Composable
private fun IdleOverlay(onStart: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xBB000000))
        .clickable(onClick = onStart),
        contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("UTNG Runner", style = MaterialTheme.typography.title3,
                color = Color(0xFFF9A825), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Toca o gira la corona", style = MaterialTheme.typography.body2,
                color = Color.White.copy(alpha = 0.8f))
        }
    }
}
