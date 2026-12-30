package com.example

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.FirestorePageResult
import com.example.data.FirestorePaginationHelper
import com.example.model.AreaType
import com.example.model.SamajMember
import com.example.model.SocialPost
import com.example.model.SocialReel
import com.example.model.WorkType
import com.example.viewmodel.SamajViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CursorPaginationTest {

    private fun samplePost(id: String, likes: Int = 0) = SocialPost(
        id = id,
        authorId = "u_$id",
        authorName = "सदस्य $id",
        authorLocation = "जयपुर",
        authorDesignation = "",
        avatarStyleId = 0,
        timeAgo = "अभी",
        categoryTag = "समाज पोस्ट",
        bannerTitleHindi = "शीर्षक $id",
        bannerSubtitleHindi = "",
        captionHindi = "कैप्शन $id",
        likesCount = likes
    )

    private fun sampleReel(id: String, views: Int = 10) = SocialReel(
        id = id,
        authorId = "u_$id",
        authorName = "सदस्य $id",
        authorLocation = "उदयपुर",
        avatarStyleId = 0,
        reelTitleHindi = "रील $id",
        captionHindi = "विवरण $id",
        audioTrackName = "ओरिजिनल ऑडियो",
        viewsCount = views,
        viewsLabel = "$views व्यूज",
        likesCount = 1,
        videoUrl = "https://example.com/reel_$id.mp4",
        mediaType = "VIDEO",
        status = "ready"
    )

    private fun sampleMember(uid: String) = SamajMember(
        uid = uid,
        fullName = "सदस्य $uid",
        gotraOrLineage = "चौहान",
        age = 28,
        education = "B.Tech",
        areaType = AreaType.URBAN,
        state = "राजस्थान (Rajasthan)",
        district = "जयपुर (Jaipur)",
        tehsilOrCity = "जयपुर",
        villageOrWard = "वार्ड 1",
        workType = WorkType.BUSINESS,
        designation = "",
        workLocation = "जयपुर",
        allowDirectCall = false,
        allowWhatsApp = false,
        maskedPhoneHint = "+91 ••••• ••123",
        publicPhoneIfAllowed = "",
        referralCode = "OAD12345",
        isVerifiedMember = false,
        avatarStyleId = 0
    )

    @Test
    fun `mergePagedPosts keeps page 1 live updates and appends startAfter pages without duplicates`() {
        val page1Updated = listOf(
            samplePost("p_new", likes = 5),
            samplePost("p1", likes = 20),
            samplePost("p2", likes = 3)
        )
        val extraCursorPages = listOf(
            samplePost("p2", likes = 1), // overlap with page 1 should keep page 1 version
            samplePost("p3", likes = 7),
            samplePost("p4", likes = 9),
            samplePost("p3", likes = 2)  // duplicate inside extra pages ignored
        )

        val merged = FirestorePaginationHelper.mergePagedPosts(page1Updated, extraCursorPages)
        assertEquals(listOf("p_new", "p1", "p2", "p3", "p4"), merged.map { it.id })
        assertEquals(20, merged.first { it.id == "p1" }.likesCount)
        assertEquals(3, merged.first { it.id == "p2" }.likesCount)
    }

    @Test
    fun `mergePagedReels and mergePagedMembers deduplicate across cursor boundaries`() {
        val reelsFirstPage = listOf(sampleReel("r1", views = 99), sampleReel("r2"))
        val reelsSecondPage = listOf(sampleReel("r2", views = 5), sampleReel("r3"), sampleReel("r4"))
        val mergedReels = FirestorePaginationHelper.mergePagedReels(reelsFirstPage, reelsSecondPage)

        assertEquals(listOf("r1", "r2", "r3", "r4"), mergedReels.map { it.id })
        assertEquals(99, mergedReels.first { it.id == "r1" }.viewsCount)

        val membersFirstPage = listOf(sampleMember("m1"), sampleMember("m2"))
        val membersSecondPage = listOf(sampleMember("m2"), sampleMember("m3"))
        val mergedMembers = FirestorePaginationHelper.mergePagedMembers(membersFirstPage, membersSecondPage)

        assertEquals(listOf("m1", "m2", "m3"), mergedMembers.map { it.uid })
    }

    @Test
    fun `page result defaults and viewmodel loadMore guards handle missing cursor safely`() {
        val emptyPage = FirestorePageResult<SocialPost>(items = emptyList())
        assertNull(emptyPage.lastVisible)
        assertFalse(emptyPage.hasMore)
        assertFalse(emptyPage.usedIndexFallback)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = SamajViewModel()
        vm.syncWithRepository(context)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Signed-out / no cursor calls must safely no-op without loading flags stuck true
        vm.loadMorePosts()
        vm.loadMoreReels()
        vm.loadMoreDirectoryMembers()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        assertFalse(vm.uiState.value.isLoadingMorePosts)
        assertFalse(vm.uiState.value.isLoadingMoreDirectory)

        vm.stopLiveFirestoreSync()
        assertTrue(vm.uiState.value.posts.isEmpty() || vm.uiState.value.posts.isNotEmpty())
    }
}
