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

##---------------Begin: proguard configuration for Retrofit  ----------
# Retrofit does reflection on generic parameters. InnerClasses is required to use Signature and
# EnclosingMethod is required to use InnerClasses.
-keepattributes Signature, InnerClasses, EnclosingMethod

# Retrofit does reflection on method and parameter annotations.
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Retain service method parameters when optimizing.
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Ignore annotation used for build tooling.
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement

# Ignore JSR 305 annotations for embedding nullability information.
-dontwarn javax.annotation.**

# Guarded by a NoClassDefFoundError try/catch and only used when on the classpath.
-dontwarn kotlin.Unit

# Top-level functions that can only be used by Kotlin.
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn ly.img.android.pesdk$*

# With R8 full mode, it sees no subtypes of Retrofit interfaces since they are created with a Proxy
# and replaces all potential values with null. Explicitly keeping the interfaces prevents this.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>
##---------------End: proguard configuration for Retrofit  ----------


##---------------Begin: proguard configuration for Gson  ----------
# Gson uses generic type information stored in a class file when working with fields. Proguard
# removes such information by default, so configure it to keep all of it.
-keepattributes Signature

# For using GSON @Expose annotation
-keepattributes *Annotation*

# Gson specific classes
-dontwarn sun.misc.**
#-keep class com.google.gson.stream.** { *; }

# Application classes that will be serialized/deserialized over Gson
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.GameSetupStreamOptionsResponse { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.streamView.model.StreamSelections { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.streamView.InfoBar { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.streamView.InfoBarType { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.streamView.UserInfoType { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.streamView.UserInfo { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerFBAuthParam { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthParam { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerTwitchAuthParam { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.StreamMeDataResponse { <fields>; }
-keep class gg.turnip.streamer.network.data.CreateStreamRequest { <fields>; }
-keep class gg.turnip.streamer.network.enitity.UserInfo { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGameDescResponse { <fields>; }
-keep class gg.turnip.streamer.network.data.CreateStreamResponse { <fields>; }
-keep class gg.turnip.streamer.network.data.TurnipResponse { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.StreamDescParam { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.StreamerGameSelectFragment { <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.Data{ <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.Moods{ <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.Games{ <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameStreamDescription.Data{ <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.MeData{ <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.SocialInfo{ <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount{ <fields>; }
-keep class gg.turnip.streamer.ui.streamSetup.gameSelect.Statistics{ <fields>; }
-keep class gg.turnip.streamer.db.InfoBar{ <fields>; }
-keep class gg.turnip.streamer.network.data.CreateStreamResponse{ <fields>; }
-keep class gg.turnip.streamer.network.data.Data{ <fields>; }
-keep class gg.turnip.streamer.network.data.Rtmp{ <fields>; }
-keep class gg.turnip.streamer.network.data.CreateStreamRequestData{ <fields>; }
-keep class gg.turnip.streamer.network.data.InfoBar{ <fields>; }
-keep class gg.turnip.streamer.network.data.Attributes{ <fields>; }
-keep class gg.turnip.streamer.network.data.Video{ <fields>; }
-keep class gg.turnip.streamer.network.data.Audio{ <fields>; }
-keep class gg.turnip.streamer.network.data.Widget{ <fields>; }
-keep class gg.turnip.streamer.network.data.Device{ <fields>; }
-keep class gg.turnip.streamer.network.data.Os{ <fields>; }
-keep class gg.turnip.streamer.network.data.Screen{ <fields>; }
-keep class gg.turnip.streamer.network.data.App{ <fields>; }
-keep class gg.turnip.streamer.network.data.Config{ <fields>; }
-keep class gg.turnip.streamer.network.remote.ErrorResponse{ <fields>; }
-keep class gg.turnip.streamer.network.remote.Error{ <fields>; }
-keep class gg.turnip.streamer.ui.user.EmailParam{ <fields>; }
-keep class gg.turnip.streamer.network.data.ClientRTMPUpdate{ <fields>; }
-keep class gg.turnip.streamer.network.data.ClientRTMPPublish{ <fields>; }
-keep class gg.turnip.streamer.network.data.ClientRTMPPublishDone{ <fields>; }


-keepnames class com.rooms.network.*
-keepnames class com.rooms.service.event.*
-keepnames class com.rooms.util.*
-keepnames class com.rooms.ui.*
-keepnames class gg.turnip.android.ui.*

-keep class com.rooms.network.data.roomList.RoomsListResponse{<fields>;}
-keep class com.rooms.network.data.roomList.RoomsList{<fields>;}
-keep class com.rooms.network.data.roomList.Room{<fields>;}
-keep class com.rooms.network.data.roomList.Members{<fields>;}
-keep class com.rooms.network.data.roomList.OtherRooms{<fields>;}
-keep class com.rooms.network.data.roomInvite.InvitedRoomDetails{<fields>;}
-keep class com.rooms.network.data.roomInvite.JoinRoomResponse{<fields>;}
-keep class com.rooms.network.data.roomInvite.RoomInviteDetails{<fields>;}
-keep class com.rooms.network.data.pusher.RoomPusherEvent{<fields>;}

-keepnames class gg.turnip.streamer.*
-keepnames class gg.turnip.in_app_notification.ui.*
-keepnames class com.turnipstyle.bottomsheet.*


# Prevent proguard from stripping interface information from TypeAdapter, TypeAdapterFactory,
# JsonSerializer, JsonDeserializer instances (so they can be used in @JsonAdapter)
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
# Prevent R8 from leaving Data object members always null
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

-keepclassmembers enum * { *; }
##---------------End: proguard configuration for Gson  ----------



##---------------Start: proguard configuration for glide  ----------
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}

# Uncomment for DexGuard only
#-keepresourcexmlelements manifest/application/meta-data@value=GlideModule
##---------------End: proguard configuration for Glide  ----------

# recommened in Branch.io sdk documentation
-keep class com.google.android.gms.** { *; }
-keep class com.facebook.applinks.** { *; }
-keepclassmembers class com.facebook.applinks.** { *; }
-keep class com.facebook.FacebookSdk { *; }
-keep class io.agora.**{*;}


# Show unobfuscated logs on Firebase.
-keepattributes SourceFile,LineNumberTable        # Keep file names and line numbers.
-keep public class * extends java.lang.Exception  # Optional: Keep custom exceptions.
-keepclassmembers class com.google.firebase.database.GenericTypeIndicator { *; }

# Razor pay
-keepclassmembers class * {
  @android.webkit.JavascriptInterface <methods>;
}

-keepattributes JavascriptInterface

-keepattributes *Annotation*

-dontwarn com.razorpay.**
-dontwarn com.google.firebase.crashlytics.**
-dontwarn ly.img.android.**
-dontwarn org.slf4j.impl.**
-dontwarn com.google.protobuf.**

-keep class com.razorpay.** {*;}

-keep class com.appsflyer.** { *; }
-keep public class com.miui.referrer.** {*;}


-optimizations !method/inlining/*

-keepclasseswithmembers class * {
    public void onPayment*(...);
}


-keep class com.blongho.** {*;}
-keep interface com.blongho.**

-keep class ly.img.android.pesdk.*
-keep class ly.img.android.pesdk.** {*;}

-keep class ly.img.android.pesdk.ui.model.*
-keep class ly.img.android.pesdk.ui.model.** {*;}
-keep public class com.miui.referrer.** {*;}
-keepattributes *Annotation*

#
#If you
#keep the line number information , uncomment this to
# hide the original source file name.
# -renamesourcefileattribute SourceFile
-keeppackagenames com.blongho.country_data
-keepclassmembers class com.blongho.country_data.* {public *;}
-keep class com.blongho.country_data.R$* {*;}

-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken
-keep public class * implements java.lang.reflect.Type
# RenderScript
-keepclasseswithmembernames class * {
native <methods>;
}
-keep class androidx.renderscript.** { *; }
-keep class ly.img.android.pesdk.** { *; }
-keep class info.mqtt.android.service.** { *;}
-dontwarn ly.img.android.pesdk.$*

# Keep generic signature of Call, Response (R8 full mode strips signatures from non-kept items).
 -keep,allowobfuscation,allowshrinking interface retrofit2.Call
 -keep,allowobfuscation,allowshrinking class retrofit2.Response

 -keep class org.eclipse.paho.clent.mqttv3.** {*;}
 -keep class org.eclipse.paho.client.mqttv3.*$* { *; }
 -keep class org.eclipse.paho.client.mqttv3.logging.JSR47Logger { *; }

 # With R8 full mode generic signatures are stripped for classes that are not
 # kept. Suspend functions are wrapped in continuations where the type argument
 # is used.
 -keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
