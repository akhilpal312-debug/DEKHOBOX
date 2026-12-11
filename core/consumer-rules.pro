# Consumer proguard rules for :core module
-keep class kotlin.coroutines.jvm.internal.SpillingKt { *; }
-keep class com.dokar.quickjs.** { *; }
-keep class com.akhil.dekhobox.core.sync.supabase.** { *; }
-keepclassmembers class com.akhil.dekhobox.core.sync.supabase.** { *; }
-keep class com.akhil.dekhobox.core.gifts.** { *; }
-keepclassmembers class com.akhil.dekhobox.core.gifts.** { *; }
