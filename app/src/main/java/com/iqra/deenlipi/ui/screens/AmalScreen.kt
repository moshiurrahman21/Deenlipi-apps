package com.iqra.deenlipi.ui.screens

import androidx.compose.runtime.Composable
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.services.MasnunDuaItem
import com.iqra.deenlipi.state.DeenlipiUiState

/**
 * Clean Worship ("ইবাদত") Screen hosting exclusively the 4 active worship modules:
 * 0 = ওয়াক্ত ট্র্যাকার, 1 = নামাজের আমল, 2 = সকাল-সন্ধ্যা, 3 = মাসনূন দোয়া
 * (History/Analytics and Time/Calculation Settings sit cleanly in top-right header icons.)
 */
@Composable
fun AmalScreen(
    state: DeenlipiUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    favoriteDuaIds: Set<String> = emptySet(),
    initialAdhkarPeriod: String = "MORNING",
    onRecordPrayer: (date: String, prayerKey: String, status: String, isJamaat: Boolean, note: String) -> Unit,
    onClearPrayerRecord: (date: String, prayerKey: String) -> Unit,
    onToggleSunnah: (date: String, sunnahKey: String, completed: Boolean) -> Unit,
    onToggleAfterPrayerAmal: (date: String, prayerKey: String, amalId: String, completed: Boolean) -> Unit = { _, _, _, _ -> },
    onToggleMorningEveningAdhkar: (date: String, period: String, adhkarId: String, completed: Boolean) -> Unit = { _, _, _, _ -> },
    onToggleFavoriteDua: (String) -> Unit = {},
    onAddDuaToAmal: (dua: MasnunDuaItem, dailyTarget: Int, updateIfExists: Boolean) -> Unit = { _, _, _ -> },
    onSelectDistrict: (String) -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onShowToast: (String) -> Unit,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {},
    onImmersiveSubpageChange: (Boolean) -> Unit = {}
) {
    PrayerTrackerScreen(
        state = state,
        selectedSubTab = selectedSubTab,
        onSelectSubTab = onSelectSubTab,
        favoriteDuaIds = favoriteDuaIds,
        initialAdhkarPeriod = initialAdhkarPeriod,
        onRecordPrayer = onRecordPrayer,
        onClearPrayerRecord = onClearPrayerRecord,
        onToggleSunnah = onToggleSunnah,
        onToggleAfterPrayerAmal = onToggleAfterPrayerAmal,
        onToggleMorningEveningAdhkar = onToggleMorningEveningAdhkar,
        onToggleFavoriteDua = onToggleFavoriteDua,
        onAddDuaToAmal = onAddDuaToAmal,
        onSelectDistrict = onSelectDistrict,
        onUpdateSettings = onUpdateSettings,
        onShowToast = onShowToast,
        hasSampleData = hasSampleData,
        sampleRecordCount = sampleRecordCount,
        onLoadSampleData = onLoadSampleData,
        onClearSampleData = onClearSampleData,
        onImmersiveSubpageChange = onImmersiveSubpageChange
    )
}
