package br.com.lbgobbi.monevo

import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import br.com.lbgobbi.monevo.data.CorTema
import br.com.lbgobbi.monevo.data.ModoTema
import br.com.lbgobbi.monevo.data.Store
import br.com.lbgobbi.monevo.ui.MonevoApp
import br.com.lbgobbi.monevo.ui.MonevoTheme
import kotlinx.coroutines.launch

/*
 * Bloqueio opcional (M2 da auditoria) + proteção de tela.
 *
 * - Se `bloqueioBiometria` estiver ligado, pede biometria OU a credencial do
 *   aparelho (PIN/padrão/senha) ao abrir e ao voltar de mais de 30s em
 *   segundo plano. Em Android < 11 (API 30) o BiometricPrompt não aceita a
 *   credencial do aparelho, então lá o pedido é só biometria (com botão
 *   "Cancelar"); sem biometria cadastrada nesse caso, vale a regra abaixo.
 * - Se o aparelho não tiver credencial/biometria cadastrada (ou o sensor
 *   estiver indisponível), NÃO trava o usuário fora: avisa uma vez por sessão
 *   e deixa entrar. O bloqueio só passa a valer quando houver credencial.
 * - `protecaoTela` (padrão ligado) aplica FLAG_SECURE: bloqueia print,
 *   gravação de tela e a prévia na tela de recentes. Aplicado já no
 *   onCreate, antes de os dados carregarem, e ajustado quando a preferência
 *   chega/muda.
 *
 * FragmentActivity é exigência do BiometricPrompt.
 */
class MainActivity : FragmentActivity() {

    private val store by lazy { Store(applicationContext) }

    private var configCarregada by mutableStateOf(false)
    private var bloqueioAtivo by mutableStateOf(false)
    private var desbloqueado by mutableStateOf(false)
    private var mensagemErro by mutableStateOf<String?>(null)
    // Aparência (Ajustes): padrão seguir o celular + Material You, até as
    // preferências carregarem; muda na hora quando o usuário escolhe.
    private var temaModo by mutableStateOf(ModoTema.SISTEMA)
    private var temaCor by mutableStateOf(CorTema.MATERIAL_YOU)
    private var avisoSemBloqueio by mutableStateOf<String?>(null)

    private var promptEmAndamento = false
    private var avisoSemBloqueioJaMostrado = false
    private var bloqueioAnterior: Boolean? = null
    /** elapsedRealtime de quando foi para segundo plano já desbloqueado. */
    private var saiuEmElapsed = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // protecaoTela tem padrão ligado: protege desde o primeiro frame.
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()

        if (savedInstanceState != null) {
            // Rotação/recriação na mesma sessão não pede desbloqueio de novo;
            // se ficou >30s fora, avaliarTimeout() trava de qualquer forma.
            desbloqueado = savedInstanceState.getBoolean(CHAVE_DESBLOQUEADO, false)
            saiuEmElapsed = savedInstanceState.getLong(CHAVE_SAIU_EM, 0L)
        }

        lifecycleScope.launch {
            store.dados.collect { dados ->
                aplicarProtecaoTela(dados.protecaoTela)
                temaModo = dados.temaModo
                temaCor = dados.temaCor
                val anterior = bloqueioAnterior
                bloqueioAnterior = dados.bloqueioBiometria
                bloqueioAtivo = dados.bloqueioBiometria
                if (!configCarregada) {
                    configCarregada = true
                    avaliarTimeout()
                } else if (anterior == false && dados.bloqueioBiometria) {
                    // Acabou de ligar nos Ajustes, já dentro do app: não trava
                    // na hora; o bloqueio vale na próxima abertura/volta.
                    desbloqueado = true
                    if (autenticacaoDisponivel() != BiometricManager.BIOMETRIC_SUCCESS) {
                        avisarSemBloqueio()
                    }
                }
            }
        }

        setContent {
            MonevoTheme(modo = temaModo, cor = temaCor) {
                val precisaDesbloquear =
                    configCarregada && bloqueioAtivo && !desbloqueado
                LaunchedEffect(precisaDesbloquear) {
                    if (precisaDesbloquear) tentarDesbloquear()
                }
                when {
                    !configCarregada -> TelaEspera()
                    precisaDesbloquear -> TelaBloqueio(
                        mensagemErro = mensagemErro,
                        aoDesbloquear = { tentarDesbloquear() },
                    )
                    else -> MonevoApp()
                }
                val aviso = avisoSemBloqueio
                if (aviso != null) {
                    AlertDialog(
                        onDismissRequest = { avisoSemBloqueio = null },
                        title = { Text("Bloqueio não aplicado") },
                        text = { Text(aviso) },
                        confirmButton = {
                            TextButton(onClick = { avisoSemBloqueio = null }) {
                                Text("Entendi")
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (configCarregada) avaliarTimeout()
    }

    override fun onStop() {
        super.onStop()
        // A tela de PIN do aparelho também para esta activity; nesse caso o
        // prompt está em andamento e não conta como "saiu do app".
        if (desbloqueado && bloqueioAtivo && !promptEmAndamento) {
            saiuEmElapsed = SystemClock.elapsedRealtime()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(CHAVE_DESBLOQUEADO, desbloqueado)
        outState.putLong(CHAVE_SAIU_EM, saiuEmElapsed)
    }

    /** Trava de novo se ficou mais de 30s em segundo plano já desbloqueado. */
    private fun avaliarTimeout() {
        if (bloqueioAtivo && desbloqueado && saiuEmElapsed > 0L &&
            SystemClock.elapsedRealtime() - saiuEmElapsed > TIMEOUT_MS
        ) {
            desbloqueado = false
        }
        saiuEmElapsed = 0L
    }

    private fun aplicarProtecaoTela(ativa: Boolean) {
        if (ativa) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun autenticadores(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            // Credencial do aparelho no BiometricPrompt só existe no Android 11+.
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }

    private fun autenticacaoDisponivel(): Int =
        BiometricManager.from(this).canAuthenticate(autenticadores())

    private fun avisarSemBloqueio() {
        if (avisoSemBloqueioJaMostrado) return
        avisoSemBloqueioJaMostrado = true
        avisoSemBloqueio =
            "O bloqueio está ligado nos Ajustes, mas este aparelho não tem " +
                "PIN, padrão, senha ou biometria disponível para confirmar. " +
                "Para não te deixar de fora, o Monevo abriu sem bloqueio. " +
                "Cadastre uma credencial nas configurações do aparelho para " +
                "o bloqueio passar a valer."
    }

    private fun tentarDesbloquear() {
        if (promptEmAndamento || desbloqueado) return
        if (autenticacaoDisponivel() != BiometricManager.BIOMETRIC_SUCCESS) {
            // Sem credencial cadastrada (ou sensor indisponível): avisa e
            // deixa entrar, em vez de travar o usuário fora do próprio app.
            desbloqueado = true
            mensagemErro = null
            avisarSemBloqueio()
            return
        }
        promptEmAndamento = true
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    promptEmAndamento = false
                    desbloqueado = true
                    mensagemErro = null
                    saiuEmElapsed = 0L
                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence,
                ) {
                    promptEmAndamento = false
                    if (autenticacaoDisponivel() !=
                        BiometricManager.BIOMETRIC_SUCCESS
                    ) {
                        // A credencial sumiu no meio do caminho: mesma regra,
                        // avisa e deixa entrar.
                        desbloqueado = true
                        mensagemErro = null
                        avisarSemBloqueio()
                    } else {
                        // Cancelou, errou demais etc.: continua bloqueado e a
                        // tela de bloqueio oferece tentar de novo.
                        mensagemErro = errString.toString()
                    }
                }
                // onAuthenticationFailed (dedo não reconhecido): o próprio
                // prompt mostra o aviso e continua aberto; nada a fazer.
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Desbloquear o Monevo")
            .setSubtitle("Confirme com biometria ou com o PIN do aparelho")
            .setAllowedAuthenticators(autenticadores())
            .setConfirmationRequired(false)
            .apply {
                // Botão negativo é incompatível com DEVICE_CREDENTIAL; só
                // existe no caminho antigo (Android < 11, só biometria).
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                    setNegativeButtonText("Cancelar")
                }
            }
            .build()
        prompt.authenticate(info)
    }

    private companion object {
        const val TIMEOUT_MS = 30_000L
        const val CHAVE_DESBLOQUEADO = "desbloqueado"
        const val CHAVE_SAIU_EM = "saiuEmElapsed"
    }
}

@Composable
private fun TelaEspera() {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) { Text("Monevo", style = MaterialTheme.typography.headlineMedium) }
    }
}

@Composable
private fun TelaBloqueio(mensagemErro: String?, aoDesbloquear: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Monevo", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "App bloqueado. Confirme com biometria ou com o PIN, " +
                    "padrão ou senha do aparelho para ver suas finanças.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            if (mensagemErro != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    mensagemErro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = aoDesbloquear) { Text("Desbloquear") }
        }
    }
}
