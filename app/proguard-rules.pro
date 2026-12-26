# ==============================================================================
# ProGuard / R8 Production Rules for Oad Rajput Samaj
# Enables aggressive, safe R8 DEX code shrinking, optimization & obfuscation
# for Google Play Console while preserving every startup entrypoint, ViewModel,
# Firebase ComponentRegistrar, Firestore model, Coroutines MainDispatcherFactory,
# Compose, Serialization, WebRTC JNI, CameraX, Coil, AdMob, and Media3 view.
# ==============================================================================

# ------------------------------------------------------------------------------
# 0. R8 DEX Optimization & Visibility Widening
# ------------------------------------------------------------------------------
-allowaccessmodification

# ------------------------------------------------------------------------------
# 1. Stack Trace & Crashlytics / Play Console Deobfuscation
# ------------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod,Exceptions,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeInvisibleParameterAnnotations

# ------------------------------------------------------------------------------
# 2. Android Entrypoints, App Startup Initializers & Keep Annotations
# ------------------------------------------------------------------------------
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep class * implements androidx.startup.Initializer {
    public <init>();
}

-keep class com.example.BuildConfig { *; }
-keep class com.example.SamajApplication { *; }
-keep class com.example.MainActivity { *; }
-keep class com.example.model.** { *; }
-keep class com.example.viewmodel.** { *; }
-keep class com.example.call.** { *; }
-keep class com.example.notifications.** { *; }
-keep class com.example.utils.CrashLogger { *; }
-keep class com.example.utils.CrashDiagnosticReport { *; }
-keep class com.example.call.IncomingCallActivity { *; }
-keep class com.example.call.SamajCallForegroundService { *; }
-keep class com.example.call.SamajFirebaseMessagingService { *; }

# Keep all app classes and data models
-keep class com.example.** { *; }
-dontwarn com.example.**
-keepclassmembers class com.example.** {
    public <init>(...);
    <fields>;
    <methods>;
}

# gRPC ServiceLoader & Channel Providers required for Firestore startup
-keep class io.grpc.** { *; }
-keepclassmembers class io.grpc.** { *; }
-dontwarn io.grpc.**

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

# Compose Saver / Parcelable safety
-keep class * implements androidx.compose.runtime.saveable.Saver { *; }
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-dontwarn androidx.compose.**

# ------------------------------------------------------------------------------
# 4. Kotlin Metadata, Coroutines & Kotlinx Serialization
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
-keep class kotlinx.coroutines.** { *; }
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
# 5. Firebase (Surgical rules; Firebase AARs bundle their own consumer rules)
# ------------------------------------------------------------------------------
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }
-keep class com.google.firebase.provider.FirebaseInitProvider { *; }
-keep class com.google.firebase.FirebaseApp { *; }
-keep class com.google.firebase.FirebaseOptions { *; }
-keep class com.google.firebase.FirebaseOptions$Builder { *; }

-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.Exclude *;
    @com.google.firebase.firestore.IgnoreExtraProperties *;
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }
-keep class * extends com.google.firebase.messaging.FirebaseMessagingService { *; }
-keep class com.google.firebase.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.storage.** { *; }
-keep class com.google.firebase.crashlytics.** { *; }
-keep class com.google.firebase.analytics.** { *; }
-keep class com.google.android.gms.measurement.** { *; }
-keep class com.google.android.gms.internal.measurement.** { *; }
-keepclassmembers class com.google.firebase.analytics.** { *; }
-keepclassmembers class com.google.android.gms.measurement.** { *; }
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.firebase.analytics.**
-dontwarn com.google.android.gms.measurement.**
-dontwarn com.google.android.gms.internal.measurement.**
-dontwarn com.google.protobuf.**
-dontwarn io.grpc.**
-dontwarn io.opencensus.**
-dontwarn com.google.errorprone.**
-dontwarn javax.annotation.**

# ------------------------------------------------------------------------------
# 6. WebRTC Two-Way Audio/Video Engine (Stream WebRTC & Native JNI Safety)
# ------------------------------------------------------------------------------
-keep class org.webrtc.** { *; }
-keep class io.getstream.webrtc.** { *; }
-keepclassmembers class * {
    @org.webrtc.CalledByNative *;
    @org.webrtc.CalledByNativeUnchecked *;
}
-keepclassmembers class * {
    native <methods>;
}
-dontwarn org.webrtc.**
-dontwarn io.getstream.webrtc.**

# ------------------------------------------------------------------------------
# 7. Google Play In-App Updates (app-update / app-update-ktx)
# ------------------------------------------------------------------------------
-keep class com.google.android.play.** { *; }
-keep class com.google.android.play.core.appupdate.AppUpdateManagerFactory { *; }
-keep class com.google.android.play.core.install.InstallStateUpdatedListener { *; }
-dontwarn com.google.android.play.core.**

# ------------------------------------------------------------------------------
# 8. AndroidX Credentials, Google Identity Sign-In & CameraX
# ------------------------------------------------------------------------------
-keep class * implements androidx.credentials.CredentialProvider {
    public <init>(...);
}
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class androidx.camera.camera2.Camera2Config$DefaultProvider { *; }
-dontwarn androidx.credentials.**
-dontwarn androidx.camera.**

# ------------------------------------------------------------------------------
# 9. Google Mobile Ads (AdMob) & Play Services
# ------------------------------------------------------------------------------
-keep class com.google.android.gms.** { *; }
-keep public class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.common.annotation.KeepName
-keep @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembers class * {
    @com.google.android.gms.common.annotation.KeepName *;
}
-keep class com.google.android.gms.dynamite.DynamiteModule { *; }
-keep class com.google.android.gms.ads.MobileAds { *; }
-keep class com.google.android.gms.ads.MobileAdsInitProvider { *; }
-keep class com.google.android.gms.ads.AdActivity { *; }
-keep class com.google.android.gms.ads.AdView { *; }
-keep class com.google.android.gms.ads.interstitial.InterstitialAd { *; }
-keep class com.google.android.gms.ads.initialization.** { *; }
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.ads.**
-dontwarn com.google.android.gms.common.**
-dontwarn android.adservices.**
-dontwarn androidx.privacysandbox.**

# Google Mobile Ads Mediation Adapters (Meta Audience Network & InMobi)
-keep class com.google.ads.mediation.** { *; }
-keep class com.facebook.ads.** { *; }
-keepclassmembers class com.facebook.ads.** { *; }
-keep class com.inmobi.** { *; }
-keepclassmembers class com.inmobi.** { *; }
-dontwarn com.google.ads.mediation.**
-dontwarn com.facebook.ads.**
-dontwarn com.inmobi.**

# ------------------------------------------------------------------------------
# 10. Networking (OkHttp / Okio), Coil & JSON
# ------------------------------------------------------------------------------
-keep class coil.** { *; }
-keep class * implements coil.util.DecoderServiceLoaderTarget { *; }
-keep class * implements coil.util.FetcherServiceLoaderTarget { *; }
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
# 11. Media3 ExoPlayer UI (Media3 AARs bundle consumer rules for extractors/codecs)
# ------------------------------------------------------------------------------
-keep class androidx.media3.** { *; }
-keep class androidx.media3.ui.PlayerView {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.common.** { *; }
-keep class androidx.media3.datasource.** { *; }
-dontwarn androidx.media3.**

# ------------------------------------------------------------------------------
# 12. Google Play Billing Library (In-App Subscriptions & Purchases)
# ------------------------------------------------------------------------------
-keep class com.android.billingclient.** { *; }
-keep class com.example.billing.** { *; }
-dontwarn com.android.billingclient.**
-dontwarn com.android.vending.billing.**
-dontwarn com.google.android.gms.internal.play_billing.**
-dontwarn com.google.android.apps.play.billingtestcompanion.**
-dontwarn org.slf4j.**

