package br.com.lbgobbi.monevo.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/*
 * Material You: no Android 12+ (API 31) as cores vêm do papel de parede do
 * aparelho (dynamic color). Abaixo disso, usa o verde da logo (#01A51E)
 * como cor-semente do esquema. Modo escuro segue o sistema.
 */

private val VerdeLogo = Color(0xFF01A51E)

private val EsquemaClaro = lightColorScheme(
    primary = VerdeLogo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB9F2C2),
    onPrimaryContainer = Color(0xFF002106),
    secondary = Color(0xFF4C6350),
    tertiary = Color(0xFF3A656C),
)

private val EsquemaEscuro = darkColorScheme(
    primary = Color(0xFF6DDB7E),
    onPrimary = Color(0xFF00390C),
    primaryContainer = Color(0xFF005313),
    onPrimaryContainer = Color(0xFFB9F2C2),
    secondary = Color(0xFFB3CCB6),
    tertiary = Color(0xFFA1CED6),
)

@Composable
fun MonevoTheme(
    escuro: Boolean = isSystemInDarkTheme(),
    conteudo: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val cores = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (escuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        escuro -> EsquemaEscuro
        else -> EsquemaClaro
    }
    MaterialTheme(colorScheme = cores, content = conteudo)
}
