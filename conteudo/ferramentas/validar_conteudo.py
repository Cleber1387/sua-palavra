# -*- coding: utf-8 -*-
"""Confere saida/versiculos_pontuados.json e saida/mensagens.json antes de irem para o app.

- todos os marcadores existem (mesma lista do MensagemPersonalizadaEngine.kt);
- todos os temas e sentimentos tem textos;
- todas as referencias existem na Biblia;
- cada combinacao de 3 sentimentos tem pelo menos 40 trechos;
- gera revisao/amostras_mensagens.txt com mensagens montadas (masculino e feminino) para leitura.

Uso: python validar_conteudo.py   (sai com erro se algo estiver errado)
"""
import itertools
import json
import os
import random
import re
import sys

sys.stdout.reconfigure(encoding="utf-8")
RAIZ = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
BIBLIA = os.path.join(RAIZ, "biblia", "biblia_blpt.json")
VERSICULOS = os.path.join(RAIZ, "saida", "versiculos_pontuados.json")
MENSAGENS = os.path.join(RAIZ, "saida", "mensagens.json")
AMOSTRAS = os.path.join(RAIZ, "revisao", "amostras_mensagens.txt")

MARCADORES = {"nome", "ele_ela", "Ele_Ela", "dele_dela", "nele_nela", "o_a", "O_A", "ao_a", "do_da", "no_na",
              "pelo_pela", "um_uma", "seu_sua", "sent1", "sent2", "sent3", "sentimentos"}
POSITIVOS = {"alegre", "feliz", "animado", "com_saude"}
FLEX = {  # forma em frase (masculino, feminino), igual ao Sentimento.kt
    "alegre": ("alegre", "alegre"), "feliz": ("feliz", "feliz"), "animado": ("animado", "animada"),
    "com_saude": ("com saúde", "com saúde"), "triste": ("triste", "triste"), "chateado": ("chateado", "chateada"),
    "magoado": ("magoado", "magoada"), "com_raiva": ("com raiva", "com raiva"), "ansioso": ("ansioso", "ansiosa"),
    "medo": ("com medo", "com medo"), "preocupado": ("preocupado", "preocupada"), "doente": ("doente", "doente"),
}
PRONOMES = {  # (masculino, feminino)
    "ele_ela": ("ele", "ela"), "dele_dela": ("dele", "dela"), "nele_nela": ("nele", "nela"), "o_a": ("o", "a"),
    "ao_a": ("ao", "à"), "do_da": ("do", "da"), "no_na": ("no", "na"), "pelo_pela": ("pelo", "pela"),
    "um_uma": ("um", "uma"), "seu_sua": ("seu", "sua"),
}

erros = []


def marcadores_invalidos(texto):
    return [m for m in re.findall(r"\{([^{}]*)\}", texto) if "|" not in m and m not in MARCADORES]


def aplicar(texto, nome, fem, sents):
    g = 1 if fem else 0
    formas = [FLEX[s][g] for s in sents]
    lista = formas[0] if len(formas) == 1 else ", ".join(formas[:-1]) + " e " + formas[-1]
    subs = {"nome": nome, "sentimentos": lista, "sent1": formas[0], "sent2": formas[1], "sent3": formas[2],
            "Ele_Ela": PRONOMES["ele_ela"][g].capitalize(), "O_A": PRONOMES["o_a"][g].upper()}
    subs.update({k: v[g] for k, v in PRONOMES.items()})
    texto = re.sub(r"\{([^{}|]+)\}", lambda m: subs.get(m.group(1), m.group(0)), texto)
    return re.sub(r"\{([^{}|]+)\|([^{}|]+)\}", lambda m: m.group(2) if fem else m.group(1), texto)


def perfil(sents):
    pos = sum(1 for s in sents if s in POSITIVOS)
    return "positivo" if pos == len(sents) else "pesado" if pos == 0 else "misto"


def main():
    biblia = {b["id"]: b for b in json.load(open(BIBLIA, encoding="utf-8"))["livros"]}
    vp = json.load(open(VERSICULOS, encoding="utf-8"))
    msg = json.load(open(MENSAGENS, encoding="utf-8"))
    S, T = vp["sentimentos"], vp["temas"]

    # ---- versiculos
    for t in vp["trechos"]:
        ref = f"{t['l']} {t['c']}:{t['i']}-{t['f']}"
        caps = biblia[t["l"]]["capitulos"]
        if t["c"] > len(caps) or t["f"] > len(caps[t["c"] - 1]) or t["i"] > t["f"]:
            erros.append(f"referencia inexistente: {ref}")
        if len(t["n"]) != len(S) or not any(t["n"]):
            erros.append(f"notas invalidas: {ref}")
        for m in marcadores_invalidos(t.get("x", "")):
            erros.append(f"marcador desconhecido {{{m}}} na explicacao de {ref}")
    pior = min((sum(1 for t in vp["trechos"] if sum(t["n"][i] for i in c) >= 3), [S[i] for i in c])
               for c in itertools.combinations(range(len(S)), 3))
    if pior[0] < 40:
        erros.append(f"combinacao com poucos trechos: {pior}")

    # ---- mensagens
    for grupo in ("aberturas", "leitura", "fechamentos"):
        for p in ("positivo", "pesado", "misto"):
            if not msg[grupo].get(p):
                erros.append(f"mensagens.{grupo}.{p} vazio")
    for s in S:
        for grupo in ("acolhida_sentimento", "conselho_sentimento", "bencao_sentimento"):
            if len(msg[grupo].get(s, [])) < 5:
                erros.append(f"mensagens.{grupo}.{s} com menos de 5 textos")
    for tema in T:
        if len(msg["explicacoes_tema"].get(tema, [])) < 2:
            erros.append(f"mensagens.explicacoes_tema.{tema} com menos de 2 textos")

    def todos_textos(o):
        if isinstance(o, str):
            yield o
        elif isinstance(o, list):
            for x in o:
                yield from todos_textos(x)
        elif isinstance(o, dict):
            for k, x in o.items():
                if k != "notas":
                    yield from todos_textos(x)
    for texto in todos_textos(msg):
        for m in marcadores_invalidos(texto):
            erros.append(f"marcador desconhecido {{{m}}} em mensagens: {texto[:60]}")

    # ---- amostras
    rnd = random.Random(7)
    exemplos = [("Maria", True, ["triste", "magoado", "ansioso"]), ("João", False, ["alegre", "feliz", "com_saude"]),
                ("Ana", True, ["com_saude", "medo", "chateado"]), ("Pedro", False, ["com_raiva", "magoado", "preocupado"]),
                ("Clara", True, ["doente", "ansioso", "animado"]), ("Lucas", False, ["medo", "doente", "triste"])]
    with open(AMOSTRAS, "w", encoding="utf-8") as f:
        f.write("Amostras de mensagens montadas (gerado por validar_conteudo.py). Leia procurando erros de concordancia.\n\n")
        for nome, fem, sents in exemplos:
            pf = perfil(sents)
            idx = [S.index(s) for s in sents]
            pesos = [1.3, 1.0, 1.0]
            ordenados = sorted(vp["trechos"], key=lambda t: -sum(t["n"][i] * w for i, w in zip(idx, pesos)))[:40]
            t = rnd.choice(ordenados)
            caps = biblia[t["l"]]["capitulos"][t["c"] - 1]
            texto_b = t.get("r") or " ".join(caps[v - 1] for v in range(t["i"], t["f"] + 1))
            exp = t.get("x") or rnd.choice(msg["explicacoes_tema"][T[t["t"]]])
            fechamento = rnd.choice(msg["bencao_sentimento"][sents[0]] if rnd.random() < 0.5 else msg["fechamentos"][pf])
            partes = [rnd.choice(msg["aberturas"][pf]),
                      rnd.choice(msg["leitura"][pf]) + " " + rnd.choice(msg["acolhida_sentimento"][sents[0]]),
                      exp,
                      rnd.choice(msg["conselho_sentimento"][rnd.choice(sents[1:])]),
                      fechamento]
            f.write(f"=== {nome} ({'F' if fem else 'M'}) | {', '.join(sents)} | perfil {pf}\n")
            f.write(f"{biblia[t['l']]['nome']} {t['c']}:{t['i']}" + (f"-{t['f']}" if t['f'] != t['i'] else "") + f" — {texto_b}\n\n")
            for p in partes:
                f.write(aplicar(p, nome, fem, sents) + "\n\n")
            if pf == "pesado":
                f.write("[CVV] " + msg["cvv"]["texto"] + "\n\n")

    if erros:
        print("ERROS:")
        for e in erros:
            print(" -", e)
        sys.exit(1)
    print(f"OK: {len(vp['trechos'])} trechos, {len(S)} sentimentos, {len(T)} temas; pior combinacao: {pior[0]} trechos ({', '.join(pior[1])})")
    print(f"Amostras: {AMOSTRAS}")


if __name__ == "__main__":
    main()
