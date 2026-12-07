# Keep Kotlin serialization classes for backup/restore
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.hypermile.app.data.backup.**$$serializer { *; }
-keepclassmembers class com.hypermile.app.data.backup.** {
    *** Companion;
}
-keepclasseswithmembers class com.hypermile.app.data.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}
