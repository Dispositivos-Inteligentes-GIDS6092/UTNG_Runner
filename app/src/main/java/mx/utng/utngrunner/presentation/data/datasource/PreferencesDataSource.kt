package mx.utng.utngrunner.presentation.data.datasource

class PreferencesDataSource(private val context: Context) {

    private val dataStore = context.createDataStore("utng_runner_prefs")

    private object Keys {
        val HIGH_SCORE = intPreferencesKey("high_score")
    }

    suspend fun getHighScore(): Int =
        dataStore.data.map { it[Keys.HIGH_SCORE] ?: 0 }.first()

    suspend fun saveHighScore(score: Int) {
        dataStore.edit { prefs -> prefs[Keys.HIGH_SCORE] = score }
    }
}
