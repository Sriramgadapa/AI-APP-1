# NeuroCore ProGuard Rules
# Advanced code obfuscation and optimization

# Optimization passes
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose

# Obfuscation
-repackageclasses ''
-allowaccessmodification
-optimizations !code/simplification/arithmetic

# Keep security classes (but obfuscate internals)
-keep class com.neurocore.security.** { *; }
-keep class com.neurocore.ai.** { *; }

# Encrypt strings
-adaptclassstrings
-adaptresourcefilenames
-adaptresourcefilecontents

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep custom views
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }

# Keep Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Obfuscate everything else
-keep,allowobfuscation class com.neurocore.** { *; }
