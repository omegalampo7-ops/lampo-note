package com.example.monetization

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Finds the host Activity behind any ContextWrapper chain.
 *
 * ProvideAppLanguage overrides LocalContext with a configuration-derived
 * context for localization, so `LocalContext.current as? Activity` is always
 * null inside the app and rewarded ads could never be presented. This helper
 * unwraps the chain back to the real Activity.
 */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * The host Activity captured at the root before ProvideAppLanguage replaces
 * LocalContext with a configuration context. A configuration context is a
 * plain ContextImpl, not a ContextWrapper, so findActivity() cannot unwrap
 * it back to the Activity; this local carries the Activity past the swap.
 */
val LocalAppActivity = staticCompositionLocalOf<Activity?> { null }
