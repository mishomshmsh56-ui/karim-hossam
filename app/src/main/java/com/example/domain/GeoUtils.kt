package com.example.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object GeoUtils {
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Computes real geographic distance in kilometers using the Haversine formula.
     */
    fun calculateDistanceKm(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun formatDistance(distanceKm: Double?, isArabic: Boolean): String? {
        if (distanceKm == null) return null
        return if (distanceKm < 1.0) {
            val meters = (distanceKm * 1000).roundToInt()
            if (isArabic) "$meters م" else "$meters m"
        } else {
            val rounded = ((distanceKm * 10.0).roundToInt() / 10.0)
            if (isArabic) "$rounded كم" else "$rounded km"
        }
    }
}

object UrlSecurityValidator {
    /**
     * Validates external merchant store URLs to prevent javascript:, data:, file:, or intent: URI injection.
     */
    fun isSafeExternalUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val trimmed = rawUrl.trim()
        val lower = trimmed.lowercase()
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) return false
        val hostPart = lower.removePrefix("https://").removePrefix("http://").substringBefore("/")
        if (hostPart.isBlank() || hostPart == "localhost" || hostPart.startsWith("127.") || hostPart.startsWith("10.") || hostPart.startsWith("192.168.")) {
            return false
        }
        return hostPart.contains(".")
    }
}

object DiscountCalculator {
    /**
     * Computes integer discount percentage ONLY for direct price-reduction offer types
     * when originalPriceEgp > currentPriceEgp > 0. Returns null for Buy-X-Get-Y, Bundles, etc.
     */
    fun computeDiscountPercent(
        offerType: OfferType,
        originalPriceEgp: Double?,
        currentPriceEgp: Double?
    ): Int? {
        if (!offerType.isDirectPriceReduction) return null
        if (originalPriceEgp == null || currentPriceEgp == null) return null
        if (originalPriceEgp <= 0.0 || currentPriceEgp < 0.0 || currentPriceEgp >= originalPriceEgp) return null
        val pct = (((originalPriceEgp - currentPriceEgp) / originalPriceEgp) * 100.0).roundToInt()
        return pct.coerceIn(1, 99)
    }
}
