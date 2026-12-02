# -*- coding: utf-8 -*-
r"""Reconstroi biblia_blpt.json a partir dos arquivos USFM locais em conteudo/biblia/usfm,
removendo notas (\f...\f*, \x...\x*), referencias cruzadas (\rq...\rq*) e espacos
sobrando antes de pontuacao, e aplicando as correcoes de digitacao de correcoes_biblia.py.
"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import correcoes_biblia  # noqa: E402

RAIZ = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
PASTA = os.path.join(RAIZ, "biblia")
USFM_DIR = os.path.join(PASTA, "usfm")

CANON = (
    "GEN EXO LEV NUM DEU JOS JDG RUT 1SA 2SA 1KI 2KI 1CH 2CH EZR NEH EST JOB PSA PRO ECC SNG "
    "ISA JER LAM EZK DAN HOS JOL AMO OBA JON MIC NAM HAB ZEP HAG ZEC MAL "
    "MAT MRK LUK JHN ACT ROM 1CO 2CO GAL EPH PHP COL 1TH 2TH 1TI 2TI TIT PHM HEB JAS 1PE 2PE 1JN 2JN 3JN JUD REV"
).split()

PARAGRAFOS = {
    "p", "q", "q1", "q2", "q3", "q4", "qm", "qm1", "qm2",
    "m", "mi", "pi", "pi1", "pi2", "li", "li1", "li2", "nb", "qr", "qc"
}


def limpar_verso(texto: str) -> str:
    t = re.sub(r"\\w\s+([^|\\]*)(\|[^\\]*)?\\w\*", r"\1", texto)
    t = re.sub(r"\\[a-z]+\d*\*?", "", t)
    t = re.sub(r"\s+([.,;:!?])", r"\1", t)
    t = re.sub(r"([(\[])\s+", r"\1", t)
    t = re.sub(r"\s+([)\]])", r"\1", t)
    t = re.sub(r"“\s+", "“", t)
    t = re.sub(r"\s+”", "”", t)
    t = re.sub(r"\s{2,}", " ", t).strip()
    return t


def main() -> None:
    livros = {}
    for arq in sorted(os.listdir(USFM_DIR)):
        if not arq.lower().endswith((".usfm", ".sfm")):
            continue
        with open(os.path.join(USFM_DIR, arq), encoding="utf-8-sig") as f:
            txt = f.read()

        txt = re.sub(r"\\f\s.*?\\f\*", " ", txt, flags=re.S)
        txt = re.sub(r"\\x\s.*?\\x\*", " ", txt, flags=re.S)
        txt = re.sub(r"\\rq\s.*?\\rq\*", " ", txt, flags=re.S)

        m = re.search(r"\\id\s+([A-Z0-9]{3})", txt)
        if not m or m.group(1) not in CANON:
            continue
        bid = m.group(1)

        nome = None
        for marc in ("toc2", "h", "toc1"):
            mm = re.search(r"\\" + marc + r"\s+(.+)", txt)
            if mm:
                nome = mm.group(1).strip()
                break

        caps, cap, cur = {}, 0, None
        for linha in txt.splitlines():
            linha = linha.rstrip()
            mc = re.match(r"\\c\s+(\d+)", linha)
            if mc:
                cap = int(mc.group(1))
                caps[cap] = {}
                cur = None
                continue
            mv = re.match(r"\\v\s+(\d+)(?:-\d+)?\s*(.*)", linha)
            if mv and cap:
                cur = int(mv.group(1))
                caps[cap][cur] = mv.group(2)
                continue
            if cur is None or not cap:
                continue
            if linha.startswith("\\"):
                marc = re.match(r"\\([a-z0-9]+)", linha)
                if marc and marc.group(1) in PARAGRAFOS:
                    resto = linha[marc.end():].strip()
                    if resto:
                        caps[cap][cur] += " " + resto
            elif linha.strip():
                caps[cap][cur] += " " + linha.strip()

        lista = []
        for c in sorted(caps):
            d = caps[c]
            mx = max(d) if d else 0
            vs = [limpar_verso(d[i]) if i in d else "" for i in range(1, mx + 1)]
            lista.append(vs)

        livros[bid] = {"id": bid, "nome": nome or bid, "capitulos": lista}

    avisos = correcoes_biblia.aplicar(livros)
    for a in avisos:
        print("AVISO:", a)
    print(f"Correcoes pontuais: {len(correcoes_biblia.CORRECOES) - len(avisos)} aplicadas, {len(avisos)} avisos")

    ordem = [b for b in CANON if b in livros]
    total_v = sum(1 for b in ordem for c in livros[b]["capitulos"] for v in c if v)
    total_c = sum(len(livros[b]["capitulos"]) for b in ordem)

    saida = {
        "versao": "Bíblia Livre Para Todos",
        "sigla": "BLPT",
        "fonte": "https://ebible.org/details.php?id=porbr2018",
        "licenca": "Creative Commons Atribuição 3.0 Brasil (CC BY 3.0 BR)",
        "livros": [{"id": b, "nome": livros[b]["nome"], "capitulos": livros[b]["capitulos"]} for b in ordem],
    }

    destino = os.path.join(PASTA, "biblia_blpt.json")
    with open(destino, "w", encoding="utf-8") as f:
        json.dump(saida, f, ensure_ascii=False, separators=(",", ":"))

    tamanho_mb = round(os.path.getsize(destino) / 1024 / 1024, 2)
    print(f"Livros: {len(ordem)} | Capitulos: {total_c} | Versiculos: {total_v} | Tamanho: {tamanho_mb} MB")


if __name__ == "__main__":
    main()
