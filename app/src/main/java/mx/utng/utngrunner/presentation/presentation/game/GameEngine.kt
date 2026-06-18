package mx.utng.utngrunner.presentation.presentation.game

import mx.utng.utngrunner.presentation.domain.model.Coin
import mx.utng.utngrunner.presentation.domain.model.GamePhase
import mx.utng.utngrunner.presentation.domain.model.GameState
import mx.utng.utngrunner.presentation.domain.model.Obstacle
import mx.utng.utngrunner.presentation.domain.model.ObstacleType
import mx.utng.utngrunner.presentation.domain.model.Player

/**
 * GameEngine: FUNCIÓN PURA.
 * - Sincronizada con el nuevo sistema de coordenadas centrado.
 */
object GameEngine {

    fun update(state: GameState, frame: Long): GameState {
        if (state.phase != GamePhase.PLAYING) return state

        val updatedPlayer  = updatePlayer(state.player)
        val newScore       = state.score + 1
        val newLevel       = calculateLevel(newScore)
        
        // Reducimos la velocidad base de 3f a 2.2f para mejor visibilidad
        val newSpeed       = 2.2f + newLevel * 0.4f 
        
        val updatedObs     = updateObstacles(state.obstacles, newSpeed, frame)
        val updatedCoins   = updateCoins(state.coins, newSpeed)
        val afterCollision = checkCollisions(
            updatedPlayer, updatedObs, updatedCoins, state.lives
        )

        return state.copy(
            player    = afterCollision.player,
            score     = newScore,
            level     = newLevel,
            lives     = afterCollision.lives,
            gameSpeed = newSpeed,
            obstacles = afterCollision.obstacles,
            coins     = afterCollision.coins,
            phase     = if (afterCollision.lives <= 0) GamePhase.DEAD
            else GamePhase.PLAYING
        )
    }

    private fun updatePlayer(p: Player): Player {
        val newVelY = p.velocityY + Player.GRAVITY
        val newY    = (p.y + newVelY).coerceAtMost(Player.FLOOR_Y)
        val landed  = newY >= Player.FLOOR_Y
        return p.copy(
            y           = newY,
            velocityY   = if (landed) 0f else newVelY,
            isJumping   = !landed && p.isJumping,
            isSliding   = p.slideFrames > 0,
            slideFrames = (p.slideFrames - 1).coerceAtLeast(0),
            isInvincible    = p.invincibleFrames > 0,
            invincibleFrames= (p.invincibleFrames - 1).coerceAtLeast(0)
        )
    }

    private fun calculateLevel(score: Int): Int =
        (1 + score / 500).coerceAtMost(5) // Subida de nivel más lenta

    private fun updateObstacles(
        obstacles: List<Obstacle>, speed: Float, frame: Long
    ): List<Obstacle> {
        val moved = obstacles
            .map { it.copy(x = it.x - speed) }
            .filter { it.x > -100f }
        
        // Spawn cada 80 frames (antes 60) para dar más espacio
        return if (frame % 80 == 0L && Math.random() < 0.5) {
            val type = ObstacleType.entries.random()
            moved + Obstacle(x = 300f, width = type.w, height = type.h, type = type)
        } else moved
    }

    private fun updateCoins(coins: List<Coin>, speed: Float): List<Coin> {
        return coins.map { it.copy(x = it.x - speed) }
            .filter { it.x > -100f }
    }

    /** Detección AABB sincronizada con FLOOR_Y */
    private fun checkCollisions(
        player: Player, obstacles: List<Obstacle>, coins: List<Coin>, currentLives: Int
    ): CollisionResult {
        var lives = currentLives
        // Usamos la misma constante que el Renderer para la base del obstáculo
        val floorBase = Player.FLOOR_Y + 20f
        
        val pLeft  = player.x - 8f
        val pRight = player.x + 8f
        val pTop   = player.y - (if (player.isSliding) 6f else 22f) + 20f
        val pBot   = player.y + 20f

        val hitObs = obstacles.filter { o ->
            !player.isInvincible &&
                    pRight > o.x + 2f && pLeft < o.x + o.width - 2f &&
                    pBot > floorBase - o.height && pTop < floorBase
        }

        val updatedCoins = coins.map { cn ->
            if (!cn.collected && Math.hypot((player.x - cn.x).toDouble(),
                    (player.y - cn.y).toDouble()) < 20.0)
                cn.copy(collected = true) else cn
        }

        val wasHit = hitObs.isNotEmpty()
        return CollisionResult(
            player    = if (wasHit) player.copy(invincibleFrames = Player.INVINCIBLE_FRAMES) else player,
            lives     = if (wasHit) (lives - 1).coerceAtLeast(0) else lives,
            obstacles = obstacles.map { if (it in hitObs) it.copy(x = -999f) else it },
            coins     = updatedCoins
        )
    }
}

data class CollisionResult(val player: Player, val lives: Int,
                           val obstacles: List<Obstacle>, val coins: List<Coin>)
