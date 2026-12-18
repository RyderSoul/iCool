-optimizationpasses 5

# Keep DataStore / Protobuf Lite generated messages and enums
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite* {
    <fields>;
    <methods>;
}
-keep class com.example.c001apk.compose.UserPreferences { *; }
-keep class com.example.c001apk.compose.UserPreferences$* { *; }

-dontusemixedcaseclassnames
-verbose

# Preserve attributes required for reflection (Gson, Retrofit, Hilt, Compose)
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions,SourceFile,LineNumberTable
-keepattributes RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeInvisibleParameterAnnotations
-renamesourcefileattribute SourceFile

# Native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Enumerations (including Proto enums ThemeMode/ThemeType/FollowType and GlassEffectMode)
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class com.example.c001apk.compose.ThemeMode { *; }
-keep class com.example.c001apk.compose.ThemeType { *; }
-keep class com.example.c001apk.compose.FollowType { *; }
-keep class com.example.c001apk.compose.ui.theme.GlassEffectMode { *; }

# Parcelable
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

-keepclassmembers class **.R$* {
    public static <fields>;
}

# Preserve annotated Javascript interface methods.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-dontnote android.support.**
-dontwarn android.support.**
-dontwarn javax.annotation.**

# @Keep annotations
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <methods>;
}
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <fields>;
}
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <init>(...);
}

-dontwarn org.xmlpull.v1.XmlPullParser
-dontwarn org.xmlpull.v1.XmlSerializer
-keep class org.xmlpull.v1.* { *; }

## Android architecture components: Lifecycle
-keepclassmembers class * implements androidx.lifecycle.LifecycleObserver {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * {
    @androidx.lifecycle.OnLifecycleEvent *;
}

##---------------Begin: proguard configuration for Gson ----------
-dontwarn sun.misc.**

# Keep all network/data models, nested classes, fields, and constructors for Gson & Parcelize
-keep class com.example.c001apk.compose.logic.model.** { *; }

# Keep TypeAdapter / TypeAdapterFactory (including Kotlin objects FeedAdapterFactory & LikeAdapterFactory)
-keep class * extends com.google.gson.TypeAdapter { *; }
-keep class * implements com.google.gson.TypeAdapterFactory { *; }
-keep class * implements com.google.gson.JsonSerializer { *; }
-keep class * implements com.google.gson.JsonDeserializer { *; }

# Prevent R8 from stripping or renaming @SerializedName / @JsonAdapter fields
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.gson.annotations.JsonAdapter <fields>;
}

# Retain generic signatures of TypeToken and its subclasses under R8 full mode
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
##---------------End: proguard configuration for Gson ----------

##---------------Begin: proguard configuration for Retrofit & OkHttp ----------
-dontnote retrofit2.Platform
-dontwarn retrofit2.**
-dontwarn org.codehaus.mojo.**
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep class retrofit2.** { *; }
-keepclasseswithmembers interface * {
    @retrofit2.http.* <methods>;
}
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn okio.**
-dontwarn okhttp3.**
##---------------End: proguard configuration for Retrofit & OkHttp ----------

## Coil & Haze
-dontwarn dev.chrisbanes.haze.**
-keep class coil.** { *; }
-dontwarn coil.**

## Aliyun OSS SDK & Commons
-keep,allowoptimization class org.apache.commons.compress.archivers.zip.**
-keep class com.alibaba.sdk.android.oss.** { *; }
-dontwarn com.alibaba.sdk.android.oss.**
-dontwarn org.apache.commons.codec.binary.**
