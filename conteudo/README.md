# Conteúdo do app (fonte)

Esta pasta é a fonte de todo o conteúdo que vai para `app/src/main/assets/conteudo`:

- `biblia/` — Bíblia Livre Para Todos (BLPT, CC BY 3.0 BR): os arquivos originais em USFM e o `biblia_blpt.json` gerado.
- `ferramentas/` — scripts em Python 3 (sem dependências externas):
  - `normalizar_biblia.py` — USFM → JSON, aplicando `correcoes_biblia.py` (130 correções de digitação e formatação);
  - `lista_ouro.py` — os 313 trechos escolhidos à mão para cada sentimento, com tema e explicação;
  - `notas_novos_sentimentos.py` — notas dos 8 sentimentos incluídos em 06/12/2026 (grato, em paz, esperançoso, confiante, amado, vitorioso, cansado, com saudade), revisadas à mão para os trechos da lista ouro e da expansão;
  - `gerar_pontuacao.py` — expansão pela Bíblia inteira com filtros de segurança; só entram a lista ouro e o que está em `revisao/aprovados.txt`;
  - `mensagens_sentimentos.py` e `ampliar_mensagens.py` — textos da mensagem personalizada;
  - `validar_conteudo.py` — confere tudo e gera amostras de mensagens;
  - `exportar_para_app.py` — grava os JSON finais nos assets do app.
- `saida/` — `versiculos_pontuados.json` e `mensagens.json` (resultado dos scripts).
- `revisao/aprovados.txt` — trechos da expansão automática aprovados um a um.

Fluxo (na pasta `conteudo/ferramentas`):

```powershell
python -X utf8 normalizar_biblia.py
python -X utf8 gerar_pontuacao.py
python -X utf8 ampliar_mensagens.py
python -X utf8 validar_conteudo.py
python -X utf8 exportar_para_app.py
```

O teste `ConteudoAssetsTest` do app confere os arquivos exportados.
