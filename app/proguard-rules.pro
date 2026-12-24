# Deenlipi Production R8 / ProGuard Rules

# Preserve Kotlin metadata for Moshi KotlinJsonAdapterFactory & reflection fallbacks
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-keep class kotlin.Metadata { *; }

# Moshi code-gen adapters and serialized models
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep class * extends com.squareup.moshi.JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
    public <init>(com.squareup.moshi.Moshi, java.lang.reflect.Type[]);
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class *JsonAdapter { *; }
-keep class com.iqra.deenlipi.services.DeenlipiBackupPayload { *; }
-keep class com.iqra.deenlipi.services.DeenlipiBackupPayloadJsonAdapter { *; }
-keep class com.iqra.deenlipi.services.SurahMeta { *; }
-keep class com.iqra.deenlipi.services.SurahMetaJsonAdapter { *; }
-keep class com.iqra.deenlipi.services.JuzMeta { *; }
-keep class com.iqra.deenlipi.services.JuzMetaJsonAdapter { *; }
-keep class com.iqra.deenlipi.services.Ayah { *; }
-keep class com.iqra.deenlipi.services.AyahJsonAdapter { *; }
-keep class com.iqra.deenlipi.services.SurahDetail { *; }
-keep class com.iqra.deenlipi.services.SurahDetailJsonAdapter { *; }

# Room Database generated implementation & migrations (keep only annotated entities & DBs, not all helper classes)
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Android BroadcastReceiver, Widget, & FileProvider entry points referenced in AndroidManifest.xml
-keep class com.iqra.deenlipi.MainActivity { *; }
-keep class com.iqra.deenlipi.services.ReminderBroadcastReceiver { *; }
-keep class com.iqra.deenlipi.services.DeenlipiMediaPlaybackService { *; }
-keep class com.iqra.deenlipi.services.DeenlipiFirebaseMessagingService { *; }
-keep class com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider { *; }
-keep class androidx.core.content.FileProvider { *; }

# AndroidX Media3 ships its own official consumer ProGuard rules; avoid blanket -keep to maximize R8 DEX shrinking
-dontwarn androidx.media3.**

# Strip verbose/debug Android Log calls in release builds to reduce DEX size and runtime memory overhead
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Coroutines & Google Play / optional Firebase suppressions
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
-dontwarn org.conscrypt.**
