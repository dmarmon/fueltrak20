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

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# KEEP Home.vehicle and all its methods (prevents R8 mis-optimization)
-keep class Home {
    *;
}

-keep class * extends com.example.fueltrak20.Home$Vehicle {
    *;
}

# Also keep all nested classes inside HideVehicle
-keepclassmembers class com.example.fueltrak20.HideVehicle {
    *;
}

-keepclassmembers class com.example.fueltrak20.HideVehicle$* {
    *;
}