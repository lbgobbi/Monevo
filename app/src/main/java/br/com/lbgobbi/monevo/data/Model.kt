package br.com.lbgobbi.monevo.data

import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

/*
 * Monevo — modelo de dados (Kotlin).
 * Valores monetários em centavos (Long) para não ter erro de ponto flutuante.
 * Nenhum dado financeiro real acompanha o código: o app começa vazio.
 */

enum class TipoLancamento { RECEITA, DESPESA }

/** Modo claro/escuro do tema (Ajustes > Aparência). Padrão: seguir o celular. */
enum class ModoTema { SISTEMA, CLARO, ESCURO }

/**
 * Fonte da cor do tema (Ajustes > Aparência): MATERIAL_YOU usa as cores
 * dinâmicas do Android (papel de parede, Android 12+); as demais são
 * cores-semente predefinidas, das quais a paleta inteira é gerada.
 */
enum class CorTema { MATERIAL_YOU, VERDE, ROXO, AZUL, ROSA, LARANJA, VERMELHO, TURQUESA }

data class Lancamento(
    val id: String = UUID.randomUUID().toString(),
    val tipo: TipoLancamento,
    val nome: String,
    val valorCentavos: Long,
    /** Data de vencimento/recebimento (ISO yyyy-MM-dd). Em saída de cartão, é o vencimento da fatura. */
    val data: String,
    val categoria: String,
    val pago: Boolean = false,
    val prioridade: Boolean = false,
    val pix: String = "",
    /** Ex.: "2 de 12" em compra parcelada; null nos demais. */
    val parcela: String? = null,
    val cartaoId: String? = null,
    /** Data da compra no cartão (para recalcular a fatura se os dias mudarem). */
    val dataCompra: String? = null,
    /** Agrupa repetições/parcelas geradas juntas (edição em escopo). */
    val grupoId: String? = null,
)

data class Cartao(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val banco: String = "",
    val bandeira: String = "",
    val limiteCentavos: Long = 0,
    val fechamento: Int = 1,
    val vencimento: Int = 10,
)

data class AtualizacaoInvestimento(
    val mes: Int, // 0 = janeiro
    val ano: Int,
    val aporteCentavos: Long = 0,
    val saldoCentavos: Long = 0,
)

data class Investimento(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val metaCentavos: Long = 0,
    val atualizacoes: List<AtualizacaoInvestimento> = emptyList(),
)

data class Dados(
    val saldoInicialCentavos: Long = 0,
    val limiteContaVariavelCentavos: Long = 0,
    val lancamentos: List<Lancamento> = emptyList(),
    val cartoes: List<Cartao> = emptyList(),
    val investimentos: List<Investimento> = emptyList(),
    val categoriasReceita: List<String> = listOf("Salário", "Estágio", "Freelance", "Pix recebido", "Outros"),
    val categoriasDespesa: List<String> = listOf(
        "Moradia", "Mercado", "Transporte", "Contas da casa", "Saúde",
        "Lazer", "Assinaturas", "Outros"
    ),
    val categoriasCartao: List<String> = listOf(
        "Mercado", "Compras", "Transporte", "Lazer", "Assinaturas", "Outros"
    ),
    /** Exigir biometria/PIN do aparelho para abrir o app. */
    val bloqueioBiometria: Boolean = false,
    /** FLAG_SECURE: bloqueia screenshot e prévia na tela de recentes. */
    val protecaoTela: Boolean = true,
    /** Ocultar os valores nas telas (modo "olho fechado"). */
    val ocultarValores: Boolean = false,
    /** Claro/escuro: seguir o celular (padrão), forçar claro ou escuro. */
    val temaModo: ModoTema = ModoTema.SISTEMA,
    /** Material You (cores do Android) ou uma cor predefinida. */
    val temaCor: CorTema = CorTema.MATERIAL_YOU,
)

/* ---------- datas ---------- */

fun hojeIso(): String = LocalDate.now().toString()

fun parseData(iso: String): LocalDate? = try {
    LocalDate.parse(iso)
} catch (e: Exception) {
    null
}

fun fmtData(iso: String): String {
    val d = parseData(iso) ?: return iso
    return "%02d/%02d/%d".format(d.dayOfMonth, d.monthValue, d.year)
}

fun doMes(l: Lancamento, mes: Int, ano: Int): Boolean {
    val d = parseData(l.data) ?: return false
    return d.year == ano && d.monthValue == mes + 1
}

fun vencido(l: Lancamento): Boolean =
    l.tipo == TipoLancamento.DESPESA && !l.pago && l.data < hojeIso()

/**
 * Vencimento da fatura de uma compra: compra até o dia de fechamento entra na
 * fatura que fecha naquele mês; depois do fechamento, na do mês seguinte.
 * O vencimento cai no mesmo mês do fechamento se vencimento > fechamento,
 * senão no mês seguinte.
 */
fun vencimentoFatura(cartao: Cartao, dataCompra: LocalDate): LocalDate {
    val fechamento = cartao.fechamento.coerceIn(1, 31)
    val vencimento = cartao.vencimento.coerceIn(1, 31)
    var mesFechamento = YearMonth.from(dataCompra)
    if (dataCompra.dayOfMonth > fechamento) mesFechamento = mesFechamento.plusMonths(1)
    val mesVencimento =
        if (vencimento > fechamento) mesFechamento else mesFechamento.plusMonths(1)
    return mesVencimento.atDay(minOf(vencimento, mesVencimento.lengthOfMonth()))
}

/* ---------- cálculos (mesmas regras do app.js da v0.1.0) ---------- */

data class TotaisMes(
    val receitas: Long,
    val receitasRecebidas: Long,
    val despesas: Long,
    val despesasPagas: Long,
    val faltaPagar: Long,
    val atrasadas: List<Lancamento>,
)

fun totaisMes(dados: Dados, mes: Int, ano: Int): TotaisMes {
    val ls = dados.lancamentos.filter { doMes(it, mes, ano) }
    fun soma(f: (Lancamento) -> Boolean) = ls.filter(f).sumOf { it.valorCentavos }
    return TotaisMes(
        receitas = soma { it.tipo == TipoLancamento.RECEITA },
        receitasRecebidas = soma { it.tipo == TipoLancamento.RECEITA && it.pago },
        despesas = soma { it.tipo == TipoLancamento.DESPESA },
        despesasPagas = soma { it.tipo == TipoLancamento.DESPESA && it.pago },
        faltaPagar = soma { it.tipo == TipoLancamento.DESPESA && !it.pago },
        atrasadas = ls.filter { vencido(it) },
    )
}

/** Saldo inicial + tudo que já entrou − tudo que já saiu − aportes (todos os anos). */
fun saldoAtual(dados: Dados): Long {
    var s = dados.saldoInicialCentavos
    for (l in dados.lancamentos) {
        if (!l.pago) continue
        s += if (l.tipo == TipoLancamento.RECEITA) l.valorCentavos else -l.valorCentavos
    }
    for (inv in dados.investimentos) {
        for (u in inv.atualizacoes) s -= u.aporteCentavos
    }
    return s
}

fun faturaDoCartao(dados: Dados, cartao: Cartao, mes: Int, ano: Int): List<Lancamento> =
    dados.lancamentos.filter { it.cartaoId == cartao.id && doMes(it, mes, ano) }
        .sortedBy { it.dataCompra ?: it.data }

fun usadoNoCartao(dados: Dados, cartao: Cartao): Long =
    dados.lancamentos.filter { it.cartaoId == cartao.id && !it.pago }
        .sumOf { it.valorCentavos }

data class TotalInvestido(val saldo: Long, val aportes: Long, val rendimento: Long)

fun totalInvestido(dados: Dados): TotalInvestido {
    var saldo = 0L
    var aportes = 0L
    for (inv in dados.investimentos) {
        val us = inv.atualizacoes.sortedBy { it.ano * 12 + it.mes }
        if (us.isNotEmpty()) saldo += us.last().saldoCentavos
        aportes += us.sumOf { it.aporteCentavos }
    }
    return TotalInvestido(saldo, aportes, saldo - aportes)
}
