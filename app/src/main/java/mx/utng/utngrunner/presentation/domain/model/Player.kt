package mx.utng.utngrunner.presentation.domain.model

data class Player(
    val x: Float          = 55f,
    val y: Float          = FLOOR_Y,   // posición Y actual
    val velocityY: Float  = 0f,        // velocidad vertical
    val isJumping: Boolean = false,
    val isSliding: Boolean = false,
    val slideFrames: Int   = 0,        // frames restantes de deslizamiento
    val isInvincible: Boolean = false,
    val invincibleFrames: Int = 0
) {
    companion object {
        // Subimos el suelo a 100f (antes era 160f) para que esté en el centro vertical de una pantalla virtual de 200
        const val FLOOR_Y = 100f 
        const val JUMP_VELOCITY = -11f
        const val GRAVITY = 0.55f
        const val SLIDE_DURATION = 30
        const val INVINCIBLE_FRAMES = 80
    }
}
