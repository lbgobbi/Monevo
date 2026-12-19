package br.com.lbgobbi.monevo.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Build
import android.os.PersistableBundle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.lbgobbi.monevo.data.Cartao
import br.com.lbgobbi.monevo.data.Dados
import br.com.lbgobbi.monevo.data.Lancamento
import br.com.lbgobbi.monevo.data.Store
import br.com.lbgobbi.monevo.data.TipoLancamento
import br.com.lbgobbi.monevo.data.doMes
import br.com.lbgobbi.monevo.data.faturaDoCartao
import br.com.lbgobbi.monevo.data.hojeIso
import br.com.lbgobbi.monevo.data.saldoAtual
import br.com.lbgobbi.monevo.data.totalInvestido
import br.com.lbgobbi.monevo.data.totaisMes
import br.com.lbgobbi.monevo.data.usadoNoCartao
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class Aba(val rotulo: String, val icone: ImageVector) {
    INICIO("Início", Icons.Filled.Home),
    MES("Mês", Icons.Filled.CalendarMonth),
    CARTOES("Cartões", Icons.Filled.CreditCard),
    INVESTIR("Investir", Icons.AutoMirrored.Filled.TrendingUp),
    ANO("Ano", Icons.Filled.DateRange),
    GRAFICO("Gráfico", Icons.Filled.BarChart),
}

/** Estado da tela + persistência. Toda mudança salva no DataStore. */
class EstadoApp(private val store: Store, inicial: Dados) {
    var dados by mutableStateOf(inicial)
        private set

    fun atualizar(scope: kotlinx.coroutines.CoroutineScope, novos: Dados) {
        dados = novos
        scope.launch {
            try {
                store.salvar(novos)
            } catch (e: Exception) {
                // Falha ao gravar (ex.: Keystore): não derruba o app; os dados
                // seguem em memória e a próxima alteração tenta de novo.
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonevoApp() {
    val context = LocalContext.current
    val store = remember { Store(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val dadosCarregados by store.dados.collectAsState(initial = null)
    val avisoDadosCorrompidos by store.avisoDadosCorrompidos.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    var aba by remember { mutableStateOf(Aba.INICIO) }
    val hoje = remember { LocalDate.now() }
    var mes by remember { mutableIntStateOf(hoje.monthValue - 1) }
    var ano by remember { mutableIntStateOf(hoje.year) }

    // Folhas/formulários abertos
    var lancamentoEditando by remember { mutableStateOf<Lancamento?>(null) }
    var novoLancamento by remember { mutableStateOf<Pair<TipoLancamento, String?>?>(null) }
    var cartaoEditando by remember { mutableStateOf<Cartao?>(null) }
    var novoCartao by remember { mutableStateOf(false) }
    var novoInvestimento by remember { mutableStateOf(false) }
    var atualizarInvestimentoId by remember { mutableStateOf<String?>(null) }
    var ajustesAbertos by remember { mutableStateOf(false) }
    var avisoCorrompidosVisto by remember { mutableStateOf(false) }

    val dados = dadosCarregados
    if (dados == null) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { Text("Monevo", style = MaterialTheme.typography.headlineMedium) }
        }
        return
    }

    val estado = remember(dados) { EstadoApp(store, dados) }
    val d = estado.dados
    fun salvar(novos: Dados) = estado.atualizar(scope, novos)
    fun aviso(msg: String) {
        scope.launch { snackbar.showSnackbar(msg) }
    }
    fun copiarPix(texto: String) {
        // M3: ClipboardManager do sistema (nao o do Compose) para marcar o
        // clip como sensivel no Android 13+ (API 33): assim a chave Pix /
        // codigo do boleto nao aparece na previa da area de transferencia.
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        val clip = ClipData.newPlainText("Pix/boleto", texto)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)
        aviso("Pix/boleto copiado")
    }
    fun alternarPago(l: Lancamento) {
        salvar(
            d.copy(
                lancamentos = d.lancamentos.map {
                    if (it.id == l.id) it.copy(pago = !it.pago) else it
                }
            )
        )
    }

    CompositionLocalProvider(LocalOcultarValores provides d.ocultarValores) {
        BackHandler(enabled = aba != Aba.INICIO) { aba = Aba.INICIO }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Monevo",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    actions = {
                        IconButton(onClick = {
                            mes--; if (mes < 0) { mes = 11; ano-- }
                        }) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Mês anterior")
                        }
                        // Mês/ano dentro de pílula colorida (Expressive).
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${MESES[mes].take(3)} / $ano",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        IconButton(onClick = {
                            mes++; if (mes > 11) { mes = 0; ano++ }
                        }) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Próximo mês")
                        }
                        if (mes != hoje.monthValue - 1 || ano != hoje.year) {
                            OutlinedButton(onClick = {
                                mes = hoje.monthValue - 1; ano = hoje.year
                            }) { Text("Hoje") }
                        }
                        IconButton(onClick = {
                            salvar(d.copy(ocultarValores = !d.ocultarValores))
                        }) {
                            Icon(
                                if (d.ocultarValores) Icons.Filled.VisibilityOff
                                else Icons.Filled.Visibility,
                                contentDescription = if (d.ocultarValores) {
                                    "Mostrar valores"
                                } else {
                                    "Ocultar valores"
                                },
                            )
                        }
                        IconButton(onClick = { ajustesAbertos = true }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Ajustes e categorias")
                        }
                    },
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Aba.entries.forEach { a ->
                        NavigationBarItem(
                            selected = aba == a,
                            onClick = { aba = a },
                            icon = { Icon(a.icone, contentDescription = a.rotulo) },
                            label = { Text(a.rotulo) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor =
                                    MaterialTheme.colorScheme.secondaryContainer,
                                selectedIconColor =
                                    MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor =
                                    MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                    }
                }
            },
            floatingActionButton = {
                LargeFloatingActionButton(
                    onClick = { novoLancamento = TipoLancamento.DESPESA to null },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "Novo lançamento",
                        modifier = Modifier.size(32.dp),
                    )
                }
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                AnimatedContent(
                    targetState = aba,
                    transitionSpec = {
                        (slideInHorizontally { it / 6 } + fadeIn())
                            .togetherWith(slideOutHorizontally { -it / 6 } + fadeOut())
                    },
                    label = "trocaDeAba",
                ) { abaAtual ->
                when (abaAtual) {
                    Aba.INICIO -> TelaInicio(
                        d, mes, ano,
                        aoAlternarPago = ::alternarPago,
                        aoEditar = { lancamentoEditando = it },
                        aoCopiarPix = ::copiarPix,
                        aoAbrirAjustes = { ajustesAbertos = true },
                    )
                    Aba.MES -> TelaMes(
                        d, mes, ano,
                        aoAlternarPago = ::alternarPago,
                        aoEditar = { lancamentoEditando = it },
                        aoCopiarPix = ::copiarPix,
                    )
                    Aba.CARTOES -> TelaCartoes(
                        d, mes, ano,
                        aoAlternarPago = ::alternarPago,
                        aoEditarLancamento = { lancamentoEditando = it },
                        aoCopiarPix = ::copiarPix,
                        aoNovoCartao = { novoCartao = true },
                        aoEditarCartao = { cartaoEditando = it },
                        aoRegistrarSaida = { novoLancamento = TipoLancamento.DESPESA to it.id },
                        aoPagarFatura = { cartao ->
                            val ids = faturaDoCartao(d, cartao, mes, ano).map { it.id }.toSet()
                            salvar(
                                d.copy(
                                    lancamentos = d.lancamentos.map {
                                        if (it.id in ids) it.copy(pago = true) else it
                                    }
                                )
                            )
                            aviso("Fatura paga")
                        },
                    )
                    Aba.INVESTIR -> TelaInvestir(
                        d,
                        aoNovo = { novoInvestimento = true },
                        aoAtualizar = { atualizarInvestimentoId = it },
                    )
                    Aba.ANO -> TelaAno(d, ano)
                    Aba.GRAFICO -> TelaGrafico(d, mes, ano)
                }
                }
            }
        }

        // ---- folhas ----
        val editando = lancamentoEditando
        val novo = novoLancamento
        if (editando != null || novo != null) {
            FolhaLancamento(
                dados = d,
                existente = editando,
                tipoInicial = novo?.first ?: TipoLancamento.DESPESA,
                cartaoIdInicial = novo?.second,
                aoFechar = { lancamentoEditando = null; novoLancamento = null },
                aoSalvar = { novos ->
                    salvar(novos)
                    lancamentoEditando = null; novoLancamento = null
                    aviso("Salvo")
                },
                aoCopiarPix = ::copiarPix,
            )
        }
        if (novoCartao || cartaoEditando != null) {
            FolhaCartao(
                dados = d,
                existente = cartaoEditando,
                aoFechar = { novoCartao = false; cartaoEditando = null },
                aoSalvar = { novos ->
                    salvar(novos)
                    novoCartao = false; cartaoEditando = null
                    aviso("Cartão salvo")
                },
            )
        }
        if (novoInvestimento) {
            FolhaInvestimento(
                dados = d,
                aoFechar = { novoInvestimento = false },
                aoSalvar = { novos ->
                    salvar(novos); novoInvestimento = false; aviso("Investimento criado")
                },
            )
        }
        val invId = atualizarInvestimentoId
        if (invId != null) {
            FolhaAtualizarInvestimento(
                dados = d,
                investimentoId = invId,
                mes = mes,
                ano = ano,
                aoFechar = { atualizarInvestimentoId = null },
                aoSalvar = { novos ->
                    salvar(novos); atualizarInvestimentoId = null; aviso("Atualizado")
                },
            )
        }
        if (ajustesAbertos) {
            FolhaAjustes(
                dados = d,
                aoFechar = { ajustesAbertos = false },
                // Tema aplica e salva na hora, sem fechar os Ajustes.
                aoMudarTema = { novos -> salvar(novos) },
                aoSalvar = { novos ->
                    salvar(novos); ajustesAbertos = false; aviso("Ajustes salvos")
                },
            )
        }
        if (avisoDadosCorrompidos && !avisoCorrompidosVisto) {
            AlertDialog(
                onDismissRequest = { avisoCorrompidosVisto = true },
                title = { Text("Dados ilegíveis preservados") },
                text = {
                    Text(
                        "Uma cópia dos dados que não puderam ser lidos foi " +
                            "preservada no aparelho, para não se perder de " +
                            "vez. Confira se está faltando algum lançamento; " +
                            "se estiver, não apague os dados do app nas " +
                            "configurações do Android."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { avisoCorrompidosVisto = true }) {
                        Text("Entendi")
                    }
                },
            )
        }
    }
}

/* ---------- telas ---------- */

/**
 * Cartão de saldo Expressive: bloco de cor cheio (primary), valor gigante,
 * subtítulo em pílula e círculo decorativo — na linha das referências.
 */
@Composable
private fun HeroSaldo(rotulo: String, valor: Long, sub: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Box {
            // Círculo decorativo vazando no canto, como nos conceitos.
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 28.dp, y = 28.dp)
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                    )
            )
            Column(Modifier.padding(24.dp)) {
                Text(rotulo, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    brl(valor),
                    style = MaterialTheme.typography.displayMedium,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.onPrimary)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        sub,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun TelaInicio(
    d: Dados, mes: Int, ano: Int,
    aoAlternarPago: (Lancamento) -> Unit,
    aoEditar: (Lancamento) -> Unit,
    aoCopiarPix: (String) -> Unit,
    aoAbrirAjustes: () -> Unit,
) {
    val t = totaisMes(d, mes, ano)
    val saldo = saldoAtual(d)
    val previsto = saldo + (t.receitas - t.receitasRecebidas) - t.faltaPagar
    val totalCartoes = d.cartoes.sumOf { usadoNoCartao(d, it) }
    val proxima = d.lancamentos
        .filter { it.tipo == TipoLancamento.DESPESA && !it.pago && it.data >= hojeIso() }
        .minByOrNull { it.data }
    val inv = totalInvestido(d)

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        if (t.atrasadas.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null)
                        Text(
                            "  ${t.atrasadas.size} conta(s) vencida(s) neste mês: " +
                                brl(t.atrasadas.sumOf { it.valorCentavos }),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
        if (previsto < 0) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "Saldo previsto negativo no fim do mês. Vale revisar as despesas.",
                        Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            HeroSaldo(
                "Saldo na conta", saldo,
                "Saldo final previsto do mês: ${brl(previsto)}"
            )
        }
        item {
            CartaoSecao("Resumo de ${MESES[mes]}") {
                LinhaValor("Receitas do mês", t.receitas, MaterialTheme.colorScheme.primary)
                LinhaValor("Despesas do mês", t.despesas, MaterialTheme.colorScheme.error)
                LinhaValor("Falta pagar", t.faltaPagar)
                LinhaValor("Total nos cartões", totalCartoes)
            }
        }
        item {
            CartaoSecao("Próxima conta") {
                if (proxima == null) {
                    Vazio("Nenhuma conta a pagar por aqui.")
                } else {
                    LinhaLancamento(
                        proxima,
                        d.cartoes.firstOrNull { it.id == proxima.cartaoId },
                        { aoAlternarPago(proxima) },
                        { aoEditar(proxima) },
                        aoCopiarPix,
                    )
                }
            }
        }
        item {
            CartaoSecao("Investimentos") {
                LinhaValor("Saldo investido", inv.saldo)
                LinhaValor("Rendimento total", inv.rendimento)
            }
        }
        item {
            OutlinedButton(onClick = aoAbrirAjustes, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Settings, contentDescription = null)
                Text("  Ajustes e categorias")
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun TelaMes(
    d: Dados, mes: Int, ano: Int,
    aoAlternarPago: (Lancamento) -> Unit,
    aoEditar: (Lancamento) -> Unit,
    aoCopiarPix: (String) -> Unit,
) {
    var busca by remember { mutableStateOf("") }
    var soPrioridade by remember { mutableStateOf(false) }
    val ls = d.lancamentos
        .filter { doMes(it, mes, ano) }
        .filter { !soPrioridade || it.prioridade }
        .filter { busca.isBlank() || it.nome.contains(busca, ignoreCase = true) }
        .sortedBy { it.data }
    val receitas = ls.filter { it.tipo == TipoLancamento.RECEITA }
    val despesas = ls.filter { it.tipo == TipoLancamento.DESPESA }
    val t = totaisMes(d, mes, ano)

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            HeroSaldo(
                "Saldo atual", saldoAtual(d),
                "Falta pagar neste mês: ${brl(t.faltaPagar)}"
            )
        }
        item {
            OutlinedTextField(
                value = busca,
                onValueChange = { busca = it.take(80) },
                label = { Text("Buscar lançamento") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(
                    selected = soPrioridade,
                    onClick = { soPrioridade = !soPrioridade },
                    label = { Text("★ Prioridade") },
                )
            }
        }
        item {
            CartaoSecao("Receitas (${receitas.size})") {
                if (receitas.isEmpty()) Vazio("Nada por aqui ainda. Toque no + para lançar.")
                receitas.forEach { l ->
                    LinhaLancamento(
                        l, d.cartoes.firstOrNull { it.id == l.cartaoId },
                        { aoAlternarPago(l) }, { aoEditar(l) }, aoCopiarPix,
                    )
                }
            }
        }
        item {
            CartaoSecao("Despesas (${despesas.size})") {
                if (despesas.isEmpty()) Vazio("Nada por aqui ainda. Toque no + para lançar.")
                despesas.forEach { l ->
                    LinhaLancamento(
                        l, d.cartoes.firstOrNull { it.id == l.cartaoId },
                        { aoAlternarPago(l) }, { aoEditar(l) }, aoCopiarPix,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun TelaCartoes(
    d: Dados, mes: Int, ano: Int,
    aoAlternarPago: (Lancamento) -> Unit,
    aoEditarLancamento: (Lancamento) -> Unit,
    aoCopiarPix: (String) -> Unit,
    aoNovoCartao: () -> Unit,
    aoEditarCartao: (Cartao) -> Unit,
    aoRegistrarSaida: (Cartao) -> Unit,
    aoPagarFatura: (Cartao) -> Unit,
) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        if (d.cartoes.isEmpty()) {
            item { CartaoSecao("Cartões") { Vazio("Nenhum cartão cadastrado ainda.") } }
        }
        items(d.cartoes.withIndex().toList(), key = { it.value.id }) { (indice, c) ->
            val usado = usadoNoCartao(d, c)
            val fracao = if (c.limiteCentavos > 0) {
                usado.toFloat() / c.limiteCentavos.toFloat()
            } else 0f
            val fatura = faturaDoCartao(d, c, mes, ano)
            val (corFundo, corTexto) = corExpressiva(indice + 1)
            CartaoSecao(
                "${c.nome} · ${c.banco} ${c.bandeira}".trim(),
                corContainer = corFundo,
                corConteudo = corTexto,
            ) {
                Text(
                    "Fecha dia ${c.fechamento} · vence dia ${c.vencimento}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                BarraProgresso(fracao, cor = corTexto, corTrilha = corTexto.copy(alpha = 0.25f))
                Text(
                    "Usado ${brl(usado)} de ${brl(c.limiteCentavos)} · " +
                        "disponível ${brl(maxOf(0L, c.limiteCentavos - usado))}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Spacer(Modifier.height(8.dp))
                LinhaValor(
                    "Fatura de ${MESES[mes]} (${fatura.size} lançamento(s))",
                    fatura.sumOf { it.valorCentavos },
                )
                fatura.forEach { l ->
                    LinhaLancamento(
                        l, c, { aoAlternarPago(l) }, { aoEditarLancamento(l) }, aoCopiarPix,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { aoRegistrarSaida(c) },
                        modifier = Modifier.weight(1f),
                    ) { Text("+ Registrar saída") }
                    Button(
                        onClick = { aoPagarFatura(c) },
                        modifier = Modifier.weight(1f),
                    ) { Text("Pagar fatura") }
                }
                OutlinedButton(
                    onClick = { aoEditarCartao(c) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Editar cartão") }
            }
        }
        item {
            Button(onClick = aoNovoCartao, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("  Novo cartão")
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun TelaInvestir(
    d: Dados,
    aoNovo: () -> Unit,
    aoAtualizar: (String) -> Unit,
) {
    val inv = totalInvestido(d)
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            HeroSaldo(
                "Total investido", inv.saldo,
                "Aportes: ${brl(inv.aportes)} · Rendimento: ${brl(inv.rendimento)}"
            )
        }
        if (d.investimentos.isEmpty()) {
            item {
                CartaoSecao("Investimentos") {
                    Vazio("Nenhum investimento cadastrado ainda.")
                }
            }
        }
        items(d.investimentos.withIndex().toList(), key = { it.value.id }) { (indice, i) ->
            val us = i.atualizacoes.sortedBy { it.ano * 12 + it.mes }
            val atual = us.lastOrNull()?.saldoCentavos ?: 0L
            val fracao = if (i.metaCentavos > 0) {
                atual.toFloat() / i.metaCentavos.toFloat()
            } else 0f
            val (corFundo, corTexto) = corExpressiva(indice)
            CartaoSecao(i.nome, corContainer = corFundo, corConteudo = corTexto) {
                Text(
                    brl(atual),
                    style = MaterialTheme.typography.headlineLarge,
                )
                if (i.metaCentavos > 0) {
                    Text(
                        "Meta: ${brl(i.metaCentavos)} (${(fracao * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    BarraProgresso(fracao, cor = corTexto, corTrilha = corTexto.copy(alpha = 0.25f))
                } else {
                    Text(
                        "Sem meta definida",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { aoAtualizar(i.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Atualizar mês") }
            }
        }
        item {
            Button(onClick = aoNovo, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("  Novo investimento")
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun TelaAno(d: Dados, ano: Int) {
    val porCategoria = remember(d, ano) {
        val mapa = mutableMapOf<String, Long>()
        d.lancamentos
            .filter { it.tipo == TipoLancamento.DESPESA }
            .filter { br.com.lbgobbi.monevo.data.parseData(it.data)?.year == ano }
            .forEach { mapa[it.categoria] = (mapa[it.categoria] ?: 0L) + it.valorCentavos }
        mapa.entries.sortedByDescending { it.value }
    }
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            CartaoSecao("Resumo de $ano") {
                Row(Modifier.fillMaxWidth()) {
                    Text("Mês", Modifier.weight(1.2f), fontWeight = FontWeight.Bold)
                    Text("Receitas", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("Despesas", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("Saldo", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                }
                MESES.forEachIndexed { m, nome ->
                    val t = totaisMes(d, m, ano)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            nome.replaceFirstChar { it.uppercase() },
                            Modifier.weight(1.2f),
                        )
                        Text(
                            brl(t.receitas), Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            brl(t.despesas), Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(brl(t.receitas - t.despesas), Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            CartaoSecao("Despesas por categoria em $ano") {
                if (porCategoria.isEmpty()) {
                    Vazio("Sem despesas neste ano.")
                } else {
                    porCategoria.forEach { (cat, valor) -> LinhaValor(cat, valor) }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun TelaGrafico(d: Dados, mes: Int, ano: Int) {
    val ls = d.lancamentos.filter { doMes(it, mes, ano) }
    fun porCategoria(tipo: TipoLancamento): List<Pair<String, Long>> {
        val mapa = mutableMapOf<String, Long>()
        ls.filter { it.tipo == tipo }.forEach {
            mapa[it.categoria] = (mapa[it.categoria] ?: 0L) + it.valorCentavos
        }
        return mapa.entries.sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    @Composable
    fun bloco(titulo: String, tipo: TipoLancamento) {
        val itens = porCategoria(tipo)
        val total = itens.sumOf { it.second }
        CartaoSecao("$titulo · ${brl(total)}") {
            if (itens.isEmpty()) {
                Vazio("Sem dados neste mês.")
            } else {
                itens.forEachIndexed { indice, (cat, valor) ->
                    val fracao = if (total > 0) valor.toFloat() / total.toFloat() else 0f
                    val (corBarra, _) = corExpressiva(indice)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(cat, Modifier.weight(1f))
                        Column(Modifier.weight(1.4f)) {
                            BarraProgresso(fracao, cor = corBarra)
                        }
                        Text(
                            "${brl(valor)} · ${(fracao * 100).toInt()}%",
                            Modifier
                                .weight(1f)
                                .padding(start = 8.dp),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }

    val despesasMes = totaisMes(d, mes, ano).despesas
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item { bloco("Receitas por categoria", TipoLancamento.RECEITA) }
        item { bloco("Despesas por categoria", TipoLancamento.DESPESA) }
        if (d.limiteContaVariavelCentavos > 0) {
            item {
                CartaoSecao("Conta variável") {
                    val fracao = despesasMes.toFloat() /
                        d.limiteContaVariavelCentavos.toFloat()
                    LinhaValor("Despesas do mês", despesasMes)
                    LinhaValor("Limite", d.limiteContaVariavelCentavos)
                    Spacer(Modifier.height(6.dp))
                    BarraProgresso(fracao)
                    Text(
                        "${(fracao * 100).toInt()}% do limite",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
