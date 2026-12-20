package com.example

import com.example.domain.AgeBracket
import com.example.domain.DiscountCalculator
import com.example.domain.GeoUtils
import com.example.domain.OfferType
import com.example.domain.PlanTier
import com.example.domain.UrlSecurityValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaleDomainAndUiTest {

    @Test
    fun `age brackets cover 3 months to seniors with zero gaps`() {
        val sorted = AgeBracket.entries.sortedBy { it.minMonths }
        assertEquals(8, sorted.size)
        assertEquals(3, sorted.first().minMonths)
        for (i in 0 until sorted.size - 1) {
            assertEquals(
                "Gap or overlap after ${sorted[i].id}",
                sorted[i].maxMonths + 1,
                sorted[i + 1].minMonths
            )
        }
        assertTrue(AgeBracket.INFANTS.overlaps(3, 24))
        assertTrue(AgeBracket.TODDLERS.overlaps(24, 36))
    }

    @Test
    fun `discount calculator returns accurate percentage only for direct price cuts`() {
        val pct = DiscountCalculator.computeDiscountPercent(OfferType.PERCENTAGE, 2000.0, 1300.0)
        assertEquals(35, pct)

        val buyXGetY = DiscountCalculator.computeDiscountPercent(OfferType.BUY_X_GET_Y, 1000.0, 1000.0)
        assertNull(buyXGetY)

        val bundle = DiscountCalculator.computeDiscountPercent(OfferType.BUNDLE, 1200.0, 900.0)
        assertNull(bundle)
    }

    @Test
    fun `haversine distance calculates realistic distance between New Cairo and Maadi`() {
        val km = GeoUtils.calculateDistanceKm(30.0252, 31.4913, 29.9602, 31.2569)
        assertTrue("Expected ~23-25km between Tagamoa and Maadi, got $km", km in 20.0..28.0)
    }

    @Test
    fun `url security validator blocks unsafe schemes and private hosts`() {
        assertTrue(UrlSecurityValidator.isSafeExternalUrl("https://example.com/shop"))
        assertFalse(UrlSecurityValidator.isSafeExternalUrl("javascript:alert(1)"))
        assertFalse(UrlSecurityValidator.isSafeExternalUrl("data:text/html,hi"))
        assertFalse(UrlSecurityValidator.isSafeExternalUrl("http://127.0.0.1:8080/admin"))
        assertFalse(UrlSecurityValidator.isSafeExternalUrl("http://localhost/test"))
    }

    @Test
    fun `subscription plans are strictly 3 fixed tiers at 0, 300, and 500 EGP`() {
        val tiers = PlanTier.entries
        assertEquals(3, tiers.size)
        assertEquals(0, PlanTier.FREE.monthlyPriceEgp)
        assertEquals(300, PlanTier.STANDARD.monthlyPriceEgp)
        assertEquals(500, PlanTier.VIP.monthlyPriceEgp)
    }
}
