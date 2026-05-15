# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.raktaseva.**$$serializer { *; }
-keepclassmembers class com.raktaseva.** { *** Companion; }
-keepclasseswithmembers class com.raktaseva.** { kotlinx.serialization.KSerializer serializer(...); }
