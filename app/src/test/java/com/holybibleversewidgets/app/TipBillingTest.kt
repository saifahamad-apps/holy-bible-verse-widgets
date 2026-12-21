package com.holybibleversewidgets.app

import com.holybibleversewidgets.app.billing.BillingManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TipBillingTest {

    @Test
    fun exactTiersMapToTheirOwnProduct() {
        assertEquals("tip_1", BillingManager.productIdForAmount(1))
        assertEquals("tip_3", BillingManager.productIdForAmount(3))
        assertEquals("tip_5", BillingManager.productIdForAmount(5))
        assertEquals("tip_10", BillingManager.productIdForAmount(10))
    }

    @Test
    fun customAmountRoundsDownToNearestTierNeverMoreThanTyped() {
        // Never charge more than the user typed.
        assertEquals("tip_1", BillingManager.productIdForAmount(2))
        assertEquals("tip_3", BillingManager.productIdForAmount(4))
        assertEquals("tip_5", BillingManager.productIdForAmount(7))
        assertEquals("tip_5", BillingManager.productIdForAmount(9))
        assertEquals("tip_10", BillingManager.productIdForAmount(100))
    }

    @Test
    fun invalidAmountsFallBackToSmallestTier() {
        assertEquals("tip_1", BillingManager.productIdForAmount(0))
        assertEquals("tip_1", BillingManager.productIdForAmount(-5))
    }

    @Test
    fun productIdRoundTripsToAmount() {
        assertEquals(1, BillingManager.amountForProductId("tip_1"))
        assertEquals(3, BillingManager.amountForProductId("tip_3"))
        assertEquals(5, BillingManager.amountForProductId("tip_5"))
        assertEquals(10, BillingManager.amountForProductId("tip_10"))
    }

    @Test
    fun unknownProductIdReturnsNull() {
        assertNull(BillingManager.amountForProductId("tip_2"))
        assertNull(BillingManager.amountForProductId("tip_99"))
        assertNull(BillingManager.amountForProductId("donation"))
        assertNull(BillingManager.amountForProductId(""))
    }
}
