# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Google AdMob & User Messaging Platform (UMP)
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
-keep class com.google.android.gms.internal.ads.** { *; }
-keep interface com.google.android.gms.ads.mediation.** { *; }
-keep class com.google.ads.mediation.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**

# AndroidX Security Crypto
-keep class androidx.security.crypto.** { *; }
-dontwarn androidx.security.crypto.**
-keep class android.security.keystore.** { *; }
-keep class java.security.** { *; }
-keep class javax.crypto.** { *; }

# Google Tink Cryptography
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**
-keep class com.google.crypto.tink.subtle.** { *; }
-dontwarn com.google.crypto.tink.subtle.**
-keep class com.google.crypto.tink.shaded.protobuf.** { *; }
-dontwarn com.google.crypto.tink.shaded.protobuf.**
-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite {
    <fields>;
}

# BouncyCastle Cryptography Provider
-keep class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**
-dontwarn org.bouncycastle.jsse.provider.**
-dontwarn org.bouncycastle.pqc.**
-keep class org.bouncycastle.jce.provider.** { *; }
-keepclassmembers class org.bouncycastle.** {
    public <methods>;
    public <fields>;
}

# AndroidX Biometric
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**

# Google Play Billing
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**
-keep class com.android.billingclient.api.** { *; }
-keepclassmembers class com.android.billingclient.api.** {
    *** get*();
    *** set*(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>();
}

# Moshi / Retrofit / OkHttp
-keep class com.squareup.moshi.** { *; }
-keepclassmembers class ** { @com.squareup.moshi.* <methods>; }
-keep @com.squareup.moshi.JsonQualifier interface *
-keepclasseswithmembers class * { @com.squareup.moshi.* <fields>; }
-dontwarn okhttp3.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**

# Kotlin Coroutines
-dontwarn kotlinx.coroutines.**

# Kotlin metadata
-keep class kotlin.Metadata { *; }
