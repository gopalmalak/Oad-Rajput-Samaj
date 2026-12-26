package com.example

import android.content.Context
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppErrorLogEntry
import com.example.model.CrashMonitorHelper
import com.example.model.OfficialAnnouncementMeta
import com.example.model.OfficialAppBridgeState
import com.example.model.OfficialAppProfileConfig
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.ui.components.SafeDrawableImage
import com.example.ui.components.SafePainterSource
import com.example.ui.components.resolveSafePainterSource
import com.example.ui.screens.OfficialAppLogoAvatar
import com.example.ui.screens.OfficialAppPublicPageModalDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.CrashDiagnosticReport
import com.example.utils.CrashLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @get:Rule
  val composeRule = createEmptyComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Oad Rajput Samaj", appName)
  }

  @Test
  fun `crash logger detects robolectric sqlite event store noise and ignores test harness logs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertTrue(CrashLogger.isRobolectricEnvironment())

    val robolectricReport = CrashDiagnosticReport(
      id = "crash_robo_test",
      fileName = "Unknown.kt",
      locationLabel = "Unknown.kt",
      rootExceptionType = "UnsatisfiedLinkError",
      rootExceptionMessage = "'long android.database.sqlite.SQLiteConnection.\$\$robo\$\$nativeOpen\$nativeBinding(java.lang.String, int, java.lang.String, boolean, boolean, int, int)'",
      stackTrace = "at android.database.sqlite.SQLiteConnection.\$\$robo\$\$nativeOpen\$nativeBinding(Unknown Source)\n" +
        "at com.google.android.datatransport.runtime.scheduling.persistence.SQLiteEventStore.getDb(SQLiteEventStore.java:105)\n" +
        "at com.google.android.datatransport.runtime.scheduling.jobscheduling.WorkInitializer.ensureContextsScheduled(WorkInitializer.java:56)",
      deviceModel = "robolectric (API 34)"
    )
    assertTrue(CrashLogger.isTestHarnessReport(robolectricReport))

    CrashLogger.saveLastCrashReport(context, robolectricReport)
    assertTrue(CrashLogger.getLocalCrashReports(context).none { it.id == "crash_robo_test" })

    val productionReport = CrashDiagnosticReport(
      id = "crash_prod_test",
      fileName = "HomeScreen.kt",
      locationLabel = "HomeScreen.kt : 120",
      rootExceptionType = "NullPointerException",
      rootExceptionMessage = "Attempt to invoke virtual method on null reference",
      deviceModel = "Samsung SM-A546E (API 34)"
    )
    assertFalse(CrashLogger.isTestHarnessReport(productionReport))

    val filteredErrors = CrashMonitorHelper.filterProductionErrors(
      listOf(
        AppErrorLogEntry(
          id = "err_robo",
          message = "UnsatisfiedLinkError: SQLiteConnection.\$\$robo\$\$nativeOpen\$nativeBinding",
          deviceModel = "robolectric (API 34)"
        ),
        AppErrorLogEntry(
          id = "err_prod",
          screenName = "FeedScreen",
          message = "Real network timeout",
          deviceModel = "Xiaomi 23021RAA2Y (API 34)"
        )
      )
    )
    assertEquals(listOf("err_prod"), filteredErrors.map { it.id })
  }

  @Test
  fun `safe drawable resolver and official app logo avatar never crash on mipmap or invalid ids`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    val adaptiveSource = resolveSafePainterSource(
      context = context,
      resId = R.mipmap.ic_launcher,
      fallbackResId = R.drawable.ic_oad_rajput_logo
    )
    assertFalse(adaptiveSource is SafePainterSource.ResourceId && adaptiveSource.resId == R.mipmap.ic_launcher)

    val invalidZeroSource = resolveSafePainterSource(
      context = context,
      resId = 0,
      fallbackResId = R.drawable.ic_oad_rajput_logo
    )
    assertTrue(invalidZeroSource is SafePainterSource.ResourceId)

    val invalidBothSource = resolveSafePainterSource(
      context = context,
      resId = -999,
      fallbackResId = null
    )
    assertEquals(SafePainterSource.IconFallback, invalidBothSource)

    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    controller.get().setContent {
      MyApplicationTheme {
        androidx.compose.foundation.layout.Column {
          OfficialAppLogoAvatar(logoUrl = null, size = 48.dp)
          OfficialAppLogoAvatar(logoUrl = "not-a-valid-url", size = 48.dp)
          SafeDrawableImage(
            resId = R.mipmap.ic_launcher,
            contentDescription = "Adaptive fallback",
            fallbackResId = R.drawable.ic_oad_rajput_logo
          )
          SafeDrawableImage(
            resId = null,
            contentDescription = "Null fallback",
            fallbackResId = null
          )
        }
      }
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    controller.pause().stop().destroy()
  }

  @Test
  fun `official app modal handles empty logo and duplicate post or reel keys safely`() {
    val bridgeState = OfficialAppBridgeState(
      isShowingPublicPage = true,
      profile = OfficialAppProfileConfig(logoUrl = ""),
      allPosts = listOf(
        SocialPost(
          id = "",
          authorId = "official",
          authorName = "ओड राजपूत समाज ऐप",
          authorLocation = "@oadrajputsamajapp",
          authorDesignation = "OFFICIAL_APP_PINNED",
          avatarStyleId = 0,
          timeAgo = "अभी",
          categoryTag = "OFFICIAL_ANNOUNCEMENT",
          bannerTitleHindi = "",
          bannerSubtitleHindi = "",
          captionHindi = "First",
          likesCount = 1
        ),
        SocialPost(
          id = "",
          authorId = "official",
          authorName = "ओड राजपूत समाज ऐप",
          authorLocation = "@oadrajputsamajapp",
          authorDesignation = "OFFICIAL_APP",
          avatarStyleId = 0,
          timeAgo = "अभी",
          categoryTag = "OFFICIAL_ANNOUNCEMENT",
          bannerTitleHindi = "Announcement 2",
          bannerSubtitleHindi = "",
          captionHindi = "Second",
          likesCount = 2
        )
      ),
      allReels = listOf(
        SocialReel(
          id = "dup",
          authorId = "official",
          authorName = "ओड राजपूत समाज ऐप",
          authorLocation = "@oadrajputsamajapp",
          avatarStyleId = 0,
          reelTitleHindi = "",
          captionHindi = "Reel 1",
          audioTrackName = "",
          viewsCount = 10,
          viewsLabel = "10 व्यूज",
          likesCount = 1
        ),
        SocialReel(
          id = "dup",
          authorId = "official",
          authorName = "ओड राजपूत समाज ऐप",
          authorLocation = "@oadrajputsamajapp",
          avatarStyleId = 0,
          reelTitleHindi = "Reel 2",
          captionHindi = "Reel 2",
          audioTrackName = "",
          viewsCount = 20,
          viewsLabel = "20 व्यूज",
          likesCount = 2
        )
      ),
      officialMetaByPostId = mapOf("" to OfficialAnnouncementMeta(targetId = "", isOfficialAnnouncement = true, isPinnedTop = true)),
      officialMetaByReelId = mapOf("dup" to OfficialAnnouncementMeta(targetId = "dup", mediaType = "REEL", isOfficialAnnouncement = true))
    )
    val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
    controller.get().setContent {
      MyApplicationTheme {
        OfficialAppPublicPageModalDialog(
          bridgeState = bridgeState,
          onDismiss = {}
        )
      }
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    composeRule.waitForIdle()
    controller.pause().stop().destroy()
  }
}
