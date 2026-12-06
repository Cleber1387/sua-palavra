# -*- coding: utf-8 -*-
"""Exporta o conteudo pronto para dentro do app (pasta assets).

Gera em <app>/src/main/assets/conteudo/:
  trechos.json   -> os trechos de versiculos_pontuados.json JA COM O TEXTO limpo e a referencia por extenso
                    (o app nao precisa carregar a Biblia inteira de 3,8 MB)
  mensagens.json -> copia de saida/mensagens.json
E em <app>/src/main/assets/biblia/<LIVRO>.json a Biblia inteira, um arquivo por livro
({"nome", "capitulos": [[versiculo, ...], ...]}), para o botao "Ler o capitulo inteiro".

Limpeza do texto para mostrar e narrar: tira "(Selá)", rotulos do Salmo 119 como "(Álefe):",
aspas que abrem ou fecham sem par e espacos duplicados. Recortes (campo "r") substituem o texto.

Uso: python exportar_para_app.py [pasta_do_app]   (padrao: C:\\dev\\palavra-do-dia\\app)
"""
import json
import os
import re
import sys

sys.stdout.reconfigure(encoding="utf-8")
RAIZ = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
# conteudo/ fica na raiz do repositorio, ao lado de app/
APP = sys.argv[1] if len(sys.argv) > 1 else os.path.normpath(os.path.join(RAIZ, "..", "app"))
DESTINO = os.path.join(APP, "src", "main", "assets", "conteudo")


def balancear_aspas(t: str) -> str:
    for abre, fecha in (("“", "”"), ("‘", "’")):
        # tira fechamentos sem abertura (da esquerda para a direita)
        saida, abertas = [], 0
        for ch in t:
            if ch == abre:
                abertas += 1
            elif ch == fecha:
                if abertas == 0:
                    continue
                abertas -= 1
            saida.append(ch)
        t = "".join(saida)
        # tira aberturas que nunca fecham (da direita para a esquerda)
        saida, fechadas = [], 0
        for ch in reversed(t):
            if ch == fecha:
                fechadas += 1
            elif ch == abre:
                if fechadas == 0:
                    continue
                fechadas -= 1
            saida.append(ch)
        t = "".join(reversed(saida))
    return t


def limpar(texto: str) -> str:
    t = re.sub(r"\s*\(Selá\)", "", texto)
    t = re.sub(r"(^|\s)\([^)]{2,12}\):\s*", r"\1", t)  # rotulos tipo "(Álefe):"
    t = re.sub(r"\s*\((Para o regente|Ao regente)[^)]*\)\.?", "", t)  # anotacoes musicais dos salmos/Habacuque
    m = re.fullmatch(r"\((.+)\)([.!?]?)", t.strip())  # versiculo inteiro entre parenteses
    if m and "(" not in m.group(1):
        t = m.group(1) + (m.group(2) or "")
    t = balancear_aspas(t)
    t = re.sub(r"\s+([.,;:!?])", r"\1", t)
    t = re.sub(r"\s{2,}", " ", t).strip()
    if t and t[0].islower():
        t = t[0].upper() + t[1:]
    return t


def limpar_versiculo_do_capitulo(texto: str) -> str:
    """Como limpar(), mas sem mexer em aspas nem em maiusculas: no capitulo inteiro elas fazem sentido."""
    t = re.sub(r"\s*\((?:[^()]*,\s*)?Selá\)", "", texto)  # "(Selá)" e "(Higaiom, Selá)"
    t = re.sub(r"(^|\s)\([^)]{2,12}\):\s*", r"\1", t)
    t = re.sub(r"\s*\((Para o regente|Ao regente)[^)]*\)\.?", "", t)
    t = re.sub(r"\s+([.,;:!?])", r"\1", t)
    return re.sub(r"\s{2,}", " ", t).strip()


def exportar_biblia(biblia: dict) -> int:
    pasta = os.path.join(APP, "src", "main", "assets", "biblia")
    os.makedirs(pasta, exist_ok=True)
    total = 0
    for livro in biblia.values():
        caps = [[limpar_versiculo_do_capitulo(v) for v in cap] for cap in livro["capitulos"]]
        caminho = os.path.join(pasta, f"{livro['id']}.json")
        with open(caminho, "w", encoding="utf-8") as f:
            json.dump({"nome": livro["nome"], "capitulos": caps}, f, ensure_ascii=False, separators=(",", ":"))
        total += os.path.getsize(caminho)
    return total


def main():
    biblia = {b["id"]: b for b in json.load(open(os.path.join(RAIZ, "biblia", "biblia_blpt.json"), encoding="utf-8"))["livros"]}
    vp = json.load(open(os.path.join(RAIZ, "saida", "versiculos_pontuados.json"), encoding="utf-8"))
    mensagens = json.load(open(os.path.join(RAIZ, "saida", "mensagens.json"), encoding="utf-8"))

    trechos = []
    for t in vp["trechos"]:
        livro = biblia[t["l"]]
        cap = livro["capitulos"][t["c"] - 1]
        bruto = t.get("r") or " ".join(cap[v - 1] for v in range(t["i"], t["f"] + 1))
        versos = f"{t['i']}" if t["i"] == t["f"] else f"{t['i']}-{t['f']}"
        e = {
            "id": f"{t['l']} {t['c']}:{versos}",
            "ref": f"{livro['nome']} {t['c']}:{versos}",
            "texto": limpar(bruto),
            "n": t["n"],
            "t": t["t"],
        }
        if t.get("x"):
            e["x"] = t["x"]
        trechos.append(e)

    os.makedirs(DESTINO, exist_ok=True)
    with open(os.path.join(DESTINO, "trechos.json"), "w", encoding="utf-8") as f:
        json.dump({"versao": vp["versao"], "biblia": "Bíblia Livre Para Todos (BLPT), CC BY 3.0 BR",
                   "sentimentos": vp["sentimentos"], "temas": vp["temas"], "trechos": trechos},
                  f, ensure_ascii=False, separators=(",", ":"))
    with open(os.path.join(DESTINO, "mensagens.json"), "w", encoding="utf-8") as f:
        json.dump(mensagens, f, ensure_ascii=False, separators=(",", ":"))

    tamanho_biblia = exportar_biblia(biblia)
    print(f"Biblia por livro: {len(biblia)} arquivos, {round(tamanho_biblia / 1024)} KB")

    restos = [t["id"] for t in trechos if re.search(r"Selá|[{}]|^\(|[“”‘’]\s*$", t["texto"]) and
              t["texto"].count("“") != t["texto"].count("”")]
    print(f"Exportados {len(trechos)} trechos e mensagens para {DESTINO}")
    print(f"trechos.json: {round(os.path.getsize(os.path.join(DESTINO, 'trechos.json')) / 1024)} KB")
    if restos:
        print("AVISO: conferir texto de", restos)


if __name__ == "__main__":
    main()
