package br.com.lbgobbi.monevo.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

/*
 * Persistência local com DataStore (Preferences): os dados inteiros viram um
 * JSON guardado só no aparelho. É a opção mais simples e robusta para o
 * tamanho atual do app (uma pessoa, poucos milhares de lançamentos no
 * máximo) e dispensa gerar código de banco (Room/kapt). Se um dia o volume
 * crescer, migrar para Room é o caminho natural.
 */

private val Context.dataStore by preferencesDataStore(name = "monevo")
private val CHAVE_DADOS = stringPreferencesKey("dados_v2")

class Store(private val context: Context) {

    val dados: Flow<Dados> = context.dataStore.data.map { prefs ->
        prefs[CHAVE_DADOS]?.let { decodificar(it) } ?: Dados()
    }

    suspend fun salvar(dados: Dados) {
        context.dataStore.edit { it[CHAVE_DADOS] = codificar(dados) }
    }
}

/* ---------- JSON (org.json já vem no Android, sem dependência nova) ---------- */

private fun codificar(d: Dados): String {
    val o = JSONObject()
    o.put("saldoInicial", d.saldoInicialCentavos)
    o.put("limiteContaVariavel", d.limiteContaVariavelCentavos)
    o.put("lancamentos", JSONArray().apply {
        d.lancamentos.forEach { l ->
            put(JSONObject().apply {
                put("id", l.id)
                put("tipo", l.tipo.name)
                put("nome", l.nome)
                put("valor", l.valorCentavos)
                put("data", l.data)
                put("categoria", l.categoria)
                put("pago", l.pago)
                put("prioridade", l.prioridade)
                put("pix", l.pix)
                put("parcela", l.parcela ?: JSONObject.NULL)
                put("cartaoId", l.cartaoId ?: JSONObject.NULL)
                put("dataCompra", l.dataCompra ?: JSONObject.NULL)
                put("grupoId", l.grupoId ?: JSONObject.NULL)
            })
        }
    })
    o.put("cartoes", JSONArray().apply {
        d.cartoes.forEach { c ->
            put(JSONObject().apply {
                put("id", c.id)
                put("nome", c.nome)
                put("banco", c.banco)
                put("bandeira", c.bandeira)
                put("limite", c.limiteCentavos)
                put("fechamento", c.fechamento)
                put("vencimento", c.vencimento)
            })
        }
    })
    o.put("investimentos", JSONArray().apply {
        d.investimentos.forEach { inv ->
            put(JSONObject().apply {
                put("id", inv.id)
                put("nome", inv.nome)
                put("meta", inv.metaCentavos)
                put("atualizacoes", JSONArray().apply {
                    inv.atualizacoes.forEach { u ->
                        put(JSONObject().apply {
                            put("mes", u.mes)
                            put("ano", u.ano)
                            put("aporte", u.aporteCentavos)
                            put("saldo", u.saldoCentavos)
                        })
                    }
                })
            })
        }
    })
    o.put("categoriasReceita", JSONArray(d.categoriasReceita))
    o.put("categoriasDespesa", JSONArray(d.categoriasDespesa))
    o.put("categoriasCartao", JSONArray(d.categoriasCartao))
    return o.toString()
}

private fun JSONObject.optStringOrNull(nome: String): String? =
    if (isNull(nome)) null else optString(nome).ifEmpty { null }

private fun JSONArray.paraListaStrings(): List<String> =
    (0 until length()).map { optString(it) }.filter { it.isNotEmpty() }

private fun decodificar(bruto: String): Dados = try {
    val o = JSONObject(bruto)
    val lancamentos = mutableListOf<Lancamento>()
    val arrL = o.optJSONArray("lancamentos") ?: JSONArray()
    for (i in 0 until arrL.length()) {
        val l = arrL.optJSONObject(i) ?: continue
        lancamentos += Lancamento(
            id = l.optString("id"),
            tipo = if (l.optString("tipo") == "RECEITA") TipoLancamento.RECEITA
            else TipoLancamento.DESPESA,
            nome = l.optString("nome"),
            valorCentavos = l.optLong("valor"),
            data = l.optString("data"),
            categoria = l.optString("categoria"),
            pago = l.optBoolean("pago"),
            prioridade = l.optBoolean("prioridade"),
            pix = l.optString("pix"),
            parcela = l.optStringOrNull("parcela"),
            cartaoId = l.optStringOrNull("cartaoId"),
            dataCompra = l.optStringOrNull("dataCompra"),
            grupoId = l.optStringOrNull("grupoId"),
        )
    }
    val cartoes = mutableListOf<Cartao>()
    val arrC = o.optJSONArray("cartoes") ?: JSONArray()
    for (i in 0 until arrC.length()) {
        val c = arrC.optJSONObject(i) ?: continue
        cartoes += Cartao(
            id = c.optString("id"),
            nome = c.optString("nome"),
            banco = c.optString("banco"),
            bandeira = c.optString("bandeira"),
            limiteCentavos = c.optLong("limite"),
            fechamento = c.optInt("fechamento", 1),
            vencimento = c.optInt("vencimento", 10),
        )
    }
    val investimentos = mutableListOf<Investimento>()
    val arrI = o.optJSONArray("investimentos") ?: JSONArray()
    for (i in 0 until arrI.length()) {
        val inv = arrI.optJSONObject(i) ?: continue
        val atualizacoes = mutableListOf<AtualizacaoInvestimento>()
        val arrU = inv.optJSONArray("atualizacoes") ?: JSONArray()
        for (j in 0 until arrU.length()) {
            val u = arrU.optJSONObject(j) ?: continue
            atualizacoes += AtualizacaoInvestimento(
                mes = u.optInt("mes"),
                ano = u.optInt("ano"),
                aporteCentavos = u.optLong("aporte"),
                saldoCentavos = u.optLong("saldo"),
            )
        }
        investimentos += Investimento(
            id = inv.optString("id"),
            nome = inv.optString("nome"),
            metaCentavos = inv.optLong("meta"),
            atualizacoes = atualizacoes,
        )
    }
    val padrao = Dados()
    Dados(
        saldoInicialCentavos = o.optLong("saldoInicial"),
        limiteContaVariavelCentavos = o.optLong("limiteContaVariavel"),
        lancamentos = lancamentos,
        cartoes = cartoes,
        investimentos = investimentos,
        categoriasReceita = o.optJSONArray("categoriasReceita")?.paraListaStrings()
            ?.ifEmpty { padrao.categoriasReceita } ?: padrao.categoriasReceita,
        categoriasDespesa = o.optJSONArray("categoriasDespesa")?.paraListaStrings()
            ?.ifEmpty { padrao.categoriasDespesa } ?: padrao.categoriasDespesa,
        categoriasCartao = o.optJSONArray("categoriasCartao")?.paraListaStrings()
            ?.ifEmpty { padrao.categoriasCartao } ?: padrao.categoriasCartao,
    )
} catch (e: Exception) {
    Dados() // JSON corrompido: começa vazio em vez de quebrar
}
