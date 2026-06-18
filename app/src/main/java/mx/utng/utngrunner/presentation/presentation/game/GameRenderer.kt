package mx.utng.utngrunner.presentation.presentation.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import mx.utng.utngrunner.presentation.domain.model.Coin
import mx.utng.utngrunner.presentation.domain.model.GameState
import mx.utng.utngrunner.presentation.domain.model.Obstacle
import mx.utng.utngrunner.presentation.domain.model.Player
import java.util.Random
import kotlin.math.sin

/** GameRenderer: Rediseño centrado y corazones vectoriales. */
object GameRenderer {

    fun draw(canvas: Canvas, size: Size, state: GameState, frame: Long) {
        // Escalamiento basado en resolución virtual de 200px
        val scale = size.width / 200f
        
        drawBackground(canvas, size)
        drawStars(canvas, size, frame)
        drawGround(canvas, size, scale)
        drawObstacles(canvas, state.obstacles, scale)
        drawCoins(canvas, state.coins, frame, scale)
        drawPlayer(canvas, state.player, frame, scale)
        drawHUD(canvas, size, state, scale)
    }

    private fun drawBackground(canvas: Canvas, size: Size) {
        val paint = Paint().apply {
            shader = LinearGradientShader(
                from = Offset(0f, 0f),
                to = Offset(0f, size.height),
                colors = listOf(Color(0xFF0A0E21), Color(0xFF1A237E))
            )
        }
        canvas.drawRect(Rect(Offset.Zero, size), paint)
    }

    private fun drawStars(canvas: Canvas, size: Size, frame: Long) {
        val paint = Paint().apply { color = Color.White }
        val random = Random(42)
        repeat(30) {
            val x = (random.nextFloat() * size.width + (frame * 0.1f)) % size.width
            val y = random.nextFloat() * (size.height * 0.8f)
            val alpha = (sin(frame * 0.05f + it) + 1f) / 2f
            paint.alpha = alpha
            canvas.drawCircle(Offset(x, y), 1f, paint)
        }
    }

    private fun drawGround(canvas: Canvas, size: Size, scale: Float) {
        val floorY = (Player.FLOOR_Y + 20f) * scale
        
        // Suelo más oscuro para resaltar obstáculos
        canvas.drawRect(
            Rect(0f, floorY, size.width, size.height),
            Paint().apply { color = Color(0xFF0F3311) }
        )
        // Línea de horizonte neón
        canvas.drawRect(
            Rect(0f, floorY, size.width, floorY + (1.5f * scale)),
            Paint().apply { color = Color(0xFF00E676) }
        )
    }

    private fun drawPlayer(canvas: Canvas, player: Player, frame: Long, scale: Float) {
        val px = player.x * scale
        val py = player.y * scale
        val alpha = if (player.isInvincible && (frame / 4) % 2 == 0L) 0.3f else 1f
        
        val bodyPaint = Paint().apply {
            color = Color(0xFFF9A825).copy(alpha = alpha)
        }
        
        val width = 16f * scale
        val height = if (player.isSliding) 10f * scale else 24f * scale
        val top = py - height + (20f * scale)
        
        canvas.drawRoundRect(
            left = px - (width / 2),
            top = top,
            right = px + (width / 2),
            bottom = py + (20f * scale),
            radiusX = 3f * scale,
            radiusY = 3f * scale,
            paint = bodyPaint
        )

        // Visor neón
        val visorPaint = Paint().apply { color = Color(0xFF00B0FF).copy(alpha = alpha) }
        canvas.drawRect(
            Rect(px + (1f * scale), top + (4f * scale), px + (7f * scale), top + (8f * scale)),
            visorPaint
        )
    }

    private fun drawObstacles(canvas: Canvas, obstacles: List<Obstacle>, scale: Float) {
        obstacles.forEach { obs ->
            val ox = obs.x * scale
            val oy = (Player.FLOOR_Y + 20f) * scale
            val h = obs.height * scale
            val w = obs.width * scale
            
            val paint = Paint().apply {
                shader = LinearGradientShader(
                    from = Offset(ox, oy - h),
                    to = Offset(ox, oy),
                    colors = listOf(Color(0xFFFF1744), Color(0xFF880E4F))
                )
            }
            
            canvas.drawRoundRect(
                left = ox,
                top = oy - h,
                right = ox + w,
                bottom = oy,
                radiusX = 4f * scale,
                radiusY = 4f * scale,
                paint = paint
            )
            
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = 8f * scale
                typeface = android.graphics.Typeface.MONOSPACE
                isAntiAlias = true
            }
            canvas.nativeCanvas.drawText(obs.type.label, ox + (2f * scale), oy - (2f * scale), textPaint)
        }
    }

    private fun drawCoins(canvas: Canvas, coins: List<Coin>, frame: Long, scale: Float) {
        val coinPaint = Paint().apply { color = Color(0xFFFFEA00) }
        coins.forEach { coin ->
            if (!coin.collected) {
                val cx = coin.x * scale
                val cy = (coin.y + sin(frame * 0.2f + coin.x) * 4f) * scale
                canvas.drawCircle(Offset(cx, cy), 5f * scale, coinPaint)
            }
        }
    }

    private fun drawHUD(canvas: Canvas, size: Size, state: GameState, scale: Float) {
        val cx = size.width / 2f
        
        // Puntuación
        val scorePaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 20f * scale
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.nativeCanvas.drawText("${state.score}", cx, size.height * 0.88f, scorePaint)
        
        // Vidas con corazones
        repeat(state.lives) { i ->
            drawHeart(canvas, (size.width * 0.35f + i * 22f * scale), size.height * 0.18f, 8f * scale)
        }
    }

    private fun drawHeart(canvas: Canvas, x: Float, y: Float, size: Float) {
        val paint = Paint().apply { 
            color = Color(0xFFFF5252)
            isAntiAlias = true
        }
        val path = Path().apply {
            moveTo(x, y + size / 4)
            cubicTo(x, y, x - size, y, x - size, y + size / 2)
            cubicTo(x - size, y + size, x, y + size * 1.5f, x, y + size * 1.5f)
            cubicTo(x, y + size * 1.5f, x + size, y + size, x + size, y + size / 2)
            cubicTo(x + size, y, x, y, x, y + size / 4)
            close()
        }
        canvas.drawPath(path, paint)
    }
}
