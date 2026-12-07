# Keep kotlinx.serialization classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.medad.writersstudio.data.**$$serializer { *; }
-keepclassmembers class com.medad.writersstudio.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.medad.writersstudio.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
