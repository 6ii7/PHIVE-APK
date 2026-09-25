# Equifidy Production ProGuard & R8 Optimization Rules

# Maintain source file names and line numbers in stack traces for crash reporting
-keepattributes SourceFile,LineNumberTable

# Preserve Annotations
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep data models used in serialization and UI state
-keep class com.example.phive.model.** { *; }

# Keep Compose runtime & UI foundations
-keep class androidx.compose.** { *; }

# Keep Coroutines internals
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Strip debug log calls in release builds for privacy and security
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# Ensure Supabase and Gemini HTTP models are kept intact
-keepclassmembers class * {
    @org.json.* <fields>;
}
