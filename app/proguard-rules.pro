# Release R8 configuration for Falush (فالش / فالوش)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Ensure SavedStateViewModelFactory reflection constructor lookup succeeds under R8 full mode
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
    public <init>(android.app.Application, androidx.lifecycle.SavedStateHandle);
}

# Strip verbose debug logs in release builds.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
