package com.icefishpuzzle.jfdsr.util

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("prefs_data", Context.MODE_PRIVATE)

    var authToken: String?
        get() = prefs.getString("auth_token", null)
        set(value) = prefs.edit().putString("auth_token", value).apply()

    var contentDestination: String?
        get() = prefs.getString("content_destination", null)
        set(value) = prefs.edit().putString("content_destination", value).apply()

    var privacyDestination: String?
        get() = prefs.getString("privacy_destination", null)
        set(value) = prefs.edit().putString("privacy_destination", value).apply()

    var maxUnlockedLevel: Int
        get() = prefs.getInt("max_unlocked_level", 1)
        set(value) = prefs.edit().putInt("max_unlocked_level", value).apply()

    fun isLevelCompleted(level: Int): Boolean {
        return prefs.getBoolean("level_${level}_completed", false)
    }

    fun setLevelCompleted(level: Int, completed: Boolean) {
        prefs.edit().putBoolean("level_${level}_completed", completed).apply()
    }

    fun getBestTime(level: Int): Long {
        return prefs.getLong("level_${level}_best_time", 0L)
    }

    fun setBestTime(level: Int, time: Long) {
        prefs.edit().putLong("level_${level}_best_time", time).apply()
    }

    fun getBestMoves(level: Int): Int {
        return prefs.getInt("level_${level}_best_moves", 0)
    }

    fun setBestMoves(level: Int, moves: Int) {
        prefs.edit().putInt("level_${level}_best_moves", moves).apply()
    }

    fun getAttempts(level: Int): Int {
        return prefs.getInt("level_${level}_attempts", 0)
    }

    fun incrementAttempts(level: Int) {
        val current = getAttempts(level)
        prefs.edit().putInt("level_${level}_attempts", current + 1).apply()
    }

    fun getStars(level: Int): Int {
        return prefs.getInt("level_${level}_stars", 0)
    }

    fun setStars(level: Int, stars: Int) {
        prefs.edit().putInt("level_${level}_stars", stars).apply()
    }

    fun updateLevelStats(level: Int, time: Long, moves: Int, stars: Int) {
        val bestTime = getBestTime(level)
        val bestMoves = getBestMoves(level)
        val currentStars = getStars(level)

        if (bestTime == 0L || time < bestTime) {
            setBestTime(level, time)
        }

        if (bestMoves == 0 || moves < bestMoves) {
            setBestMoves(level, moves)
        }

        if (stars > currentStars) {
            setStars(level, stars)
        }

        setLevelCompleted(level, true)

        if (level >= maxUnlockedLevel && level < 12) {
            maxUnlockedLevel = level + 1
        }
    }

    fun hasToken(): Boolean {
        return !authToken.isNullOrEmpty()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
