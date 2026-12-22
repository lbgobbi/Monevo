<div align="center">

<img src="Monevo_icon.png" alt="Logo do Monevo" width="160" />

<h1>💚 Monevo</h1>

**App financeiro pessoal para Android, em português e reais (R$)** —
receitas, despesas, cartões, investimentos e gráficos, 100% offline
e com os seus dados só no seu aparelho.

[![Versão](https://img.shields.io/badge/vers%C3%A3o-v0.4.2-01A51E)](https://github.com/lbgobbi/Monevo/releases/tag/v0.4.2)
[![Android](https://img.shields.io/badge/Android-APK-3DDC84?logo=android&logoColor=white)](https://github.com/lbgobbi/Monevo/releases)
[![Offline](https://img.shields.io/badge/100%25-offline-01A51E)](#privacidade)
[![Em breve no F-Droid](https://img.shields.io/badge/F--Droid-em%20breve-lightgrey)](#em-breve)

</div>

> [!WARNING]
> **Seus dados ficam só no seu aparelho.** O Monevo não tem conta, não
> pede permissão de internet e não envia nada para servidor nenhum.
> O app começa vazio — nenhum dado financeiro real acompanha o código.
>
> O projeto está **em desenvolvimento** e sendo lapidado aos poucos:
> espere mudanças frequentes entre versões.

## 📸 Capturas de tela

<!-- As capturas de tela entram aqui. Sugestão de organização:
     | Início | Mês | Cartões |
     |---|---|---|
     | ![Início](design/screenshots/inicio.png) | ![Mês](design/screenshots/mes.png) | ![Cartões](design/screenshots/cartoes.png) |
     | Investir | Ano | Gráfico |
     |---|---|---|
     | ![Investir](design/screenshots/investir.png) | ![Ano](design/screenshots/ano.png) | ![Gráfico](design/screenshots/grafico.png) |
-->
*Em breve — as imagens do app serão adicionadas aqui.*

## ✨ Recursos

- 🏠 **Início** — saldo na conta, falta pagar, total nos cartões,
  próxima conta, alertas de contas vencidas e saldo final previsto do mês.
- 🗓️ **Mês** — receitas e despesas do mês em ordem de data, com baixa
  rápida (✓) e contas recorrentes ou parceladas.
- 💳 **Cartões** — limite com barra de usado/disponível, dias de
  fechamento e vencimento, registrar saída (à vista ou parcelada) e
  pagar a fatura.
- 📈 **Investir** — atualização mensal com aporte e saldo no banco; o
  rendimento é calculado sozinho. Metas com barra de progresso.
- 📅 **Ano** — resumo mês a mês de receitas, despesas e saldo.
- 📊 **Gráfico** — receitas e despesas por categoria, em R$ e porcentagem.
- 🏷️ **Categorias cadastráveis** para receitas, despesas e cartões.
- ★ **Selo Prioridade** para destacar as contas importantes da casa.
- 📋 **Pix/boleto** guardado junto da conta, com botão de copiar.
- ⌨️ **Máscara de moeda brasileira** da direita para a esquerda:
  digitar `1` vira `0,01`, `3` vira `0,13`, `2` vira `1,32`.
- 🎨 **Material 3 Expressive** — visual Material 3 do Google em tudo (abas,
  cartões, botões, folhas e ícones Material).
- 🌈 **Tema do seu jeito** — nos Ajustes: **Material You** (cores do seu
  Android/papel de parede, Android 12+) ou uma cor predefinida (verde,
  roxo, azul, rosa, laranja, vermelho, turquesa) tingindo o app inteiro.
- 🌙 **Claro, escuro ou seguir o celular** (padrão), aplicado na hora.

## ⬇️ Baixar agora

### Android

<a href="https://github.com/lbgobbi/Monevo/releases">
  <img src="https://img.shields.io/badge/Baixar%20APK-Android-01A51E?style=for-the-badge&logo=android&logoColor=white" alt="Baixar APK para Android" />
</a>

1. Abra a aba **[Releases](https://github.com/lbgobbi/Monevo/releases)**
   deste repositório e baixe o arquivo `monevo-vX.Y.Z.apk` da versão
   mais recente.
2. Instale no Android (pode ser preciso permitir “instalar apps de
   fontes desconhecidas” para o navegador ou gerenciador de arquivos).
3. Pronto: o app abre vazio, sem conta e sem internet.

> **Assinatura:** desde a v0.2.1 o projeto tem infraestrutura de
> assinatura de produção (build release com R8, chave só em secrets —
> ver [Assinatura do APK](#-assinatura-do-apk)). Enquanto a chave não
> é cadastrada nos secrets, o workflow avisa no log e o APK sai
> *debug* (chave de teste pública), ideal só para uso pessoal/testes.
> Confira o arquivo `.sha256` ao lado do APK na release para validar
> o download.

### 🔜 Em breve

- **F-Droid** — publicação planejada para em breve, para baixar e
  atualizar o app pela loja livre.
- Novas plataformas entram nesta seção conforme o projeto crescer.

## 🔒 Privacidade

- **100% offline**: o app nem pede permissão de internet, e tráfego
  em texto claro é proibido por configuração
  (`res/xml/network_security_config.xml`).
- **Sem conta e sem servidor**: os dados ficam no armazenamento local
  do aparelho.
- **Sem backup automático**: o backup do Android está desligado
  (`allowBackup=false` + regras em `res/xml/` excluindo tudo da nuvem
  e da transferência entre aparelhos). Seus lançamentos, chaves Pix e
  códigos de boleto **não** vão para o Google Drive nem para outro
  celular sozinhos. O outro lado: trocar de aparelho não leva os
  dados automaticamente.
- **Código limpo**: nenhum dado financeiro real acompanha o projeto —
  cada instalação começa do zero.

## 🛠️ Como compilar

Pré-requisitos: **JDK 17** e **Android SDK** (plataforma 34), ou o
**Android Studio**.

```bash
# Com Gradle instalado (8.9+):
gradle assembleDebug

# O APK sai em:
# app/build/outputs/apk/debug/app-debug.apk

# Release (minificado com R8). Sem as variáveis de assinatura abaixo,
# sai SEM assinatura de produção (app-release-unsigned.apk, não instala):
gradle assembleRelease
```

No Android Studio, basta abrir esta pasta como projeto e clicar em ▶
(Run) ou em *Build → Build APK(s)*.

A cada tag de versão (`v0.1.0`, `v0.2.0`, …), o GitHub Actions compila
o APK (com o `.sha256` dele) e anexa à release automaticamente — o
arquivo do workflow é `.github/workflows/build-apk.yml`, com actions
fixadas por SHA e permissões mínimas por job. O Dependabot
(`.github/dependabot.yml`) vigia dependências e actions semanalmente,
só propondo PRs para revisão.

## 🔏 Assinatura do APK

O APK de produção é assinado com uma chave própria (keystore), que
**nunca** entra no repositório: o Gradle lê tudo de variáveis de
ambiente e o GitHub Actions lê dos *secrets* do repositório
(*Settings → Secrets and variables → Actions*).

| Secret | O que é |
|---|---|
| `KEYSTORE_BASE64` | O arquivo `.jks` codificado em base64 (uma linha só) |
| `KEYSTORE_PASSWORD` | Senha do keystore |
| `KEY_ALIAS` | Alias da chave dentro do keystore |
| `KEY_PASSWORD` | Senha da chave |

Com os 4 secrets cadastrados, o workflow decodifica o keystore num
arquivo temporário, exporta `KEYSTORE_PATH` e publica o
`assembleRelease` assinado. **Sem os secrets**, ele avisa bem visível
no log/resumo e gera o APK *debug* (transição da v0.2.1, para não
quebrar a release antes do cadastro) — cadastre a chave e gere uma
nova tag para o primeiro release assinado de verdade.

Para gerar a chave (uma única vez, na sua máquina):

```bash
keytool -genkeypair -v -keystore monevo-release.jks -alias monevo \
  -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 monevo-release.jks   # cole a saída no secret KEYSTORE_BASE64
```

> ⚠️ **Guarde backup do `.jks` e das senhas fora do GitHub** (gerenciador
> de senhas/cofre). Perder a chave impede atualizar o app já instalado
> nos aparelhos — só desinstalando e perdendo os dados locais.
> E atenção na troca debug → produção: como a assinatura muda, quem
> tem o APK debug instalado precisa desinstalar antes de instalar o
> assinado (os dados locais se perdem nessa troca única).

Compilando release localmente, as mesmas variáveis valem:
`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## 🗂️ Estrutura do projeto

```
app/src/main/
├── AndroidManifest.xml              # sem internet, sem backup, sem cleartext
├── res/xml/                         # regras de backup/transferência e rede
└── java/br/com/lbgobbi/monevo/
    ├── MainActivity.kt              # entrada do app (Compose)
    ├── data/
    │   ├── Model.kt                 # modelos e cálculos (centavos)
    │   └── Store.kt                 # persistência local (DataStore + JSON)
    └── ui/
        ├── Theme.kt                 # Material 3 Expressive (dynamic color)
        ├── App.kt                   # abas e telas
        ├── Forms.kt                 # folhas de lançamento/cartão/etc.
        └── Components.kt            # máscara de moeda, linhas, cartões
.github/workflows/build-apk.yml      # gera o APK a cada tag v* (SHA-pinned)
.github/dependabot.yml               # vigia dependências e actions
CHANGELOG.md                         # histórico de versões
```

Desde a v0.2.0 o app é **Kotlin + Jetpack Compose + Material 3**
(Material 3 Expressive): nada de WebView. Os dados ficam num DataStore local,
só no aparelho.

O ícone do app (carteira branca sobre fundo verde `#01A51E`) é um
*adaptive icon* em vetor XML (`res/drawable/ic_launcher_foreground.xml`
+ `ic_launcher_background.xml`), recriado a partir da logo original
desenhada pelo autor — assim ele fica nítido em qualquer tamanho.

## 🏷️ Versões

Novas versões sobem quando há mudanças prontas — em geral uma vez por
semana — sempre com tag, notas no [CHANGELOG.md](CHANGELOG.md) e APK
anexado à [release](https://github.com/lbgobbi/Monevo/releases).

## 🧭 Roteiro

- [ ] Publicar no **F-Droid**
- [ ] Adicionar **capturas de tela** neste README
- [ ] Cadastrar a chave de assinatura nos secrets (infra pronta na v0.2.1)
- [x] Licença pública **GPL-3.0** (arquivo [LICENSE](LICENSE))
- [x] **Repositório público**, aberto a contribuições da comunidade
  (veja [CONTRIBUTING.md](CONTRIBUTING.md))

## 🤝 Contribuindo / Procuramos ajuda

O Monevo é software livre feito por voluntários — e ajuda é muito
bem-vinda, **sem compromisso e sem prazo**: ajuda quem pode, quando
pode. Comece pelo [CONTRIBUTING.md](CONTRIBUTING.md) e pelas issues
marcadas com
[`help wanted`](https://github.com/lbgobbi/Monevo/issues?q=is%3Aissue+is%3Aopen+label%3A%22help+wanted%22)
e
[`good first issue`](https://github.com/lbgobbi/Monevo/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22).

Especialmente procuramos:

- 🔒 **Revisão de segurança e privacidade** — o app guarda dados
  financeiros no aparelho; se você entende de segurança Android, sua
  revisão vale ouro. Achou algo sensível? Veja o
  [SECURITY.md](SECURITY.md) e reporte de forma privada.
- 🤖 **Revisão de código Android/Kotlin/Compose** — boas práticas,
  performance e acessibilidade.
- 🎨 **Design** — contribuições de design são bem-vindas, seguindo
  o foco visual do projeto: **Material 3 Expressive**.
- ✨ **Novas funções** — pode adicionar funções! Ideias e PRs com
  recursos novos são bem-vindos (função grande, abra uma issue
  antes pra conversar).

Uma regra é inegociável: o Monevo é **offline, sem coleta de dados,
sem telemetria, sem rastreadores e sem anúncios** — os dados ficam
só no aparelho. Contribuição que fure isso não entra. As diretrizes
completas estão no [CONTRIBUTING.md](CONTRIBUTING.md).

Todo mundo é bem-vindo, de quem está aprendendo a quem tem anos de
estrada. Respeito sempre: [Código de Conduta](CODE_OF_CONDUCT.md).

## 🙏 Agradecimentos

O Monevo nasceu como um espaço financeiro dentro do Muse e virou app
Android para viver na tela inicial do celular, offline e sob controle
total de quem usa.

## ⚖️ Licença e aviso legal

O Monevo é **software livre**, licenciado sob a
[GNU General Public License v3.0 (GPL-3.0)](LICENSE).

Em português simples: você pode usar, estudar, modificar e distribuir
este código. Mas, se distribuir o Monevo ou uma versão modificada dele,
precisa disponibilizar o código-fonte também, sob a mesma licença —
o código é aberto, e quem pegar precisa manter aberto.

O Monevo é apenas uma ferramenta de organização financeira pessoal:
**não é uma instituição financeira**, não movimenta dinheiro e **não
oferece recomendação de investimento**. Os números que ele mostra são
os que você lança — confira sempre os valores oficiais no seu banco.
