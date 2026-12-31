package com.iqra.deenlipi.services

import android.app.WallpaperManager
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.LruCache
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.iqra.deenlipi.R
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

enum class WallpaperCategory(val id: String, val labelBn: String) {
    ALL("all", "সব"),
    CINEMATIC("cinematic", "সিনেম্যাটিক"),
    DHIKR("dhikr", "জিকির ও ইস্তিগফার"),
    SABR("sabr", "সবর ও তাওয়াক্কুল"),
    DUA("dua", "দোয়া ও প্রশান্তি"),
    FAJR("fajr", "ফজর ও সালাত"),
    JUMMAH("jummah", "জুমআহ ও কুরআন")
}

enum class WallpaperPalette(
    val id: String,
    val labelBn: String,
    val bgTop: Int,
    val bgMid: Int,
    val bgBottom: Int,
    val glowColor: Int,
    val primaryText: Int,
    val secondaryText: Int,
    val accentColor: Int,
    val isDark: Boolean
) {
    AMOLED_GOLD(
        id = "amoled_gold",
        labelBn = "AMOLED গোল্ড",
        bgTop = Color.parseColor("#000000"),
        bgMid = Color.parseColor("#000000"),
        bgBottom = Color.parseColor("#000000"),
        glowColor = Color.parseColor("#063327"),
        primaryText = Color.parseColor("#E8C468"),
        secondaryText = Color.parseColor("#EFE7D4"),
        accentColor = Color.parseColor("#C9A24D"),
        isDark = true
    ),
    SAGE_MINIMAL(
        id = "sage_minimal",
        labelBn = "সেজ গ্রিন",
        bgTop = Color.parseColor("#E3EBE2"),
        bgMid = Color.parseColor("#D4E1D2"),
        bgBottom = Color.parseColor("#C5D6C3"),
        glowColor = Color.parseColor("#F5F9F4"),
        primaryText = Color.parseColor("#183A2B"),
        secondaryText = Color.parseColor("#2B4D3D"),
        accentColor = Color.parseColor("#8D6E2D"),
        isDark = false
    ),
    WARM_BEIGE(
        id = "warm_beige",
        labelBn = "ওয়ার্ম বেজ",
        bgTop = Color.parseColor("#FAF4EA"),
        bgMid = Color.parseColor("#F1E6D4"),
        bgBottom = Color.parseColor("#E6D6BE"),
        glowColor = Color.parseColor("#FFFDF9"),
        primaryText = Color.parseColor("#23392E"),
        secondaryText = Color.parseColor("#473A2B"),
        accentColor = Color.parseColor("#A57B2E"),
        isDark = false
    ),
    ROYAL_EMERALD(
        id = "royal_emerald",
        labelBn = "রয়্যাল এমারাল্ড",
        bgTop = Color.parseColor("#041F18"),
        bgMid = Color.parseColor("#0A3B2E"),
        bgBottom = Color.parseColor("#05231B"),
        glowColor = Color.parseColor("#135C48"),
        primaryText = Color.parseColor("#F0CE78"),
        secondaryText = Color.parseColor("#F5F1E6"),
        accentColor = Color.parseColor("#D4AF56"),
        isDark = true
    ),
    MIDNIGHT_SKY(
        id = "midnight_sky",
        labelBn = "মিডনাইট আকাশ",
        bgTop = Color.parseColor("#060E1F"),
        bgMid = Color.parseColor("#0E2142"),
        bgBottom = Color.parseColor("#162F59"),
        glowColor = Color.parseColor("#1E3E73"),
        primaryText = Color.parseColor("#F3D894"),
        secondaryText = Color.parseColor("#EEF3FA"),
        accentColor = Color.parseColor("#D9BC73"),
        isDark = true
    ),
    FAJR_DAWN(
        id = "fajr_dawn",
        labelBn = "ফজরের ভোর",
        bgTop = Color.parseColor("#131024"),
        bgMid = Color.parseColor("#35223B"),
        bgBottom = Color.parseColor("#9C6345"),
        glowColor = Color.parseColor("#D99459"),
        primaryText = Color.parseColor("#FFF2D6"),
        secondaryText = Color.parseColor("#FDECD2"),
        accentColor = Color.parseColor("#F4CA7B"),
        isDark = true
    ),
    ROSE_SAND(
        id = "rose_sand",
        labelBn = "রোজি প্যাস্টেল",
        bgTop = Color.parseColor("#F7ECE8"),
        bgMid = Color.parseColor("#EEDBD5"),
        bgBottom = Color.parseColor("#E3C9C0"),
        glowColor = Color.parseColor("#FFF8F6"),
        primaryText = Color.parseColor("#3A2128"),
        secondaryText = Color.parseColor("#57353D"),
        accentColor = Color.parseColor("#9E645C"),
        isDark = false
    ),
    OCEAN_TEAL(
        id = "ocean_teal",
        labelBn = "ওশান টিল",
        bgTop = Color.parseColor("#051E26"),
        bgMid = Color.parseColor("#0C3A47"),
        bgBottom = Color.parseColor("#145261"),
        glowColor = Color.parseColor("#1E6B7D"),
        primaryText = Color.parseColor("#EED286"),
        secondaryText = Color.parseColor("#EDF7F9"),
        accentColor = Color.parseColor("#CFAF5F"),
        isDark = true
    )
}

enum class WallpaperLayoutStyle(val id: String, val labelBn: String) {
    CALLIGRAPHY_HALO("halo", "ক্যালিগ্রাফি ফ্রেম"),
    MIHRAB_ARCH("mihrab", "মেহরাব আর্চ"),
    MOSQUE_HORIZON("mosque", "মসজিদ দিগন্ত"),
    MINIMAL_EDITORIAL("editorial", "মিনিমাল কোট"),
    STARRY_CRESCENT("starry", "তারার আকাশ"),
    ISLAMIC_MANDALA("mandala", "ইসলামিক মণ্ডলা"),
    GLASS_CARD("glass", "গ্লাস কার্ড")
}

enum class WallpaperApplyTarget(val labelBn: String) {
    HOME_SCREEN("হোম স্ক্রিন"),
    LOCK_SCREEN("লক স্ক্রিন"),
    BOTH("হোম ও লক উভয় স্ক্রিন")
}

data class IslamicWallpaperItem(
    val id: String,
    val category: WallpaperCategory,
    val arabicText: String,
    val banglaHeadline: String,
    val banglaSubtitle: String,
    val referenceBn: String,
    val defaultPalette: WallpaperPalette,
    val defaultLayout: WallpaperLayoutStyle,
    val assetPath: String? = null,
    val remoteImageUrl: String? = null
) {
    val isCinematicPhoto: Boolean get() = !assetPath.isNullOrBlank() || !remoteImageUrl.isNullOrBlank()
    val isCloudWallpaper: Boolean get() = !remoteImageUrl.isNullOrBlank()
}

object IslamicWallpaperService {

    val CATALOG: List<IslamicWallpaperItem> = listOf(
        // 0. Featured Viral Cinematic Photo-Typography Pack (100% Original, Offline Assets)
        IslamicWallpaperItem(
            id = "wp_cine_tawbah",
            category = WallpaperCategory.SABR,
            arabicText = "",
            banglaHeadline = "তুমি তো তওবা করেছিলে",
            banglaSubtitle = "রবের কাছে ফিরে এসো, তিনি পরম ক্ষমাশীল",
            referenceBn = "সিনেম্যাটিক · তওবা",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cine_tawbah.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_sabr",
            category = WallpaperCategory.SABR,
            arabicText = "",
            banglaHeadline = "সবর করো, আল্লাহ সবকিছু দেখছেন",
            banglaSubtitle = "কষ্টের পরেই রয়েছে সুন্দর স্বস্তি",
            referenceBn = "সিনেম্যাটিক · সবর",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cine_sabr.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_gunah",
            category = WallpaperCategory.SABR,
            arabicText = "",
            banglaHeadline = "কীভাবে আমি গুনাহ করি?",
            banglaSubtitle = "আমি তো আল্লাহর দৃষ্টির বাইরে নই!",
            referenceBn = "সিনেম্যাটিক · তাকওয়া",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cine_gunah.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_fajr",
            category = WallpaperCategory.FAJR,
            arabicText = "",
            banglaHeadline = "ঘুম থেকে নামাজ উত্তম",
            banglaSubtitle = "ফজরের নূরে শুরু হোক তোমার সুন্দর দিন",
            referenceBn = "সিনেম্যাটিক · ফজর",
            defaultPalette = WallpaperPalette.FAJR_DAWN,
            defaultLayout = WallpaperLayoutStyle.MOSQUE_HORIZON,
            assetPath = "wallpapers/wp_cine_fajr.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_dua",
            category = WallpaperCategory.DUA,
            arabicText = "",
            banglaHeadline = "ভাগ্য বদলাতে পারে কেবল দোয়া",
            banglaSubtitle = "আল্লাহর কাছে চাইতে কখনো ক্লান্ত হয়ো না",
            referenceBn = "সিনেম্যাটিক · দোয়া",
            defaultPalette = WallpaperPalette.MIDNIGHT_SKY,
            defaultLayout = WallpaperLayoutStyle.STARRY_CRESCENT,
            assetPath = "wallpapers/wp_cine_dua.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_tawakkul",
            category = WallpaperCategory.SABR,
            arabicText = "",
            banglaHeadline = "নিরাশ হয়ো না, আল্লাহ আমাদের সাথেই আছেন",
            banglaSubtitle = "সকল দুশ্চিন্তা ছেড়ে তাঁর ওপর ভরসা রাখো",
            referenceBn = "সিনেম্যাটিক · তাওয়াক্কুল",
            defaultPalette = WallpaperPalette.OCEAN_TEAL,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cine_tawakkul.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_dhikr_sage",
            category = WallpaperCategory.DHIKR,
            arabicText = "",
            banglaHeadline = "আল্লাহর জিকিরেই অন্তর প্রশান্ত হয়",
            banglaSubtitle = "সূরা আর-রা‘দ · আয়াত ২৮",
            referenceBn = "সিনেম্যাটিক · জিকির",
            defaultPalette = WallpaperPalette.SAGE_MINIMAL,
            defaultLayout = WallpaperLayoutStyle.MINIMAL_EDITORIAL,
            assetPath = "wallpapers/wp_cine_dhikr_sage.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_jummah",
            category = WallpaperCategory.JUMMAH,
            arabicText = "",
            banglaHeadline = "জুমআহ মোবারক",
            banglaSubtitle = "বেশি বেশি দরুদ ও সূরা কাহাফ পাঠ করুন",
            referenceBn = "সিনেম্যাটিক · জুমআহ",
            defaultPalette = WallpaperPalette.ROYAL_EMERALD,
            defaultLayout = WallpaperLayoutStyle.MIHRAB_ARCH,
            assetPath = "wallpapers/wp_cine_jummah.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_musafir",
            category = WallpaperCategory.SABR,
            arabicText = "",
            banglaHeadline = "দুনিয়া মাত্র কয়েক দিনের মুসাফিরখানা",
            banglaSubtitle = "আখিরাতের পাথেয় গুছিয়ে নাও",
            referenceBn = "সিনেম্যাটিক · আখিরাত",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cine_musafir.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_alhamdulillah",
            category = WallpaperCategory.DHIKR,
            arabicText = "",
            banglaHeadline = "সকল অবস্থায় আলহামদুলিল্লাহ",
            banglaSubtitle = "শোকরগুজার অন্তরই সবচেয়ে সুখী",
            referenceBn = "সিনেম্যাটিক · শোকর",
            defaultPalette = WallpaperPalette.WARM_BEIGE,
            defaultLayout = WallpaperLayoutStyle.MINIMAL_EDITORIAL,
            assetPath = "wallpapers/wp_cine_alhamdulillah.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cine_astaghfirullah",
            category = WallpaperCategory.DHIKR,
            arabicText = "أَسْتَغْفِرُ اللَّهَ",
            banglaHeadline = "আস্তাগফিরুল্লাহ",
            banglaSubtitle = "নিশ্চয়ই আল্লাহ পরম ক্ষমাশীল ও দয়ালু",
            referenceBn = "সিনেম্যাটিক · ইস্তিগফার",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cine_astaghfirullah.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_12_allah_sees_me",
            category = WallpaperCategory.CINEMATIC,
            arabicText = "أَلَمْ يَعْلَم بِأَنَّ اللَّهَ يَرَىٰ",
            banglaHeadline = "আল্লাহ আমাকে দেখছেন",
            banglaSubtitle = "সূরা আল-আলাক · ৯৬:১৪",
            referenceBn = "সিনেম্যাটিক · তাকওয়া",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_12_allah_sees_me.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_01_ease_hardship",
            category = WallpaperCategory.SABR,
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            banglaHeadline = "নিশ্চয়ই কষ্টের সাথেই স্বস্তি রয়েছে",
            banglaSubtitle = "সূরা আল-ইনশিরাহ · ৯৪:৬",
            referenceBn = "সিনেম্যাটিক · সবর",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_01_ease_hardship.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_02_hasbunallah",
            category = WallpaperCategory.SABR,
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            banglaHeadline = "আমাদের জন্য আল্লাহই যথেষ্ট",
            banglaSubtitle = "তিনিই উত্তম কর্মবিধায়ক",
            referenceBn = "সিনেম্যাটিক · তাওয়াক্কুল",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_02_hasbunallah.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_03_sabr_arches",
            category = WallpaperCategory.SABR,
            arabicText = "وَاصْبِرْ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            banglaHeadline = "ধৈর্য ধরুন — আল্লাহ ধৈর্যশীলদের সাথে আছেন",
            banglaSubtitle = "সূরা আল-আনফাল · ৮:৪৬",
            referenceBn = "সিনেম্যাটিক · ধৈর্য",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_03_sabr_arches.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_04_dhikr_lantern",
            category = WallpaperCategory.DHIKR,
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            banglaHeadline = "আল্লাহর স্মরণেই অন্তর প্রশান্তি লাভ করে",
            banglaSubtitle = "সূরা আর-রাদ · ১৩:২৮",
            referenceBn = "সিনেম্যাটিক · জিকির",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_04_dhikr_lantern.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_05_quran_light",
            category = WallpaperCategory.JUMMAH,
            arabicText = "إِنَّ هَٰذَا الْقُرْآنَ يَهْدِي",
            banglaHeadline = "কুরআন হলো হৃদয়ের আলো ও হেদায়েতের পথ",
            banglaSubtitle = "সূরা আল-ইসরা · ১৭:৯",
            referenceBn = "সিনেম্যাটিক · কুরআন",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_05_quran_light.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_06_hope_maghrib",
            category = WallpaperCategory.DUA,
            arabicText = "لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ",
            banglaHeadline = "আল্লাহর রহমত থেকে কখনো নিরাশ হয়ো না",
            banglaSubtitle = "সূরা আয-যুমার · ৩৯:৫৩",
            referenceBn = "সিনেম্যাটিক · রহমত",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_06_hope_maghrib.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_07_favors_peaks",
            category = WallpaperCategory.DHIKR,
            arabicText = "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ",
            banglaHeadline = "তোমরা তোমাদের রবের কোন নেয়ামতকে অস্বীকার করবে?",
            banglaSubtitle = "সূরা আর-রাহমান",
            referenceBn = "সিনেম্যাটিক · শোকর",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_07_favors_peaks.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_08_dua_fajr",
            category = WallpaperCategory.DUA,
            arabicText = "ادْعُونِي أَسْتَجِبْ لَكُمْ",
            banglaHeadline = "আমাকে ডাকো — আমি তোমাদের দোয়া কবুল করব",
            banglaSubtitle = "সূরা গাফির · ৪০:৬০",
            referenceBn = "সিনেম্যাটিক · দোয়া",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_08_dua_fajr.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_09_allah_with_us",
            category = WallpaperCategory.FAJR,
            arabicText = "إِنَّ اللَّهَ مَعَنَا",
            banglaHeadline = "ভয় পেয়ো না — নিশ্চয়ই আল্লাহ আমাদের সাথে আছেন",
            banglaSubtitle = "সূরা আত-তাওবাহ · ৯:৪০",
            referenceBn = "সিনেম্যাটিক · ঈমান",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_09_allah_with_us.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_10_tasbih_candle",
            category = WallpaperCategory.DHIKR,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            banglaHeadline = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            banglaSubtitle = "সব পবিত্রতা ও প্রশংসা আল্লাহর",
            referenceBn = "সিনেম্যাটিক · তাসবিহ",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_10_tasbih_candle.jpg"
        ),
        IslamicWallpaperItem(
            id = "wp_cloud_11_straight_path",
            category = WallpaperCategory.DUA,
            arabicText = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            banglaHeadline = "হে আল্লাহ! আমাদের সরল-সঠিক পথ প্রদর্শন করুন",
            banglaSubtitle = "সূরা আল-ফাতিহা · ১:৬",
            referenceBn = "সিনেম্যাটিক · হেদায়েত",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            assetPath = "wallpapers/wp_cloud_11_straight_path.jpg"
        )
    )

    fun filterByCategory(
        category: WallpaperCategory,
        sourceItems: List<IslamicWallpaperItem> = CATALOG
    ): List<IslamicWallpaperItem> {
        return when (category) {
            WallpaperCategory.ALL, WallpaperCategory.CINEMATIC -> sourceItems
            else -> sourceItems.filter { it.category == category }
        }
    }

    /**
     * Dynamically fetches additional Cinematic Islamic Wallpapers published in Firebase Firestore
     * collection `islamic_wallpapers` (fields: titleBn, subtitleBn, referenceBn, categoryId, imageUrl, active).
     * Returns emptyList() safely when offline or when Firebase is unavailable.
     */
    suspend fun fetchCloudWallpapers(context: Context): List<IslamicWallpaperItem> {
        if (!MosqueCloudRepository.isFirebaseAvailable(context)) return emptyList()
        return runCatching {
            val snap = Firebase.firestore
                .collection("islamic_wallpapers")
                .whereEqualTo("active", true)
                .get()
                .await()
            val offlineIds = CATALOG.map { it.id }.toSet()
            snap.documents.mapNotNull { doc ->
                val url = doc.getString("imageUrl")?.trim().orEmpty()
                if (url.isBlank() || doc.id in offlineIds) return@mapNotNull null
                val catId = doc.getString("categoryId")?.trim().orEmpty()
                val category = WallpaperCategory.entries.firstOrNull { it.id.equals(catId, ignoreCase = true) }
                    ?: WallpaperCategory.CINEMATIC
                IslamicWallpaperItem(
                    id = doc.id,
                    category = category,
                    arabicText = doc.getString("arabicText").orEmpty(),
                    banglaHeadline = doc.getString("titleBn")?.ifBlank { "সিনেম্যাটিক ওয়ালপেপার" } ?: "সিনেম্যাটিক ওয়ালপেপার",
                    banglaSubtitle = doc.getString("subtitleBn").orEmpty(),
                    referenceBn = doc.getString("referenceBn")?.ifBlank { "ক্লাউড · সিনেম্যাটিক" } ?: "ক্লাউড · সিনেম্যাটিক",
                    defaultPalette = WallpaperPalette.AMOLED_GOLD,
                    defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
                    assetPath = null,
                    remoteImageUrl = url
                )
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Resolves crisp Full HD dimensions matching the current phone's exact screen aspect ratio
     * so wallpapers fit seamlessly across 16:9, 19.5:9, 20:9, and tall modern displays.
     */
    fun resolveTargetWallpaperSize(context: Context): Pair<Int, Int> {
        val dm = context.resources.displayMetrics
        val rawW = dm.widthPixels.coerceAtLeast(720)
        val rawH = dm.heightPixels.coerceAtLeast(1280)
        val portraitW = min(rawW, rawH)
        val portraitH = maxOf(rawW, rawH)
        val aspect = (portraitH.toFloat() / portraitW.toFloat()).coerceIn(1.6f, 2.35f)
        val targetW = 1080
        val targetH = (targetW * aspect).roundToInt().coerceIn(1920, 2520)
        return targetW to targetH
    }

    @Volatile
    private var cachedEmdadiaArabicTypeface: Typeface? = null
    @Volatile
    private var cachedBengaliBoldTypeface: Typeface? = null
    @Volatile
    private var cachedBengaliMediumTypeface: Typeface? = null

    /**
     * Strictly bounded 10 MB Bitmap LruCache for wallpaper thumbnails to satisfy
     * Google Play's P90 Bitmap Memory Optimization requirements on all devices.
     */
    private val thumbnailCache = object : LruCache<String, Bitmap>(10 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    fun clearThumbnailCache() {
        thumbnailCache.evictAll()
    }

    /**
     * Returns a memory-efficient RGB_565 thumbnail (50% less Bitmap RAM than ARGB_8888)
     * backed by our bounded 10 MB LruCache.
     */
    fun getOrRenderThumbnailBitmap(
        context: Context,
        item: IslamicWallpaperItem,
        palette: WallpaperPalette,
        layoutStyle: WallpaperLayoutStyle = item.defaultLayout,
        showArabic: Boolean = true
    ): Bitmap {
        val key = "${item.id}_${palette.id}_${layoutStyle.id}_$showArabic"
        thumbnailCache.get(key)?.takeIf { !it.isRecycled }?.let { return it }
        val rendered = renderWallpaperBitmap(
            item = item,
            palette = palette,
            layoutStyle = layoutStyle,
            width = 320,
            height = 568,
            includeWatermark = true,
            context = context,
            showArabic = showArabic,
            useLowMemoryConfig = true
        )
        thumbnailCache.put(key, rendered)
        return rendered
    }

    private fun loadAssetWallpaperBitmap(
        context: Context,
        assetPath: String,
        reqWidth: Int,
        reqHeight: Int,
        useLowMemoryConfig: Boolean = false
    ): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, opts) }
            var sample = 1
            if (opts.outWidth > 0 && opts.outHeight > 0) {
                while (opts.outWidth / (sample * 2) >= reqWidth && opts.outHeight / (sample * 2) >= reqHeight) {
                    sample *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = if (useLowMemoryConfig) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, decodeOpts) }
        }.getOrNull()
    }

    private fun loadRemoteWallpaperBitmap(
        context: Context,
        itemId: String,
        remoteUrl: String,
        reqWidth: Int,
        reqHeight: Int,
        useLowMemoryConfig: Boolean = false
    ): Bitmap? {
        return runCatching {
            val dir = File(context.filesDir, "cloud_wallpapers").apply { if (!exists()) mkdirs() }
            val safeId = itemId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "cloud_wp" }
            val cachedFile = File(dir, "$safeId.jpg")
            if (!cachedFile.exists() || cachedFile.length() < 1024L) {
                val conn = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                    instanceFollowRedirects = true
                }
                try {
                    if (conn.responseCode in 200..299) {
                        val tmp = File(dir, "$safeId.tmp")
                        conn.inputStream.use { input ->
                            FileOutputStream(tmp).use { output -> input.copyTo(output) }
                        }
                        if (tmp.length() > 1024L) {
                            tmp.renameTo(cachedFile)
                        } else {
                            tmp.delete()
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            }
            if (!cachedFile.exists()) return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(cachedFile.absolutePath, opts)
            var sample = 1
            if (opts.outWidth > 0 && opts.outHeight > 0) {
                while (opts.outWidth / (sample * 2) >= reqWidth && opts.outHeight / (sample * 2) >= reqHeight) {
                    sample *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = if (useLowMemoryConfig) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(cachedFile.absolutePath, decodeOpts)
        }.getOrNull()
    }

    private fun resolveArabicTypeface(context: Context?): Typeface {
        cachedEmdadiaArabicTypeface?.let { return it }
        val loaded = context?.let { ctx ->
            runCatching { ResourcesCompat.getFont(ctx, R.font.imdadia_hafezi_indopak) }.getOrNull()
                ?: runCatching { ResourcesCompat.getFont(ctx, R.font.amiri_quran) }.getOrNull()
        }
        if (loaded != null) {
            cachedEmdadiaArabicTypeface = loaded
            return loaded
        }
        return Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }

    private fun resolveBengaliBoldTypeface(context: Context?): Typeface {
        cachedBengaliBoldTypeface?.let { return it }
        val loaded = context?.let { ctx ->
            runCatching { ResourcesCompat.getFont(ctx, R.font.noto_sans_bengali_bold) }.getOrNull()
        }
        if (loaded != null) {
            cachedBengaliBoldTypeface = loaded
            return loaded
        }
        return Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }

    private fun resolveBengaliMediumTypeface(context: Context?): Typeface {
        cachedBengaliMediumTypeface?.let { return it }
        val loaded = context?.let { ctx ->
            runCatching { ResourcesCompat.getFont(ctx, R.font.noto_sans_bengali_medium) }.getOrNull()
        }
        if (loaded != null) {
            cachedBengaliMediumTypeface = loaded
            return loaded
        }
        return Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }

    /**
     * Renders a copyright-free, ultra-clean, responsive Islamic wallpaper Bitmap at requested dimensions.
     * Uses the authentic Emdadia Hafezi Indo-Pak Quran font when [context] is supplied and [showArabic] is true.
     */
    fun renderWallpaperBitmap(
        item: IslamicWallpaperItem,
        palette: WallpaperPalette = item.defaultPalette,
        layoutStyle: WallpaperLayoutStyle = item.defaultLayout,
        width: Int = 1080,
        height: Int = 2160,
        includeWatermark: Boolean = true,
        context: Context? = null,
        showArabic: Boolean = true,
        useLowMemoryConfig: Boolean = false
    ): Bitmap {
        // Load bundled high-resolution cinematic artwork directly when assetPath is present
        val asset = item.assetPath
        if (!asset.isNullOrBlank() && context != null) {
            val loaded = loadAssetWallpaperBitmap(context, asset, width, height, useLowMemoryConfig)
            if (loaded != null) return loaded
        }
        // Or load & cache Firebase Cloud Cinematic artwork when remoteImageUrl is present
        val remoteUrl = item.remoteImageUrl
        if (!remoteUrl.isNullOrBlank() && context != null) {
            val loaded = loadRemoteWallpaperBitmap(context, item.id, remoteUrl, width, height, useLowMemoryConfig)
            if (loaded != null) return loaded
        }

        val w = width.coerceAtLeast(360)
        val h = height.coerceAtLeast(640)
        val scale = w / 1080f

        val bitmapConfig = if (useLowMemoryConfig) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
        val bitmap = Bitmap.createBitmap(w, h, bitmapConfig)
        val canvas = Canvas(bitmap)

        // 1. Base Fill + Background Gradient
        canvas.drawColor(palette.bgTop)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(palette.bgTop, palette.bgMid, palette.bgBottom),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // 2. Soft Center Radial Aura
        val auraCenterY = h * 0.50f
        val auraRadius = w * 0.72f
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w / 2f, auraCenterY, auraRadius,
                intArrayOf(
                    withAlpha(palette.glowColor, if (palette.isDark) 215 else 160),
                    withAlpha(palette.glowColor, 0)
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w / 2f, auraCenterY, auraRadius, auraPaint)

        // 3. Layout-Specific Architectural & Geometric Art
        when (layoutStyle) {
            WallpaperLayoutStyle.CALLIGRAPHY_HALO -> drawCalligraphyHaloDecor(canvas, w, h, scale, palette)
            WallpaperLayoutStyle.MIHRAB_ARCH -> drawMihrabArchDecor(canvas, w, h, scale, palette)
            WallpaperLayoutStyle.MOSQUE_HORIZON -> drawMosqueHorizonDecor(canvas, w, h, scale, palette)
            WallpaperLayoutStyle.MINIMAL_EDITORIAL -> drawMinimalEditorialDecor(canvas, w, h, scale, palette)
            WallpaperLayoutStyle.STARRY_CRESCENT -> drawStarryCrescentDecor(canvas, w, h, scale, palette)
            WallpaperLayoutStyle.ISLAMIC_MANDALA -> drawIslamicMandalaDecor(canvas, w, h, scale, palette)
            WallpaperLayoutStyle.GLASS_CARD -> drawGlassCardDecor(canvas, w, h, scale, palette)
        }

        // 4. Typography Block — positioned in the harmonious center safe-zone
        // (keeps top ~22% clear for phone lock-screen clock and bottom ~15% clear for shortcuts)
        val contentMaxW = (w * (if (layoutStyle == WallpaperLayoutStyle.GLASS_CARD) 0.72f else 0.78f)).roundToInt()
        val hasArabic = showArabic && item.arabicText.isNotBlank()
        val hasHeadline = item.banglaHeadline.isNotBlank()
        val hasSubtitle = item.banglaSubtitle.isNotBlank()
        val hasRef = item.referenceBn.isNotBlank()

        val arabicFontSize = when {
            item.arabicText.length <= 16 -> 114f * scale
            item.arabicText.length <= 28 -> 90f * scale
            else -> 72f * scale
        }
        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.primaryText
            textSize = arabicFontSize
            typeface = resolveArabicTypeface(context)
            if (palette.isDark) {
                setShadowLayer(16f * scale, 0f, 4f * scale, withAlpha(palette.accentColor, 95))
            }
        }

        val headlineBaseSize = if (!hasArabic) {
            if (item.banglaHeadline.length <= 24) 70f else 56f
        } else {
            if (item.banglaHeadline.length <= 24) 56f else 46f
        }
        val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (hasArabic) palette.secondaryText else palette.primaryText
            textSize = headlineBaseSize * scale
            typeface = resolveBengaliBoldTypeface(context)
            if (!hasArabic && palette.isDark) {
                setShadowLayer(12f * scale, 0f, 3f * scale, withAlpha(palette.accentColor, 80))
            }
        }

        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.secondaryText, 220)
            textSize = (if (!hasArabic) 38f else 34f) * scale
            typeface = resolveBengaliMediumTypeface(context)
        }

        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 230)
            textSize = 27f * scale
            typeface = resolveBengaliBoldTypeface(context)
            letterSpacing = 0.04f
        }

        val arabicLayout = if (hasArabic) createCenteredLayout(item.arabicText, arabicPaint, contentMaxW, 1.2f) else null
        val headlineLayout = if (hasHeadline) createCenteredLayout(item.banglaHeadline, headlinePaint, contentMaxW, 1.28f) else null
        val subtitleLayout = if (hasSubtitle) createCenteredLayout(item.banglaSubtitle, subtitlePaint, contentMaxW, 1.32f) else null
        val refLayout = if (hasRef) createCenteredLayout(item.referenceBn, refPaint, contentMaxW, 1.2f) else null

        val gapArabicToHeadline = 44f * scale
        val gapHeadlineToSub = 24f * scale
        val gapSubToRef = 36f * scale
        val emblemH = 56f * scale

        var totalTextH = 0f
        if (arabicLayout != null) totalTextH += arabicLayout.height
        if (headlineLayout != null) totalTextH += (if (totalTextH > 0f) gapArabicToHeadline else 0f) + headlineLayout.height
        if (subtitleLayout != null) totalTextH += (if (totalTextH > 0f) gapHeadlineToSub else 0f) + subtitleLayout.height
        if (refLayout != null) totalTextH += (if (totalTextH > 0f) gapSubToRef else 0f) + refLayout.height
        totalTextH += emblemH + 28f * scale

        val blockCenterY = when (layoutStyle) {
            WallpaperLayoutStyle.MOSQUE_HORIZON -> h * 0.45f
            WallpaperLayoutStyle.MIHRAB_ARCH -> h * 0.52f
            else -> h * 0.50f
        }
        var cursorY = (blockCenterY - totalTextH / 2f).coerceIn(h * 0.24f, h * 0.62f)
        val textLeft = (w - contentMaxW) / 2f

        if (arabicLayout != null) {
            canvas.save()
            canvas.translate(textLeft, cursorY)
            arabicLayout.draw(canvas)
            canvas.restore()
            cursorY += arabicLayout.height + gapArabicToHeadline
        }

        if (headlineLayout != null) {
            canvas.save()
            canvas.translate(textLeft, cursorY)
            headlineLayout.draw(canvas)
            canvas.restore()
            cursorY += headlineLayout.height + gapHeadlineToSub
        }

        if (subtitleLayout != null) {
            canvas.save()
            canvas.translate(textLeft, cursorY)
            subtitleLayout.draw(canvas)
            canvas.restore()
            cursorY += subtitleLayout.height + gapSubToRef
        }

        if (refLayout != null) {
            // Subtle accent divider above reference
            val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(palette.accentColor, 140)
                strokeWidth = 2f * scale
            }
            val divHalf = 54f * scale
            canvas.drawLine(w / 2f - divHalf, cursorY - 14f * scale, w / 2f + divHalf, cursorY - 14f * scale, divPaint)

            canvas.save()
            canvas.translate(textLeft, cursorY)
            refLayout.draw(canvas)
            canvas.restore()
            cursorY += refLayout.height + 34f * scale
        }

        // Small crescent & star emblem below typography
        drawCrescentAndStar(
            canvas = canvas,
            cx = w / 2f,
            cy = cursorY + 18f * scale,
            radius = 22f * scale,
            color = withAlpha(palette.accentColor, 225)
        )

        // 5. Tasteful, understated bottom "দ্বীনলিপি" watermark
        if (includeWatermark) {
            drawDeenlipiWatermark(canvas, w, h, scale, palette)
        }

        return bitmap
    }

    private fun drawCalligraphyHaloDecor(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        // Double fine hairline frame
        val padOuter = 44f * scale
        val padInner = 58f * scale
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(palette.accentColor, if (palette.isDark) 135 else 115)
            strokeWidth = 2.2f * scale
        }
        canvas.drawRoundRect(
            RectF(padOuter, padOuter, w - padOuter, h - padOuter),
            24f * scale, 24f * scale, borderPaint
        )
        borderPaint.alpha = if (palette.isDark) 75 else 65
        borderPaint.strokeWidth = 1.4f * scale
        canvas.drawRoundRect(
            RectF(padInner, padInner, w - padInner, h - padInner),
            18f * scale, 18f * scale, borderPaint
        )

        // Corner diamond accents
        val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 155)
            style = Paint.Style.FILL
        }
        val dSize = 7f * scale
        listOf(
            padInner to padInner,
            (w - padInner) to padInner,
            padInner to (h - padInner),
            (w - padInner) to (h - padInner)
        ).forEach { (cx, cy) ->
            drawDiamond(canvas, cx, cy, dSize, diamondPaint)
        }

        // Subtle 8-point Rub-el-Hizb Islamic geometric star behind center calligraphy
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(palette.accentColor, if (palette.isDark) 34 else 40)
            strokeWidth = 2f * scale
        }
        val cx = w / 2f
        val cy = h * 0.49f
        val half = 250f * scale
        canvas.drawRect(cx - half, cy - half, cx + half, cy + half, starPaint)
        canvas.save()
        canvas.rotate(45f, cx, cy)
        canvas.drawRect(cx - half, cy - half, cx + half, cy + half, starPaint)
        canvas.restore()
    }

    private fun drawMihrabArchDecor(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        val archLeft = w * 0.11f
        val archRight = w * 0.89f
        val archBottom = h * 0.87f
        val archShoulderY = h * 0.34f
        val archApexY = h * 0.18f
        val cx = w / 2f

        val archPath = Path().apply {
            moveTo(archLeft, archBottom)
            lineTo(archLeft, archShoulderY)
            cubicTo(
                archLeft, archShoulderY - (archShoulderY - archApexY) * 0.55f,
                cx - (cx - archLeft) * 0.38f, archApexY + (archShoulderY - archApexY) * 0.18f,
                cx, archApexY
            )
            cubicTo(
                cx + (archRight - cx) * 0.38f, archApexY + (archShoulderY - archApexY) * 0.18f,
                archRight, archShoulderY - (archShoulderY - archApexY) * 0.55f,
                archRight, archShoulderY
            )
            lineTo(archRight, archBottom)
            close()
        }

        val archFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = withAlpha(palette.accentColor, if (palette.isDark) 18 else 22)
        }
        canvas.drawPath(archPath, archFill)

        val archStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(palette.accentColor, if (palette.isDark) 155 else 135)
            strokeWidth = 2.6f * scale
        }
        canvas.drawPath(archPath, archStroke)

        // Delicate hanging lantern line from apex
        val cordLen = 68f * scale
        canvas.drawLine(cx, archApexY, cx, archApexY + cordLen, archStroke)
        val ornamentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 200)
            style = Paint.Style.FILL
        }
        drawDiamond(canvas, cx, archApexY + cordLen + 12f * scale, 13f * scale, ornamentPaint)
    }

    private fun drawMosqueHorizonDecor(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        // Soft stars in upper sky
        drawSubtleStars(canvas, w, (h * 0.42f).roundToInt(), scale, palette, count = 26)

        // Glowing horizon moon/sun halo behind central dome
        val horizonY = h * 0.86f
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w / 2f, horizonY - 40f * scale, w * 0.48f,
                intArrayOf(withAlpha(palette.accentColor, 95), withAlpha(palette.accentColor, 0)),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w / 2f, horizonY - 40f * scale, w * 0.48f, glowPaint)

        // Minimalist mosque silhouette (central dome + two side domes + twin slender minarets)
        val silColor = if (palette.isDark) Color.parseColor("#04080D") else withAlpha(palette.primaryText, 38)
        val silPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = silColor
            style = Paint.Style.FILL
        }
        val cx = w / 2f
        val baseTop = horizonY

        // Base plinth
        canvas.drawRect(0f, baseTop, w.toFloat(), h.toFloat(), silPaint)

        // Main center dome
        val mainDomeR = 148f * scale
        val mainDome = Path().apply {
            moveTo(cx - mainDomeR, baseTop)
            cubicTo(
                cx - mainDomeR, baseTop - mainDomeR * 0.95f,
                cx - mainDomeR * 0.3f, baseTop - mainDomeR * 1.15f,
                cx, baseTop - mainDomeR * 1.38f
            )
            cubicTo(
                cx + mainDomeR * 0.3f, baseTop - mainDomeR * 1.15f,
                cx + mainDomeR, baseTop - mainDomeR * 0.95f,
                cx + mainDomeR, baseTop
            )
            close()
        }
        canvas.drawPath(mainDome, silPaint)

        // Side domes
        val sideR = 78f * scale
        listOf(cx - 210f * scale, cx + 210f * scale).forEach { sx ->
            canvas.drawArc(
                RectF(sx - sideR, baseTop - sideR, sx + sideR, baseTop + sideR),
                180f, 180f, true, silPaint
            )
        }

        // Twin slender minarets
        listOf(cx - 320f * scale, cx + 320f * scale).forEach { mx ->
            val mw = 24f * scale
            val mh = 225f * scale
            canvas.drawRect(mx - mw / 2f, baseTop - mh, mx + mw / 2f, baseTop, silPaint)
            val spire = Path().apply {
                moveTo(mx - mw * 0.7f, baseTop - mh)
                lineTo(mx, baseTop - mh - 46f * scale)
                lineTo(mx + mw * 0.7f, baseTop - mh)
                close()
            }
            canvas.drawPath(spire, silPaint)
        }

        // Crisp hairline accent above plinth
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 110)
            strokeWidth = 2f * scale
        }
        canvas.drawLine(w * 0.14f, baseTop, w * 0.86f, baseTop, linePaint)
    }

    private fun drawMinimalEditorialDecor(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        // Ultra-clean Pinterest editorial rules & subtle top/bottom corner marks
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 130)
            strokeWidth = 2f * scale
        }
        val topRuleY = h * 0.22f
        val botRuleY = h * 0.82f
        val margin = w * 0.16f

        canvas.drawLine(margin, topRuleY, w - margin, topRuleY, linePaint)
        canvas.drawLine(margin, botRuleY, w - margin, botRuleY, linePaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 185)
            style = Paint.Style.FILL
        }
        drawDiamond(canvas, w / 2f, topRuleY, 9f * scale, dotPaint)
        drawDiamond(canvas, w / 2f, botRuleY, 9f * scale, dotPaint)
    }

    private fun drawStarryCrescentDecor(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        drawSubtleStars(canvas, w, (h * 0.82f).roundToInt(), scale, palette, count = 42)
        // Subtle celestial rings around center
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(palette.accentColor, if (palette.isDark) 52 else 58)
            strokeWidth = 1.8f * scale
        }
        canvas.drawCircle(w / 2f, h * 0.49f, w * 0.36f, ringPaint)
        ringPaint.alpha = if (palette.isDark) 28 else 32
        canvas.drawCircle(w / 2f, h * 0.49f, w * 0.43f, ringPaint)

        // Prominent celestial crescent in upper center-right (clear of clock)
        drawCrescentAndStar(
            canvas = canvas,
            cx = w * 0.78f,
            cy = h * 0.24f,
            radius = 34f * scale,
            color = withAlpha(palette.accentColor, 200)
        )
    }

    private fun drawIslamicMandalaDecor(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        val cx = w / 2f
        val cy = h * 0.50f
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = withAlpha(palette.accentColor, if (palette.isDark) 46 else 54)
            strokeWidth = 2f * scale
        }
        // 12-petal radial Islamic geometric rosette mandala
        val petalRadius = 210f * scale
        val orbitRadius = 155f * scale
        for (i in 0 until 12) {
            val angle = i * (2.0 * PI / 12.0)
            val px = cx + (orbitRadius * cos(angle)).toFloat()
            val py = cy + (orbitRadius * sin(angle)).toFloat()
            canvas.drawCircle(px, py, petalRadius * 0.52f, strokePaint)
        }
        // Concentric delicate filigree rings
        strokePaint.alpha = if (palette.isDark) 78 else 85
        canvas.drawCircle(cx, cy, 340f * scale, strokePaint)
        strokePaint.alpha = if (palette.isDark) 36 else 42
        canvas.drawCircle(cx, cy, 385f * scale, strokePaint)

        // Subtle corner architectural brackets
        val m = 56f * scale
        val bLen = 84f * scale
        val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 150)
            strokeWidth = 2.6f * scale
            strokeCap = Paint.Cap.ROUND
        }
        // Top-left
        canvas.drawLine(m, m, m + bLen, m, bracketPaint)
        canvas.drawLine(m, m, m, m + bLen, bracketPaint)
        // Top-right
        canvas.drawLine(w - m, m, w - m - bLen, m, bracketPaint)
        canvas.drawLine(w - m, m, w - m, m + bLen, bracketPaint)
        // Bottom-left
        canvas.drawLine(m, h - m, m + bLen, h - m, bracketPaint)
        canvas.drawLine(m, h - m, m, h - m - bLen, bracketPaint)
        // Bottom-right
        canvas.drawLine(w - m, h - m, w - m - bLen, h - m, bracketPaint)
        canvas.drawLine(w - m, h - m, w - m, h - m - bLen, bracketPaint)
    }

    private fun drawGlassCardDecor(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        // Atmospheric glowing bokeh orbs behind the frosted card
        val orbSpecs = listOf(
            Triple(w * 0.22f, h * 0.30f, 240f * scale),
            Triple(w * 0.82f, h * 0.68f, 280f * scale),
            Triple(w * 0.78f, h * 0.28f, 160f * scale)
        )
        orbSpecs.forEach { (ox, oy, orad) ->
            val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    ox, oy, orad,
                    intArrayOf(
                        withAlpha(palette.accentColor, if (palette.isDark) 82 else 68),
                        withAlpha(palette.accentColor, 0)
                    ),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(ox, oy, orad, orbPaint)
        }

        // Frosted Glassmorphism Center Card
        val cardRect = RectF(w * 0.085f, h * 0.25f, w * 0.915f, h * 0.77f)
        val cornerR = 54f * scale
        val glassFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (palette.isDark) Color.argb(42, 255, 255, 255) else Color.argb(115, 255, 255, 255)
        }
        canvas.drawRoundRect(cardRect, cornerR, cornerR, glassFill)

        val glassRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.4f * scale
            shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                intArrayOf(
                    withAlpha(palette.accentColor, 185),
                    withAlpha(palette.primaryText, 65),
                    withAlpha(palette.accentColor, 145)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(cardRect, cornerR, cornerR, glassRim)
    }

    private fun drawSubtleStars(
        canvas: Canvas,
        w: Int,
        maxY: Int,
        scale: Float,
        palette: WallpaperPalette,
        count: Int
    ) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        // Deterministic pleasant starfield distribution (zero Random flakiness)
        for (i in 0 until count) {
            val fx = ((i * 37 + 19) % 94 + 3) / 100f
            val fy = ((i * 53 + 11) % 92 + 4) / 100f
            val x = w * fx
            val y = maxY * fy
            val r = (if (i % 4 == 0) 3.6f else 2.0f) * scale
            starPaint.color = withAlpha(palette.accentColor, if (i % 3 == 0) 170 else 95)
            canvas.drawCircle(x, y, r, starPaint)
        }
    }

    private fun drawCrescentAndStar(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        color: Int
    ) {
        val crescentPath = Path()
        val outer = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
        val inner = Path().apply {
            addCircle(cx + radius * 0.36f, cy - radius * 0.12f, radius * 0.84f, Path.Direction.CW)
        }
        crescentPath.op(outer, inner, Path.Op.DIFFERENCE)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        canvas.drawPath(crescentPath, paint)

        // Small 5-point star nestled inside crescent curve
        drawFivePointStar(canvas, cx + radius * 0.38f, cy - radius * 0.14f, radius * 0.28f, paint)
    }

    private fun drawFivePointStar(canvas: Canvas, cx: Float, cy: Float, outerR: Float, paint: Paint) {
        val innerR = outerR * 0.44f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = -PI / 2.0 + i * PI / 5.0
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        canvas.drawPath(p, paint)
    }

    private fun drawDeenlipiWatermark(
        canvas: Canvas,
        w: Int,
        h: Int,
        scale: Float,
        palette: WallpaperPalette
    ) {
        val y = h - 78f * scale
        val wmColor = withAlpha(
            if (palette.isDark) palette.secondaryText else palette.primaryText,
            122
        )
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = wmColor
            textSize = 23f * scale
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            letterSpacing = 0.08f
        }
        val label = "দ্বীনলিপি"
        val textW = wmPaint.measureText(label)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(palette.accentColor, 100)
            strokeWidth = 1.4f * scale
        }
        val lineGap = 16f * scale
        val lineLen = 28f * scale
        val midY = y - 7f * scale
        canvas.drawLine(w / 2f - textW / 2f - lineGap - lineLen, midY, w / 2f - textW / 2f - lineGap, midY, linePaint)
        canvas.drawLine(w / 2f + textW / 2f + lineGap, midY, w / 2f + textW / 2f + lineGap + lineLen, midY, linePaint)
        canvas.drawText(label, w / 2f, y, wmPaint)
    }

    private fun createCenteredLayout(
        text: String,
        paint: TextPaint,
        maxWidth: Int,
        lineSpacingMult: Float
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(false)
            .build()
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }

    /**
     * Applies the rendered wallpaper directly to Home Screen, Lock Screen, or Both via WallpaperManager.
     */
    fun applyWallpaper(
        context: Context,
        bitmap: Bitmap,
        target: WallpaperApplyTarget
    ): Result<Unit> = runCatching {
        val wm = WallpaperManager.getInstance(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val flag = when (target) {
                WallpaperApplyTarget.HOME_SCREEN -> WallpaperManager.FLAG_SYSTEM
                WallpaperApplyTarget.LOCK_SCREEN -> WallpaperManager.FLAG_LOCK
                WallpaperApplyTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            wm.setBitmap(bitmap, null, true, flag)
        } else {
            wm.setBitmap(bitmap)
        }
    }

    /**
     * Saves the rendered wallpaper to the user's Pictures/DeenLipi Gallery using Scoped Storage.
     */
    fun saveToGallery(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String = "deenlipi_wallpaper"
    ): Result<String> = runCatching {
        val filename = "${fileNamePrefix}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/DeenLipi")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("গ্যালারিতে সেভ করা যায়নি")
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        } ?: error("ফাইল লেখা যায়নি")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        filename
    }

    /**
     * Prepares a cached PNG Uri for sharing via Android Share Sheet (safe to run on IO/Default dispatcher).
     */
    fun prepareShareWallpaperUri(
        context: Context,
        bitmap: Bitmap
    ): Result<android.net.Uri> = runCatching {
        val cacheDir = File(context.cacheDir, "shared_wallpapers").apply { mkdirs() }
        val file = File(cacheDir, "deenlipi_wallpaper_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /**
     * Launches the Android Share Sheet on the Main thread with proper ClipData + URI read permission.
     */
    fun launchShareIntent(
        context: Context,
        uri: android.net.Uri,
        caption: String
    ): Result<Unit> = runCatching {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$caption\n— দ্বীনলিপি অ্যাপ")
            clipData = ClipData.newRawUri("DeenLipi Wallpaper", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, "ইসলামিক ওয়ালপেপার শেয়ার করুন").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is android.app.Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }

    /**
     * Shares the wallpaper PNG via Android Share Sheet (WhatsApp, Facebook, Messenger, etc.).
     */
    fun shareWallpaper(
        context: Context,
        bitmap: Bitmap,
        caption: String
    ): Result<Unit> = prepareShareWallpaperUri(context, bitmap).mapCatching { uri ->
        launchShareIntent(context, uri, caption).getOrThrow()
    }
}
