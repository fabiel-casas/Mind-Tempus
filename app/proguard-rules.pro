# MindTempus R8 release optimization rules
#
# Follow Google Play Vitals DEX code optimization guidelines:
# - Never add -dontoptimize, -dontobfuscate, or broad package wildcards (-keep class foo.** { *; }).
# - Prefer narrow, targeted keep rules with allowshrinking/allowoptimization/allowobfuscation
#   modifiers or Jetpack @Keep annotations only where reflection/JNI genuinely requires them.
# - Library-specific consumer rules (Kotlin Coroutines, Room, Compose, Koin, kotlinx.serialization,
#   Firebase) are automatically merged from their AAR/JAR META-INF/proguard/ descriptors.
#
# Reference: https://developer.android.com/google/play/vitals/code-optimization
