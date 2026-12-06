# Palavra do Dia — guia para continuar o trabalho

App Android pessoal (Kotlin + Jetpack Compose + Material 3, MVVM), 100% offline.
O usuário cadastra nome e gênero, escolhe exatamente 3 de 20 sentimentos e recebe um trecho
da Bíblia (BLPT, CC BY 3.0 BR) com uma mensagem personalizada e narração (TTS).

## Onde fica cada coisa
- **Código do app:** `C:\dev\palavra-do-dia` (fora do OneDrive de propósito — o Gradle gera milhares de arquivos).
- **Conteúdo (fonte, desde 02/12/2026):** pasta `conteudo\` deste repositório (Bíblia, ferramentas Python, `saida\`, `revisao\aprovados.txt`). A cópia antiga no OneDrive não é mais atualizada.
- **Plano e progresso:** `C:\Users\clebe\OneDrive\Desktop\palavra do dia\`
  - `PLANO.md` (decisões e arquitetura) e `PROGRESSO.md` (checklist + diário) — **ler os dois antes de começar** e atualizar o `PROGRESSO.md` ao final de cada etapa.
  - `conteudo\biblia\biblia_blpt.json` — Bíblia inteira (66 livros, 31.100 versículos). Formato: `livros[].{id, nome, capitulos[][]}` (índices base 0; versículo ausente = `""`).
  - `conteudo\ferramentas\lista_ouro.py` — 313 trechos curados: `(livro, cap, v_ini, v_fim, {sentimento: 1..3}, tema, explicacao)` + `RECORTES`.
  - `conteudo\ferramentas\notas_novos_sentimentos.py` — notas dos 8 sentimentos de 06/12/2026 (grato … com saudade) dadas à mão; nos trechos da expansão, as notas desses 8 vêm só daqui (o algoritmo é ignorado).
  - `conteudo\ferramentas\normalizar_biblia.py` — reconstrói o JSON a partir do USFM e aplica `correcoes_biblia.py` (130 correções de digitação).
  - `conteudo\ferramentas\gerar_pontuacao.py` — expansão + filtros → `saida\versiculos_pontuados.json`. Só entram lista ouro + `revisao\aprovados.txt`.
  - `conteudo\ferramentas\validar_conteudo.py` — confere os dois JSON de `saida\` e gera `revisao\amostras_mensagens.txt`.
  - `conteudo\saida\` — `versiculos_pontuados.json` (599 trechos; campos `l c i f n t x o r`, ver `legenda`) e `mensagens.json` (601 textos: aberturas/leitura/fechamentos por perfil positivo|pesado|misto; por sentimento `acolhida_sentimento`, `conselho_sentimento`, `bencao_sentimento`; explicações por tema; CVV). Novos textos por sentimento ficam em `ferramentas\mensagens_sentimentos.py` e entram com `ampliar_mensagens.py`.. Vão para `app\src\main\assets` na Fase 6.

Fluxo de conteúdo (rodar em `conteudo\ferramentas` com `python -X utf8`; ver `conteudo\README.md`): `normalizar_biblia.py` → `gerar_pontuacao.py` → `validar_conteudo.py` → `exportar_para_app.py` (grava `app\src\main\assets\conteudo\trechos.json` e `mensagens.json`; o teste `ConteudoAssetsTest` confere esses arquivos).

## Narração (voz)
Depois de clonar, rode `powershell -ExecutionPolicy Bypass -File scripts\preparar-narracao.ps1 [-Voz faber-medium]`: baixa o AAR do sherpa-onnx 1.13.8 para `app\libs` e a voz para `app\src\main\assets\voz` (os dois ficam fora do Git). Não atualize para o sherpa-onnx 2.x: a 2.0 removeu o espeak-ng que as vozes Piper usam. Código em `narracao/` (`ControleNarracao`, `NarradorNeural`, `NarradorAndroid`) e `domain/RoteiroNarracao`.
Ajustes aprovados de ouvido (06/12/2026): entonação calma (`noiseScale` 0.5, `noiseScaleW` 0.6), tom 5% mais grave (`PlaybackParams.setPitch(0.95)`, sem mudar a velocidade) e pausas "5B leve" (+150 ms entre falas, 120 ms nas vírgulas) em `RoteiroNarracao`. A velocidade (`ESCALA_DURACAO` 1.1) não deve mudar.

## Comandos (PowerShell)
O Java do sistema é o 8; use o JDK do Android Studio:
```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat testDebugUnitTest assembleDebug
```
APK de debug: `app\build\outputs\apk\debug\app-debug.apk`. Emulador: `Medium_Phone_API_37.0`.
Git não está no PATH: `$env:LOCALAPPDATA\GitHubDesktop\app-3.7.1\resources\app\git\cmd\git.exe`.

## Código (pacote `com.cleber.palavradodia`)
- `domain/` — `Sentimento` (20: 10 bons e 10 que pesam, com flexão de gênero e ordem de marcação), `Genero`, `SaudacaoHelper`,
  `MensagemPersonalizadaEngine` (marcadores abaixo).
- `data/preferences/UserPreferencesRepository` — DataStore: tema, tamanho do texto, nome, gênero, histórico (trechos e frases já usados), lembrete e música de fundo.
- `data/conteudo/` — `ConteudoParser` (org.json) e `ConteudoRepository` (lê os assets uma vez).
- `domain/` também tem `MotorVersiculos`, `Historico`, `Conteudo` (Trecho, Perfil, ConteudoMensagens).
- `ui/PalavraViewModel` — escolhe trecho + mensagem; "Outro versículo" não repete na mesma tela.
- `ui/` — `MainViewModel`, `navigation/Routes`, telas `BoasVindas`, `Inicio`, `PalavraDoDia`, `Capitulo`, `Configuracoes`, `Sobre`, `Privacidade`; `ui/components` tem a identidade visual (céu, botões, cartões).
- `domain/PeriodoDoDia` — manhã/tarde/noite (mesmas faixas da saudação); o motor evita frases como "esta noite" de manhã. Expressões novas presas a horário entram em `REGRAS`.
- `lembrete/` — lembrete diário opcional: `AgendadorLembrete` (AlarmManager inexato, janela de 10 min, sem permissão de alarme exato) e `LembreteReceiver` (mostra o aviso, agenda o próximo e reagenda após reiniciar ou atualizar).
- `compartilhar/CompartilharPalavra` — desenha a imagem do versículo (Canvas, 1080 px) e abre o compartilhamento via FileProvider (`${applicationId}.arquivos`, só `cache/compartilhar/`). Só o versículo vai na imagem, nunca o nome.
- `narracao/MusicaFundo` — música opcional sob a narração (`res/raw/musica_fundo.ogg`, composição própria gerada por `scripts\gerar_musica_fundo.py`; precisa de numpy e ffmpeg).
- Capítulo inteiro: `assets/biblia/<LIVRO>.json` (66 arquivos, gerados por `exportar_para_app.py`), lidos por `data/conteudo/BibliaRepository`; `domain/ReferenciaTrecho` lê o id do trecho ("PSA 4:7-8").
- `domain/PoliticaPrivacidade` — texto da política; o teste regenera `docs/privacidade.html` se divergir.

## Marcadores de texto (mensagens e explicações)
`{nome}`, `{ele_ela}`, `{Ele_Ela}`, `{dele_dela}`, `{nele_nela}`, `{o_a}`, `{O_A}` (início de frase), `{ao_a}`,
`{do_da}`, `{no_na}`, `{pelo_pela}`, `{um_uma}`, `{seu_sua}`, `{sent1}`..`{sent3}`, `{sentimentos}` e pares livres `{masc|fem}`.
Cuidado: `{seu_sua}`/`{seu|sua}` concorda com o **substantivo**, não com a pessoa ("o seu dia" sempre).
Os textos falam **com** o leitor, na segunda pessoa ("convida você", "o seu coração"), nunca dele na terceira ("convida o Cleber", "o coração da Maria", "quando ele caminha"): o nome só aparece chamando a pessoa ("Maria, ..."). A conversão de 06/12/2026 foi feita por `ferramentas/falar_com_leitor.py`.

## Convenções
- Textos de interface e comentários em português; tom gentil, sem prometer cura nem diagnosticar.
- Mínimo API 26; tudo offline; sem permissão de internet. Permissões só de notificação e de reiniciar (para o lembrete).
- Não publicar `abrir-agy.bat`, `local.properties` nem chaves de assinatura.
