# Add project specific ProGuard rules here.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.kirbypet.app.model.**$$serializer { *; }
-keepclassmembers class com.kirbypet.app.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.kirbypet.app.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
