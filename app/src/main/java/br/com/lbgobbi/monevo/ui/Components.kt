package br.com.lbgobbi.monevo.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.lbgobbi.monevo.data.Cartao
import br.com.lbgobbi.monevo.data.Lancamento
import br.com.lbgobbi.monevo.data.TipoLancamento
import br.com.lbgobbi.monevo.data.fmtData
import br.com.lbgobbi.monevo.data.vencido
import java.text.NumberFormat
import java.util.Locale

val MESES = listOf(
    "janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho",
    "agosto", "setembro", "outubro", "novembro", "dezembro"
)

private val formatoBrl: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

/**
 * Ocultar valores (B5): quando ligado, todo valor exibido via [brl] vira
 * "R$ ••••". Provido no topo do MonevoApp a partir de `Dados.ocultarValores`.
 * Campos de edição (CampoMoeda) não passam por aqui de propósito: quem está
 * digitando precisa conferir o valor.
 */
val LocalOcultarValores = compositionLocalOf { false }

/** Centavos -> "R$ 1.234,56" (ou "R$ ••••" com ocultar valores ligado). */
@Composable
fun brl(centavos: Long): String =
    if (LocalOcultarValores.current) "R$ ••••"
    else formatoBrl.format(centavos / 100.0)

/** Centavos -> texto da máscara, sem o "R$": 132 -> "1,32". */
fun mascaraTexto(centavos: Long): String {
    if (centavos == 0L) return ""
    val sinal = if (centavos < 0) "-" else ""
    val abs = kotlin.math.abs(centavos)
    val reais = (abs / 100).toString()
    val comMilhar = reais.reversed().chunked(3).joinToString(".").reversed()
    return "%s%s,%02d".format(sinal, comMilhar, abs % 100)
}

/**
 * Campo de moeda com máscara brasileira da direita para a esquerda:
 * digitar 1 = 0,01; 3 = 0,13; 2 = 1,32. Backspace volta um dígito.
 */
@Composable
fun CampoMoeda(
    rotulo: String,
    centavos: Long,
    aoMudar: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = mascaraTexto(centavos),
        onValueChange = { texto ->
            val digitos = texto.filter { it.isDigit() }.trimStart('0')
            aoMudar(if (digitos.isEmpty()) 0L else digitos.take(15).toLong())
        },
        label = { Text(rotulo) },
        prefix = { Text("R$ ") },
        placeholder = { Text("0,00") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Card de seção Expressive: cantos de 32dp e, opcionalmente, bloco de cor
 * cheio (container) com o conteúdo na cor "on" correspondente.
 */
@Composable
fun CartaoSecao(
    titulo: String,
    modifier: Modifier = Modifier,
    corContainer: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    corConteudo: Color = MaterialTheme.colorScheme.onSurface,
    conteudo: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = corContainer,
            contentColor = corConteudo,
        ),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(12.dp))
            conteudo()
        }
    }
}

/** Paleta expressiva rotativa para cards coloridos (metas, categorias). */
@Composable
fun corExpressiva(indice: Int): Pair<Color, Color> {
    val cs = MaterialTheme.colorScheme
    val pares = listOf(
        cs.primaryContainer to cs.onPrimaryContainer,
        cs.secondaryContainer to cs.onSecondaryContainer,
        cs.tertiaryContainer to cs.onTertiaryContainer,
    )
    return pares[((indice % pares.size) + pares.size) % pares.size]
}

@Composable
fun Vazio(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

/** Barra grossa em pílula, animada — assinatura do Expressive. */
@Composable
fun BarraProgresso(
    fracao: Float,
    modifier: Modifier = Modifier,
    cor: Color = MaterialTheme.colorScheme.primary,
    corTrilha: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val animada by animateFloatAsState(
        targetValue = fracao.coerceIn(0f, 1f),
        label = "barraProgresso",
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(50))
            .background(corTrilha)
    ) {
        Box(
            Modifier
                .fillMaxWidth(animada)
                .height(16.dp)
                .clip(RoundedCornerShape(50))
                .background(cor)
        )
    }
}

/** Linha de lançamento com baixa rápida, selos e copiar Pix/boleto. */
@Composable
fun LinhaLancamento(
    l: Lancamento,
    cartao: Cartao?,
    aoAlternarPago: () -> Unit,
    aoEditar: () -> Unit,
    aoCopiarPix: (String) -> Unit,
) {
    val receita = l.tipo == TipoLancamento.RECEITA
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { aoEditar() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Ícone dentro de forma colorida (Expressive): verde/roxo conforme
        // receita/despesa; o toque continua dando baixa.
        val (fundoIcone, corIcone) = if (receita) {
            MaterialTheme.colorScheme.primaryContainer to
                MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.tertiaryContainer to
                MaterialTheme.colorScheme.onTertiaryContainer
        }
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(fundoIcone)
                .clickable { aoAlternarPago() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = when {
                    l.pago -> Icons.Filled.CheckCircle
                    receita -> Icons.AutoMirrored.Filled.TrendingUp
                    else -> Icons.AutoMirrored.Filled.TrendingDown
                },
                contentDescription = if (l.pago) "Desmarcar" else "Dar baixa",
                tint = corIcone,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(l.nome, style = MaterialTheme.typography.bodyLarge)
            val meta = buildString {
                append(l.categoria)
                if (cartao != null) append(" · ${cartao.nome}")
                append(" · ${fmtData(l.data)}")
                if (l.parcela != null) append(" · parcela ${l.parcela}")
            }
            Text(
                meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 2.dp),
            ) {
                if (l.prioridade) {
                    AssistChip(
                        onClick = aoEditar,
                        shape = RoundedCornerShape(50),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            leadingIconContentColor =
                                MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        label = { Text("Prioridade") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                modifier = Modifier.width(16.dp),
                            )
                        },
                    )
                }
                if (vencido(l)) {
                    AssistChip(
                        onClick = aoEditar,
                        shape = RoundedCornerShape(50),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            labelColor = MaterialTheme.colorScheme.onErrorContainer,
                            leadingIconContentColor =
                                MaterialTheme.colorScheme.onErrorContainer,
                        ),
                        label = { Text("vencida") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                modifier = Modifier.width(16.dp),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        },
                    )
                } else if (l.pago) {
                    AssistChip(
                        onClick = aoEditar,
                        shape = RoundedCornerShape(50),
                        label = { Text(if (receita) "recebido" else "pago") },
                    )
                }
            }
        }
        if (l.pix.isNotEmpty()) {
            IconButton(onClick = { aoCopiarPix(l.pix) }) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar Pix/boleto")
            }
        }
        Text(
            (if (receita) "+ " else "− ") + brl(l.valorCentavos),
            style = MaterialTheme.typography.titleMedium,
            color = if (receita) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
fun LinhaValor(rotulo: String, valor: Long, cor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(rotulo, style = MaterialTheme.typography.bodyMedium)
        Text(
            brl(valor),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = cor,
        )
    }
}
