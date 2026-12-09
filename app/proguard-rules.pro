# ==============================================================================
# ProGuard / R8 Production Rules for Oad Rajput Samaj
# Enables R8 DEX code optimization & obfuscation for Play Console while safely
# preserving every startup entrypoint, ViewModel, Firebase ComponentRegistrar,
# Coroutines MainDispatcherFactory, Compose, Serialization, WebRTC, AdMob,
# Coil, Play App Update, and Model class/member.
# ==============================================================================

# ------------------------------------------------------------------------------
# 1. Stack Trace & Crashlytics / Play Console Deobfuscation
# ------------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod,Exceptions,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeInvisibleParameterAnnotations

# ------------------------------------------------------------------------------
# 2. Android Entrypoints, App Startup Initializers & App Models/Data
# ------------------------------------------------------------------------------
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep class * implements androidx.startup.Initializer { *; }

-keep class com.example.BuildConfig { *; }
-keep class com.example.SamajApplication { *; }
-keep class com.example.MainActivity { *; }
-keep class com.example.call.IncomingCallActivity { *; }
-keep class com.example.call.SamajCallForegroundService { *; }
-keep class com.example.call.SamajFirebaseMessagingService { *; }
-keep class com.example.model.** { *; }
-keep class com.example.data.** { *; }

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
# 3. Jetpack Compose & AndroidX Lifecycle / ViewModel (Reflection Safety)
# ------------------------------------------------------------------------------
# Compose viewModel() instantiates ViewModels via reflection (getDeclaredConstructor)
-keep public class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}
-keep public class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(...);
}
-keep public class com.example.viewmodel.SamajViewModel { *; }
-keep public class com.example.viewmodel.SamajUiState { *; }
-keep public class com.example.viewmodel.MainTab { *; }

# Compose Runtime & UI reflection / Saver / Parcelable safety
-keepclassmembers class androidx.compose.runtime.** {
    public static ** *;
}
-keep class * implements androidx.compose.runtime.saveable.Saver { *; }
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
-keep class androidx.activity.EdgeToEdge { *; }
-keep class androidx.activity.SystemBarStyle { *; }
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

# Kotlin Coroutines (ServiceLoader MainDispatcherFactory & AtomicFU/volatile fields)
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }
-keep class * implements kotlinx.coroutines.internal.MainDispatcherFactory { *; }
-keep class * implements kotlinx.coroutines.CoroutineExceptionHandler { *; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**
-dontwarn kotlin.reflect.**

# ------------------------------------------------------------------------------
# 5. Firebase (App, ComponentRegistrars, Auth, Firestore, Storage, Messaging, Crashlytics)
# ------------------------------------------------------------------------------
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }
-keep class com.google.firebase.provider.** { *; }
-keep class com.google.firebase.FirebaseApp { *; }
-keep class com.google.firebase.FirebaseOptions { *; }
-keep class com.google.firebase.FirebaseOptions$Builder { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.storage.** { *; }
-keep class com.google.firebase.messaging.** { *; }
-keep class com.google.firebase.crashlytics.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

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
-keep class androidx.credentials.** { *; }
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
-keep class com.google.android.gms.dynamite.** { *; }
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
-keep class * implements coil.util.DecoderServiceLoaderTarget { *; }
-keep class * implements coil.util.FetcherServiceLoaderTarget { *; }
-keep class okhttp3.** { *; }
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

# ------------------------------------------------------------------------------
# 11. Media3 ExoPlayer, DataSource, Extractors & UI
# ------------------------------------------------------------------------------
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.datasource.** { *; }
-keep class androidx.media3.extractor.** { *; }
-keep class androidx.media3.ui.** { *; }
-keep class androidx.media3.common.** { *; }
-dontwarn androidx.media3.**

