# BouncyCastle providers are resolved by algorithm name at runtime.
-keep class org.bouncycastle.jce.provider.BouncyCastleProvider { *; }
-keep class org.bouncycastle.jcajce.provider.** { *; }
-dontwarn org.bouncycastle.**
-dontwarn javax.naming.**

# Protocol buffer lite generated messages are reflected by the runtime.
-keep class com.google.protobuf.** { *; }
-keep class com.shieldremote.app.protocol.** { *; }
