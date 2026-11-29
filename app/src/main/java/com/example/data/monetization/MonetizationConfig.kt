package com.example.data.monetization

/**
 * Future-ready monetization & ad abstraction.
 * Per product rules, advertisements and billing are DISABLED initially (AD_ENABLED = false).
 * No ads load and no fake ad buttons are shown until explicitly enabled with verified credentials.
 */
object MonetizationConfig {
    const val AD_ENABLED: Boolean = false
    const val BILLING_ENABLED: Boolean = false
}

enum class AdPlacement {
    REWARDED_HINT,
    REWARDED_EXTRA_LIFE,
    REWARDED_BONUS_COINS,
    INTERSTITIAL_BETWEEN_LEVELS
}

interface AdService {
    val isEnabled: Boolean
    fun isPlacementReady(placement: AdPlacement): Boolean
    suspend fun requestRewardedAd(placement: AdPlacement): Boolean
}

class DisabledAdService : AdService {
    override val isEnabled: Boolean = MonetizationConfig.AD_ENABLED
    override fun isPlacementReady(placement: AdPlacement): Boolean = false
    override suspend fun requestRewardedAd(placement: AdPlacement): Boolean = false
}

interface BillingService {
    val isEnabled: Boolean
    suspend fun restorePurchases(): Result<Int>
}

class DisabledBillingService : BillingService {
    override val isEnabled: Boolean = MonetizationConfig.BILLING_ENABLED
    override suspend fun restorePurchases(): Result<Int> = Result.success(0)
}
