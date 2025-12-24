# SQLCipher rules
-keep class net.zetetic.** { *; }
-dontwarn net.zetetic.**

# Room rules
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.**

# Keep Kotlin metadata
-keepclassmembers class ** {
    ** CREATOR;
}

-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes SourceFile,LineNumberTable

# Security library
-keep class androidx.security.crypto.** { *; }
