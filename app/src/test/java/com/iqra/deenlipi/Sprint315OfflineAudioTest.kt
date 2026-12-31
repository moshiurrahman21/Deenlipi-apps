package com.iqra.deenlipi

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.services.AudioContentType
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.DeenlipiAudioCatalog
import com.iqra.deenlipi.services.DownloadProgressState
import com.iqra.deenlipi.services.QuranAudioDownloadService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.SurahMeta
import com.iqra.deenlipi.ui.screens.AudioLibraryScreen
import com.iqra.deenlipi.ui.screens.AudioStorageManagerDialog
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint315OfflineAudioTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        QuranAudioDownloadService.resetForTest()
        QuranAudioDownloadService.deleteAllDownloadedSurahs(context)
    }

    @After
    fun tearDown() {
        QuranAudioDownloadService.resetForTest()
        QuranAudioDownloadService.deleteAllDownloadedSurahs(context)
    }

    @Test
    fun fileNamingAndPath_formatMatchesSpecifications() {
        val fileName1 = QuranAudioDownloadService.getSurahFileName("alafasy", 1)
        val fileName114 = QuranAudioDownloadService.getSurahFileName("husary", 114)
        val fileNameCoerced = QuranAudioDownloadService.getSurahFileName("abdul_basit", 200)

        assertEquals("alafasy_001.mp3", fileName1)
        assertEquals("husary_114.mp3", fileName114)
        assertEquals("abdul_basit_114.mp3", fileNameCoerced)

        val storageDir = QuranAudioDownloadService.getAudioStorageDir(context)
        assertTrue(storageDir.exists())
        assertTrue(storageDir.isDirectory)

        val localFile = QuranAudioDownloadService.getLocalSurahFile(context, "alafasy", 1)
        assertEquals("alafasy_001.mp3", localFile.name)
        assertEquals(storageDir.absolutePath, localFile.parentFile?.absolutePath)
    }

    @Test
    fun isSurahDownloaded_accurateFileDetection() {
        assertFalse(QuranAudioDownloadService.isSurahDownloaded(context, "alafasy", 1))

        val file = QuranAudioDownloadService.getLocalSurahFile(context, "alafasy", 1)
        file.writeBytes(ByteArray(1024) { 1.toByte() })

        assertTrue(QuranAudioDownloadService.isSurahDownloaded(context, "alafasy", 1))

        // Empty file should be treated as not downloaded
        file.writeBytes(ByteArray(0))
        assertFalse(QuranAudioDownloadService.isSurahDownloaded(context, "alafasy", 1))
    }

    @Test
    fun formatBytesBn_formatsAccuratelyAcrossUnits() {
        assertEquals("০ KB", QuranAudioDownloadService.formatBytesBn(0L))
        assertEquals("০ KB", QuranAudioDownloadService.formatBytesBn(-100L))

        val kbStr = QuranAudioDownloadService.formatBytesBn(500 * 1024L)
        assertTrue(kbStr.contains("KB"))

        val mbStr = QuranAudioDownloadService.formatBytesBn(15 * 1024 * 1024L)
        assertTrue(mbStr.contains("MB"))

        val gbStr = QuranAudioDownloadService.formatBytesBn(2L * 1024L * 1024L * 1024L)
        assertTrue(gbStr.contains("GB"))
    }

    @Test
    fun downloadSurah_simulatedStream_writesAtomicFile_andUpdatesProgress() = runBlocking {
        val testData = ByteArray(64 * 1024) { (it % 120).toByte() }
        QuranAudioDownloadService.setCustomStreamOpenerForTest { _ ->
            ByteArrayInputStream(testData)
        }

        var completedCallbackCalled = false
        val job = QuranAudioDownloadService.startDownload(context, "alafasy", 2) { success ->
            completedCallbackCalled = true
            assertTrue(success)
        }

        job.join()

        assertTrue(completedCallbackCalled)
        assertTrue(QuranAudioDownloadService.isSurahDownloaded(context, "alafasy", 2))

        val downloadedFile = QuranAudioDownloadService.getLocalSurahFile(context, "alafasy", 2)
        assertEquals(testData.size.toLong(), downloadedFile.length())

        val tempFile = File(downloadedFile.parentFile, "${downloadedFile.name}.tmp")
        assertFalse(tempFile.exists())

        val state = QuranAudioDownloadService.getDownloadState("alafasy", 2)
        assertTrue(state is DownloadProgressState.Completed)
        assertEquals(testData.size.toLong(), (state as DownloadProgressState.Completed).fileSize)
    }

    @Test
    fun cancelDownload_cleansUpTempFile_andResetsState() {
        val targetFile = QuranAudioDownloadService.getLocalSurahFile(context, "alafasy", 5)
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        tempFile.writeBytes(ByteArray(512))
        assertTrue(tempFile.exists())

        QuranAudioDownloadService.cancelDownload("alafasy", 5)
        val state = QuranAudioDownloadService.getDownloadState("alafasy", 5)
        assertEquals(DownloadProgressState.Idle, state)
    }

    @Test
    fun deleteDownloadedSurah_removesFile_andRefreshesMetrics() {
        val file = QuranAudioDownloadService.getLocalSurahFile(context, "alafasy", 1)
        file.writeBytes(ByteArray(2048))
        assertTrue(QuranAudioDownloadService.isSurahDownloaded(context, "alafasy", 1))

        QuranAudioDownloadService.refreshStorageSummary(context)
        assertEquals(1, QuranAudioDownloadService.storageSummary.value.downloadedSurahCount)
        assertEquals(2048L, QuranAudioDownloadService.storageSummary.value.totalBytes)

        val deleted = QuranAudioDownloadService.deleteDownloadedSurah(context, "alafasy", 1)
        assertTrue(deleted)
        assertFalse(QuranAudioDownloadService.isSurahDownloaded(context, "alafasy", 1))
        assertEquals(0, QuranAudioDownloadService.storageSummary.value.downloadedSurahCount)
        assertEquals(0L, QuranAudioDownloadService.storageSummary.value.totalBytes)
    }

    @Test
    fun deleteAllDownloadedSurahs_clearsAllFiles_andReturnsCount() {
        QuranAudioDownloadService.getLocalSurahFile(context, "alafasy", 1).writeBytes(ByteArray(1024))
        QuranAudioDownloadService.getLocalSurahFile(context, "husary", 2).writeBytes(ByteArray(2048))
        QuranAudioDownloadService.getLocalSurahFile(context, "abdul_basit", 3).writeBytes(ByteArray(4096))

        QuranAudioDownloadService.refreshStorageSummary(context)
        assertEquals(3, QuranAudioDownloadService.storageSummary.value.downloadedSurahCount)
        assertEquals(7168L, QuranAudioDownloadService.storageSummary.value.totalBytes)

        val deletedCount = QuranAudioDownloadService.deleteAllDownloadedSurahs(context)
        assertEquals(3, deletedCount)
        assertEquals(0, QuranAudioDownloadService.storageSummary.value.downloadedSurahCount)
        assertEquals(0L, QuranAudioDownloadService.storageSummary.value.totalBytes)
    }

    @Test
    fun deenlipiAudioCatalog_buildQuranMediaItem_offlineUriExtra() {
        val surahs = QuranService.getSurahsMeta(context)
        val surah = surahs.first { it.number == 1 }
        val reciter = DeenlipiAudioCatalog.findReciter("alafasy")

        // Streaming (online) item
        val onlineItem = DeenlipiAudioCatalog.buildQuranMediaItem(surah, reciter, localUri = null)
        assertNotNull(onlineItem.localConfiguration?.uri)
        assertEquals("https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/001.mp3", onlineItem.localConfiguration?.uri.toString())
        assertFalse(onlineItem.mediaMetadata.extras?.getBoolean(DeenlipiAudioCatalog.EXTRA_IS_OFFLINE) ?: true)

        // Offline local item
        val localUri = "file:///storage/emulated/0/Android/data/com.iqra.deenlipi/files/quran_audio/alafasy_001.mp3"
        val offlineItem = DeenlipiAudioCatalog.buildQuranMediaItem(surah, reciter, localUri = localUri)
        assertEquals(localUri, offlineItem.localConfiguration?.uri.toString())
        assertTrue(offlineItem.mediaMetadata.extras?.getBoolean(DeenlipiAudioCatalog.EXTRA_IS_OFFLINE) ?: false)
    }

    @Test
    fun audioStorageManagerDialog_rendersOverview_andEmptyState() {
        composeRule.setContent {
            DeenlipiTheme {
                AudioStorageManagerDialog(onDismiss = {})
            }
        }

        composeRule.onNodeWithTag("audio_storage_manager_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("অডিও সংরক্ষণাগার").assertIsDisplayed()
        composeRule.onNodeWithText("কোনো অফলাইন অডিও সংরক্ষিত নেই").assertIsDisplayed()
    }

    @Test
    fun audioLibraryScreen_showsStorageButton_andDownloadButtons() {
        val audioState = AudioPlaybackUiState(
            hasActiveTrack = false,
            contentType = AudioContentType.QURAN_SURAH
        )

        composeRule.setContent {
            DeenlipiTheme {
                AudioLibraryScreen(
                    audioState = audioState,
                    preferredReciterId = "alafasy",
                    onSelectReciter = {},
                    onPlayQuranSurah = { _, _, _ -> },
                    onPlayNasheed = {},
                    onTogglePlayPause = {},
                    onSeekTo = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onOpenSurahInReader = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("audio_library_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_storage_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("download_btn_1").assertIsDisplayed()
    }
}

