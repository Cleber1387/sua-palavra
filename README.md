# Sua Palavra

App Android que recebe você pelo nome, pergunta como você está se sentindo (3 de 12 sentimentos) e entrega
um trecho da Bíblia escolhido para esse momento, com uma mensagem de paz personalizada e narração por voz.
Tudo funciona **no próprio aparelho**: sem internet, sem conta, sem anúncios e sem coleta de dados.

- Texto bíblico: Bíblia Livre Para Todos (BLPT), CC BY 3.0 BR.
- Voz: Piper "cadu" (CC0) rodando offline com sherpa-onnx.
- Kotlin + Jetpack Compose + Material 3, mínimo Android 8.0 (API 26).

## Como compilar

1. Instale o Android Studio (traz o JDK e o SDK).
2. Baixe a biblioteca e a voz da narração (são grandes e ficam fora do Git):
   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts\preparar-narracao.ps1
   ```
   Opcional: `-Voz faber-medium` (ou `jeff-medium`) para outra voz em domínio público.
   O sherpa-onnx fica fixo na 1.13.8: a versão 2.0 removeu o eSpeak NG, que essas vozes usam.
3. Compile e rode os testes:
   ```powershell
   $env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat testDebugUnitTest assembleDebug
   ```
   O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

O conteúdo (versículos pontuados e mensagens) já vem pronto em `app/src/main/assets/conteudo`.

## Privacidade

O app não pede permissão de internet e guarda nome, gênero e histórico só no aparelho.
Política completa: [`docs/privacidade.html`](docs/privacidade.html), publicada em <https://cleber1387.github.io/sua-palavra/privacidade.html> (GitHub Pages, pasta `docs/` da branch `main`).

## Licença

Copyright © 2026 Cleber Oliveira.

Este programa é software livre: você pode redistribuí-lo e/ou modificá-lo sob os termos da
**GNU General Public License, versão 3**, conforme publicada pela Free Software Foundation.
Ele é distribuído na esperança de ser útil, mas **sem nenhuma garantia**. Veja o arquivo [`LICENSE`](LICENSE).

Créditos e licenças de terceiros (Bíblia, voz, bibliotecas): [`CREDITOS.md`](CREDITOS.md).
