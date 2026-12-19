# Monevo 💰

App financeiro pessoal em português, pensado para o celular: receitas, despesas,
cartões de crédito, investimentos e gráficos — tudo em reais (R$), com visual
suave e modo escuro automático.

O Monevo nasceu como um espaço dentro do Muse e agora também é um **app Android
instalável (APK)**, para usar offline, direto na tela inicial.

## Privacidade primeiro

- **100% offline**: o app nem pede permissão de internet.
- **Seus dados ficam só no seu aparelho** (armazenamento local do app).
- O código **não contém nenhum dado financeiro real** — o app começa vazio.

## O que ele faz

- **Início**: saldo na conta, falta pagar, total nos cartões, próxima conta,
  alertas de contas vencidas e saldo final previsto do mês.
- **Mês**: receitas e despesas do mês em ordem de data, com baixa rápida (✓).
- **Cartões**: limite com barra de usado/disponível, dias de fechamento e
  vencimento, registrar saída (à vista ou parcelada) e pagar a fatura.
- **Investir**: atualização mensal com aporte e saldo no banco; o rendimento é
  calculado sozinho. Metas com barra de progresso.
- **Ano**: resumo mês a mês de receitas, despesas e saldo.
- **Gráfico**: receitas e despesas por categoria, em R$ e porcentagem.
- Categorias cadastráveis, selo ★ Prioridade para contas da casa, Pix/boleto
  guardado junto da conta com botão de copiar e máscara de moeda brasileira
  (digitar `1` vira `0,01`, `3` vira `0,13`, `2` vira `1,32`).

## Como baixar o APK

A cada versão, o GitHub Actions compila o APK automaticamente e anexa na
**release** correspondente (aba *Releases* deste repositório). É só baixar o
arquivo `monevo-vX.Y.Z.apk` e instalar no Android (pode ser preciso permitir
"instalar apps de fontes desconhecidas" para o navegador/arquivos).

> Por enquanto o APK é a versão *debug* (assinada com a chave de depuração),
> ideal para uso pessoal e testes. A assinatura de produção entra quando o
> app for publicado de verdade.

## Como compilar você mesmo

Pré-requisitos: **JDK 17** e **Android SDK** (plataforma 34), ou o
**Android Studio**.

```bash
# Com Gradle instalado (8.9+):
gradle assembleDebug

# O APK sai em:
# app/build/outputs/apk/debug/app-debug.apk
```

No Android Studio, basta abrir esta pasta como projeto e clicar em ▶ (Run)
ou em *Build → Build APK(s)*.

## Estrutura do projeto

```
app/src/main/
├── AndroidManifest.xml          # sem permissão de internet, de propósito
├── java/br/com/lbgobbi/monevo/
│   └── MainActivity.java        # WebView que roda o app local
└── assets/
    ├── index.html               # telas e abas
    ├── app.css                  # visual soft + modo escuro automático
    └── app.js                   # regras, cálculos e dados (localStorage)
.github/workflows/build-apk.yml  # gera o APK a cada tag v*
CHANGELOG.md                     # histórico de versões
```

A interface é um app web local dentro de uma WebView Android. Isso mantém o
código simples, rápido de lapidar e fácil de portar no futuro.

O ícone do app (carteira branca sobre fundo verde `#01A51E`) é um *adaptive
icon* em vetor XML (`res/drawable/ic_launcher_foreground.xml` +
`ic_launcher_background.xml`), recriado a partir da logo original desenhada
pelo autor — assim ele fica nítido em qualquer tamanho, sem arquivo de
imagem pesado no projeto.

## Versões

Novas versões sobem quando há mudanças prontas — em geral uma vez por semana —
sempre com tag (`v0.1.0`, `v0.2.0`, …), notas no [CHANGELOG.md](CHANGELOG.md)
e APK anexado à release.

## Licença e código aberto

Por enquanto este repositório é **privado** e o código ainda **não tem licença
pública**. A intenção é abrir o código no futuro, com uma licença aberta
(provavelmente MIT), quando o app estiver mais maduro. Até lá, todos os
direitos reservados ao autor.
