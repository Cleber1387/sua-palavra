# Créditos e licenças de terceiros

O **Sua Palavra** é software livre, distribuído sob a **GNU General Public License v3.0** (veja `LICENSE`).
Ele usa o seguinte conteúdo e as seguintes bibliotecas de terceiros, cada um com a sua licença:

| Componente | Uso no app | Licença | Origem |
|---|---|---|---|
| Bíblia Livre Para Todos (BLPT) — Diego Santos, Mario Sérgio e Marco Teles | Texto bíblico. Foram corrigidos 130 erros de digitação e de formatação (lista em `conteudo/ferramentas/correcoes_biblia.py`, na pasta de conteúdo do projeto). | Creative Commons Atribuição 3.0 Brasil (CC BY 3.0 BR) | https://ebible.org/details.php?id=porbr2018 |
| Voz Piper pt-BR "cadu" (medium, int8) | Narração neural offline | CC0 (domínio público) | https://github.com/OHF-Voice/voice-datasets · https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models |
| sherpa-onnx 1.13.8 (k2-fsa) | Motor de voz no aparelho | Apache License 2.0 | https://github.com/k2-fsa/sherpa-onnx |
| eSpeak NG (dentro do sherpa-onnx) | Pronúncia (texto para fonemas) | GNU GPL v3.0 | https://github.com/espeak-ng/espeak-ng |
| ONNX Runtime (dentro do sherpa-onnx) | Execução do modelo de voz | MIT | https://github.com/microsoft/onnxruntime |
| Jetpack Compose, AndroidX (Activity, Lifecycle, Navigation, DataStore, Core) | Interface e armazenamento local | Apache License 2.0 | https://developer.android.com/jetpack |
| Kotlin e kotlinx.coroutines | Linguagem e concorrência | Apache License 2.0 | https://kotlinlang.org |
| Ícones Material (seta, informação, volume, editar etc.) | Ícones da interface | Apache License 2.0 | https://fonts.google.com/icons |

Textos originais do app (mensagens, explicações dos versículos, seleção de trechos), a música de fundo (composta por código em `scripts/gerar_musica_fundo.py`, sem samples de terceiros) e o código: © 2026 Cleber Oliveira, sob a GPL-3.0.

O aplicativo oferece conforto espiritual e reflexão e não substitui acompanhamento médico ou psicológico profissional.
