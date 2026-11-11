package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun `verify AdMob test config constants`() {
    assertEquals("ca-app-pub-3940256099942544~3347511713", com.example.ui.components.AdMobConfig.TEST_APP_ID)
    assertEquals("ca-app-pub-3940256099942544/6300978111", com.example.ui.components.AdMobConfig.TEST_BANNER_AD_UNIT_ID)
    assertEquals(com.example.ui.components.AdMobConfig.TEST_BANNER_AD_UNIT_ID, com.example.ui.components.AdMobConfig.activeBannerAdUnitId)
  }

  @Test
  fun `verify Super Admin authorized email whitelist`() {
    val whitelist = com.example.viewmodel.SamajViewModel.AUTHORIZED_ADMIN_EMAILS
    assertTrue(whitelist.contains("admin@oadrajputsamaj.org"))
    assertTrue(whitelist.contains("gopalmalak71@gmail.com"))
  }

  @Test
  fun `verify LgdLocationRegistry pre-populated hierarchy`() {
    val map = com.example.model.LgdLocationRegistry.stateToDistrictsMap
    assertTrue(map.containsKey("राजस्थान (Rajasthan)"))
    assertTrue(map.containsKey("गुजरात (Gujarat)"))
    val rajasthanDistricts = map["राजस्थान (Rajasthan)"]
    assertNotNull(rajasthanDistricts)
    assertTrue(rajasthanDistricts!!.containsKey("जयपुर (Jaipur)"))
  }
}
