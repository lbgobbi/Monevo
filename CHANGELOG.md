# Changelog — Monevo

Todas as versões do Monevo são registradas aqui. O formato segue
[Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o
versionamento é [SemVer](https://semver.org/lang/pt-BR/).

## [Não lançado]

### A fazer / lapidar aos poucos
- Resumo em imagem para compartilhar.
- Reordenar categorias arrastando.
- Cadastrar a chave de assinatura de produção nos secrets do GitHub
  (infra pronta na v0.2.1; até lá o workflow avisa e gera APK debug).
- Subir AGP/Kotlin/Compose BOM/targetSdk juntos, em rodada própria
  testada (o Dependabot já vigia e propõe).

## [0.4.2] — 2026-12-22

### Corrigido
- **Ícone do app na proporção da logo oficial**: a carteira branca
  aparecia enorme, encostando nas bordas da gaveta de apps; agora ela
  fica com o mesmo respiro do arquivo da logo, sem cortar.
- **Tela inicial alinhada com a prévia aprovada**: pílula dos meses
  mais grossa, cartão de saldo com mais altura e respiro, espaçamento
  maior entre os cartões e dock inferior mais grossa, com o botão "+"
  maior. Só proporção e espaçamento, sem mudar funções.

## [0.4.1] — 2026-12-22

### Mudado
- **Tela de Ajustes redesenhada** (prévia aprovada): cartões agrupados
  (Aparência, Privacidade, Conta, Categorias), ícone + título + explicação
  curta, categorias como etiquetas — tocar numa abre renomear, reordenar
  e excluir, com etiqueta "+ Nova" para criar.
- Ajustes em **tela cheia com flechinha pra voltar** no topo: acabou o
  deslizar pra baixo pra fechar.
- **Salvar automático**: cada mudança grava na hora; sem botão
  "Salvar ajustes"/"Cancelar".

## [0.4.0] — 2026-12-21

Redesign aprovado em prévia pelo Luan (Material 3 Expressive).

### Adicionado
- **Licença GPL-3.0**: o Monevo passa a ser software livre sob a GNU
  General Public License v3.0 (arquivo `LICENSE`) — pode usar,
  modificar e distribuir, mas versões distribuídas precisam manter o
  código aberto sob a mesma licença.

### Mudado
- **Dock nova**: pílula preta flutuante só com ícones (Início, Investir,
  Resumo), círculo claro deslizando com molinha atrás do selecionado e
  bolha preta separada com "+" (escolha Receita/Saída).
- **Sem aba Cartões**: tocar no cartão central da tela inicial abre a
  tela daquele cartão (fatura, pagar fatura, meses anteriores pelo
  seletor de mês).
- **Resumo** absorve Mês/Gráfico/Ano, com alternância interna
  (Lançamentos / Gráfico / Ano).
- **Tela inicial nova**: seletor de mês em grupo de botões, bloco de
  saldo menor com o previsto ao lado, resumo do mês, próxima conta e
  cartões em carrossel horizontal (central largo, pontinha dos vizinhos
  nas laterais, sem loop infinito), cada um com estado da fatura,
  vencimento, limite disponível x total e iniciais na cor do banco.

### Mantido
- Todas as funcionalidades, dados, temas e a privacidade da v0.3.3.

## [0.3.3] — 2026-12-21

### Removido
- **Proteção de tela**: o app não bloqueia mais prints, gravação de
  tela nem a prévia na tela de recentes, e o interruptor saiu dos
  Ajustes.

## [0.3.2] — 2026-12-21

Ícone novo, alinhado (imagem enviada pelo Luan).

### Mudado
- **Ícone do app**: carteira branca sobre verde `#01A51E` recriada em
  vetor a partir da nova logo (2000×2000), com as proporções medidas
  da imagem e o conjunto centralizado — corrigindo o desalinhamento
  do ícone anterior na tela inicial.

### Mantido
- Todas as funcionalidades, dados, temas e a privacidade da v0.3.1.

## [0.3.1] — 2026-12-19

Opções de tema completas nos Ajustes (pedido do Luan).

### Adicionado
- **Aparência nos Ajustes**, aplicando e salvando na hora, sem reiniciar:
  - **Fonte da cor**: **Material You** (cores dinâmicas do Android/papel
    de parede, Android 12+) ou cores predefinidas — verde Monevo, roxo,
    azul, rosa, laranja, vermelho e turquesa. A paleta inteira (blocos
    Expressive inclusive) é gerada da cor-semente escolhida, no claro
    e no escuro.
  - **Modo**: seguir o celular (padrão), sempre claro ou sempre escuro.
- Em Android anterior ao 12, sem dynamic color, o Material You usa o
  verde Monevo, com aviso discreto nos Ajustes.
- Ícones da barra de status/navegação acompanham o modo escolhido.

### Mantido
- Todas as funcionalidades, dados e a privacidade da v0.2.1; quem não
  mexer nos Ajustes continua com Material You seguindo o celular,
  como na v0.3.0.

## [0.3.0] — 2026-12-19

Visual Material 3 Expressive, na linha do Metrolist e das referências
enviadas pelo Luan.

### Mudado
- **Material 3 Expressive** (aproximado com shapes/cores/tipografia, pois a
  biblioteca Material3 atual ainda não expõe as APIs Expressive oficiais):
  cantos bem arredondados em tudo, tipografia grande e pesada nos valores
  e títulos, movimento suave entre abas.
- Cartão de saldo em bloco de cor cheio, valor gigante, subtítulo em
  pílula e círculo decorativo.
- Cards de metas/investimentos e cartões em blocos coloridos rotativos
  (verde, roxo, rosa dos containers do tema).
- Ícones de lançamento dentro de formas coloridas; chips em pílula;
  barras de progresso grossas, arredondadas e animadas; gráfico com
  barras coloridas por categoria.
- FAB grande arredondado, mês/ano em pílula na barra superior, folhas
  com topo de 36dp, botões altos em pílula e campos arredondados.
- Dynamic color continua como base no Android 12+; modo claro e escuro.

### Mantido
- Todas as funcionalidades e dados: 6 abas, lançamentos, cartões,
  investimentos/metas, categorias e a privacidade da v0.2.1
  (criptografia, bloqueio, ocultar valores, proteção de tela).

## [0.2.1] — 2026-12-19

Correções da auditoria de segurança do app (privacidade local e
distribuição). Sem mudança de recurso para quem usa, além do bloqueio
opcional do app.

### Segurança
- **Backup automático desligado**: `allowBackup=false` + regras de
  extração excluindo tudo do backup na nuvem e da transferência entre
  aparelhos (`res/xml/data_extraction_rules.xml` e `backup_rules.xml`).
  Os dados financeiros não saem mais do aparelho nem pelo backup do
  Android — a promessa "dados só no seu aparelho" agora vale também aí.
  (Consequência: trocar de celular não leva os dados sozinho.)
- **Tráfego em texto claro proibido** (`usesCleartextTraffic=false` +
  `network_security_config`), como defesa em profundidade: o app já
  não pedia permissão de internet e continua sem pedir.
- **Infraestrutura de assinatura de produção**: build release com R8
  (`minifyEnabled` + `shrinkResources`), `signingConfig` lido só de
  variáveis de ambiente/secrets — nenhuma chave ou senha no código.
  Com os secrets cadastrados o workflow publica o APK release assinado;
  sem eles, avisa no log e gera debug (transição, ver README).
  Cada release passa a trazer também o arquivo `.sha256` do APK.
- **Workflow endurecido**: actions fixadas por SHA completo,
  permissões mínimas por job (build só lê; escrita só no job separado
  que anexa à release, sem acesso aos secrets) e publicação com o
  `gh` CLI oficial no lugar de action de terceiro.
- **Dependabot** semanal (Gradle + GitHub Actions), só propondo PRs.
- Dependências atualizadas dentro do seguro para a matriz atual
  (activity-compose 1.9.3, lifecycle 2.8.7, datastore 1.1.7) e
  `androidx.biometric` adicionada para o bloqueio do app.
  AGP 8.5.2/Kotlin 2.0.20/targetSdk 34 mantidos de propósito nesta
  rodada (sobem juntos depois, testados).
- `ui-tooling-preview` saiu do APK de produção (só debug).
- **Dados criptografados no aparelho** (AES-GCM, chave no Android
  Keystore), com migração transparente dos dados atuais.
- **Bloqueio opcional do app** com biometria/PIN do aparelho e
  **proteção de tela** (bloqueia print e prévia em recentes), nos
  Ajustes.
- **Ocultar valores** com o olho na barra superior.
- Pix/boleto copiado marcado como sensível no clipboard (Android 13+).
- Limites de tamanho nos campos de texto e, se os dados guardados
  estiverem ilegíveis, cópia preservada + aviso em vez de apagar calado.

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
