# ProGuard rules for 中医医案录
-keep class com.tcm.casebook.data.entity.** { *; }
-keep class com.tcm.casebook.data.model.** { *; }
-keepclassmembers class com.tcm.casebook.data.model.** { *; }
-keepattributes *Annotation*, Signature, Exception, InnerClasses
-dontwarn org.apache.poi.**
-dontwarn org.apache.xmlbeans.**
-dontwarn javax.xml.**
-dontwarn org.openxmlformats.**
