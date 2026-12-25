-keep public class com.google.android.gms.* { public *; }
-keepnames @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembernames class * {
    @com.google.android.gms.common.annotation.KeepName *;
}

-keep @interface androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclasseswithmembers class * { @androidx.annotation.Keep *; }

# R8 removes the constructor call of an unused library object but keeps its new-instance.
# ART registers the finalizer at allocation, so such a Path is finalized with mNativePath == 0,
# and on Android 6-7.1 the native Path finalizer dereferences it (SIGSEGV in FinalizerDaemon).
# Calls to kept constructors are never dropped, and kept Path fields keep their constructed values.
-keepclassmembers class * extends android.graphics.Path {
    <init>(...);
}
-keepclassmembers,allowobfuscation class * {
    android.graphics.Path *;
    android.graphics.Path[] *;
}

# org.webrtc and org.jni_zero: TMessagesProj_Modules/webrtc/consumer-rules.pro
# org.telegram.messenger: only the names that native code and reflection resolve at runtime.
# Before changing these rules see TMessagesProj/proguard-checklist.md and run Tools/r8_keep_check.py.
# Static JNI exports Java_org_telegram_messenger_<Class>_<method> (Utilities, Intro, MediaController, MrzRecognizer).
-keepclasseswithmembers,includedescriptorclasses class org.telegram.messenger.* {
    native <methods>;
}
# gifvideo.cpp: FindClass + GetMethodID, called from the native reader.
-keep class org.telegram.messenger.AnimatedFileDrawableStream {
    int read(int, int);
    void cancel();
    boolean isFinishedLoadingFile();
    boolean isCanceled();
    java.lang.String getFinishedFilePath();
}
# NotificationBadge.BADGERS holds class literals, instances are made with Class.newInstance().
-keep class org.telegram.messenger.NotificationBadge$* implements org.telegram.messenger.NotificationBadge$Badger {
    <init>();
}
-keep class org.telegram.messenger.camera.* { *; }
-keep class org.telegram.messenger.secretmedia.* { *; }
-keep class org.telegram.messenger.support.* { *; }
-keep class org.telegram.messenger.support.* { *; }
-keep class org.telegram.messenger.time.* { *; }
-keep class org.telegram.messenger.video.* { *; }
-keep class org.telegram.messenger.voip.* { *; }
-keep class org.telegram.SQLite.** { *; }
-keep class org.telegram.tgnet.ConnectionsManager { *; }
-keep class org.telegram.tgnet.NativeByteBuffer { *; }
-keep class org.telegram.tgnet.RequestTimeDelegate { *; }
-keep class org.telegram.tgnet.RequestDelegate { *; }
-keep class org.telegram.ui.Stories.recorder.FfmpegAudioWaveformLoader { *; }
-keep class androidx.mediarouter.app.MediaRouteButton { *; }
-keepclassmembers class ** {
    @android.webkit.JavascriptInterface <methods>;
}

-keep class org.telegram.utils.code.highlight.PrismaHighlighter {
    private static native <methods>;
}

# https://developers.google.com/ml-kit/known-issues#android_issues
-keep class com.google.mlkit.nl.languageid.internal.LanguageIdentificationJni { *; }

# WidgetSandbox: JNI_OnLoad uses RegisterNatives; backend methods are called by native workers.
-keep class org.telegram.utils.twidget.WidgetSandboxNative { *; }
# The client's share (filters, gesture arbiter) in the client library: static Java_* exports, resolved by name.
-keepclasseswithmembers,includedescriptorclasses class org.telegram.utils.twidget.WidgetClientNative {
    native <methods>;
}
-keep class org.telegram.utils.twidget.WidgetSandboxBackend { *; }
# The isolated engine process's backend (WidgetEngineService): the same JNI callbacks.
-keep class org.telegram.utils.twidget.WidgetEngineBackend { *; }
# The app zygote instantiates it by the name in the manifest (android:zygotePreloadName).
-keep class org.telegram.utils.twidget.WidgetEnginePreload { *; }

# Huawei Services
-keep class com.huawei.hianalytics.**{ *; }
-keep class com.huawei.updatesdk.**{ *; }
-keep class com.huawei.hms.**{ *; }

# Don't warn about checkerframework and Kotlin annotations
-dontwarn org.checkerframework.**
-dontwarn javax.annotation.**

-keep class io.nano.tex.** {*;}

-keep class org.telegram.tgnet.** { *; }

# JLatexMath: macro/atom classes are loaded reflectively by Class.forName
-keep class org.scilab.forge.jlatexmath.** { *; }
-keep class ru.noties.jlatexmath.** { *; }
-dontwarn org.scilab.forge.jlatexmath.**

# Use -keep to explicitly keep any other classes shrinking would remove
#-dontoptimize
#-dontobfuscate
# SealGram: org.sealgram/Seal* classes are plain app code called directly from
# our own hooks (normal method calls), never looked up by name via reflection
# or declared in the manifest — so R8 is free to rename/inline/shrink them
# like any other class. Only the specific STOCK Telegram members that our
# code reaches via reflection (below) need their names kept stable.
-keepclassmembers class org.telegram.messenger.MessageObject { public *; }
-keepclassmembers class org.telegram.messenger.SendMessagesHelper$SendMessageParams { public *; }
-keepclassmembers class org.telegram.tgnet.TLRPC$User { public *; }
-keepclassmembers class org.telegram.messenger.NotificationCenter { public static int didReceiveNewMessages; }
-keepclassmembers class org.telegram.messenger.ApplicationLoader { public static android.content.Context applicationContext; }
-keepclassmembers class org.telegram.ui.LaunchActivity { public static org.telegram.ui.LaunchActivity instance; public static org.telegram.ui.ActionBar.BaseFragment getSafeLastFragment(); }
-keepclassmembers class org.telegram.ui.SessionsActivity { public <init>(int); }
-keepclassmembers class org.telegram.ui.ChatActivity { public void showAlert(java.lang.String, java.lang.String); private long dialog_id; private java.lang.Runnable hideAlertViewRunnable; }
-keepclassmembers class org.telegram.ui.ActionBar.AlertDialog { public android.view.View getButton(int); }
-keepclassmembers class org.telegram.ui.ActionBar.BaseFragment { public boolean presentFragment(org.telegram.ui.ActionBar.BaseFragment); }
-keepclassmembers class org.telegram.messenger.MessagesController { public static org.telegram.messenger.MessagesController getInstance(int); public org.telegram.tgnet.TLRPC$User getUser(java.lang.Long); }
-keepclassmembers class org.telegram.messenger.AndroidUtilities { public static void runOnUIThread(java.lang.Runnable, long); public static void cancelRunOnUIThread(java.lang.Runnable); public static boolean openForView(java.io.File, java.lang.String, java.lang.String, android.app.Activity, org.telegram.ui.ActionBar.Theme$ResourcesProvider, boolean); }
-keepclassmembers class org.telegram.messenger.LocaleController { public static org.telegram.messenger.LocaleController getInstance(); public org.telegram.messenger.LocaleController$LocaleInfo getCurrentLocaleInfo(); }
-keepclassmembers class org.telegram.messenger.LocaleController$LocaleInfo { public java.lang.String shortName; }

# SealGram: these classes are looked up by name with Class.forName(String),
# so the CLASS NAME must stay stable (plain -keep with no member list does
# exactly that — it stops the class being renamed or stripped, nothing
# more). Their members are NOT exempted here: only the exact reflected
# members pinned above by -keepclassmembers keep their names; everything
# else in these classes (private fields/methods, unused members) is still
# free to be renamed or removed by R8.
-keep class org.telegram.messenger.AndroidUtilities
-keep class org.telegram.messenger.LocaleController
-keep class org.telegram.messenger.MessagesController
-keep class org.telegram.messenger.NotificationCenter
-keep class org.telegram.ui.SessionsActivity
-keep class org.telegram.ui.ActionBar.BaseFragment
-keep class org.telegram.ui.ChatActivity
-keep class org.telegram.ui.ActionBar.AlertDialog

-keep class org.luaj.vm2.** { *; }
-dontwarn org.luaj.vm2.**
-dontwarn org.apache.bcel.**
-dontwarn javax.script.**

# Harder obfuscation (standard R8 flags, no anti-debug/anti-tamper):
# flatten every renamed class into one package so the guard/crypt/grammar/
# spy/account package layout no longer leaks the app's structure, run more
# optimization passes, and let R8 widen access modifiers to merge/inline
# more aggressively. Line numbers are kept (mapped back locally from each
# build's own mapping.txt) so SealGram's own CrashLog is still useful to us;
# only the source file name shown in traces is scrubbed.
-repackageclasses ''
-allowaccessmodification
-overloadaggressively
-optimizationpasses 5
-renamesourcefileattribute ""
-keepattributes SourceFile,LineNumberTable,Signature,Exceptions,InnerClasses,EnclosingMethod
