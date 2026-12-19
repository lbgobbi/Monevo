package br.com.lbgobbi.monevo.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.lbgobbi.monevo.data.AtualizacaoInvestimento
import br.com.lbgobbi.monevo.data.Cartao
import br.com.lbgobbi.monevo.data.CorTema
import br.com.lbgobbi.monevo.data.Dados
import br.com.lbgobbi.monevo.data.Investimento
import br.com.lbgobbi.monevo.data.Lancamento
import br.com.lbgobbi.monevo.data.ModoTema
import br.com.lbgobbi.monevo.data.TipoLancamento
import br.com.lbgobbi.monevo.data.fmtData
import br.com.lbgobbi.monevo.data.hojeIso
import br.com.lbgobbi.monevo.data.parseData
import br.com.lbgobbi.monevo.data.vencimentoFatura
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Folha(
    titulo: String,
    aoFechar: () -> Unit,
    conteudo: @Composable () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = aoFechar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                titulo,
                style = MaterialTheme.typography.headlineMedium,
            )
            conteudo()
        }
    }
}

@Composable
private fun CampoTexto(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    placeholder: String = "",
    // B2: teto de tamanho para texto colado nao inchar o JSON guardado.
    limite: Int = 80,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { aoMudar(it.take(limite)) },
        label = { Text(rotulo) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CampoNumero(rotulo: String, valor: Int, aoMudar: (Int) -> Unit) {
    OutlinedTextField(
        value = if (valor == 0) "" else valor.toString(),
        onValueChange = { aoMudar(it.filter { c -> c.isDigit() }.take(3).toIntOrNull() ?: 0) },
        label = { Text(rotulo) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoData(rotulo: String, iso: String, aoMudar: (String) -> Unit) {
    var aberto by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { aberto = true }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
        Icon(Icons.Filled.DateRange, contentDescription = null)
        Text("  $rotulo: ${fmtData(iso)}")
    }
    if (aberto) {
        val inicial = parseData(iso)?.atStartOfDay(ZoneOffset.UTC)?.toInstant()
            ?.toEpochMilli()
        val estadoData = rememberDatePickerState(initialSelectedDateMillis = inicial)
        DatePickerDialog(
            onDismissRequest = { aberto = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoData.selectedDateMillis?.let { millis ->
                        val data = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC).toLocalDate()
                        aoMudar(data.toString())
                    }
                    aberto = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { aberto = false }) { Text("Cancelar") }
            },
        ) {
            DatePicker(state = estadoData)
        }
    }
}

@Composable
private fun CampoCategoria(
    categorias: List<String>,
    valor: String,
    aoMudar: (String) -> Unit,
) {
    var menuAberto by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = valor,
            onValueChange = { aoMudar(it.take(80)) },
            label = { Text("Categoria") },
            placeholder = { Text("Categoria (nova entra na lista)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { menuAberto = true }) {
            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Escolher categoria")
        }
        DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
            categorias.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat) },
                    onClick = { aoMudar(cat); menuAberto = false },
                )
            }
        }
    }
}

private enum class EscopoEdicao { SO_ESTE, ESTE_E_PROXIMOS, TODOS }

/* ---------- lançamento ---------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolhaLancamento(
    dados: Dados,
    existente: Lancamento?,
    tipoInicial: TipoLancamento,
    cartaoIdInicial: String?,
    aoFechar: () -> Unit,
    aoSalvar: (Dados) -> Unit,
    aoCopiarPix: (String) -> Unit,
) {
    val cartaoId = cartaoIdInicial ?: existente?.cartaoId
    val cartao = dados.cartoes.firstOrNull { it.id == cartaoId }

    var tipo by remember { mutableStateOf(existente?.tipo ?: tipoInicial) }
    var nome by remember { mutableStateOf(existente?.nome ?: "") }
    var valor by remember { mutableLongStateOf(existente?.valorCentavos ?: 0L) }
    var data by remember {
        mutableStateOf(existente?.dataCompra ?: existente?.data ?: hojeIso())
    }
    var categoria by remember { mutableStateOf(existente?.categoria ?: "") }
    var pix by remember { mutableStateOf(existente?.pix ?: "") }
    var pago by remember { mutableStateOf(existente?.pago ?: false) }
    var prioridade by remember { mutableStateOf(existente?.prioridade ?: false) }
    var repetir by remember { mutableIntStateOf(1) }
    var parcelas by remember { mutableIntStateOf(1) }
    var erro by remember { mutableStateOf<String?>(null) }
    var escopoPendente by remember { mutableStateOf(false) }

    val categorias = when {
        tipo == TipoLancamento.RECEITA -> dados.categoriasReceita
        cartaoId != null -> dados.categoriasCartao
        else -> dados.categoriasDespesa
    }

    fun comCategoriaCadastrada(base: Dados, cat: String): Dados {
        fun adicionar(lista: List<String>) =
            if (lista.any { it.equals(cat, ignoreCase = true) }) lista else lista + cat
        return when {
            tipo == TipoLancamento.RECEITA ->
                base.copy(categoriasReceita = adicionar(base.categoriasReceita))
            cartaoId != null ->
                base.copy(categoriasCartao = adicionar(base.categoriasCartao))
            else -> base.copy(categoriasDespesa = adicionar(base.categoriasDespesa))
        }
    }

    fun salvar(escopo: EscopoEdicao = EscopoEdicao.SO_ESTE) {
        val cat = categoria.trim().ifEmpty { "Outros" }
        val dataBase = parseData(data) ?: LocalDate.now()
        if (existente != null) {
            val grupo = existente.grupoId
            val novos = dados.lancamentos.map { l ->
                val alvo = when {
                    l.id == existente.id -> true
                    grupo == null || l.grupoId != grupo -> false
                    escopo == EscopoEdicao.SO_ESTE -> false
                    escopo == EscopoEdicao.TODOS -> true
                    else -> l.data >= existente.data
                }
                if (!alvo) {
                    l
                } else if (l.id == existente.id) {
                    val venc = if (cartao != null) {
                        vencimentoFatura(cartao, dataBase).toString()
                    } else data
                    l.copy(
                        tipo = tipo, nome = nome.trim(), valorCentavos = valor,
                        data = venc, categoria = cat, pago = pago,
                        prioridade = prioridade, pix = pix.trim(),
                        dataCompra = if (cartao != null) data else null,
                    )
                } else {
                    // Nos demais do grupo, só nome/categoria/prioridade/pix acompanham.
                    l.copy(
                        nome = nome.trim(), categoria = cat,
                        prioridade = prioridade, pix = pix.trim(),
                    )
                }
            }
            aoSalvar(comCategoriaCadastrada(dados.copy(lancamentos = novos), cat))
            return
        }

        val vezes = maxOf(repetir, parcelas).coerceIn(1, 60)
        val grupoId = if (vezes > 1) UUID.randomUUID().toString() else null
        val valorParcela = if (parcelas > 1) {
            Math.round(valor.toDouble() / parcelas)
        } else valor
        val criados = (0 until vezes).map { i ->
            val dataItem = dataBase.plusMonths(i.toLong())
            val venc = if (cartao != null) {
                vencimentoFatura(cartao, dataItem).toString()
            } else dataItem.toString()
            Lancamento(
                tipo = tipo,
                nome = nome.trim(),
                valorCentavos = valorParcela,
                data = venc,
                categoria = cat,
                pago = if (i == 0) pago else false,
                prioridade = prioridade,
                pix = pix.trim(),
                parcela = if (parcelas > 1) "${i + 1} de $parcelas" else null,
                cartaoId = cartaoId,
                dataCompra = if (cartao != null) dataItem.toString() else null,
                grupoId = grupoId,
            )
        }
        aoSalvar(
            comCategoriaCadastrada(
                dados.copy(lancamentos = dados.lancamentos + criados), cat
            )
        )
    }

    Folha(
        titulo = if (existente != null) "Editar lançamento" else "Novo lançamento",
        aoFechar = aoFechar,
    ) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().height(56.dp)) {
            SegmentedButton(
                selected = tipo == TipoLancamento.RECEITA,
                onClick = { tipo = TipoLancamento.RECEITA },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) { Text("Receita") }
            SegmentedButton(
                selected = tipo == TipoLancamento.DESPESA,
                onClick = { tipo = TipoLancamento.DESPESA },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) { Text("Despesa") }
        }
        if (cartao != null) {
            Text(
                "Saída do cartão ${cartao.nome}: a data é a da compra e o " +
                    "lançamento cai na fatura certa pelo fechamento (dia ${cartao.fechamento}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        CampoTexto("Nome", nome, { nome = it }, "Ex.: Mercado, salário, aluguel")
        CampoMoeda("Valor", valor, { valor = it })
        CampoData(
            if (cartao != null) "Data da compra" else "Data", data, { data = it }
        )
        CampoCategoria(categorias, categoria) { categoria = it }
        CampoTexto("Chave Pix / código do boleto (opcional)", pix, { pix = it },
            "Cole aqui para copiar depois", limite = 200)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = pago, onCheckedChange = { pago = it })
            Text(
                if (tipo == TipoLancamento.RECEITA) "Já recebido" else "Já pago"
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = prioridade, onCheckedChange = { prioridade = it })
            Text("★ Prioridade (conta da casa)")
        }
        if (existente == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    CampoNumero("Repetir por (meses)", repetir) { repetir = it }
                }
                Column(Modifier.weight(1f)) {
                    CampoNumero("Parcelas no cartão", parcelas) { parcelas = it }
                }
            }
            if (cartao != null && parcelas > 1) {
                val primeira = vencimentoFatura(
                    cartao, parseData(data) ?: LocalDate.now()
                )
                Text(
                    "Prévia: $parcelas parcelas de ${brl(Math.round(valor.toDouble() / parcelas))}, " +
                        "primeira fatura vencendo em ${fmtData(primeira.toString())}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (erro != null) {
            Text(erro!!, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                if (nome.isBlank() || valor <= 0) {
                    erro = "Preencha nome e valor 🙂"
                } else if (existente?.grupoId != null) {
                    escopoPendente = true
                } else {
                    salvar()
                }
            },
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) { Text("Salvar") }
        if (!existente?.pix.isNullOrEmpty()) {
            OutlinedButton(
                onClick = { aoCopiarPix(existente!!.pix) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null)
                Text("  Copiar Pix/boleto")
            }
        }
        if (existente != null) {
            OutlinedButton(
                onClick = {
                    aoSalvar(
                        dados.copy(
                            lancamentos = dados.lancamentos.filter { it.id != existente.id }
                        )
                    )
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Text("  Excluir lançamento")
            }
        }
        OutlinedButton(onClick = aoFechar, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Cancelar")
        }
    }

    if (escopoPendente) {
        AlertDialog(
            onDismissRequest = { escopoPendente = false },
            title = { Text("Aplicar a edição em quais lançamentos?") },
            text = { Text("Este lançamento faz parte de uma repetição/parcelamento.") },
            confirmButton = {
                Column {
                    TextButton(onClick = {
                        escopoPendente = false; salvar(EscopoEdicao.SO_ESTE)
                    }) { Text("Só este lançamento") }
                    TextButton(onClick = {
                        escopoPendente = false; salvar(EscopoEdicao.ESTE_E_PROXIMOS)
                    }) { Text("Este e os próximos") }
                    TextButton(onClick = {
                        escopoPendente = false; salvar(EscopoEdicao.TODOS)
                    }) { Text("Todos os lançamentos") }
                }
            },
            dismissButton = {
                TextButton(onClick = { escopoPendente = false }) { Text("Cancelar") }
            },
        )
    }
}

/* ---------- cartão ---------- */

@Composable
fun FolhaCartao(
    dados: Dados,
    existente: Cartao?,
    aoFechar: () -> Unit,
    aoSalvar: (Dados) -> Unit,
) {
    var nome by remember { mutableStateOf(existente?.nome ?: "") }
    var banco by remember { mutableStateOf(existente?.banco ?: "") }
    var bandeira by remember { mutableStateOf(existente?.bandeira ?: "") }
    var limite by remember { mutableLongStateOf(existente?.limiteCentavos ?: 0L) }
    var fechamento by remember { mutableIntStateOf(existente?.fechamento ?: 1) }
    var vencimento by remember { mutableIntStateOf(existente?.vencimento ?: 10) }
    var erro by remember { mutableStateOf<String?>(null) }

    Folha(
        titulo = if (existente != null) "Editar cartão" else "Novo cartão",
        aoFechar = aoFechar,
    ) {
        CampoTexto("Nome do cartão", nome, { nome = it }, "Ex.: Nubank")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) { CampoTexto("Banco", banco, { banco = it }) }
            Column(Modifier.weight(1f)) {
                CampoTexto("Bandeira", bandeira, { bandeira = it }, "Visa, Master...")
            }
        }
        CampoMoeda("Limite", limite, { limite = it })
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                CampoNumero("Dia de fechamento", fechamento) { fechamento = it }
            }
            Column(Modifier.weight(1f)) {
                CampoNumero("Dia de vencimento", vencimento) { vencimento = it }
            }
        }
        if (existente != null) {
            Text(
                "Mudar fechamento/vencimento move as compras não pagas para a fatura certa.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (erro != null) Text(erro!!, color = MaterialTheme.colorScheme.error)
        Button(
            onClick = {
                if (nome.isBlank()) {
                    erro = "Dê um nome ao cartão 🙂"
                    return@Button
                }
                val cartao = Cartao(
                    id = existente?.id ?: UUID.randomUUID().toString(),
                    nome = nome.trim(),
                    banco = banco.trim(),
                    bandeira = bandeira.trim(),
                    limiteCentavos = limite,
                    fechamento = fechamento.coerceIn(1, 31),
                    vencimento = vencimento.coerceIn(1, 31),
                )
                val cartoes = if (existente != null) {
                    dados.cartoes.map { if (it.id == cartao.id) cartao else it }
                } else {
                    dados.cartoes + cartao
                }
                // Recalcula a fatura das compras não pagas deste cartão.
                val lancamentos = dados.lancamentos.map { l ->
                    if (l.cartaoId == cartao.id && !l.pago && l.dataCompra != null) {
                        val compra = parseData(l.dataCompra)
                        if (compra != null) {
                            l.copy(data = vencimentoFatura(cartao, compra).toString())
                        } else l
                    } else l
                }
                aoSalvar(dados.copy(cartoes = cartoes, lancamentos = lancamentos))
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Salvar") }
        if (existente != null) {
            OutlinedButton(
                onClick = {
                    aoSalvar(
                        dados.copy(cartoes = dados.cartoes.filter { it.id != existente.id })
                    )
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Text("  Excluir cartão")
            }
        }
        OutlinedButton(onClick = aoFechar, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Cancelar")
        }
    }
}

/* ---------- investimentos ---------- */

@Composable
fun FolhaInvestimento(
    dados: Dados,
    aoFechar: () -> Unit,
    aoSalvar: (Dados) -> Unit,
) {
    var nome by remember { mutableStateOf("") }
    var meta by remember { mutableLongStateOf(0L) }
    var erro by remember { mutableStateOf<String?>(null) }

    Folha(titulo = "Novo investimento", aoFechar = aoFechar) {
        CampoTexto("Nome", nome, { nome = it }, "Ex.: Tesouro Selic, CDB, caixinha")
        CampoMoeda("Meta (opcional)", meta, { meta = it })
        if (erro != null) Text(erro!!, color = MaterialTheme.colorScheme.error)
        Button(
            onClick = {
                if (nome.isBlank()) {
                    erro = "Dê um nome ao investimento 🙂"
                    return@Button
                }
                aoSalvar(
                    dados.copy(
                        investimentos = dados.investimentos + Investimento(
                            nome = nome.trim(), metaCentavos = meta,
                        )
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Salvar") }
        OutlinedButton(onClick = aoFechar, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Cancelar")
        }
    }
}

@Composable
fun FolhaAtualizarInvestimento(
    dados: Dados,
    investimentoId: String,
    mes: Int,
    ano: Int,
    aoFechar: () -> Unit,
    aoSalvar: (Dados) -> Unit,
) {
    val inv = dados.investimentos.firstOrNull { it.id == investimentoId }
    if (inv == null) {
        aoFechar()
        return
    }
    var aporte by remember { mutableLongStateOf(0L) }
    var saldo by remember { mutableLongStateOf(0L) }

    Folha(titulo = "Atualizar ${inv.nome}", aoFechar = aoFechar) {
        Text(
            "Informe o saldo atual no banco (já com rendimentos). " +
                "O rendimento é calculado sozinho: saldo − aportes.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CampoMoeda("Aporte deste mês (opcional)", aporte, { aporte = it })
        CampoMoeda("Saldo atual no banco", saldo, { saldo = it })
        Button(
            onClick = {
                val novas = inv.atualizacoes
                    .filter { !(it.mes == mes && it.ano == ano) } +
                    AtualizacaoInvestimento(
                        mes = mes, ano = ano,
                        aporteCentavos = aporte, saldoCentavos = saldo,
                    )
                aoSalvar(
                    dados.copy(
                        investimentos = dados.investimentos.map {
                            if (it.id == inv.id) it.copy(atualizacoes = novas) else it
                        }
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Salvar atualização") }
        OutlinedButton(onClick = aoFechar, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Cancelar")
        }
    }
}

/* ---------- ajustes e categorias ---------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolhaAjustes(
    dados: Dados,
    aoFechar: () -> Unit,
    aoSalvar: (Dados) -> Unit,
    // Tema aplica e salva na hora (sem fechar a folha), para a pessoa
    // ver a cor/modo mudando enquanto escolhe.
    aoMudarTema: (Dados) -> Unit = {},
) {
    var saldoInicial by remember { mutableLongStateOf(dados.saldoInicialCentavos) }
    var limiteVariavel by remember {
        mutableLongStateOf(dados.limiteContaVariavelCentavos)
    }
    var bloqueioBiometria by remember { mutableStateOf(dados.bloqueioBiometria) }
    var protecaoTela by remember { mutableStateOf(dados.protecaoTela) }
    var ocultarValores by remember { mutableStateOf(dados.ocultarValores) }
    var temaModo by remember { mutableStateOf(dados.temaModo) }
    var temaCor by remember { mutableStateOf(dados.temaCor) }
    var receita by remember { mutableStateOf(dados.categoriasReceita) }
    var despesa by remember { mutableStateOf(dados.categoriasDespesa) }
    var cartao by remember { mutableStateOf(dados.categoriasCartao) }
    // Renomeações para aplicar nos lançamentos ao salvar: (antiga, nova, tipo)
    var renomeacoes by remember {
        mutableStateOf<List<Triple<String, String, TipoLancamento?>>>(emptyList())
    }

    @Composable
    fun interruptor(
        titulo: String,
        descricao: String,
        ligado: Boolean,
        aoMudar: (Boolean) -> Unit,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.bodyLarge)
                Text(
                    descricao,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = ligado, onCheckedChange = aoMudar)
        }
    }

    @Composable
    fun editorCategorias(
        titulo: String,
        lista: List<String>,
        tipo: TipoLancamento?,
        aoMudar: (List<String>) -> Unit,
    ) {
        var nova by remember(titulo) { mutableStateOf("") }
        var renomeando by remember(titulo) { mutableStateOf<String?>(null) }
        var textoRenomear by remember(titulo) { mutableStateOf("") }

        Text(titulo, style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold)
        lista.forEachIndexed { indice, cat ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(cat, Modifier.weight(1f))
                IconButton(
                    onClick = {
                        if (indice > 0) {
                            val copia = lista.toMutableList()
                            val tmp = copia[indice - 1]
                            copia[indice - 1] = copia[indice]
                            copia[indice] = tmp
                            aoMudar(copia)
                        }
                    },
                    enabled = indice > 0,
                ) { Icon(Icons.Filled.ArrowUpward, contentDescription = "Subir") }
                IconButton(
                    onClick = {
                        if (indice < lista.lastIndex) {
                            val copia = lista.toMutableList()
                            val tmp = copia[indice + 1]
                            copia[indice + 1] = copia[indice]
                            copia[indice] = tmp
                            aoMudar(copia)
                        }
                    },
                    enabled = indice < lista.lastIndex,
                ) { Icon(Icons.Filled.ArrowDownward, contentDescription = "Descer") }
                IconButton(onClick = { renomeando = cat; textoRenomear = cat }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Renomear")
                }
                IconButton(onClick = { aoMudar(lista - cat) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Excluir da lista")
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = nova,
                onValueChange = { nova = it.take(80) },
                label = { Text("Nova categoria") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = {
                val nome = nova.trim()
                if (nome.isNotEmpty() &&
                    lista.none { it.equals(nome, ignoreCase = true) }
                ) {
                    aoMudar(lista + nome)
                    nova = ""
                }
            }) { Icon(Icons.Filled.Add, contentDescription = "Adicionar categoria") }
        }
        val antiga = renomeando
        if (antiga != null) {
            AlertDialog(
                onDismissRequest = { renomeando = null },
                title = { Text("Renomear categoria") },
                text = {
                    OutlinedTextField(
                        value = textoRenomear,
                        onValueChange = { textoRenomear = it.take(80) },
                        label = { Text("Novo nome") },
                        singleLine = true,
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val novoNome = textoRenomear.trim()
                        if (novoNome.isNotEmpty()) {
                            aoMudar(lista.map { if (it == antiga) novoNome else it })
                            renomeacoes = renomeacoes + Triple(antiga, novoNome, tipo)
                        }
                        renomeando = null
                    }) { Text("Salvar") }
                },
                dismissButton = {
                    TextButton(onClick = { renomeando = null }) { Text("Cancelar") }
                },
            )
        }
        Spacer(Modifier.height(4.dp))
    }


    fun aplicarTema(modo: ModoTema, cor: CorTema) {
        temaModo = modo
        temaCor = cor
        aoMudarTema(dados.copy(temaModo = modo, temaCor = cor))
    }

    @Composable
    fun secaoAparencia() {
        Text(
            "Aparência",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        // Modo: seguir o celular / claro / escuro, em pílulas segmentadas.
        val modos = listOf(
            ModoTema.SISTEMA to "Celular",
            ModoTema.CLARO to "Claro",
            ModoTema.ESCURO to "Escuro",
        )
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            modos.forEachIndexed { indice, (modo, rotulo) ->
                SegmentedButton(
                    selected = temaModo == modo,
                    onClick = { aplicarTema(modo, temaCor) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = indice, count = modos.size,
                    ),
                ) { Text(rotulo) }
            }
        }
        Text(
            when (temaModo) {
                ModoTema.SISTEMA ->
                    "Segue o celular: modo claro lá, Monevo claro aqui " +
                        "(e o mesmo no escuro)."
                ModoTema.CLARO -> "Sempre claro, independente do celular."
                ModoTema.ESCURO -> "Sempre escuro, independente do celular."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Material You em destaque: cores dinâmicas do Android.
        val youSelecionado = temaCor == CorTema.MATERIAL_YOU
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    if (youSelecionado) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                )
                .border(
                    width = if (youSelecionado) 2.dp else 0.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(28.dp),
                )
                .clickable { aplicarTema(temaModo, CorTema.MATERIAL_YOU) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            ) {
                Icon(
                    Icons.Filled.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Material You",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "Usa as cores do seu Android (papel de parede).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    Text(
                        "Neste Android (anterior ao 12) as cores do " +
                            "aparelho não estão disponíveis; o Monevo " +
                            "usa o verde Monevo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (youSelecionado) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Selecionado",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        // Cores predefinidas: bolinhas com seleção visível.
        val coresPredefinidas = listOf(
            CorTema.VERDE to "Verde",
            CorTema.ROXO to "Roxo",
            CorTema.AZUL to "Azul",
            CorTema.ROSA to "Rosa",
            CorTema.LARANJA to "Laranja",
            CorTema.VERMELHO to "Vermelho",
            CorTema.TURQUESA to "Turquesa",
        )
        coresPredefinidas.chunked(4).forEach { linha ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                linha.forEach { (cor, rotulo) ->
                    val selecionada = temaCor == cor
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { aplicarTema(temaModo, cor) }
                            .padding(vertical = 6.dp)
                            .semantics {
                                contentDescription =
                                    "Cor $rotulo" +
                                        if (selecionada) ", selecionada" else ""
                            },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(corSemente(cor) ?: Color.Gray)
                                .border(
                                    width = if (selecionada) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape,
                                ),
                        ) {
                            if (selecionada) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            rotulo,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selecionada) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        Text(
            "A cor escolhida muda o app inteiro, no claro e no escuro.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Folha(titulo = "Ajustes", aoFechar = aoFechar) {
        secaoAparencia()
        Text(
            "Privacidade",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        interruptor(
            titulo = "Bloqueio por biometria ou PIN",
            descricao = "Pede biometria ou o PIN, padrão ou senha do " +
                "aparelho ao abrir o Monevo e ao voltar depois de mais de " +
                "30 segundos fora do app. Se o aparelho não tiver PIN nem " +
                "biometria cadastrados, o app avisa e deixa entrar.",
            ligado = bloqueioBiometria,
            aoMudar = { bloqueioBiometria = it },
        )
        interruptor(
            titulo = "Proteção de tela",
            descricao = "Impede prints, gravação de tela e a prévia do " +
                "Monevo na tela de recentes. Atenção: com isso ligado, " +
                "você também não consegue tirar print do app.",
            ligado = protecaoTela,
            aoMudar = { protecaoTela = it },
        )
        interruptor(
            titulo = "Ocultar valores",
            descricao = "Mostra os valores como R$ •••• nas telas. Dá para " +
                "alternar rápido no olho da barra superior. Nos " +
                "formulários de edição o valor continua visível, para " +
                "você conferir o que está digitando.",
            ligado = ocultarValores,
            aoMudar = { ocultarValores = it },
        )
        CampoMoeda("Saldo inicial na conta", saldoInicial, { saldoInicial = it })
        CampoMoeda("Limite da Conta variável", limiteVariavel, { limiteVariavel = it })
        Text(
            "Excluir uma categoria só tira da lista; o histórico continua. " +
                "Renomear atualiza os lançamentos existentes.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        editorCategorias("Categorias de receitas", receita, TipoLancamento.RECEITA) {
            receita = it
        }
        editorCategorias("Categorias de despesas", despesa, TipoLancamento.DESPESA) {
            despesa = it
        }
        editorCategorias("Categorias de cartões", cartao, null) { cartao = it }
        Button(
            onClick = {
                var lancamentos = dados.lancamentos
                renomeacoes.forEach { (antiga, novaCat, tipo) ->
                    lancamentos = lancamentos.map { l ->
                        val combinaTipo = when (tipo) {
                            null -> l.cartaoId != null
                            else -> l.tipo == tipo && l.cartaoId == null
                        }
                        if (combinaTipo && l.categoria == antiga) {
                            l.copy(categoria = novaCat)
                        } else l
                    }
                }
                aoSalvar(
                    dados.copy(
                        bloqueioBiometria = bloqueioBiometria,
                        protecaoTela = protecaoTela,
                        ocultarValores = ocultarValores,
                        temaModo = temaModo,
                        temaCor = temaCor,
                        saldoInicialCentavos = saldoInicial,
                        limiteContaVariavelCentavos = limiteVariavel,
                        categoriasReceita = receita,
                        categoriasDespesa = despesa,
                        categoriasCartao = cartao,
                        lancamentos = lancamentos,
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Salvar ajustes") }
        OutlinedButton(onClick = aoFechar, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Cancelar")
        }
    }
}
