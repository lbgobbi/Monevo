# Regras do R8/ProGuard do Monevo (build release, auditoria A2).
#
# Compose, DataStore, Lifecycle e Biometric já trazem regras próprias
# (consumer rules) dentro dos AARs — o R8 as aplica sozinho. As regras
# abaixo são só uma rede de segurança conservadora para o que este app
# usa via reflexão/framework; nada aqui desliga a minificação.

# Atributos que o Kotlin/Compose esperam preservar.
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-renamesourcefileattribute SourceFile
-keepattributes SourceFile, LineNumberTable

# org.json é do framework Android (não vai no APK): só silenciar avisos.
-dontwarn org.json.**
-keep class org.json.** { *; }

# DataStore (Preferences): serialização interna não pode ser renomeada.
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**

# BiometricPrompt: callbacks e classes acessadas pelo framework.
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**

# Activity de entrada (também já é mantida pelo manifesto).
-keep class * extends androidx.activity.ComponentActivity { *; }
-keep class * extends androidx.fragment.app.FragmentActivity { *; }

# Compose: runtime é sensível a renomeação de símbolos internos;
# as consumer rules cobrem o resto (UI/material3 são minificados).
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**
