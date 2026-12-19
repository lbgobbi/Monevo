package br.com.lbgobbi.monevo.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Material 3 Expressive (pedido de Luan, v0.3.0): a versão da biblioteca
 * Material3 neste projeto (1.3, BOM 2024.09.03) ainda não expõe as APIs
 * Expressive oficiais (MaterialShapes, ButtonGroup, FAB menu etc., que
 * chegaram na linha 1.4). Então a linguagem é aproximada com o que a lib
 * já oferece: shapes bem arredondadas, tipografia grande e pesada nos
 * valores/títulos, cores vibrantes em blocos grandes (primary/secondary/
 * tertiary e seus containers) e componentes em pílula. Quando a matriz
 * AGP/Kotlin/BOM subir, dá para trocar pelas APIs oficiais sem mudar o
 * desenho.
 *
 * Dynamic color (Material You) continua sendo a base no Android 12+;
 * abaixo disso, esquema vibrante derivado do verde da logo (#01A51E)
 * com roxo e rosa de apoio, na linha das referências do Luan.
 */

private val VerdeLogo = Color(0xFF01A51E)

private val EsquemaClaro = lightColorScheme(
    primary = VerdeLogo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB9F2C2),
    onPrimaryContainer = Color(0xFF002106),
    secondary = Color(0xFF5B4BD6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3DEFF),
    onSecondaryContainer = Color(0xFF1B0F5C),
    tertiary = Color(0xFFC2185B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9E4),
    onTertiaryContainer = Color(0xFF3E0018),
)

private val EsquemaEscuro = darkColorScheme(
    primary = Color(0xFF6DDB7E),
    onPrimary = Color(0xFF00390C),
    primaryContainer = Color(0xFF005313),
    onPrimaryContainer = Color(0xFFB9F2C2),
    secondary = Color(0xFFC6BEFF),
    onSecondary = Color(0xFF2C1E8F),
    secondaryContainer = Color(0xFF4232A8),
    onSecondaryContainer = Color(0xFFE3DEFF),
    tertiary = Color(0xFFFFB1C8),
    onTertiary = Color(0xFF5E1130),
    tertiaryContainer = Color(0xFF7E2747),
    onTertiaryContainer = Color(0xFFFFD9E4),
)

/** Cantos bem arredondados em tudo: a assinatura do Expressive. */
private val FormasExpressivas = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

/** Tipografia expressiva: valores e títulos grandes e pesados. */
private val TipografiaExpressiva = Typography(
    displayLarge = TextStyle(
        fontSize = 57.sp, lineHeight = 64.sp, fontWeight = FontWeight.ExtraBold,
    ),
    displayMedium = TextStyle(
        fontSize = 45.sp, lineHeight = 52.sp, fontWeight = FontWeight.ExtraBold,
    ),
    displaySmall = TextStyle(
        fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.ExtraBold,
    ),
    headlineLarge = TextStyle(
        fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold,
    ),
    headlineMedium = TextStyle(
        fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold,
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold,
    ),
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
    MaterialTheme(
        colorScheme = cores,
        shapes = FormasExpressivas,
        typography = TipografiaExpressiva,
        content = conteudo,
    )
}
