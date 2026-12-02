# -*- coding: utf-8 -*-
"""Baixa a Biblia Livre Para Todos (ebible.org, id porbr2018), converte USFM -> JSON e confere os numeros.

Uso:  python baixar_biblia.py
Saida: pasta biblia, com biblia_blpt.json e a pasta usfm
"""
import io, json, os, re, sys, urllib.request, zipfile

sys.stdout.reconfigure(encoding="utf-8")

RAIZ = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
PASTA = os.path.join(RAIZ, "biblia")
USFM_DIR = os.path.join(PASTA, "usfm")
os.makedirs(USFM_DIR, exist_ok=True)

ID = "porbr2018"
UA = {"User-Agent": "Mozilla/5.0 (palavra-do-dia build script)"}
CANON = ("GEN EXO LEV NUM DEU JOS JDG RUT 1SA 2SA 1KI 2KI 1CH 2CH EZR NEH EST JOB PSA PRO ECC SNG ISA JER LAM EZK DAN "
         "HOS JOL AMO OBA JON MIC NAM HAB ZEP HAG ZEC MAL MAT MRK LUK JHN ACT ROM 1CO 2CO GAL EPH PHP COL 1TH 2TH "
         "1TI 2TI TIT PHM HEB JAS 1PE 2PE 1JN 2JN 3JN JUD REV").split()


def baixar(url):
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=90) as r:
        return r.read()


# ---------- 1) download ----------
dados = None
urls = [f"https://ebible.org/Scriptures/{ID}_usfm.zip"]
for url in urls:
    try:
        dados = baixar(url)
        print("OK ", url, len(dados), "bytes")
        break
    except Exception as e:
        print("FALHOU", url, e)
if dados is None:
    try:
        html = baixar(f"https://ebible.org/details.php?id={ID}").decode("utf-8", "replace")
        achados = re.findall(r'href="([^"]*usfm[^"]*\.zip)"', html, flags=re.I)
        print("links usfm na pagina de detalhes:", achados)
        for a in achados:
            u = a if a.startswith("http") else "https://ebible.org/" + a.lstrip("/")
            try:
                dados = baixar(u)
                print("OK ", u, len(dados), "bytes")
                break
            except Exception as e:
                print("FALHOU", u, e)
    except Exception as e:
        print("Nao consegui abrir a pagina de detalhes:", e)
if dados is None:
    print("SEM DOWNLOAD"); sys.exit(1)

with zipfile.ZipFile(io.BytesIO(dados)) as z:
    nomes = z.namelist()
    z.extractall(USFM_DIR)
print("Arquivos no zip:", len(nomes))

# texto de copyright que vem junto do download
for n in nomes:
    if re.search(r"copy|licen|copr", n, flags=re.I):
        bruto = open(os.path.join(USFM_DIR, n), encoding="utf-8", errors="replace").read()
        limpo = re.sub(r"<[^>]+>", " ", bruto)
        limpo = re.sub(r"\s+", " ", limpo).strip()
        print("--- copyright:", n, "---")
        print(limpo[:1800])


# ---------- 2) USFM -> estrutura ----------
def limpar(t):
    t = re.sub(r"\\w\s+([^|\\]*)(\|[^\\]*)?\\w\*", r"\1", t)
    t = re.sub(r"\\[a-z]+\d*\*?", "", t)
    t = re.sub(r"\s+", " ", t).strip()
    return t


PARAGRAFOS = {"p", "q", "q1", "q2", "q3", "q4", "qm", "qm1", "qm2", "m", "mi", "pi", "pi1", "pi2", "li", "li1", "li2", "nb", "qr", "qc"}
livros = {}
for arq in sorted(os.listdir(USFM_DIR)):
    if not arq.lower().endswith((".usfm", ".sfm")):
        continue
    txt = open(os.path.join(USFM_DIR, arq), encoding="utf-8-sig").read()
    txt = re.sub(r"\\f\s.*?\\f\*", "", txt, flags=re.S)
    txt = re.sub(r"\\x\s.*?\\x\*", "", txt, flags=re.S)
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
            cap = int(mc.group(1)); caps[cap] = {}; cur = None
            continue
        mv = re.match(r"\\v\s+(\d+)(?:-\d+)?\s*(.*)", linha)
        if mv and cap:
            cur = int(mv.group(1)); caps[cap][cur] = mv.group(2)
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
    lacunas = 0
    for c in sorted(caps):
        d = caps[c]
        mx = max(d) if d else 0
        vs = []
        for i in range(1, mx + 1):
            if i in d:
                vs.append(limpar(d[i]))
            else:
                vs.append(""); lacunas += 1
        lista.append(vs)
    livros[bid] = {"id": bid, "nome": nome or bid, "capitulos": lista, "lacunas": lacunas}

ordem = [b for b in CANON if b in livros]
faltando = [b for b in CANON if b not in livros]
total_v = sum(1 for b in ordem for c in livros[b]["capitulos"] for v in c if v)
total_c = sum(len(livros[b]["capitulos"]) for b in ordem)
total_l = sum(livros[b]["lacunas"] for b in ordem)
print(f"\nLivros: {len(ordem)} de 66 | capitulos: {total_c} | versiculos com texto: {total_v} | lacunas: {total_l}")
if faltando:
    print("Livros que nao encontrei:", faltando)

saida = {
    "versao": "Biblia Livre Para Todos",
    "sigla": "BLPT",
    "fonte": f"https://ebible.org/details.php?id={ID}",
    "licenca": "Creative Commons Attribution 4.0 Brasil (CC BY 4.0)",
    "livros": [{"id": b, "nome": livros[b]["nome"], "capitulos": livros[b]["capitulos"]} for b in ordem],
}
destino = os.path.join(PASTA, "biblia_blpt.json")
with open(destino, "w", encoding="utf-8") as f:
    json.dump(saida, f, ensure_ascii=False, separators=(",", ":"))
print("Gravado:", destino, round(os.path.getsize(destino) / 1024 / 1024, 2), "MB")

# ---------- 3) amostras para conferir ----------
def pegar(bid, c, v):
    try:
        return livros[bid]["capitulos"][c - 1][v - 1]
    except Exception:
        return "(nao encontrado)"

print("\nAmostras:")
for rotulo, bid, c, v in [("Salmos 34:18", "PSA", 34, 18), ("Filipenses 4:6", "PHP", 4, 6),
                          ("Isaias 41:10", "ISA", 41, 10), ("Joao 14:27", "JHN", 14, 27),
                          ("Mateus 11:28", "MAT", 11, 28)]:
    print(f"- {rotulo}: {pegar(bid, c, v)}")
print("\nNomes dos livros:", ", ".join(livros[b]["nome"] for b in ordem))
