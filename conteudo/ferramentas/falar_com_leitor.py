"""
Passa os textos que falavam do leitor na terceira pessoa ("convida o Cleber", "o coracao da Maria",
"quando ele caminha") para a segunda pessoa ("convida voce", "o seu coracao", "quando voce caminha").
O nome so continua onde chama a pessoa diretamente ("Maria, ...").

Uso (em conteudo/ferramentas):  python -X utf8 falar_com_leitor.py [--aplicar]
Sem --aplicar so mostra quantas trocas faria e lista as frases que precisam de revisao a mao.
Feito em 06/12/2026 a pedido do Cleber; os arquivos ja foram convertidos (rodar de novo nao muda nada).
"""
import re
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
ARQUIVOS = [
    AQUI / "lista_ouro.py",
    AQUI / "ampliar_mensagens.py",
    AQUI.parent / "saida" / "mensagens.json",
]

# artigo/contracao antes do substantivo -> possessivo que concorda com o substantivo
ARTIGOS = r"o|a|os|as|do|da|dos|das|no|na|nos|nas|ao|à|aos|às|pelo|pela|pelos|pelas"


def possessivo(artigo: str) -> str:
    plural = artigo.endswith("s")
    feminino = artigo.rstrip("s").endswith(("a", "à"))
    return ("suas" if plural else "sua") if feminino else ("seus" if plural else "seu")


DONO = r"(?:\{do_da\} \{nome\}|\{dele_dela\})"


def converter(texto: str) -> str:
    # "o coração {do_da} {nome}" / "a coragem {dele_dela}" -> "o seu coração" / "a sua coragem"
    # (artigo + uma ou duas palavras; a segunda so se for minuscula e nao for preposicao)
    def troca_dono(m):
        art, nome_coisa = m.group(1), m.group(2)
        return f"{art} {possessivo(art.lower())} {nome_coisa}"

    texto = re.sub(rf"\b({ARTIGOS}) (\w+(?: (?!de\b|do\b|da\b|em\b|e\b|que\b)[a-zà-ú]\w*)?) {DONO}",
                   troca_dono, texto, flags=re.IGNORECASE)
    texto = re.sub(r"\{O_A\} \{nome\}", "Você", texto)
    texto = re.sub(r"\{o_a\} \{nome\}", "você", texto)
    texto = re.sub(r"\{ao_a\} \{nome\}", "a você", texto)
    texto = re.sub(r"\{pelo_pela\} \{nome\}", "por você", texto)
    texto = re.sub(r"\{no_na\} \{nome\}", "em você", texto)
    texto = re.sub(r"\{do_da\} \{nome\}", "de você", texto)
    texto = texto.replace("{dele_dela}", "de você")
    texto = texto.replace("{nele_nela}", "em você")
    texto = texto.replace("{Ele_Ela}", "Você").replace("{ele_ela}", "você")
    return texto


def main():
    aplicar = "--aplicar" in sys.argv
    for arq in ARQUIVOS:
        linhas = arq.read_text(encoding="utf-8").split("\n")
        trocas = 0
        for i, linha in enumerate(linhas):
            if "Marcadores:" in linha:  # a legenda do JSON continua listando todos
                continue
            nova = converter(linha)
            if nova != linha:
                trocas += 1
                linhas[i] = nova
                if "de você" in nova or nova.count("você") > 1:
                    print(f"  revisar {arq.name}:{i + 1}: {nova.strip()[:220]}")
        print(f"{arq.name}: {trocas} linhas")
        if aplicar:
            arq.write_text("\n".join(linhas), encoding="utf-8")


if __name__ == "__main__":
    main()
