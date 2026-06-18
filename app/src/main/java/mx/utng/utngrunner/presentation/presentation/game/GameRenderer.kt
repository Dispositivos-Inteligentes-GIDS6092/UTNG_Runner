package mx.utng.utngrunner.presentation.presentation.game

/** GameRenderer: SOLO dibuja. No toca la lógica de juego. */
object GameRenderer {

    private val COLORS = GameColors()

    fun draw(canvas: Canvas, size: Size, state: GameState, frame: Long) {
        drawBackground(canvas, size)
        drawGround(canvas, size)
        drawCoins(canvas, state.coins, frame)
        drawObstacles(canvas, state.obstacles)
        drawPlayer(canvas, state.player, frame)
        drawHUD(canvas, size, state)
    }

    private fun drawBackground(canvas: Canvas, size: Size) {
        // Gradiente de cielo nocturno
        val paint = Paint().apply {
            shader = LinearGradientShader(
                from = Offset(0f, 0f), to = Offset(0f, size.height),
                colors = listOf(Color(0xFF0D1B4A), Color(0xFF1A237E))
            )
        }
        canvas.drawRect(Rect(Offset.Zero, size), paint)
    }

    private fun drawPlayer(canvas: Canvas, player: Player, frame: Long) {
        // Parpadeo de invencibilidad
        val alpha = if (player.isInvincible && (frame / 4) % 2 == 0L) 0.3f else 1f
        val legSwing = if (player.isJumping) 0f else sin(frame * 0.3f) * 8f
        val yPos = player.y

        val bodyPaint = Paint().apply {
            color = Color(0xFFE65100).copy(alpha = alpha)
        }
        // Cuerpo del personaje
        canvas.drawRect(Rect(player.x - 6f, yPos - 10f, player.x + 14f, yPos + 14f), bodyPaint)

        // Casco UTNG
        val helmetPaint = Paint().apply { color = Color(0xFF1A237E).copy(alpha = alpha) }
        canvas.drawRect(Rect(player.x - 5f, yPos - 24f, player.x + 13f, yPos - 14f), helmetPaint)
        // ... más dibujo del personaje ...
    }

    private fun drawHUD(canvas: Canvas, size: Size, state: GameState) {
        val cx = size.width / 2f
        // Hora del sistema en la parte superior
        drawCenteredText(canvas, getSystemTime(), cx, 22f, 14.sp)
        // Puntuación inferior
        drawCenteredText(canvas, "${state.score} pts", cx, size.height - 14f, 11.sp)
        // Vidas
        repeat(state.lives) { i ->
            drawHeart(canvas, 8f + i * 16f, 36f)
        }
    }
}
