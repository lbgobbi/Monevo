package br.com.lbgobbi.monevo.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/*
 * Criptografia em repouso dos dados (auditoria M1).
 *
 * AES-256-GCM com chave gerada e guardada no Android Keystore: a chave nunca
 * sai do aparelho (não entra em backup nem é extraível pelo app), então o
 * texto cifrado sozinho — num backup, numa extração forense ou num aparelho
 * com root — não revela os dados financeiros.
 *
 * Formato gravado: "enc1:" + Base64(iv || ciphertext+tag), com IV aleatório
 * de 12 bytes gerado pelo próprio Cipher a cada escrita e tag GCM de 128
 * bits (detecta qualquer adulteração/corrupção na leitura).
 *
 * Sem a biblioteca security-crypto (depreciada): Keystore + javax.crypto
 * direto, como recomendado na auditoria.
 */
internal object Cripto {

    /** Marcador de formato: distingue texto cifrado do JSON antigo em claro. */
    const val PREFIXO = "enc1:"

    private const val ALIAS_CHAVE = "monevo_dados_v1"
    private const val TAMANHO_IV = 12 // bytes; padrão recomendado para GCM
    private const val TAMANHO_TAG_BITS = 128
    private const val TRANSFORMACAO = "AES/GCM/NoPadding"

    /** Evita duas threads gerarem a chave ao mesmo tempo na primeira escrita. */
    private val travaChave = Any()

    fun estaCifrado(bruto: String): Boolean = bruto.startsWith(PREFIXO)

    /**
     * Cifra [texto] e devolve no formato gravado. Cria a chave no Keystore
     * na primeira chamada. Lança exceção se o Keystore falhar — quem chama
     * NUNCA deve cair para texto claro como fallback.
     */
    fun cifrar(texto: String): String {
        val cipher = Cipher.getInstance(TRANSFORMACAO)
        // Sem IV informado: com randomized encryption (padrão da chave GCM),
        // o Keystore gera um IV aleatório novo a cada init.
        cipher.init(Cipher.ENCRYPT_MODE, obterChave(criarSeAusente = true))
        val iv = cipher.iv
        val cifrado = cipher.doFinal(texto.toByteArray(Charsets.UTF_8))
        return PREFIXO + Base64.encodeToString(iv + cifrado, Base64.NO_WRAP)
    }

    /**
     * Decifra um valor no formato gravado. Lança exceção (chave ausente,
     * Base64 inválido, tag GCM não confere...) se não der para decifrar —
     * quem chama trata como corrupção e preserva o conteúdo bruto.
     * Não cria chave nova aqui: uma chave recém-criada jamais decifraria o
     * conteúdo antigo e só esconderia o problema.
     */
    fun decifrar(bruto: String): String {
        require(estaCifrado(bruto)) { "conteúdo sem o marcador $PREFIXO" }
        val bytes = Base64.decode(bruto.removePrefix(PREFIXO), Base64.NO_WRAP)
        require(bytes.size > TAMANHO_IV) { "conteúdo cifrado curto demais" }
        val iv = bytes.copyOfRange(0, TAMANHO_IV)
        val cifrado = bytes.copyOfRange(TAMANHO_IV, bytes.size)
        val cipher = Cipher.getInstance(TRANSFORMACAO)
        cipher.init(
            Cipher.DECRYPT_MODE,
            obterChave(criarSeAusente = false),
            GCMParameterSpec(TAMANHO_TAG_BITS, iv),
        )
        return String(cipher.doFinal(cifrado), Charsets.UTF_8)
    }

    private fun obterChave(criarSeAusente: Boolean): SecretKey = synchronized(travaChave) {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(ALIAS_CHAVE, null) as? SecretKey)?.let { return@synchronized it }
        if (!criarSeAusente) {
            throw IllegalStateException("chave de criptografia ausente no Keystore")
        }
        val gerador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gerador.init(
            KeyGenParameterSpec.Builder(
                ALIAS_CHAVE,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        gerador.generateKey()
    }
}
