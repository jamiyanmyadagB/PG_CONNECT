# PGConnect ProGuard / R8 Keep Rules
# These rules ensure essential classes are not minified/released

# Retrofit interfaces
-keepclassmembers class * {
    @retrofit2.http.* *;
}

# OkHttp
-keep class com.squareup.okhttp3.** { *; }
-keep interface com.squareup.okhttp3.** { *; }

# Kotlin serialization
-keep class kotlinx.serialization.json.** { *; }

# Hilt

# Room
-keep @androidx.room.Entity class * {
    * get;
    * set;
}

# Material 3 / Compose
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.platform.* { *; }
-keep class androidx.compose.material3.* { *; }

# Retrofit converters
-keep class com.fasterxml.jackson.module.kotlin.** { *; }

# EncryptedSharedPreferences (Keystore)
-keep class android.security.keystore.** { *; }

# Razorpay SDK
-keep class com.razorpay.** { *; }

# Firebase/Messaging
-keep class com.google.firebase.messaging.** { *; }

# AI client
-keep class com.pgconnect.api.ai.** { *; }

# Design system
-keep class com.pgconnect.app.designsystem.** { *; }

# Security: do not leak PII/tokens in logs
-keepclassmembers class com.pgconnect.api.common.** { *; }

# Keep all model classes that are serialized/deserialized
-keep class com.pgconnect.api.resident.model.** { *; }
-keep class com.pgconnect.api.owner.model.** { *; }
-keep class com.pgconnect.api.caretaker.model.** { *; }
-keep class com.pgconnect.api.visitor.model.** { *; }
-keep class com.pgconnect.api.audit.model.** { *; }

# Allow desk clock and alarm to work
-keep class * implements android.os.Parcelable { *; }

# Keep enum constants
-keep enum * { *; }


# Print configuration mapping for debugging (release only)
-printmapping mapping.txt
-dontwarn com.google.errorprone.annotations.**
-dontwarn com.google.crypto.tink.**
