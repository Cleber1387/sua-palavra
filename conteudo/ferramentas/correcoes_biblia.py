# -*- coding: utf-8 -*-
"""Correcoes de digitacao e formatacao da BLPT, aplicadas por normalizar_biblia.py.

Levantamento feito em 02/12/2026 (palavras raras proximas de palavras comuns, palavras
repetidas, hifens soltos, pontuacao sem espaco). Nomes proprios e formas verbais validas
foram mantidos. Cada correcao e conferida: se o trecho antigo nao existir mais, o script avisa.
"""
import re

# (referencia, trecho errado, trecho correto)
CORRECOES = [
    # ---------- letras trocadas / faltando ----------
    ("PSA 29:3", "SEHOR", "SENHOR"),
    ("AMO 9:14", "Isarael", "Israel"),
    ("PHM 1:25", "Cirsto", "Cristo"),
    ("JER 13:26", "Asim também", "Assim também"),
    ("ACT 13:2", "Espirito Santo", "Espírito Santo"),
    ("MAT 20:13", "Poré ele", "Porém ele"),
    ("PSA 127:2", "Inutil", "Inútil"),
    ("PSA 25:16", "Olha para mim, e mim, e tem", "Olha para mim, e tem"),
    ("PSA 31:7", "jubiliarei", "jubilarei"),
    ("PSA 94:19", "mulitdão", "multidão"),
    ("PSA 105:22", "sabeoria", "sabedoria"),
    ("PSA 50:16", "preverso", "perverso"),
    ("PSA 55:23", "decer", "descer"),
    ("PSA 68:9", "quuando", "quando"),
    ("MRK 2:19", "dissem", "disse"),
    ("JHN 14:5", "diss:", "disse:"),
    ("MAT 21:24", "dise-lhes", "disse-lhes"),
    ("JHN 8:52", "disserams", "disseram"),
    ("JHN 7:25", "dizam", "diziam"),
    ("1KI 8:37", "nesta herra", "nesta terra"),
    ("ISA 62:6", "Jerusalém, obre", "Jerusalém, sobre"),
    ("JOS 7:15", "porquae", "porque"),
    ("ECC 8:13", "diane de", "diante de"),
    ("NUM 19:15", "sera impuro", "será impuro"),
    ("LUK 20:31", "e e morreram semm deixar", "e morreram sem deixar"),
    ("HOS 1:2", "munto", "muito"),
    ("1KI 8:50", "os teem cativos", "os têm cativos"),
    ("1CO 16:2", "à pate", "à parte"),
    ("ACT 23:27", "a ponte de", "a ponto de"),
    ("1CH 19:11", "os pôes", "os pôs"),
    ("1CH 2:19", "tmou", "tomou"),
    ("LUK 11:32", "aquie", "aqui"),
    ("LUK 12:26", "tends", "tendes"),
    ("1SA 4:3", "ao campamento", "ao acampamento"),
    ("HEB 11:34", "tonaram-se", "tornaram-se"),
    ("EZK 39:27", "Quando eu trouxé-los", "Quando eu os trouxer"),
    ("MAT 21:30", "respdondendo", "respondendo"),
    ("REV 20:8", "o numero", "o número"),
    ("LAM 3:6", "já morrera há", "já morreram há"),
    ("JOB 20:23", "vendre", "ventre"),
    ("MAT 7:17", "a arvore má", "a árvore má"),
    ("GEN 49:8", "esterá", "estará"),
    ("JER 36:10", "pático", "pátio"),
    ("MAT 14:16", "ncessário", "necessário"),
    ("1CH 2:7", "maldiçãos", "maldição"),
    ("NEH 11:20", "estevem", "estiveram"),
    ("JER 52:4", "decimo", "décimo"),
    ("2TI 2:16", "inútes", "inúteis"),
    ("JOB 7:5", "meu pele", "minha pele"),
    ("AMO 5:11", "um carga", "uma carga"),
    ("ISA 23:12", "alinda", "ainda"),
    ("ISA 42:13", "grade ruído", "grande ruído"),
    ("ZEC 1:6", "nossos antos", "nossos atos"),
    ("PRO 16:22", "para queles", "para aqueles"),
    ("2CH 22:7", "destruíção", "destruição"),
    ("JER 47:3", "caruagens", "carruagens"),
    ("1CH 19:6", "carruragens", "carruagens"),
    ("2CH 1:17", "trziam", "traziam"),
    ("REV 2:24", "dourina", "doutrina"),
    ("MAT 5:33", "ouvstes", "ouvistes"),
    ("2KI 9:27", "siguiu-o", "seguiu-o"),
    ("EZK 17:23", "se tronará", "se tornará"),
    ("GEN 17:17", "postrou-se", "prostrou-se"),
    ("2TI 3:3", "dominio", "domínio"),
    ("LUK 12:28", "amanhá", "amanhã"),
    ("LUK 4:40", "de varias doenças", "de várias doenças"),
    ("JER 25:36", "dos lideres", "dos líderes"),
    ("REV 6:15", "os rigos", "os ricos"),
    ("EZR 8:1", "o reinando do rei", "o reinado do rei"),
    ("AMO 9:3", "mandia", "mandarei"),
    ("1KI 18:9", "Em que ei pecado", "Em que pequei"),
    ("1KI 22:3", "Gileade e nossa", "Gileade é nossa"),
    ("1KI 17:13", "vai, face como", "vai, faze como"),
    ("ISA 66:14", "pelos seu servos", "pelos seus servos"),
    # ---------- palavras repetidas ----------
    ("EXO 2:19", "beber as as ovelhas", "beber às ovelhas"),
    ("NUM 16:33", "Xeol, a a terra", "Xeol, e a terra"),
    ("JDG 20:42", "das das cidade", "das cidades"),
    ("1KI 1:51", "Eis que que", "Eis que"),
    ("1KI 3:21", "eis que que", "eis que"),
    ("1KI 11:31", "Eis que que", "Eis que"),
    ("1KI 13:3", "eis que que", "eis que"),
    ("2CH 9:6", "eis que que", "eis que"),
    ("JER 6:10", "Eis que que", "Eis que"),
    ("JER 7:20", "Eis que que", "Eis que"),
    ("JER 9:7", "Eis que que", "Eis que"),
    ("1CH 1:11", "aos leabeus, aos leabeus", "aos leabeus"),
    ("1CH 5:1", "cama de de", "cama de"),
    ("2CH 22:9", "para para", "para"),
    ("EZR 2:34", "de de", "de"),
    ("EZR 6:10", "ao ao", "ao"),
    ("NEH 2:12", "o o em que", "o animal em que"),
    ("JOB 2:1", "e e Satanás", "e Satanás"),
    ("JOB 13:11", "sobre sobre", "sobre"),
    ("JOB 15:13", "tais tais", "tais"),
    ("JOB 20:2", "meus meus", "meus"),
    ("PSA 104:25", "há há", "há"),
    ("PRO 22:1", "o o ouro", "o ouro"),
    ("PRO 23:25", "aquela te te gerou", "aquela que te gerou"),
    ("ISA 1:25", "minha minha", "minha"),
    ("ISA 8:5", "a a falar", "a falar"),
    ("ISA 43:9", "isto isto", "isto"),
    ("ISA 58:4", "vossa vossa", "vossa"),
    ("ISA 65:5", "de de", "de"),
    ("ISA 66:14", "do do", "do"),
    ("JER 14:9", "nós nós", "nós"),
    ("JER 17:16", "ser ser", "ser"),
    ("EZK 8:4", "a a glória", "a glória"),
    ("EZK 17:18", "todas todas", "todas"),
    ("EZK 28:2", "de de", "de"),
    ("EZK 47:9", "este este", "este"),
    ("DAN 5:16", "puderes puderes", "puderes"),
    ("DAN 8:27", "do do", "do"),
    ("AMO 1:5", "de de", "de"),
    ("AMO 6:10", "da da", "da"),
    ("HAB 1:14", "como como", "como"),
    ("LUK 11:8", "seu seu", "seu"),
    ("JHN 9:20", "seus Seus", "seus"),
    ("JHN 9:40", "dos dos", "dos"),
    ("ACT 5:14", "que que", "que"),
    ("ACT 10:7", "E e quando", "E quando"),
    ("ACT 14:16", "os os", "os"),
    ("ACT 21:27", "quase quase", "quase"),
    ("GAL 2:2", "eu eu", "eu"),
    ("EPH 5:13", "se se torna", "se torna"),
    ("2PE 1:14", "meu meu", "meu"),
    ("REV 2:8", "o o primeiro", "o primeiro"),
    ("REV 21:1", "e e já", "e já"),
    # ---------- sobras de marcacao da fonte ----------
    ("MRK 14:70", "semelhante }”", "semelhante”"),
    ("ROM 16:20", "Jesus} Cristo", "Jesus Cristo"),
    ("ROM 5:1", "temos RP, TR, NA e SBL: temos paz", "temos paz"),
]

PRONOMES = r"(?:a|o|as|os|la|lo|las|los|na|no|nas|nos|lhe|lhes|se|me|te|vos)"


def corrigir_formatacao(t: str) -> str:
    """Ajustes gerais: hifen solto ('disse -lhes', 'vendo- o', 'Todo- Poderoso')
    e falta de espaco depois da pontuacao ('mim.Porém', 'senhor,o')."""
    t = re.sub(r"(\w) -(" + PRONOMES + r")\b", r"\1-\2", t)
    t = re.sub(r"(\w)- (\w)", r"\1-\2", t)
    t = re.sub(r"([A-Za-zÀ-ÿ\)”’])([.,;:!?])([A-Za-zÀ-ÿ“‘(])", r"\1\2 \3", t)
    return t


def aplicar(livros_por_id: dict) -> list:
    """Aplica as correcoes em {id: {'capitulos': [[...]]}}. Retorna lista de avisos."""
    avisos = []
    for ref, antigo, novo in CORRECOES:
        livro, cv = ref.split()
        c, v = (int(x) for x in cv.split(":"))
        caps = livros_por_id[livro]["capitulos"]
        texto = caps[c - 1][v - 1]
        if antigo not in texto:
            avisos.append(f"{ref}: trecho nao encontrado: {antigo!r}")
            continue
        caps[c - 1][v - 1] = texto.replace(antigo, novo, 1)
    for livro in livros_por_id.values():
        livro["capitulos"] = [[corrigir_formatacao(v) for v in cap] for cap in livro["capitulos"]]
    return avisos
