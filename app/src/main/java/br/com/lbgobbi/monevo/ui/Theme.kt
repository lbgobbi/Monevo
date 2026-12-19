package br.com.lbgobbi.monevo.ui

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import br.com.lbgobbi.monevo.data.CorTema
import br.com.lbgobbi.monevo.data.ModoTema
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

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
 * Aparência (v0.3.1, pedido de Luan): o usuário escolhe nos Ajustes
 *  - a fonte da cor: Material You (dynamic color do papel de parede,
 *    Android 12+) ou uma cor predefinida, da qual a paleta inteira —
 *    blocos Expressive inclusive — é gerada a partir da cor-semente;
 *  - o modo: claro, escuro ou seguir o celular (padrão).
 * Em Android < 12 não há dynamic color: Material You cai para o verde
 * Monevo (esquema vibrante da logo #01A51E, com roxo e rosa de apoio).
 */

/** Verde da logo (#01A51E): semente do "Verde Monevo" e reserva do Material You. */
private val VerdeLogo = Color(0xFF01A51E)

/** Cores-semente predefinidas dos Ajustes (null = Material You). */
fun corSemente(cor: CorTema): Color? = when (cor) {
    CorTema.MATERIAL_YOU -> null
    CorTema.VERDE -> VerdeLogo
    CorTema.ROXO -> Color(0xFF7C4DFF)
    CorTema.AZUL -> Color(0xFF2962FF)
    CorTema.ROSA -> Color(0xFFE91E63)
    CorTema.LARANJA -> Color(0xFFF57C00)
    CorTema.VERMELHO -> Color(0xFFD32F2F)
    CorTema.TURQUESA -> Color(0xFF00ACC1)
}

/*
 * Geração de paleta a partir da cor-semente, em HSL: mantém o matiz da
 * semente no primary, gira +45° para o secondary e -55° para o tertiary
 * (blocos Expressive coloridos e harmoniosos) e tinge levemente as
 * superfícies com o matiz da semente. Tons escolhidos para contraste
 * legível em claro e escuro, na linha dos tons do Material 3.
 */
private data class Hsl(val matiz: Float, val saturacao: Float, val luz: Float)

private fun Color.paraHsl(): Hsl {
    val r = red; val g = green; val b = blue
    val maior = max(r, max(g, b)); val menor = min(r, min(g, b))
    val luz = (maior + menor) / 2f
    val delta = maior - menor
    if (delta == 0f) return Hsl(0f, 0f, luz)
    val saturacao = if (luz > 0.5f) delta / (2f - maior - menor)
    else delta / (maior + menor)
    val matiz = when (maior) {
        r -> 60f * (((g - b) / delta) % 6f)
        g -> 60f * ((b - r) / delta + 2f)
        else -> 60f * ((r - g) / delta + 4f)
    }
    return Hsl((matiz + 360f) % 360f, saturacao, luz)
}

private fun corHsl(matiz: Float, saturacao: Float, luz: Float): Color {
    val h = ((matiz % 360f) + 360f) % 360f
    val s = saturacao.coerceIn(0f, 1f)
    val l = luz.coerceIn(0f, 1f)
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r, g, b) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m)
}

private fun esquemaDaSemente(semente: Color, escuro: Boolean): ColorScheme {
    val hsl = semente.paraHsl()
    val h = hsl.matiz
    // Saturação viva, mas sem estourar em cores já muito saturadas.
    val s = hsl.saturacao.coerceIn(0.45f, 0.85f)
    val h2 = h + 45f   // secondary
    val h3 = h - 55f   // tertiary
    return if (!escuro) {
        lightColorScheme(
            primary = corHsl(h, s, 0.36f),
            onPrimary = Color.White,
            primaryContainer = corHsl(h, s * 0.75f, 0.88f),
            onPrimaryContainer = corHsl(h, s, 0.12f),
            secondary = corHsl(h2, s * 0.8f, 0.40f),
            onSecondary = Color.White,
            secondaryContainer = corHsl(h2, s * 0.65f, 0.90f),
            onSecondaryContainer = corHsl(h2, s * 0.8f, 0.14f),
            tertiary = corHsl(h3, s * 0.85f, 0.40f),
            onTertiary = Color.White,
            tertiaryContainer = corHsl(h3, s * 0.7f, 0.90f),
            onTertiaryContainer = corHsl(h3, s * 0.85f, 0.14f),
            background = corHsl(h, s * 0.35f, 0.98f),
            onBackground = corHsl(h, s * 0.4f, 0.10f),
            surface = corHsl(h, s * 0.35f, 0.98f),
            onSurface = corHsl(h, s * 0.4f, 0.10f),
            surfaceVariant = corHsl(h, s * 0.4f, 0.92f),
            onSurfaceVariant = corHsl(h, s * 0.35f, 0.34f),
            surfaceTint = corHsl(h, s, 0.36f),
            outline = corHsl(h, s * 0.3f, 0.52f),
            outlineVariant = corHsl(h, s * 0.35f, 0.82f),
            inverseSurface = corHsl(h, s * 0.4f, 0.20f),
            inverseOnSurface = corHsl(h, s * 0.35f, 0.95f),
            inversePrimary = corHsl(h, s * 0.8f, 0.80f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = corHsl(h, s * 0.35f, 0.96f),
            surfaceContainer = corHsl(h, s * 0.38f, 0.94f),
            surfaceContainerHigh = corHsl(h, s * 0.4f, 0.92f),
            surfaceContainerHighest = corHsl(h, s * 0.42f, 0.90f),
        )
    } else {
        darkColorScheme(
            primary = corHsl(h, s * 0.85f, 0.78f),
            onPrimary = corHsl(h, s, 0.16f),
            primaryContainer = corHsl(h, s * 0.8f, 0.32f),
            onPrimaryContainer = corHsl(h, s * 0.75f, 0.90f),
            secondary = corHsl(h2, s * 0.7f, 0.80f),
            onSecondary = corHsl(h2, s * 0.8f, 0.16f),
            secondaryContainer = corHsl(h2, s * 0.65f, 0.30f),
            onSecondaryContainer = corHsl(h2, s * 0.65f, 0.90f),
            tertiary = corHsl(h3, s * 0.75f, 0.80f),
            onTertiary = corHsl(h3, s * 0.85f, 0.16f),
            tertiaryContainer = corHsl(h3, s * 0.7f, 0.30f),
            onTertiaryContainer = corHsl(h3, s * 0.7f, 0.90f),
            background = corHsl(h, s * 0.35f, 0.07f),
            onBackground = corHsl(h, s * 0.3f, 0.90f),
            surface = corHsl(h, s * 0.35f, 0.07f),
            onSurface = corHsl(h, s * 0.3f, 0.90f),
            surfaceVariant = corHsl(h, s * 0.35f, 0.22f),
            onSurfaceVariant = corHsl(h, s * 0.3f, 0.74f),
            surfaceTint = corHsl(h, s * 0.85f, 0.78f),
            outline = corHsl(h, s * 0.3f, 0.55f),
            outlineVariant = corHsl(h, s * 0.3f, 0.30f),
            inverseSurface = corHsl(h, s * 0.3f, 0.90f),
            inverseOnSurface = corHsl(h, s * 0.4f, 0.15f),
            inversePrimary = corHsl(h, s, 0.40f),
            surfaceContainerLowest = corHsl(h, s * 0.35f, 0.04f),
            surfaceContainerLow = corHsl(h, s * 0.35f, 0.10f),
            surfaceContainer = corHsl(h, s * 0.35f, 0.13f),
            surfaceContainerHigh = corHsl(h, s * 0.35f, 0.17f),
            surfaceContainerHighest = corHsl(h, s * 0.35f, 0.22f),
        )
    }
}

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
    modo: ModoTema = ModoTema.SISTEMA,
    cor: CorTema = CorTema.MATERIAL_YOU,
    conteudo: @Composable () -> Unit,
) {
    val escuro = when (modo) {
        ModoTema.SISTEMA -> isSystemInDarkTheme()
        ModoTema.CLARO -> false
        ModoTema.ESCURO -> true
    }
    val context = LocalContext.current
    val semente = corSemente(cor)
    val cores = when {
        // Cor predefinida: paleta gerada da semente, claro e escuro.
        semente != null -> esquemaDaSemente(semente, escuro)
        // Material You: cores dinâmicas do Android (papel de parede).
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (escuro) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        // Android < 12 sem dynamic color: verde Monevo.
        else -> esquemaDaSemente(VerdeLogo, escuro)
    }
    // Ícones da barra de status/navegação acompanham o modo escolhido,
    // mesmo quando ele difere do modo do celular.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val janela = (view.context as? Activity)?.window
            if (janela != null) {
                val controlador = WindowCompat.getInsetsController(janela, view)
                controlador.isAppearanceLightStatusBars = !escuro
                controlador.isAppearanceLightNavigationBars = !escuro
            }
        }
    }
    MaterialTheme(
        colorScheme = cores,
        shapes = FormasExpressivas,
        typography = TipografiaExpressiva,
        content = conteudo,
    )
}
