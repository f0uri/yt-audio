# Rules for NewPipe Extractor
-keep class org.schabi.newpipe.extractor.timeago.patterns.** { *; }
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.classfile.ClassFileWriter
-dontwarn org.mozilla.javascript.tools.**

# Keep NewPipe Extractor entry points (uses reflection in places)
-keep class org.schabi.newpipe.extractor.** { *; }
-keepclassmembers class org.schabi.newpipe.extractor.** { *; }

# Keep the app's model classes and ViewModel (referenced from UI / JSON)
-keep class com.youssef.naghma.data.** { *; }
-keep class com.youssef.naghma.NaghmaViewModel { *; }
