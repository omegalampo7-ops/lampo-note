package com.example.monetization

import com.example.BuildConfig

/**
 * Centralized Google AdMob identifiers for account ca-app-pub-9364958832360252.
 *
 * Shipped builds request live inventory so ads can earn. The launch extra
 * `lampo_test_ads` flips [testAds] so the screenshot harness and manual checks
 * request Google's official test units instead of touching live inventory.
 */
object AdMobConstants {
    const val ADMOB_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    // Same three values, named, for anything that wants the live ids explicitly.
    const val REAL_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val REAL_BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REAL_REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    /** In-memory only: set by a launch extra from dev tooling, never persisted. */
    @Volatile
    var testAds: Boolean = false

    // Test ids live in BuildConfig and are only non-empty in the debug variant, so a
    // release dex never contains a ca-app-pub-3940256099942544 id at all.
    private val testBannerUnitId: String get() = BuildConfig.TEST_BANNER_AD_UNIT_ID
    private val testRewardedUnitId: String get() = BuildConfig.TEST_REWARDED_AD_UNIT_ID

    val bannerUnitId: String
        get() = if (testAds && testBannerUnitId.isNotEmpty()) testBannerUnitId else BANNER_AD_UNIT_ID

    val rewardedUnitId: String
        get() = if (testAds && testRewardedUnitId.isNotEmpty()) testRewardedUnitId else REWARDED_AD_UNIT_ID
}
