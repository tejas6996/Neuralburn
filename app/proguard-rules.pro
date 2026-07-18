# Keep Kotlin Serialization metadata.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep @Serializable model classes and their serializers.
-keep,includedescriptorclasses class com.neuralburn.**$$serializer { *; }
-keepclassmembers class com.neuralburn.** {
    *** Companion;
}
-keepclasseswithmembers class com.neuralburn.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
