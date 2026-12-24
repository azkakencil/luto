# Keep Room entities & DAOs
-keep class com.example.data.local.** { *; }
-keep class com.example.domain.model.** { *; }

# Keep reflection metadata used by Firebase/Firestore/Room consumer rules
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Strip verbose and debug logging in release builds for smaller/faster bytecode
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}

# Keep OkHttp optional platform integrations quiet
-dontwarn okhttp3.**
-dontwarn okio.**
