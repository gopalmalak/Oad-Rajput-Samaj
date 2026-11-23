# ==============================================================================
# ProGuard / R8 Production Rules for Oad Rajput Samaj
# Prevents release build crashes with Firebase, Firestore, Storage, Ads & JSON
# ==============================================================================

# Maintain line numbers and attributes for debugging Play Console stack traces
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# ------------------------------------------------------------------------------
# App Data Models & DTOs (Firestore / JSON Serialization)
# ------------------------------------------------------------------------------
-keep class com.example.model.** { *; }
-keep class com.example.data.** { *; }
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# ------------------------------------------------------------------------------
# Firebase Core, Auth, Firestore & Storage
# ------------------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-keep interface com.google.firebase.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.Exclude *;
    @com.google.firebase.firestore.IgnoreExtraProperties *;
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }
-keepattributes RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations
-dontwarn com.google.firebase.**
-dontwarn io.grpc.**
-dontwarn io.opencensus.**

# ------------------------------------------------------------------------------
# Google Mobile Ads (AdMob) & Play Services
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

# ------------------------------------------------------------------------------
# JSON / Gson / Kotlin Serialization / Moshi
# ------------------------------------------------------------------------------
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep,includedescriptorclasses class kotlinx.serialization.** { *; }
-dontwarn com.google.gson.**
-dontwarn kotlinx.serialization.**

# ------------------------------------------------------------------------------
# Kotlin Coroutines & Reflection Metadata
# ------------------------------------------------------------------------------
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# ------------------------------------------------------------------------------
# AndroidX Credentials & Google Identity (Sign-In)
# ------------------------------------------------------------------------------
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# ------------------------------------------------------------------------------
# ViewModels & Lifecycle (Prevent R8 reflection crashes on launch)
# ------------------------------------------------------------------------------
-keep class com.example.viewmodel.** { *; }
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}

# ------------------------------------------------------------------------------
# Google Maps, Location & Play Services Base/Tasks
# ------------------------------------------------------------------------------
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.android.gms.tasks.** { *; }
-keep class com.google.android.gms.maps.** { *; }
-keep class com.google.android.gms.location.** { *; }
-dontwarn com.google.android.gms.common.**
-dontwarn com.google.android.gms.maps.**
-dontwarn com.google.android.gms.location.**

# ------------------------------------------------------------------------------
# Firestore Protobuf, gRPC, OkHttp, Privacy Sandbox & Coil
# ------------------------------------------------------------------------------
-keep class com.google.protobuf.** { *; }
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-keep class io.grpc.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-dontwarn com.google.protobuf.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn com.google.errorprone.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn android.adservices.**
-dontwarn androidx.privacysandbox.**
-dontwarn coil.**

# ------------------------------------------------------------------------------
# Google Play In-App Updates (Play Core app-update / app-update-ktx)
# ------------------------------------------------------------------------------
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**

# ------------------------------------------------------------------------------
# WebRTC Two-Way Audio/Video Engine & Incoming Call Services
# ------------------------------------------------------------------------------
-keep class org.webrtc.** { *; }
-dontwarn org.webrtc.**
-keep class com.example.call.** { *; }
-keep class com.google.firebase.messaging.** { *; }
-dontwarn com.google.firebase.messaging.**
