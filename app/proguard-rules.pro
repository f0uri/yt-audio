# Rules for NewPipe Extractor
-keep class org.schabi.newpipe.extractor.timeago.patterns.** { *; }
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.classfile.ClassFileWriter
-dontwarn org.mozilla.javascript.tools.**

# Rhino (NewPipe's JS engine) references desktop-Java classes that do not
# exist on Android — R8 fails the build on them unless they are ignored.
# Round 1 (run #95): java.beans, java.sql, java.lang.management, java.lang.instrument.
# Round 2 (run #96): javax.script (Rhino's JSR-223 engine) and jdk.dynalink
# (Rhino's optimizer) — plus java.awt / javax.swing pre-emptively, which
# Rhino's tools/debugger reference.
-dontwarn java.beans.**
-dontwarn java.lang.instrument.**
-dontwarn java.lang.management.**
-dontwarn java.lang.ref.Reference
-dontwarn java.sql.**
-dontwarn javax.script.**
-dontwarn jdk.dynalink.**
-dontwarn java.awt.**
-dontwarn javax.swing.**

# Keep NewPipe Extractor entry points (uses reflection in places)
-keep class org.schabi.newpipe.extractor.** { *; }
-keepclassmembers class org.schabi.newpipe.extractor.** { *; }

# Keep the app's model classes and ViewModel (referenced from UI / JSON)
-keep class com.youssef.naghma.data.** { *; }
-keep class com.youssef.naghma.NaghmaViewModel { *; }
