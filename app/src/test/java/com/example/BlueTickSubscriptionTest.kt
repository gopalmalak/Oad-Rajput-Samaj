package com.example

import com.example.model.AreaType
import com.example.model.BlueTickPlan
import com.example.model.BlueTickPlansCatalog
import com.example.model.SamajMember
import com.example.model.WorkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlueTickSubscriptionTest {

    private fun sampleMember(
        hasBlueTick: Boolean = false,
        expiryAtMillis: Long = 0L
    ): SamajMember = SamajMember(
        uid = "user_001",
        fullName = "ठाकुर राजवीर सिंह ओड",
        gotraOrLineage = "भाटी ओड",
        age = 29,
        education = "B.Tech",
        areaType = AreaType.URBAN,
        state = "राजस्थान",
        district = "उदयपुर",
        tehsilOrCity = "उदयपुर",
        villageOrWard = "वार्ड 12",
        workType = WorkType.PRIVATE_JOB,
        designation = "Software Engineer",
        workLocation = "उदयपुर",
        hasBlueTick = hasBlueTick,
        blueTickExpiryAtMillis = expiryAtMillis
    )

    @Test
    fun `default plans contain 1 month 6 months and 1 year active plans under blue_tick_membership`() {
        val plans: List<BlueTickPlan> = BlueTickPlansCatalog.defaultPlans
        assertEquals(3, plans.size)
        assertEquals(listOf(30, 180, 365), plans.map { it.durationDays })
        assertEquals(listOf(49, 499, 999), plans.map { it.priceInr })
        assertEquals(
            listOf(
                BlueTickPlansCatalog.MEMBERSHIP_PRODUCT_ID,
                BlueTickPlansCatalog.MEMBERSHIP_PRODUCT_ID,
                BlueTickPlansCatalog.MEMBERSHIP_PRODUCT_ID
            ),
            plans.map { it.googlePlayProductId }
        )
        assertEquals(
            listOf("plan-1-month", "plan-6-months", "plan-1-year"),
            plans.map { it.resolvedGooglePlayBasePlanId }
        )
        assertEquals(
            listOf(
                "blue_tick_membership:plan-1-month",
                "blue_tick_membership:plan-6-months",
                "blue_tick_membership:plan-1-year"
            ),
            plans.map { it.storeCatalogKey }
        )
        assertTrue(plans.all { it.isActive })
    }

    @Test
    fun `legacy firestore plan docs normalize cleanly to blue_tick_membership base plans`() {
        val legacy1m = BlueTickPlan(
            id = "plan_1_month",
            name = "1 Month Blue Tick",
            durationDays = 30,
            priceInr = 99,
            googlePlayProductId = "oad_blue_tick_1m",
            isActive = false
        )
        val normalized = BlueTickPlansCatalog.normalizeLegacyDefaultPlan(legacy1m)
        assertEquals("blue_tick_membership", normalized.googlePlayProductId)
        assertEquals("plan-1-month", normalized.googlePlayBasePlanId)
        assertEquals(49, normalized.priceInr)
        assertFalse(normalized.isActive)
    }

    @Test
    fun `computeExpiryMillis adds exact days for 30 180 and 365 day plans`() {
        val start = 1_700_000_000_000L
        val day = BlueTickPlansCatalog.DAY_IN_MILLIS

        assertEquals(start + 30L * day, BlueTickPlansCatalog.computeExpiryMillis(start, 30))
        assertEquals(start + 180L * day, BlueTickPlansCatalog.computeExpiryMillis(start, 180))
        assertEquals(start + 365L * day, BlueTickPlansCatalog.computeExpiryMillis(start, 365))
    }

    @Test
    fun `blue tick active expired revoked and permanent admin states behave accurately`() {
        val now = 1_700_000_000_000L
        val day = BlueTickPlansCatalog.DAY_IN_MILLIS

        val freeUser = sampleMember(hasBlueTick = false, expiryAtMillis = now + 30L * day)
        assertFalse(freeUser.isBlueTickActive(now))
        assertFalse(freeUser.isBlueTickExpired(now))
        assertEquals(0, freeUser.blueTickRemainingDays(now))

        val activeUser = sampleMember(hasBlueTick = true, expiryAtMillis = now + 5L * day)
        assertTrue(activeUser.isBlueTickActive(now))
        assertFalse(activeUser.isBlueTickExpired(now))
        assertEquals(5, activeUser.blueTickRemainingDays(now))

        val exactBoundaryExpired = sampleMember(hasBlueTick = true, expiryAtMillis = now)
        assertFalse(exactBoundaryExpired.isBlueTickActive(now))
        assertTrue(exactBoundaryExpired.isBlueTickExpired(now))
        assertEquals(0, exactBoundaryExpired.blueTickRemainingDays(now))

        val pastExpired = sampleMember(hasBlueTick = true, expiryAtMillis = now - 1000L)
        assertFalse(pastExpired.isBlueTickActive(now))
        assertTrue(pastExpired.isBlueTickExpired(now))
        assertEquals(0, pastExpired.blueTickRemainingDays(now))

        val permanentAdminGrant = sampleMember(hasBlueTick = true, expiryAtMillis = 0L)
        assertTrue(permanentAdminGrant.isBlueTickActive(now))
        assertFalse(permanentAdminGrant.isBlueTickExpired(now))
        assertEquals(0, permanentAdminGrant.blueTickRemainingDays(now))
    }
}
