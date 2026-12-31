package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import com.iqra.deenlipi.ui.theme.arabicTextStyle

private data class NooraniLetter(val ar: String, val nameBn: String, val makhrajBn: String)
private data class NooraniRule(val titleBn: String, val sampleAr: String, val descBn: String)

private val NOORANI_LETTERS = listOf(
    NooraniLetter("ا", "আলিফ", "মুখের খালি জায়গা"),
    NooraniLetter("ب", "বা", "দুই ঠোঁটের ভেজা অংশ"),
    NooraniLetter("ت", "তা", "জিহ্বার আগা ও উপরের দাঁতের গোড়া"),
    NooraniLetter("ث", "সা", "জিহ্বার আগা ও উপরের দাঁতের কিনারা"),
    NooraniLetter("ج", "জীম", "জিহ্বার মধ্যভাগ ও উপরের তালু"),
    NooraniLetter("ح", "হা", "কণ্ঠনালীর মধ্যভাগ"),
    NooraniLetter("خ", "খা", "কণ্ঠনালীর উপরের অংশ"),
    NooraniLetter("د", "দাল", "জিহ্বার আগা ও উপরের দাঁতের গোড়া"),
    NooraniLetter("ذ", "যাল", "জিহ্বার আগা ও উপরের দাঁতের কিনারা"),
    NooraniLetter("ر", "রা", "জিহ্বার আগা ও উপরের মাড়ি"),
    NooraniLetter("ز", "যা", "জিহ্বার আগা ও নিচের দাঁতের ভেতর"),
    NooraniLetter("س", "সীন", "জিহ্বার আগা ও নিচের দাঁতের ভেতর"),
    NooraniLetter("ش", "শীন", "জিহ্বার মধ্যভাগ ও উপরের তালু"),
    NooraniLetter("ص", "সাদ", "জিহ্বার আগা (মোটা আওয়াজ)"),
    NooraniLetter("ض", "দাদ", "জিহ্বার কিনারা ও উপরের মাড়ির দাঁত"),
    NooraniLetter("ط", "ত্বা", "জিহ্বার আগা ও উপরের দাঁতের গোড়া (মোটা)"),
    NooraniLetter("ظ", "যোয়া", "জিহ্বার আগা ও উপরের দাঁতের কিনারা (মোটা)"),
    NooraniLetter("ع", "আইন", "কণ্ঠনালীর মধ্যভাগ"),
    NooraniLetter("غ", "গাইন", "কণ্ঠনালীর উপরের অংশ"),
    NooraniLetter("ف", "ফা", "নিচের ঠোঁটের পেট ও উপরের দাঁতের আগা"),
    NooraniLetter("ق", "ক্বাফ", "জিহ্বার গোড়া ও উপরের নরম তালু"),
    NooraniLetter("ك", "কাফ", "জিহ্বার গোড়ার একটু সামনে"),
    NooraniLetter("ل", "লাম", "জিহ্বার আগার কিনারা ও উপরের মাড়ি"),
    NooraniLetter("م", "মীম", "দুই ঠোঁটের শুকনো অংশ"),
    NooraniLetter("ن", "নূন", "জিহ্বার আগা ও উপরের দাঁতের মাড়ি"),
    NooraniLetter("و", "ওয়াও", "দুই ঠোঁট গোল করে"),
    NooraniLetter("ه", "হা", "কণ্ঠনালীর নিচের অংশ"),
    NooraniLetter("ء", "হামযাহ", "কণ্ঠনালীর নিচের অংশ"),
    NooraniLetter("ي", "ইয়া", "জিহ্বার মধ্যভাগ ও উপরের তালু")
)

private val NOORANI_RULES = listOf(
    NooraniRule("১. হরকত (যবর, যের, পেশ)", "بَ  بِ  بُ", "এক যবর (আ-কার), এক যের (ই-কার) এবং এক পেশ (উ-কার)-কে হরকত বলে। হরকতের উচ্চারণ তাড়াতাড়ি করতে হয় (টেনে নয়)।"),
    NooraniRule("২. তানভীন (দুই যবর, দুই যের, দুই পেশ)", "بًا  بٍ  بٌ", "দুই যবর, দুই যের, দুই পেশকে তানভীন বলে। এর উচ্চারণে শেষে নূন সাকিনের আওয়াজ আসে।"),
    NooraniRule("৩. জযম / সুকূন ও কলকলাহ", "قَطْبُ جَدٍّ ◄ أَبْ  أَجْ  أَدْ", "জযমযুক্ত হরফ পূর্বের হরকতের সাথে মিলিয়ে পড়তে হয়। ক্বফ, ত্বা, বা, জীম, দাল—এই ৫ হরফে জযম হলে প্রতিধ্বনি (কলকলাহ) হয়।"),
    NooraniRule("৪. তাশদীদ (দ্বিত্ব উচ্চারণ)", "إِنَّ  رَبِّ  ثُمَّ", "তাশদীদযুক্ত হরফ দুইবার উচ্চারিত হয়—প্রথমবার পূর্বের হরফের সাথে, দ্বিতীয়বার নিজের হরকতের সাথে। নূন ও মীমে তাশদীদ হলে ওয়াজিব গুন্নাহ হয়।"),
    NooraniRule("৫. মদ্দ (টেনে পড়া)", "قَالَ  قِيلَ  يَقُولُ", "যবরের পর খালি আলিফ, যেরের পর জযমযুক্ত ইয়া এবং পেশের পর জযমযুক্ত ওয়াও হলে ১ আলিফ পরিমাণ টেনে পড়তে হয় (মদ্দে আসলী)।"),
    NooraniRule("৬. ওয়াকফ (থামার প্রধান চিহ্ন)", "مـ (লাযিম) • ط (মুতলাক) • ج (জায়িয) • لا (থামবেন না)", "কুরআন তিলাওয়াতে আয়াতের অর্থ অক্ষুণ্ণ রাখতে ওয়াকফ চিহ্ন মেনে থামা জরুরি।")
)

/**
 * Dedicated Offline Noorani Quran & Noorani Qaida Experience (Phase 4).
 * Works 100% offline immediately without forcing the user to upload any PDF.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NooraniQuranScreen(
    onOpenSurahInNooraniStyle: (surahNumber: Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val surahs = remember { QuranService.getSurahsMeta(context) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Noorani Qaida, 1=Noorani Surah List

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("noorani_quran_screen")
    ) {
        TopAppBar(
            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            title = {
                Column {
                    Text("নূরানী কুরআন ও কায়দা", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "১০০% অফলাইন • এমদাদিয়া হাফেজী ইন্দো-পাক লিপি",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("noorani_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("noorani_tab_qaida"),
                text = { Text("নূরানী কায়দা (হরফ ও তাজবীদ)", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("noorani_tab_surahs"),
                text = { Text("নূরানী কুরআন (১১৪ সূরা)", fontWeight = FontWeight.Bold) }
            )
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "১. আরবি ২৯টি হরফ ও মাখরাজ (নূরানী পদ্ধতি)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    item {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NOORANI_LETTERS.forEach { letter ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.width(106.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = letter.ar,
                                            style = arabicTextStyle(fontSize = 26.sp, styleId = QuranArabicScriptStyle.INDOPAK.id, lineHeightMultiplier = 1.6f),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(letter.nameBn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = letter.makhrajBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "২. হরকত, তানভীন, তাশদীদ, মদ্দ ও ওয়াকফ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    items(NOORANI_RULES) { rule ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(rule.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = rule.sampleAr,
                                        style = arabicTextStyle(fontSize = 24.sp, styleId = QuranArabicScriptStyle.INDOPAK.id),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Text(rule.descBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(surahs, key = { it.number }) { surah ->
                        Card(
                            onClick = { onOpenSurahInNooraniStyle(surah.number) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("noorani_surah_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${BengaliFormat.number(surah.number)}. সূরা ${surah.nameBn}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${surah.meaningBn} • ${surah.revelationTypeBn} • ${BengaliFormat.number(surah.totalAyahs)} আয়াত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = surah.nameAr,
                                    style = arabicTextStyle(fontSize = 22.sp, styleId = QuranArabicScriptStyle.INDOPAK.id),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
