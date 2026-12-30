package com.example.utils

import java.util.concurrent.ConcurrentHashMap

/**
 * Rate limiting aur abuse guard utility: rapid duplicate submits, reports, aur OTP requests
 * ko rokne ke liye client-side cooldown (e.g. 2000ms - 4000ms) manage karta hai.
 */
object SecurityRateLimitGuard {
    private val lastActionTimestamps = ConcurrentHashMap<String, Long>()

    fun allowAction(actionKey: String, cooldownMs: Long = 3000L): Boolean {
        val cleanKey = actionKey.trim()
        if (cleanKey.isBlank()) return true
        val now = System.currentTimeMillis()
        val lastTime = lastActionTimestamps[cleanKey] ?: 0L
        if (now - lastTime < cooldownMs) {
            return false // Cooldown active — duplicate request blocked
        }
        lastActionTimestamps[cleanKey] = now
        return true
    }

    fun reset(actionKey: String) {
        lastActionTimestamps.remove(actionKey.trim())
    }
}
