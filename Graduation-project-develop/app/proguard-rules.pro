# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK directory.

#-------------------------------------------------------------------------------------------------
# General
#-------------------------------------------------------------------------------------------------
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

#-------------------------------------------------------------------------------------------------
# Kotlin
#-------------------------------------------------------------------------------------------------
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.flow.**

#-------------------------------------------------------------------------------------------------
# Kotlin Serialization
#-------------------------------------------------------------------------------------------------
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep serializable classes
-keep,includedescriptorclasses class com.example.translatorappproject.**$$serializer { *; }
-keepclassmembers class com.example.translatorappproject.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.translatorappproject.** {
    kotlinx.serialization.KSerializer serializer(...);
}

#-------------------------------------------------------------------------------------------------
# Data Layer - DTOs and Models
#-------------------------------------------------------------------------------------------------
-keep class com.example.translatorappproject.data.dto.** { *; }
-keep class com.example.translatorappproject.data.model.** { *; }
-keep class com.example.translatorappproject.data.local.entity.** { *; }
-keep class com.example.translatorappproject.domain.model.** { *; }

# Keep navigation destinations (serializable)
-keep class com.example.translatorappproject.presentation.navigation.** { *; }

#-------------------------------------------------------------------------------------------------
# Room Database
#-------------------------------------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class *
-keepclassmembers @androidx.room.Dao class * { *; }
-keep class com.example.translatorappproject.data.local.database.** { *; }
-dontwarn androidx.room.**

#-------------------------------------------------------------------------------------------------
# Media3 / ExoPlayer
#-------------------------------------------------------------------------------------------------
-keep class androidx.media3.** { *; }
-keep interface androidx.media3.** { *; }
-dontwarn androidx.media3.**
-keepclassmembers class androidx.media3.** {
    *;
}

#-------------------------------------------------------------------------------------------------
# WorkManager
#-------------------------------------------------------------------------------------------------
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context,androidx.work.WorkerParameters);
}
-keep class androidx.work.** { *; }
-dontwarn androidx.work.**

#-------------------------------------------------------------------------------------------------
# DataStore
#-------------------------------------------------------------------------------------------------
-keep class androidx.datastore.** { *; }
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { *; }
-dontwarn androidx.datastore.**

#-------------------------------------------------------------------------------------------------
# Cloudy (Blur library)
#-------------------------------------------------------------------------------------------------
-keep class com.skydoves.cloudy.** { *; }
-dontwarn com.skydoves.cloudy.**

#-------------------------------------------------------------------------------------------------
# Ktor
#-------------------------------------------------------------------------------------------------
-keep class io.ktor.** { *; }
-keepclassmembers class io.ktor.** { *; }
-dontwarn io.ktor.**

# Ktor uses Java NIO
-dontwarn java.nio.**
-dontwarn org.slf4j.**

#-------------------------------------------------------------------------------------------------
# Coil
#-------------------------------------------------------------------------------------------------
-dontwarn coil3.**
-keep class coil3.** { *; }

#-------------------------------------------------------------------------------------------------
# Koin
#-------------------------------------------------------------------------------------------------
-keepnames class org.koin.** { *; }
-keep class org.koin.** { *; }
-keepclassmembers class * {
    @org.koin.core.annotation.* <methods>;
}
-dontwarn org.koin.**

#-------------------------------------------------------------------------------------------------
# Firebase
#-------------------------------------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

#-------------------------------------------------------------------------------------------------
# Lottie
#-------------------------------------------------------------------------------------------------
-dontwarn com.airbnb.lottie.**
-keep class com.airbnb.lottie.** { *; }

#-------------------------------------------------------------------------------------------------
# Jetpack Compose
#-------------------------------------------------------------------------------------------------
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# Keep Compose runtime
-keep class androidx.compose.runtime.** { *; }
-keepclassmembers class androidx.compose.runtime.** { *; }

#-------------------------------------------------------------------------------------------------
# Navigation 3
#-------------------------------------------------------------------------------------------------
-keep class androidx.navigation3.** { *; }
-dontwarn androidx.navigation3.**

#-------------------------------------------------------------------------------------------------
# AndroidX Paging
#-------------------------------------------------------------------------------------------------
-keep class androidx.paging.** { *; }
-dontwarn androidx.paging.**

#-------------------------------------------------------------------------------------------------
# AndroidX Lifecycle
#-------------------------------------------------------------------------------------------------
-keep class androidx.lifecycle.** { *; }
-keepclassmembers class * implements androidx.lifecycle.LifecycleObserver {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class androidx.lifecycle.Lifecycle$State { *; }
-keepclassmembers class androidx.lifecycle.Lifecycle$Event { *; }

#-------------------------------------------------------------------------------------------------
# VisionLab / Apero SDKs
#-------------------------------------------------------------------------------------------------
-keep class com.visionlab.** { *; }
-keep class com.apero.** { *; }
-keep class vn.apero.** { *; }
-dontwarn com.visionlab.**
-dontwarn com.apero.**
-dontwarn vn.apero.**

# Ads SDK
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

# Billing SDK
-keep class com.android.vending.billing.** { *; }
-dontwarn com.android.vending.billing.**

#-------------------------------------------------------------------------------------------------
# OkHttp / Okio (used by various libraries)
#-------------------------------------------------------------------------------------------------
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

#-------------------------------------------------------------------------------------------------
# Reflection (used by various libraries)
#-------------------------------------------------------------------------------------------------
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeInvisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes RuntimeInvisibleParameterAnnotations

#-------------------------------------------------------------------------------------------------
# R8 full mode compatibility
#-------------------------------------------------------------------------------------------------
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

#-------------------------------------------------------------------------------------------------
# Debugging - Remove in production if not needed
#-------------------------------------------------------------------------------------------------
# Uncomment these lines if you need to debug crashes in release builds
# -keepattributes SourceFile,LineNumberTable
# -keep public class * extends java.lang.Exception
