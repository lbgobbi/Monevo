package br.com.lbgobbi.monevo.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

/*
 * Persistência local com DataStore (Preferences): os dados inteiros viram um
 * JSON guardado só no aparelho, cifrado com AES-GCM e chave no Android
 * Keystore (ver Cripto.kt — auditoria M1). É a opção mais simples e robusta
 * para o tamanho atual do app (uma pessoa, poucos milhares de lançamentos
 * no máximo) e dispensa gerar código de banco (Room/kapt). Se um dia o
 * volume crescer, migrar para Room é o caminho natural.
 *
 * Migração: versões antigas guardavam o JSON em texto claro (começando com
 * '{'). Esse formato continua sendo lido normalmente e a próxima escrita já
 * grava cifrado — sem o usuário perceber nada.
 *
 * Corrupção (auditoria B3): se o conteúdo guardado não decifrar ou não for
 * um JSON válido, ele NÃO é apagado em silêncio. A cópia bruta é preservada
 * numa chave separada (dados_corrompidos_<timestamp>), o app abre vazio e
 * [avisoDadosCorrompidos] sinaliza para a UI avisar o usuário. A chave
 * principal só é sobrescrita quando o usuário salvar algo novo.
 */

private val Context.dataStore by preferencesDataStore(name = "monevo")
private val CHAVE_DADOS = stringPreferencesKey("dados_v2")

class Store(private val context: Context) {

    private val _avisoDadosCorrompidos = MutableStateFlow(false)

    /** True quando houve corrupção preservada nesta sessão (para a UI avisar). */
    val avisoDadosCorrompidos: StateFlow<Boolean> = _avisoDadosCorrompidos.asStateFlow()

    /**
     * Conteúdo corrompido já preservado nesta sessão. Sem esta trava, o
     * edit() da preservação dispararia uma nova emissão com o mesmo conteúdo
     * corrompido, que preservaria de novo, em loop.
     */
    @Volatile
    private var corrompidoJaPreservado: String? = null

    val dados: Flow<Dados> = context.dataStore.data.map { prefs ->
        val bruto = prefs[CHAVE_DADOS]
        if (bruto.isNullOrEmpty()) {
            Dados()
        } else {
            try {
                val json = when {
                    Cripto.estaCifrado(bruto) -> Cripto.decifrar(bruto)
                    bruto.trimStart().startsWith("{") -> bruto // formato antigo, texto claro
                    else -> throw IllegalStateException("formato de dados desconhecido")
                }
                decodificar(json)
            } catch (e: Exception) {
                preservarCorrompido(bruto)
                Dados()
            }
        }
    }

    suspend fun salvar(dados: Dados) {
        // Cifra antes de abrir a edição: se a criptografia falhar, a exceção
        // sobe e nada é gravado — nunca cair para texto claro como fallback.
        val gravado = Cripto.cifrar(codificar(dados))
        context.dataStore.edit { it[CHAVE_DADOS] = gravado }
    }

    /** Guarda a cópia bruta do conteúdo ilegível e sinaliza para a UI. */
    private suspend fun preservarCorrompido(bruto: String) {
        _avisoDadosCorrompidos.value = true
        synchronized(this) {
            if (corrompidoJaPreservado == bruto) return
            corrompidoJaPreservado = bruto
        }
        try {
            val chave = stringPreferencesKey("dados_corrompidos_${System.currentTimeMillis()}")
            context.dataStore.edit { it[chave] = bruto }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Não derruba a leitura dos dados por falha ao preservar; libera
            // a trava para tentar de novo numa próxima emissão.
            synchronized(this) {
                if (corrompidoJaPreservado == bruto) corrompidoJaPreservado = null
            }
        }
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
    o.put("bloqueioBiometria", d.bloqueioBiometria)
    o.put("protecaoTela", d.protecaoTela)
    o.put("ocultarValores", d.ocultarValores)
    o.put("temaModo", d.temaModo.name)
    o.put("temaCor", d.temaCor.name)
    return o.toString()
}

private fun JSONObject.optStringOrNull(nome: String): String? =
    if (isNull(nome)) null else optString(nome).ifEmpty { null }

private fun JSONArray.paraListaStrings(): List<String> =
    (0 until length()).map { optString(it) }.filter { it.isNotEmpty() }

/**
 * Decodifica o JSON. Lança exceção se estiver corrompido — quem chama
 * (Store.dados) preserva a cópia bruta e sinaliza, em vez de apagar em
 * silêncio como antes (auditoria B3).
 */
private fun decodificar(bruto: String): Dados {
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
    return Dados(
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
        // Dados antigos não têm estes campos: valem os padrões do modelo.
        bloqueioBiometria = o.optBoolean("bloqueioBiometria", padrao.bloqueioBiometria),
        protecaoTela = o.optBoolean("protecaoTela", padrao.protecaoTela),
        ocultarValores = o.optBoolean("ocultarValores", padrao.ocultarValores),
        // Valor desconhecido/ausente (dados antigos) cai no padrão.
        temaModo = runCatching { ModoTema.valueOf(o.optString("temaModo")) }
            .getOrDefault(padrao.temaModo),
        temaCor = runCatching { CorTema.valueOf(o.optString("temaCor")) }
            .getOrDefault(padrao.temaCor),
    )
}
