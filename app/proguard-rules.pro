# ==============================================================================
# ProGuard / R8 Production Rules for Oad Rajput Samaj
# Enables full R8 DEX code optimization & obfuscation for Play Console while
# preserving every runtime-reflected, JNI, Compose, Serialization, Firebase,
# WebRTC, Play App Update, and Model class/member safely.
# ==============================================================================

# ------------------------------------------------------------------------------
# 1. Stack Trace & Crashlytics / Play Console Deobfuscation
# ------------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeInvisibleParameterAnnotations

# ------------------------------------------------------------------------------
# 2. App Data Models, Enums & Manifest Entrypoints
# ------------------------------------------------------------------------------
-keep class com.example.model.** { *; }
-keep class com.example.SamajApplication { *; }
-keep class com.example.MainActivity { *; }
-keep class com.example.call.IncomingCallActivity { *; }
-keep class com.example.call.SamajCallForegroundService { *; }
-keep class com.example.call.SamajFirebaseMessagingService { *; }

-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Preserve Kotlin / Java Enum values() and valueOf(String) for safe deserialization
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ------------------------------------------------------------------------------
# 3. Jetpack Compose & AndroidX Lifecycle / ViewModel
# ------------------------------------------------------------------------------
# ViewModel constructors instantiated via ViewModelProvider reflection
# (Methods and fields remain obfuscated & optimized by R8)
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(...);
}

# Compose Runtime & UI reflection / Saver / Parcelable safety
-keepclassmembers class androidx.compose.runtime.** {
    public static ** *;
}
-keep class * implements androidx.compose.runtime.saveable.Saver { *; }
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
-dontwarn androidx.compose.**

# ------------------------------------------------------------------------------
# 4. Kotlin Metadata, Reflection, Coroutines & Kotlinx Serialization
# ------------------------------------------------------------------------------
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}
-keepclassmembers class **$WhenMappings {
    <fields>;
}

# Kotlinx Serialization (preserves @Serializable classes, Companion & $$serializer)
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class **
-keepclasseswithmembers class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-dontwarn kotlinx.serialization.**

# Kotlin Coroutines (ServiceLoader & AtomicFU/volatile fields)
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**
-dontwarn kotlin.reflect.**

# ------------------------------------------------------------------------------
# 5. Firebase (Firestore, Auth, Storage, Messaging, Crashlytics)
#    Note: Firebase AARs include official consumer ProGuard rules; targeted rules
#    below protect reflection annotations while letting R8 optimize DEX code.
# ------------------------------------------------------------------------------
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.Exclude *;
    @com.google.firebase.firestore.IgnoreExtraProperties *;
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }
-keep class * extends com.google.firebase.messaging.FirebaseMessagingService { *; }
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.protobuf.**
-dontwarn io.grpc.**
-dontwarn io.opencensus.**
-dontwarn com.google.errorprone.**
-dontwarn javax.annotation.**

# ------------------------------------------------------------------------------
# 6. WebRTC Two-Way Audio/Video Engine (JNI @CalledByNative Safety)
# ------------------------------------------------------------------------------
# WebRTC native C++ libraries invoke Java classes/methods directly via JNI
-keep class org.webrtc.** { *; }
-keepclassmembers class * {
    @org.webrtc.CalledByNative *;
}
-keepclassmembers class * {
    native <methods>;
}
-dontwarn org.webrtc.**

# ------------------------------------------------------------------------------
# 7. Google Play In-App Updates (app-update / app-update-ktx)
# ------------------------------------------------------------------------------
-keep class com.google.android.play.core.appupdate.** { *; }
-keep class com.google.android.play.core.install.** { *; }
-keep class com.google.android.play.core.common.** { *; }
-dontwarn com.google.android.play.core.**

# ------------------------------------------------------------------------------
# 8. AndroidX Credentials, Google Identity Sign-In & CameraX
# ------------------------------------------------------------------------------
-keep class androidx.credentials.playservices.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class androidx.camera.camera2.Camera2Config$DefaultProvider { *; }
-dontwarn androidx.credentials.**
-dontwarn androidx.camera.**

# ------------------------------------------------------------------------------
# 9. Google Mobile Ads (AdMob) & Play Services
# ------------------------------------------------------------------------------
-keep public class com.google.android.gms.ads.** {
    public *;
}
-keep public class com.google.ads.** {
    public *;
}
-keep class com.google.android.gms.common.annotation.KeepName
-keep @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembers class * {
    @com.google.android.gms.common.annotation.KeepName *;
}
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.ads.**
-dontwarn com.google.android.gms.common.**
-dontwarn android.adservices.**
-dontwarn androidx.privacysandbox.**

# ------------------------------------------------------------------------------
# 10. Networking (OkHttp / Okio), Coil & JSON (Gson)
# ------------------------------------------------------------------------------
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-dontwarn com.google.gson.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn coil.**
