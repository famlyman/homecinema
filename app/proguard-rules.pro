# Keep Compose symbols
-keep class androidx.compose.** { *; }
-keep class org.jetbrains.compose.** { *; }

# Keep Moshi adapters
-keep class com.squareup.moshi.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json *;
}

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep OkHttp
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep Coil
-keep class coil3.** { *; }

# Keep Kotlinx datetime
-keep class kotlinx.datetime.** { *; }

# Keep our models
-keep class com.clay.homecinema.model.** { *; }
-keep class com.clay.homecinema.data.** { *; }