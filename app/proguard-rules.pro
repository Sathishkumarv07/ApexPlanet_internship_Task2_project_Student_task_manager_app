# Keep Firebase & Firestore
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Keep Retrofit & Gson
-keep class com.squareup.retrofit2.** { *; }
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep Task & User models
-keep class com.example.studenttaskmanager.model.** { *; }
-keep class com.example.studenttaskmanager.api.** { *; }
