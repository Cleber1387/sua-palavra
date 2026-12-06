# -*- coding: utf-8 -*-
"""Fase 5 - Expansao da lista ouro pela Biblia inteira.

Le biblia/biblia_blpt.json e ferramentas/lista_ouro.py e gera:
  saida/versiculos_pontuados.json   -> tabela usada pelo app (sem o texto; o app le da Biblia)
  revisao/expansao_conferencia.txt  -> topo de cada sentimento com o texto, para revisao humana

Passos:
  1. Monta trechos: junta versiculos vizinhos quando a frase continua (ex.: FIL 4:6 + 4:7)
     ou quando o versiculo depende do anterior ("Porque...", "Para que...", minuscula).
  2. Filtros de seguranca: tira genealogias, leis, listas, guerras, maldicoes, juizo/ira divina,
     trechos muito curtos ou muito longos e trechos cheios de nomes proprios.
  3. Pontua cada trecho por sentimento: semelhanca (TF-IDF) com a lista ouro + vocabulario do
     sentimento + peso do livro.
  4. Converte em notas 0-3 por sentimento (os melhores de cada um) e escolhe o tema.
  5. A lista ouro entra inteira, com as notas e explicacoes escritas a mao, e tem prioridade.

Uso: python gerar_pontuacao.py
"""
import importlib.util
import json
import math
import os
import re
import sys
import unicodedata
from collections import Counter, defaultdict

sys.stdout.reconfigure(encoding="utf-8")

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.normpath(os.path.join(AQUI, ".."))
BIBLIA = os.path.join(RAIZ, "biblia", "biblia_blpt.json")
SAIDA = os.path.join(RAIZ, "saida", "versiculos_pontuados.json")
REVISAO = os.path.join(RAIZ, "revisao", "expansao_conferencia.txt")
EXCLUIR = os.path.join(RAIZ, "revisao", "excluir.txt")
APROVADOS = os.path.join(RAIZ, "revisao", "aprovados.txt")


def ler_aprovados():
    """revisao/aprovados.txt: se existir, so os trechos novos listados ali entram no app."""
    if not os.path.exists(APROVADOS):
        return None
    refs = set()
    for linha in open(APROVADOS, encoding="utf-8"):
        linha = linha.split("#")[0].strip()
        m = re.match(r"([1-3]?[A-Z]{2,3})\s+(\d+):(\d+)(?:-(\d+))?$", linha)
        if m:
            a = int(m.group(3))
            refs.add((m.group(1), int(m.group(2)), a, int(m.group(4) or a)))
        elif linha:
            print("AVISO: linha ignorada em aprovados.txt:", linha)
    return refs


def ler_exclusoes():
    """revisao/excluir.txt: uma referencia por linha ('PSA 69:20' ou 'PSA 69' para o capitulo todo).
    Tudo depois de '#' e comentario. Um versiculo excluido derruba qualquer trecho que o contenha."""
    versos, capitulos = set(), set()
    if not os.path.exists(EXCLUIR):
        return versos, capitulos
    for linha in open(EXCLUIR, encoding="utf-8"):
        linha = linha.split("#")[0].strip()
        if not linha:
            continue
        m = re.match(r"([1-3]?[A-Z]{2,3})\s+(\d+)(?::(\d+)(?:-(\d+))?)?$", linha)
        if not m:
            print("AVISO: linha ignorada em excluir.txt:", linha)
            continue
        lv, c, a, b = m.group(1), int(m.group(2)), m.group(3), m.group(4)
        if a is None:
            capitulos.add((lv, c))
        else:
            for v in range(int(a), int(b or a) + 1):
                versos.add((lv, c, v))
    return versos, capitulos

spec = importlib.util.spec_from_file_location("lista_ouro", os.path.join(AQUI, "lista_ouro.py"))
lista_ouro = importlib.util.module_from_spec(spec)
spec.loader.exec_module(lista_ouro)
SENTIMENTOS = list(lista_ouro.SENTIMENTOS)
TEMAS = list(lista_ouro.TEMAS)

spec = importlib.util.spec_from_file_location("notas_novos", os.path.join(AQUI, "notas_novos_sentimentos.py"))
notas_novos = importlib.util.module_from_spec(spec)
spec.loader.exec_module(notas_novos)

# Quantos trechos novos (fora da lista ouro) cada sentimento recebe, e a divisao das notas.
POR_SENTIMENTO = 150
FATIA_NOTA3, FATIA_NOTA2 = 0.15, 0.40  # 15% nota 3, 40% nota 2, resto nota 1
MAX_VERSOS_TRECHO = 4
MIN_PALAVRAS, MAX_PALAVRAS = 9, 75


# ---------------------------------------------------------------- texto
def sem_acento(s: str) -> str:
    return "".join(c for c in unicodedata.normalize("NFD", s) if unicodedata.category(c) != "Mn")


STOP = set(sem_acento("""
a o as os um uma uns umas de do da dos das em no na nos nas por pelo pela pelos pelas para com sem sob
e ou mas que se nao sim ja tambem como quando porque pois porem entao assim mais menos muito muita muitos
eu tu ele ela nos vos eles elas me te lhe lhes mim ti si meu minha meus minhas teu tua teus tuas seu sua
seus suas nosso nossa nossos nossas vosso vossa vossos vossas este esta estes estas esse essa esses essas
aquele aquela aqueles aquelas isto isso aquilo ao aos todo toda todos todas ha sera ser e foi era sao
estar esta estao tem tinha havia disse diz dizendo eis ate sobre ante apos entre contra desde quem qual
cujo onde la aqui ali agora hoje dia dias vez vezes coisa coisas
""").split())


def raiz(p: str) -> str:
    return p[:6] if len(p) > 6 else p


def tokens(texto: str) -> list:
    t = sem_acento(texto.lower())
    return [raiz(w) for w in re.findall(r"[a-z]+", t) if w not in STOP and len(w) > 2]


# ---------------------------------------------------------------- vocabulario por sentimento
# So palavras de RESPOSTA/consolo: palavras do problema (lagrimas, ira, doenca) atraem lamentos.
VOCAB = {
    "alegre": "alegria alegrar alegrem jubilo jubilai regozijo cantar cantai cantico louvor louvai dancar festa celebrar riso contente exultar",
    "feliz": "feliz felicidade bem-aventurado bendito bendize bencao abencoar bondade graca agradecer gratidao favor dadiva satisfeito",
    "animado": "forca coragem animo esforcai esforca vencer vitoria avancar renovar asas aguias perseverar esperanca alegria",
    "com_saude": "saude vigor bencao agradecer gracas dadiva sustentar prosperar alegria louvor vida",
    "triste": "consolar consolo enxugar alegria esperanca perto amor acolher conforto renovar coracao",
    "chateado": "paciencia consolo esperar animo descanso renovar perseverar paz esperanca bondade",
    "magoado": "sarar curar perdoar perdao consolar acolher amor misericordia compaixao restaurar perto coracao",
    "com_raiva": "manso mansidao paciencia brando calma perdoar paz amor tardio bondade misericordia domina",
    "ansioso": "paz descanso descansar confiar lancar repouso aquietar sossego cuidado sustentar entregar",
    "medo": "temas refugio escudo rocha fortaleza proteger guardar livrar socorro salvar coragem esconderijo abrigo contigo",
    "preocupado": "cuidado prover suprir confiar entregar sustentar caminho dirigir guiar sabedoria necessidade",
    "doente": "curar sarar saude forca restaurar vida renovar sustentar levantar socorro fortalecer",
    "grato": "gracas agradecer gratidao louvor louvai bendizei bendito bondade beneficio dadiva bom cantai maravilhas",
    "em_paz": "paz descanso descansar repouso sossego tranquilo aquietar deitar dormir seguro quietude",
    "esperancoso": "esperanca esperar promessa futuro renovar novo manha aguardar fiel cumprir",
    "confiante": "confiar confianca firme seguro rocha fortaleza escudo abalado temerei sustentar fiel",
    "amado": "amor amou amado amada misericordia compaixao bondade filhos pai cuidado precioso",
    "vitorioso": "vitoria vencer vencedores triunfar alvo premio coroa forca coragem esforcai levantar",
    "cansado": "cansado descanso descansar alivio fardo carga jugo forca renovar sustentar repouso",
    "com_saudade": "consolar consolo lembrar lagrimas esperanca perto contigo comigo morada vida eterna",
}
VOCAB = {s: {raiz(sem_acento(w)) for w in ws.split()} for s, ws in VOCAB.items()}

TEMA_VOCAB = {
    "paz_descanso": "paz descanso descansar repouso sossego tranquilo aquietar deitar dormir",
    "forca_coragem": "forca forte coragem esforcai animo vencer vitoria firme",
    "refugio_protecao": "refugio escudo rocha fortaleza proteger guardar livrar abrigo esconderijo socorro",
    "cura_alivio": "curar sarar saude enfermidade doenca restaurar consolar consolo alivio",
    "alegria_gratidao": "alegria alegrar jubilo louvor louvai cantar agradecer gracas gratidao",
    "esperanca_promessa": "esperanca esperar promessa futuro renovar novo prometer",
    "mansidao_perdao": "perdoar perdao manso mansidao paciencia ira amor misericordia compaixao",
    "presenca_cuidado": "contigo comigo perto presenca amor cuidado pastor pai nunca deixarei",
    "confianca_provisao": "confiar confianca prover suprir sustentar entregar necessidade pao",
    "sabedoria_direcao": "sabedoria caminho guiar dirigir ensinar entendimento conselho veredas",
}
TEMA_VOCAB = {t: {raiz(sem_acento(w)) for w in ws.split()} for t, ws in TEMA_VOCAB.items()}

# ---------------------------------------------------------------- filtros de seguranca
CAPITULOS_FORA = {
    "GEN": [5, 10, 11, 25, 36, 46], "EXO": list(range(21, 32)) + list(range(35, 41)),
    "LEV": "todos", "NUM": [1, 2, 3, 4, 5, 6, 7, 15, 18, 19, 26, 28, 29, 30, 31, 33, 34, 35],
    "DEU": list(range(12, 27)) + [28], "JOS": list(range(12, 22)), "1CH": list(range(1, 10)) + [11, 12, 23, 24, 25, 26, 27],
    "EZR": [2, 8, 10], "NEH": [3, 7, 10, 11, 12], "EZK": list(range(40, 49)), "SNG": "todos",
}
PESO_LIVRO = {
    "PSA": 1.25, "PRO": 1.0, "ISA": 0.85, "LAM": 0.9, "MAT": 1.05, "MRK": 1.0, "LUK": 1.05, "JHN": 1.1,
    "ACT": 0.75, "ROM": 1.1, "1CO": 1.0, "2CO": 1.1, "GAL": 1.0, "EPH": 1.1, "PHP": 1.15, "COL": 1.1,
    "1TH": 1.05, "2TH": 1.05, "1TI": 0.9, "2TI": 1.0, "TIT": 0.9, "PHM": 0.7, "HEB": 1.05, "JAS": 1.0,
    "1PE": 1.1, "2PE": 0.85, "1JN": 1.1, "2JN": 0.7, "3JN": 0.8, "JUD": 0.8, "REV": 0.55, "JER": 0.65,
    "JOB": 0.6, "ECC": 0.6, "DAN": 0.55, "ZEP": 0.7, "HAB": 0.75, "MIC": 0.7, "NAM": 0.6, "JOL": 0.7,
    "HOS": 0.6, "ZEC": 0.6, "MAL": 0.6, "RUT": 0.6, "GEN": 0.55, "EXO": 0.5, "NUM": 0.45, "DEU": 0.65,
    "JOS": 0.55, "JDG": 0.35, "1SA": 0.4, "2SA": 0.45, "1KI": 0.35, "2KI": 0.3, "1CH": 0.4, "2CH": 0.45,
    "EZR": 0.35, "NEH": 0.5, "EST": 0.35, "EZK": 0.45, "AMO": 0.45, "OBA": 0.3, "JON": 0.5, "HAG": 0.55,
}
PESO_CAPITULO = {("ISA", c): 1.2 for c in range(40, 67)}
PESO_CAPITULO.update({("JER", c): 1.0 for c in (29, 30, 31, 32, 33)})
PESO_CAPITULO.update({("REV", 21): 1.0, ("REV", 22): 0.9, ("LAM", 3): 1.15, ("DEU", 31): 1.0, ("JOS", 1): 1.0})

# palavras que derrubam o trecho (comparadas sem acento e em minusculas)
PROIBIDO = re.compile(r"\b(" + "|".join([
    r"mat(ar|ou|arei|aram|em|ara|asse|ando)", r"mort[oa]s", r"cadaver", r"sangue", r"prostitu\w*", r"adulter\w*",
    r"idol[oa]s?", r"maldit[oa]s?", r"amaldico\w*", r"maldic\w*", r"destru(ir|irei|ira|irao|icao|idos?)", r"extermin\w*",
    r"assol\w*", r"holocaust\w*", r"sacrifici\w*", r"circunc\w*", r"concubin\w*", r"lepr\w*", r"castig\w*",
    r"vinganc\w*", r"vingar\w*", r"inferno", r"condena\w*", r"guerra", r"batalha", r"espadas?", r"lancas?",
    r"degol\w*", r"queimad[oa]s?", r"fornica\w*", r"pecador(es)?", r"impi[oa]s?", r"perversos?", r"tolos?",
    r"rameira", r"vomit\w*", r"esterco", r"cova", r"xeol", r"sepultur\w*", r"enforc\w*", r"apedrej\w*",
    r"escrav\w*", r"virgindade", r"deitar-se com", r"nus?", r"nudez", r"demoni\w*", r"satanas", r"diabo",
    r"besta", r"dragao", r"babilonia", r"filisteus?", r"egipcios", r"assirios?", r"caldeus",
]) + r")\b")
PROIBIDO_EXTRA = re.compile(r"\b(matarao|mataste|morto|odiados|obedecei aos vossos senhores|faraos?|juizo)\b")

# Lamento sem consolo nao entra; trecho que termina em lamento tambem nao.
LAMENTO = {raiz(sem_acento(w)) for w in (
    "angustia angustiado tristeza chorar lagrimas abatido abateu consumido consomem enfraquece morte morrer "
    "inimigos adversarios perseguidores odeiam aflicao gemido desamparou desamparado esqueceu rejeitaste "
    "escarnio envergonhado dores sofrimento ferido fraco miseria clamor contra suspiros").split()}
CONFORTO = {raiz(sem_acento(w)) for w in (
    "consolar consolo livrar livra livrou salvar salvacao socorro curar sarar refugio paz descanso esperanca "
    "alegria amor bondade misericordia perto contigo comigo guardar proteger restaurar renovar fiel confiar "
    "ajudar ajuda forca fortalece sustenta acolhe levanta louvarei alegrar").split()}
# Tom pesado em geral (lamento + juizo + rejeicao). O trecho precisa ter mais conforto que peso.
PESADO = LAMENTO | {raiz(sem_acento(w)) for w in (
    "fogo perecem perecer viuvez feiticarias arrependei blasfemias rejeitaste desprezaste indignaste recusa "
    "testemunho endureceu cegou soberba soberbos arrogante orgulho verme ferrugem violentos malfeitores maldade "
    "transgredimos rebeldes ameaca terror tremor espanto trevas pecados vaidade engano mentira falsidade "
    "provocar invejas maliciosa insensato castiga punir pune").split()}
POSITIVOS = {"alegre", "feliz", "animado", "com_saude", "grato", "em_paz", "esperancoso", "confiante",
             "amado", "vitorioso"}
MAX_POR_CAPITULO = 3     # por sentimento, para dar variedade
NOTA_MINIMA = 0.5       # fracao da media dos 20 melhores; abaixo disso o trecho e ruido

IRA_DIVINA = re.compile(r"\b(minha|tua|sua|teu|seu|meu|grande) (ira|furor|indignacao|colera)\b|\b(ira|furor|indignacao) d[oe] (senhor|deus)\b|\bdia d[ao] (senhor|ira)\b")
NOMES_OK = {"SENHOR", "Senhor", "Deus", "Jesus", "Cristo", "Espírito", "Santo", "Pai", "Filho", "Altíssimo",
            "Israel", "Jacó", "Sião", "Jerusalém", "DEUS", "Salvador", "Todo-Poderoso", "Amém", "Selá", "Cordeiro"}


def limpar_exibicao(texto: str) -> str:
    """Mesma limpeza que o app fara: tira '(Selá)' e rotulos como '(Álefe):'."""
    t = re.sub(r"\s*\(Selá\)", "", texto)
    t = re.sub(r"^\([^)]{2,12}\):\s*", "", t)
    return re.sub(r"\s{2,}", " ", t).strip()


def nomes_proprios(texto: str) -> int:
    n = 0
    for frase in re.split(r"(?<=[.!?:;“”])\s+", texto):
        palavras = frase.split()
        for w in palavras[1:]:
            w2 = w.strip(".,;:!?“”‘’()")
            if w2[:1].isupper() and w2 not in NOMES_OK:
                n += 1
    return n


def fim_de_frase(texto: str) -> bool:
    return bool(re.search(r"[.!?][”’)]*\s*$", texto))


def depende_do_anterior(texto: str) -> bool:
    t = texto.lstrip("“‘(")
    if t[:1].islower():
        return True
    return bool(re.match(r"(Porque|Pois|Para que|Portanto|Por isso|Por isto|Mas|Porém|Então|Assim|Que|Nem|E)\b", t))


# ---------------------------------------------------------------- montagem dos trechos
def carregar():
    bib = json.load(open(BIBLIA, encoding="utf-8"))
    return {b["id"]: b["capitulos"] for b in bib["livros"]}, [b["id"] for b in bib["livros"]]


def montar_trechos(livros, ordem):
    trechos = {}
    for lv in ordem:
        fora = CAPITULOS_FORA.get(lv)
        if fora == "todos":
            continue
        for ci, cap in enumerate(livros[lv], 1):
            if fora and ci in fora:
                continue
            n = len(cap)
            for v in range(1, n + 1):
                if not cap[v - 1]:
                    continue
                ini = v
                if depende_do_anterior(cap[v - 1]):
                    if v == 1 or not cap[v - 2] or depende_do_anterior(cap[v - 2]):
                        continue  # nao da para comecar a frase aqui
                    ini = v - 1
                fim = v
                while not fim_de_frase(cap[fim - 1]) and fim < n and fim - ini + 1 < MAX_VERSOS_TRECHO and cap[fim]:
                    fim += 1
                if not fim_de_frase(cap[fim - 1]):
                    continue  # frase longa demais: fica de fora
                trechos[(lv, ci, ini, fim)] = limpar_exibicao(" ".join(cap[i - 1] for i in range(ini, fim + 1)))
    return trechos


def passa_filtros(chave, texto):
    lv, c, a, b = chave
    palavras = texto.split()
    if not (MIN_PALAVRAS <= len(palavras) <= MAX_PALAVRAS):
        return False
    baixo = sem_acento(texto.lower())
    if PROIBIDO.search(baixo) or IRA_DIVINA.search(baixo) or PROIBIDO_EXTRA.search(baixo):
        return False
    if c == 1 and a <= 3 and lv in PESO_LIVRO and "graça" in texto.lower() and "paz" in texto.lower():
        return False  # saudacao de carta
    lista_toks = tokens(texto)
    toks = set(lista_toks)
    if toks & LAMENTO and not toks & CONFORTO:
        return False
    pesado = sum(1 for t in lista_toks if t in PESADO)
    conforto = sum(1 for t in lista_toks if t in CONFORTO)
    if pesado > 2 or pesado >= conforto + 1:
        return False
    ultima_frase = set(tokens(re.split(r"(?<=[.!?;:])\s+", texto.strip())[-1]))
    if ultima_frase & LAMENTO and not ultima_frase & CONFORTO:
        return False  # termina em lamento
    if re.search(r"\d", texto):
        return False
    if nomes_proprios(texto) > 2:
        return False
    return True


# ---------------------------------------------------------------- pontuacao
class TfIdf:
    def __init__(self, docs):
        df = Counter()
        for d in docs:
            df.update(set(d))
        self.n = len(docs)
        self.idf = {t: math.log((1 + self.n) / (1 + c)) + 1 for t, c in df.items()}

    def vetor(self, toks):
        tf = Counter(toks)
        v = {t: (1 + math.log(c)) * self.idf.get(t, 1.0) for t, c in tf.items()}
        norma = math.sqrt(sum(x * x for x in v.values())) or 1.0
        return {t: x / norma for t, x in v.items()}


def cos(a, b):
    if len(a) > len(b):
        a, b = b, a
    return sum(x * b.get(t, 0.0) for t, x in a.items())


def main():
    livros, ordem = carregar()
    todos = montar_trechos(livros, ordem)
    print(f"Trechos montados: {len(todos)}")
    candidatos = {k: t for k, t in todos.items() if passa_filtros(k, t)}
    print(f"Depois dos filtros de seguranca: {len(candidatos)}")
    ex_versos, ex_caps = ler_exclusoes()
    candidatos = {k: t for k, t in candidatos.items()
                  if (k[0], k[1]) not in ex_caps
                  and not any((k[0], k[1], v) in ex_versos for v in range(k[2], k[3] + 1))}
    print(f"Depois da revisao manual (excluir.txt: {len(ex_versos)} versiculos, {len(ex_caps)} capitulos): {len(candidatos)}")

    # lista ouro
    ouro = {}
    for lv, c, a, b, notas, tema, exp in lista_ouro.LISTA_OURO:
        texto = limpar_exibicao(" ".join(livros[lv][c - 1][i - 1] for i in range(a, b + 1)))
        recorte = getattr(lista_ouro, "RECORTES", {}).get((lv, c, a))
        if recorte:
            miolo = recorte[0].lower() + recorte[1:].rstrip(".;:,")
            if miolo not in texto and recorte[1:].rstrip(".;:,") not in texto:
                raise SystemExit(f"ERRO: recorte de {lv} {c}:{a} nao e copia literal do versiculo")
            texto = recorte
        extras = notas_novos.NOTAS_NOVAS.get((lv, c, a), {})
        repetidas = set(extras) & set(notas)
        if repetidas:
            raise SystemExit(f"ERRO: {lv} {c}:{a} tem nota repetida para {repetidas}")
        notas = {**notas, **extras}
        invalidas = set(notas) - set(SENTIMENTOS)
        if invalidas:
            raise SystemExit(f"ERRO: {lv} {c}:{a} tem sentimento desconhecido {invalidas}")
        ouro[(lv, c, a, b)] = {"notas": notas, "tema": tema, "exp": exp, "texto": texto, "recorte": recorte}

    docs = {k: tokens(t) for k, t in candidatos.items()}
    for k, o in ouro.items():
        docs.setdefault(k, tokens(o["texto"]))
    tfidf = TfIdf(list(docs.values()))
    vet = {k: tfidf.vetor(d) for k, d in docs.items()}

    # versiculos cobertos pela lista ouro nao viram trecho novo
    cobertos = {(lv, c, v) for (lv, c, a, b) in ouro for v in range(a, b + 1)}

    ouro_por_sent = {s: [(k, o["notas"][s] / 3.0) for k, o in ouro.items() if s in o["notas"]] for s in SENTIMENTOS}

    brutos = defaultdict(dict)  # sentimento -> chave -> pontuacao
    tema_vizinho = {}
    for k, toks in docs.items():
        if k in ouro or any((k[0], k[1], v) in cobertos for v in range(k[2], k[3] + 1)):
            continue
        lv, c = k[0], k[1]
        peso = PESO_CAPITULO.get((lv, c), PESO_LIVRO.get(lv, 0.5))
        conj = set(toks)
        v = vet[k]
        sim_ouro = {g: cos(v, vet[g]) for g in ouro}
        g_mais_perto = max(sim_ouro, key=sim_ouro.get)
        tema_vizinho[k] = ouro[g_mais_perto]["tema"] if sim_ouro[g_mais_perto] > 0.15 else None
        for s in SENTIMENTOS:
            sims = sorted((sim_ouro[g] * w for g, w in ouro_por_sent[s]), reverse=True)[:3]
            sim = sum(sims) / 3.0 if sims else 0.0
            lex = len(conj & VOCAB[s])
            lex_norm = min(lex, 4) / 4.0
            if (lex == 0 and sim < 0.12) or (lex == 1 and sim < 0.06):
                continue  # uma palavra solta nao basta
            p = (0.6 * sim + 0.4 * lex_norm) * peso
            if len(toks) > 30:
                p *= 0.85  # trechos longos cansam na tela e na narracao
            if s in POSITIVOS and conj & LAMENTO:
                p *= 0.5  # dia bom pede texto de celebracao, nao de lamento
            brutos[s][k] = p

    # notas 0-3: os melhores de cada sentimento
    escolhidos = defaultdict(dict)
    topos = {}
    for s in SENTIMENTOS:
        topo, usados, textos, por_cap = [], set(), set(), Counter()
        ordenados = sorted(brutos[s].items(), key=lambda kv: kv[1], reverse=True)
        media_topo = sum(p for _, p in ordenados[:20]) / max(1, min(20, len(ordenados)))
        corte = NOTA_MINIMA * media_topo
        for k, p in ordenados:
            if p < corte or len(topo) >= POR_SENTIMENTO:
                break
            versos = {(k[0], k[1], v) for v in range(k[2], k[3] + 1)}
            texto = candidatos[k]
            if versos & usados or texto in textos or por_cap[(k[0], k[1])] >= MAX_POR_CAPITULO:
                continue  # sobreposto, repetido ou capitulo ja bem representado
            topo.append((k, p))
            usados |= versos
            textos.add(texto)
            por_cap[(k[0], k[1])] += 1
        topos[s] = topo
        n3, n2 = int(len(topo) * FATIA_NOTA3), int(len(topo) * (FATIA_NOTA3 + FATIA_NOTA2))
        for i, (k, _) in enumerate(topo):
            escolhidos[k][s] = 3 if i < n3 else 2 if i < n2 else 1

    revisados = dict(escolhidos)  # tudo que o algoritmo sugeriu (vai para o arquivo de revisao)
    aprovados = ler_aprovados()
    if aprovados is not None:
        nao_achados = aprovados - set(escolhidos)
        resgatados = {}
        for k in sorted(nao_achados):
            if k in ouro or any((k[0], k[1], v) in cobertos for v in range(k[2], k[3] + 1)):
                continue  # virou (ou foi absorvido por) trecho da lista ouro
            # so os 12 sentimentos originais: os novos vem de notas_novos_sentimentos.py
            notas_k = {s: brutos[s][k] for s in SENTIMENTOS[:SENTIMENTOS.index("grato")] if k in brutos[s]}
            if not notas_k:
                print("AVISO: aprovado mas sem pontuacao em nenhum sentimento (ficou de fora):", k)
                continue
            # trecho ja revisado e aprovado nao some do app por pequenas mudancas na pontuacao
            melhores = sorted(notas_k, key=notas_k.get, reverse=True)[:2]
            resgatados[k] = {s: 1 for s in melhores}
        if resgatados:
            print("Aprovados fora do topo, mantidos com nota 1:", sorted(resgatados))
        escolhidos = {k: v for k, v in escolhidos.items() if k in aprovados}
        escolhidos.update(resgatados)
        print(f"Revisao manual: {len(escolhidos)} de {len(revisados)} trechos sugeridos foram aprovados")

    def tema_de(k, toks):
        conj = set(toks)
        pont = {t: len(conj & vs) for t, vs in TEMA_VOCAB.items()}
        t, p = max(pont.items(), key=lambda kv: kv[1])
        return t if p > 0 else (tema_vizinho.get(k) or "presenca_cuidado")

    saida = []
    for k, o in ouro.items():
        e = {"l": k[0], "c": k[1], "i": k[2], "f": k[3],
             "n": [o["notas"].get(s, 0) for s in SENTIMENTOS],
             "t": TEMAS.index(o["tema"]), "x": o["exp"], "o": 1}
        if o["recorte"]:
            e["r"] = o["recorte"]
        saida.append(e)
    novos = set(SENTIMENTOS[SENTIMENTOS.index("grato"):])
    for k, notas in escolhidos.items():
        # sentimentos novos na expansao: so a revisao manual decide (o algoritmo errava muito)
        notas = {s: n for s, n in notas.items() if s not in novos}
        notas.update(notas_novos.NOTAS_NOVAS_EXPANSAO.get(k, {}))
        if not notas:
            print("AVISO: trecho aprovado ficou sem nenhuma nota:", k)
            continue
        saida.append({"l": k[0], "c": k[1], "i": k[2], "f": k[3],
                      "n": [notas.get(s, 0) for s in SENTIMENTOS],
                      "t": TEMAS.index(tema_de(k, docs[k]))})
    saida.sort(key=lambda e: (ordem.index(e["l"]), e["c"], e["i"]))

    os.makedirs(os.path.dirname(SAIDA), exist_ok=True)
    json.dump({
        "versao": 1,
        "biblia": "BLPT",
        "sentimentos": SENTIMENTOS,
        "temas": TEMAS,
        "legenda": {"l": "livro", "c": "capitulo", "i": "versiculo inicial", "f": "versiculo final",
                    "n": "notas 0-3 na ordem de 'sentimentos'", "t": "indice do tema",
                    "x": "explicacao escrita a mao (so lista ouro)", "o": "1 = lista ouro",
                    "r": "recorte: texto a mostrar e narrar no lugar do versiculo inteiro"},
        "trechos": saida,
    }, open(SAIDA, "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))

    # resumo e arquivo de revisao
    cont = Counter()
    for e in saida:
        for s, n in zip(SENTIMENTOS, e["n"]):
            if n:
                cont[s] += 1
    print(f"Trechos no arquivo: {len(saida)} ({len(ouro)} da lista ouro + {len(escolhidos)} da expansao)")
    print("Trechos por sentimento:", dict(sorted(cont.items(), key=lambda kv: kv[1])))
    print(f"Tamanho: {round(os.path.getsize(SAIDA) / 1024)} KB -> {SAIDA}")

    with open(REVISAO, "w", encoding="utf-8") as f:
        f.write("Expansao da lista ouro - conferencia (gerado por gerar_pontuacao.py)\n")
        f.write("Cada trecho novo aparece uma vez, no sentimento em que tem a maior nota.\n")
        f.write("Para tirar um trecho, copie a referencia para revisao/excluir.txt e rode o script de novo.\n\n")
        f.write("[OK] = aprovado em revisao/aprovados.txt (so esses entram no app).\n\n")
        principal = {}
        for k, notas in revisados.items():
            s = max(notas, key=lambda s: (notas[s], brutos[s][k]))
            principal.setdefault(s, []).append(k)
        for s in SENTIMENTOS:
            itens = sorted(principal.get(s, []), key=lambda k: -brutos[s][k])
            f.write(f"==================== {s.upper()} ({len(itens)}) ====================\n")
            for k in itens:
                ref = f"{k[0]} {k[1]}:{k[2]}" + (f"-{k[3]}" if k[3] != k[2] else "")
                outros = ",".join(f"{x}{n}" for x, n in revisados[k].items())
                ok = "[OK]" if k in escolhidos else "    "
                f.write(f"{ok} {ref:14} {outros:34} {candidatos[k]}\n")
            f.write("\n")
    print(f"Revisao: {REVISAO}")


if __name__ == "__main__":
    main()
