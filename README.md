<div align="center">

<img src="Monevo_icon.png" alt="Logo do Monevo" width="160" />

<h1>💚 Monevo</h1>

**App financeiro pessoal para Android, em português e reais (R$)** —
receitas, despesas, cartões, investimentos e gráficos, 100% offline
e com os seus dados só no seu aparelho.

[![Versão](https://img.shields.io/badge/vers%C3%A3o-v0.2.0-01A51E)](https://github.com/lbgobbi/Monevo/releases/tag/v0.2.0)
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
- 🎨 **Material You** — visual Material 3 do Google em tudo (abas,
  cartões, botões, folhas e ícones Material), com as cores do papel de
  parede no Android 12+ e verde da logo como reserva.
- 🌙 **Modo escuro automático**, seguindo o sistema.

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

> Por enquanto o APK é a versão *debug* (assinada com a chave de
> depuração), ideal para uso pessoal e testes. A assinatura de
> produção entra quando o app for publicado de verdade.

### 🔜 Em breve

- **F-Droid** — publicação planejada para em breve, para baixar e
  atualizar o app pela loja livre.
- Novas plataformas entram nesta seção conforme o projeto crescer.

## 🔒 Privacidade

- **100% offline**: o app nem pede permissão de internet.
- **Sem conta e sem servidor**: os dados ficam no armazenamento local
  do aparelho.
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
```

No Android Studio, basta abrir esta pasta como projeto e clicar em ▶
(Run) ou em *Build → Build APK(s)*.

A cada tag de versão (`v0.1.0`, `v0.2.0`, …), o GitHub Actions compila
o APK e anexa à release automaticamente — o arquivo do workflow é
`.github/workflows/build-apk.yml`.

## 🗂️ Estrutura do projeto

```
app/src/main/
├── AndroidManifest.xml              # sem permissão de internet, de propósito
└── java/br/com/lbgobbi/monevo/
    ├── MainActivity.kt              # entrada do app (Compose)
    ├── data/
    │   ├── Model.kt                 # modelos e cálculos (centavos)
    │   └── Store.kt                 # persistência local (DataStore + JSON)
    └── ui/
        ├── Theme.kt                 # Material You (dynamic color)
        ├── App.kt                   # abas e telas
        ├── Forms.kt                 # folhas de lançamento/cartão/etc.
        └── Components.kt            # máscara de moeda, linhas, cartões
.github/workflows/build-apk.yml      # gera o APK a cada tag v*
CHANGELOG.md                         # histórico de versões
```

Desde a v0.2.0 o app é **Kotlin + Jetpack Compose + Material 3**
(Material You): nada de WebView. Os dados ficam num DataStore local,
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
- [ ] Assinatura de produção do APK
- [ ] **Abrir o código** com licença pública quando o app amadurecer

## 🙏 Agradecimentos

O Monevo nasceu como um espaço financeiro dentro do Muse e virou app
Android para viver na tela inicial do celular, offline e sob controle
total de quem usa.

## ⚖️ Licença e aviso legal

Por enquanto este repositório é **privado** e o código ainda **não tem
licença pública**. A intenção é abrir o código no futuro, com uma
licença aberta (provavelmente MIT), quando o app estiver mais maduro.
Até lá, todos os direitos reservados ao autor.

O Monevo é apenas uma ferramenta de organização financeira pessoal:
**não é uma instituição financeira**, não movimenta dinheiro e **não
oferece recomendação de investimento**. Os números que ele mostra são
os que você lança — confira sempre os valores oficiais no seu banco.
