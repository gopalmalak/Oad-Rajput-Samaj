package com.example.utils

import android.content.Context
import android.provider.Settings

/**
 * Accessibiliy aur reduced motion setting ko detect karne ke liye helper utility.
 * Animator duration scale ya transition animation scale 0 hone par heavy animations ko simplify karta hai.
 */
object AccessibilityMotionHelper {
    fun isReducedMotionEnabled(context: Context): Boolean {
        return runCatching {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager
            val animatorScale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            val transitionScale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.TRANSITION_ANIMATION_SCALE,
                1f
            )
            animatorScale == 0f || transitionScale == 0f || (am != null && am.isEnabled && am.isTouchExplorationEnabled)
        }.getOrDefault(false)
    }
}
