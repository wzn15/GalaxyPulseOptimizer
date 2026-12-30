# Shizuku AIDL & UserService
-keep class com.galaxypulse.optimizer.IShellService { *; }
-keep class com.galaxypulse.optimizer.IShellService$Stub { *; }
-keep class com.galaxypulse.optimizer.data.privilege.ShellUserService { *; }
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-dontwarn rikka.shizuku.**
-dontwarn moe.shizuku.**

# libsu
-keep class com.topjohnwu.superuser.** { *; }
-dontwarn com.topjohnwu.superuser.**

# Android services & Quick Settings tiles
-keep class com.galaxypulse.optimizer.service.** { *; }

# Keep enum names used by SharedPreferences persistence
-keepclassmembers enum com.galaxypulse.optimizer.data.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# JSON & Kotlin metadata
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class org.json.** { *; }
