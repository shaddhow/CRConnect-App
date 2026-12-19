# ==============================================================================
# CRConnect R8 / ProGuard Hardening Rules
# ==============================================================================

# Flatten and obfuscate non-kept packages into a single package 'o'
-repackageclasses 'o'
-allowaccessmodification
-optimizationpasses 5

# Strip all debug/info/warn/error logs and stack traces in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int println(...);
}
-assumenosideeffects class java.lang.Throwable {
    public void printStackTrace();
    public void printStackTrace(java.io.PrintStream);
    public void printStackTrace(java.io.PrintWriter);
}

# Preserve @Keep annotated classes and members (models serialized by Gson/Firebase)
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes *Annotation*
-keep,allowobfuscation @interface androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Gson TypeToken and generic serialization support
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Keep Firebase Realtime Database & Firestore deserialized POJOs
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName *;
    @com.google.firebase.firestore.PropertyName *;
}

# uCrop / Glide / ML Kit / Play Services safety rules
-dontwarn com.yalantis.ucrop**
-keep class com.yalantis.ucrop** { *; }
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keepclassmembers class * extends com.bumptech.glide.request.target.ViewTarget { *; }

# ML Kit Document Scanner & Text Recognition (prevent R8 full-mode/repackageclasses NPE)
-dontwarn com.google.mlkit.**
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_document_scanner.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_text_common.** { *; }
-keep class com.google.android.gms.internal.mlkit_common.** { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }
