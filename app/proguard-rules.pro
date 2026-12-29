# HexDeck R8 / ProGuard rules

# Preserve line numbers for crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,*Annotation*

# Keep all Firestore DTOs and domain models used in serialization/deserialization
-keep class com.example.model.** { *; }
-keepclassmembers class com.example.model.** { *; }

# Keep @androidx.annotation.Keep classes and members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Keep Firestore DocumentId / ServerTimestamp annotated fields
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.ServerTimestamp *;
}
