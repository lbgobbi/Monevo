# Contribuindo com o Monevo 💚

Obrigado por se interessar pelo Monevo! Este é um projeto livre
(GPL-3.0), feito aos poucos e com carinho. Toda ajuda é bem-vinda:
código, revisão, tradução, teste no aparelho, ideia, relato de bug.

**Sem compromisso e sem prazo.** Aqui ninguém deve nada a ninguém:
ajuda quem pode, quando pode, com o tempo que tiver. Se uma tarefa
ficar parada um ano, tudo bem — ela espera. E se você começar algo e
não conseguir terminar, sem problema: avisa na issue e outra pessoa
continua (ou não, e vida que segue).

## Por onde começar

- Dê uma olhada nas issues marcadas com
  [`good first issue`](https://github.com/lbgobbi/Monevo/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22)
  (tarefas pequenas, boas pra primeira contribuição) e
  [`help wanted`](https://github.com/lbgobbi/Monevo/issues?q=is%3Aissue+is%3Aopen+label%3A%22help+wanted%22)
  (onde ajuda é especialmente bem-vinda).
- Achou um bug ou teve uma ideia? Abra uma
  [issue](https://github.com/lbgobbi/Monevo/issues/new) contando o que
  aconteceu, o que você esperava e, se der, um print ou passo a passo.
- **Mudança grande? Abra uma issue antes** pra conversar a ideia.
  Isso evita você gastar horas em algo que talvez não encaixe no rumo
  do projeto. Correção pequena e óbvia pode ir direto pro PR.

## Como compilar

Pré-requisitos: **JDK 17** e **Android SDK** (plataforma 34), ou o
**Android Studio**.

```bash
# Com Gradle instalado (8.9+):
gradle assembleDebug

# O APK sai em:
# app/build/outputs/apk/debug/app-debug.apk
```

No Android Studio, basta abrir a pasta do projeto e clicar em ▶
(Run) ou em *Build → Build APK(s)*.

O app é **Kotlin + Jetpack Compose + Material 3 Expressive**, 100%
offline: sem permissão de internet, sem conta, sem servidor. Os dados
ficam só no aparelho (DataStore local, valores em centavos).

## Como enviar sua contribuição

1. Faça um *fork* do repositório e crie uma branch a partir da `main`.
2. Faça a mudança — **PRs pequenos** são muito mais fáceis de revisar
   e aprovar do que um PR gigante com tudo junto.
3. Teste no seu aparelho ou emulador, se puder.
4. Abra o *pull request* contando, em português simples, o que mudou
   e por quê. Se resolve uma issue, mencione o número dela.

Não precisa ser perfeito: se algo precisar de ajuste, a gente conversa
no PR. Quem está aprendendo é tão bem-vindo quanto quem já tem anos
de estrada.

## O que a gente mais procura agora

- 🔒 **Revisão de segurança e privacidade** — o Monevo guarda dados
  financeiros no aparelho. Se você entende de segurança Android
  (armazenamento, criptografia, backup, permissões), uma revisão do
  código vale ouro. Achou algo sensível? Veja o
  [SECURITY.md](SECURITY.md) antes de abrir issue pública.
- 🤖 **Revisão de código Android/Kotlin/Compose** — boas práticas,
  performance, acessibilidade, organização do código.
- 🎨 **Design** — contribuições de design são bem-vindas: o visual
  está sendo lapidado e sugestões, prints de referência e PRs de
  interface ajudam muito. O foco visual do projeto é o
  **Material 3 Expressive**, então mudanças de design devem seguir
  essa linguagem (formas, cores, componentes e animações).
- ✨ **Novas funções** — pode adicionar funções! Ideias e PRs com
  recursos novos são bem-vindos, desde que respeitem as diretrizes
  abaixo. Pra função grande, abra uma issue antes pra conversar.
- 🧪 **Teste em aparelhos diferentes** — instalou e algo quebrou ou
  ficou estranho? Conta pra gente numa issue.

## Diretrizes do projeto

O Monevo tem um rumo claro, inspirado em projetos livres como o
Metrolist. Dentro dele, quase tudo é negociável — menos o item 1:

1. **Offline e sem coleta, sempre (inegociável).** O foco do app é
   ser 100% offline: **sem coleta de dados, sem telemetria, sem
   rastreadores, sem anúncios, sem conta e sem servidor**. Os dados
   financeiros ficam só no aparelho de quem usa. Qualquer
   contribuição que fure isso — SDK de analytics, crash report que
   envia dados, anúncio, permissão de internet sem necessidade
   real — **não entra**, por melhor que seja a intenção.
2. **Design Material 3 Expressive.** Contribuições de design são
   bem-vindas e incentivadas, mas seguindo a linguagem visual do
   Material 3 Expressive. Se a sua ideia foge disso, abra uma issue
   pra conversar antes de codar.
3. **Funções novas são bem-vindas.** Pode propor e implementar
   recursos novos — o app está crescendo. Só pedimos: função grande
   começa com uma issue, e nenhuma função pode quebrar o item 1.
4. **Simples e em português.** O Monevo é feito pra pessoas comuns,
   em pt-BR e reais (R$). Textos claros, sem jargão desnecessário.

## Regras da casa

- **Nunca** envie dados financeiros reais, chaves, senhas ou arquivos
  de assinatura no código ou nas issues. O app começa vazio e o
  repositório também.
- Respeito sempre: veja nosso
  [Código de Conduta](CODE_OF_CONDUCT.md).
- Ao contribuir, você concorda que sua contribuição é licenciada sob
  a [GPL-3.0](LICENSE), a mesma licença do projeto: código aberto,
  e quem pegar mantém aberto.

Obrigado por fazer parte! 💚
