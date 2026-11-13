# Dinlipi Production R8 / ProGuard Rules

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
-keep class com.example.data.** { *; }
-keep class com.example.services.DinlipiBackupPayload { *; }
-keep class com.example.services.DinlipiBackupPayloadJsonAdapter { *; }
-keep class com.example.services.SurahMeta { *; }
-keep class com.example.services.SurahMetaJsonAdapter { *; }
-keep class com.example.services.JuzMeta { *; }
-keep class com.example.services.JuzMetaJsonAdapter { *; }
-keep class com.example.services.Ayah { *; }
-keep class com.example.services.AyahJsonAdapter { *; }
-keep class com.example.services.SurahDetail { *; }
-keep class com.example.services.SurahDetailJsonAdapter { *; }

# Room Database generated implementation & migrations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Android BroadcastReceiver & FileProvider entry points referenced in AndroidManifest.xml
-keep class com.example.MainActivity { *; }
-keep class com.example.services.ReminderBroadcastReceiver { *; }
-keep class com.example.services.DinlipiMediaPlaybackService { *; }
-keep class androidx.core.content.FileProvider { *; }

# AndroidX Media3 / ExoPlayer & MediaSession
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Coroutines & Google Play / optional Firebase suppressions
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
-dontwarn org.conscrypt.**
