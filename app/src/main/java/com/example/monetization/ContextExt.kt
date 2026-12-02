package com.example.monetization

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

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
