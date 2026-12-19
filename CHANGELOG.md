# Changelog — Monevo

Todas as versões do Monevo são registradas aqui. O formato segue
[Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o
versionamento é [SemVer](https://semver.org/lang/pt-BR/).

## [Não lançado]

### A fazer / lapidar aos poucos
- Resumo em imagem para compartilhar.
- Reordenar categorias arrastando.

## [0.2.0] — 2026-12-19

Migração de arquitetura: o Monevo virou um app Android moderno de verdade.

### Mudado
- **Kotlin + Jetpack Compose + Material 3 (Material You)** no lugar de
  Java + WebView com app web local.
- Visual Material You em tudo: cores do papel de parede no Android 12+
  (dynamic color), verde da logo (#01A51E) como reserva, ícones Material
  oficiais, barra de abas, cartões, botão flutuante e folhas Material.
- Persistência local moderna com **DataStore** (antes: localStorage da
  WebView). Valores em centavos, sem erro de ponto flutuante.
- Saída de cartão cai na fatura certa pelo dia de fechamento, com prévia
  do vencimento; mudar fechamento/vencimento move compras não pagas.
- Edição de repetição/parcelamento com escopo: só este, este e os
  próximos ou todos.
- Categorias com adicionar, renomear (atualiza lançamentos), excluir da
  lista e reordenar por setas.

### Mantido
- As 6 abas (Início, Mês, Cartões, Investir, Ano, Gráfico), lançamentos
  com Pix/boleto copiar, selo ★ Prioridade, repetir/parcelar, cartões
  com limite e pagar fatura, investimentos com aporte/saldo/rendimento/
  metas, máscara de moeda brasileira, modo escuro automático e
  100% offline, sem permissão de internet, começando vazio.

## [0.1.0] — 2026-12-19

Primeira versão do Monevo como app Android instalável (APK).

### Adicionado
- Projeto Android (WebView + app web local, 100% offline, sem permissão de internet).
- Abas Início, Mês, Cartões, Investir, Ano e Gráfico, em português e reais (R$).
- Lançamentos de receitas e despesas com categoria, data, Pix/boleto com botão de copiar,
  selo ★ Prioridade, repetir por meses e parcelar.
- Cartões com limite, barra de usado/disponível, dias de fechamento e vencimento,
  registrar saída e pagar fatura.
- Investimentos com atualização mensal (aporte + saldo no banco), rendimento calculado
  automaticamente e metas com barra de progresso.
- Categorias cadastráveis (receitas, despesas e cartões); categoria nova digitada
  ao lançar entra na lista sozinha.
- Máscara de moeda brasileira da direita para a esquerda (digitar 1 = 0,01).
- Modo escuro automático seguindo o sistema.
- Ícone do app: carteira branca sobre fundo verde (#01A51E), recriado em
  vetor (adaptive icon) a partir da logo original.
- GitHub Actions que gera o APK a cada tag de versão e anexa à release.
- O app começa vazio: nenhum dado financeiro real acompanha o código.
