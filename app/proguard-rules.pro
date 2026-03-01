# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keepattributes SourceFile,LineNumberTable
-keep class com.google.firebase.crashlytics.** { *; }

# Keep all classes that are annotated with @Serializable
-keep public class * implements kotlinx.serialization.KSerializer { *; }
-keep class * { @kotlinx.serialization.Serializable <fields>; }-keep @kotlinx.serialization.Serializable class * { *; }

# --- Explicitly keep data model classes and their members ---
-keepclassmembers class com.vraj.kaaditiri.data.models.** { *; }
-keep class com.vraj.kaaditiri.data.models.** { *; }