package com.example.stylicamakeupclothingbrandapp.utils

object NavigationThrottle {
    private var lastNavTime = 0L
    private const val MIN_INTERVAL = 600L

    fun canNavigate(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastNavTime < MIN_INTERVAL) return false
        lastNavTime = now
        return true
    }
}