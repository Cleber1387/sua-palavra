# -*- coding: utf-8 -*-
"""Amplia saida/mensagens.json (02/12/2026) para a mensagem nao ficar repetitiva e nascer dos sentimentos.

- acrescenta aberturas, leituras do momento, fechamentos e explicacoes por tema;
- troca "por_sentimento" pelos tres grupos de mensagens_sentimentos.py:
  acolhida (1o sentimento), conselho (2o/3o sentimento) e bencao (fechamento do 1o sentimento).
Pode rodar mais de uma vez: nao duplica textos.

Uso: python ampliar_mensagens.py
"""
import importlib.util
import json
import os
import re
import sys

sys.stdout.reconfigure(encoding="utf-8")
AQUI = os.path.dirname(os.path.abspath(__file__))
ARQ = os.path.normpath(os.path.join(AQUI, "..", "saida", "mensagens.json"))

spec = importlib.util.spec_from_file_location("ms", os.path.join(AQUI, "mensagens_sentimentos.py"))
ms = importlib.util.module_from_spec(spec)
spec.loader.exec_module(ms)

ABERTURAS = {
    "positivo": [
        "{nome}, que alegria ver o seu coração assim! Separamos uma palavra para celebrar com você.",
        "Bom te ver de novo, {nome}! Hoje a palavra vem para somar à sua alegria.",
        "{nome}, quando o dia sorri, vale a pena parar e agradecer. Vamos juntos?",
        "{nome}, o seu dia começou bonito. Que esta palavra o deixe ainda melhor.",
        "Que bom saber que você está bem, {nome}! Aqui vai uma palavra para guardar no coração.",
        "{nome}, dias assim são presentes. Separamos uma palavra para você abrir com calma.",
        "Olá, {nome}! A sua alegria de hoje merece uma palavra à altura.",
        "{nome}, que esta palavra seja como um brinde ao bom momento que você está vivendo.",
        "{nome}, Deus se alegra com você. Receba esta palavra com um sorriso.",
        "Que dia bom para ouvir a Palavra, {nome}! Ela vem para confirmar o que o seu coração já sente.",
    ],
    "pesado": [
        "{nome}, que bom que você veio. Respire fundo; esta palavra foi separada com carinho para você.",
        "{nome}, mesmo nos dias difíceis existe um lugar de descanso. Fique um pouco aqui.",
        "{nome}, você não precisa explicar tudo. Deus já sabe, e esta palavra é para você.",
        "Olá, {nome}. Vamos com calma: leia devagar, sem pressa nenhuma.",
        "{nome}, sei que hoje não está fácil. Que esta palavra seja um abraço silencioso.",
        "{nome}, obrigado por ser {sincero|sincera} sobre como você está. Isso já é um passo de coragem.",
        "{nome}, quando tudo parece pesado, uma palavra de Deus pode ser luz. Receba esta.",
        "{nome}, você é {bem-vindo|bem-vinda} aqui do jeito que está. Esta palavra veio para acolher você.",
        "{nome}, pare um instante e respire. Deus tem algo a dizer ao seu coração hoje.",
        "{nome}, nem sempre conseguimos sozinhos, e não precisamos. Esta palavra é companhia para o seu dia.",
    ],
    "misto": [
        "{nome}, o seu dia está cheio de coisas diferentes, e Deus está presente em todas elas.",
        "{nome}, há luz e há peso no seu coração hoje. Esta palavra fala com os dois.",
        "Olá, {nome}! Que esta palavra fortaleça o que está bom e alivie o que está difícil.",
        "{nome}, viver é sentir muitas coisas ao mesmo tempo. Separamos uma palavra para o seu momento.",
        "{nome}, Deus não espera tudo estar resolvido para falar com você. Receba esta palavra.",
        "{nome}, que bom que você parou um pouco. Aqui vai uma palavra para equilibrar o seu dia.",
        "{nome}, mesmo com o coração dividido, você pode descansar nesta palavra.",
        "{nome}, esta palavra chegou para caminhar com você pelo dia inteiro, nos momentos bons e nos difíceis.",
        "{nome}, Deus conhece cada parte do que você está sentindo. Receba esta palavra com calma.",
        "{nome}, o que alegra e o que pesa cabem na mesma oração. Vamos começar por esta palavra.",
    ],
}

LEITURA = {
    "positivo": [
        "Hoje você está {sentimentos}. Que bom! Momentos assim lembram o quanto Deus é bom.",
        "Estar {sent1} já é um presente; estar também {sent2} e {sent3} é motivo de festa.",
        "Hoje você está {sentimentos}. Que essa leveza acompanhe o seu coração por muito tempo.",
        "Quando a gente está {sentimentos}, fica mais fácil enxergar as bênçãos do dia.",
        "Você está {sentimentos}. Aproveite para agradecer e para espalhar esse bem por aí.",
        "Que dia bonito para estar {sentimentos}! Deus se alegra com você.",
        "Estar {sentimentos} é sinal de que há coisas boas florescendo na sua vida.",
    ],
    "pesado": [
        "Hoje você está {sentimentos}. Tudo bem não estar bem; Deus caminha com você mesmo assim.",
        "Estar {sent1} já seria bastante; com tudo o mais que você sente, é natural que o dia pareça mais pesado.",
        "Você contou que está {sentimentos}. Que bom que você não guardou isso só para si.",
        "Quando estamos {sentimentos}, cada pequeno passo conta. Hoje, o passo foi chegar até aqui.",
        "Sentir-se {sentimentos} não diminui o seu valor nem o amor de Deus por você.",
        "Hoje pesa estar {sentimentos}. Vamos olhar para isso com carinho, sem pressa.",
        "Mesmo {sentimentos}, você continua sendo {amado|amada} e {cuidado|cuidada} por Deus.",
    ],
    "misto": [
        "Você está {sentimentos}. Uma parte do coração está leve, outra pede cuidado, e as duas importam.",
        "Hoje você está {sent1}, mas também {sent2} e {sent3}. Deus entende essa mistura.",
        "Estar {sentimentos} ao mesmo tempo é mais comum do que parece. Você não está {sozinho|sozinha} nisso.",
        "Estando {sentimentos}, vale a pena agradecer pelo que está bom e entregar o que pesa.",
        "Você está {sentimentos}. Deixe que o que é bom sustente você nas partes difíceis.",
        "Sentir-se {sentimentos} mostra que a vida é feita de várias cores, e Deus cuida de todas.",
    ],
}

FECHAMENTOS = {
    "positivo": [
        "Que o seu dia continue cheio de luz, {nome}.",
        "Leve esta alegria para casa e para quem você ama, {nome}.",
        "Que Deus abençoe cada momento bom de hoje, {nome}.",
        "Que a gratidão seja a sua companhia até a noite, {nome}.",
        "Siga {sorrindo|sorrindo}, {nome}: hoje é dia de agradecer.",
        "Que esta palavra fique com você como uma boa lembrança, {nome}.",
        "Um abraço, {nome}. Que dias assim se repitam muitas vezes.",
        "Que a paz de Deus faça morada no seu coração, {nome}.",
        "Volte sempre que quiser, {nome}. Haverá sempre uma palavra esperando por você.",
        "Que o Senhor abençoe a sua casa e a sua alegria, {nome}.",
    ],
    "pesado": [
        "Você não está {sozinho|sozinha}, {nome}. Deus está bem perto.",
        "Que esta noite traga descanso ao seu corpo e à sua alma, {nome}.",
        "Um passo de cada vez, {nome}. Deus segura a sua mão.",
        "Que amanhã seja um pouco mais leve, {nome}.",
        "Guarde esta palavra no coração, {nome}, e volte a ela quando precisar.",
        "Que o Senhor seja o seu abrigo hoje, {nome}.",
        "Cuide de você hoje, {nome}. Você merece esse cuidado.",
        "Que a esperança volte a florescer em você, {nome}.",
        "Um abraço apertado, {nome}. Dias difíceis também passam.",
        "Que a paz de Deus envolva você como um cobertor quente, {nome}.",
    ],
    "misto": [
        "Que o equilíbrio e a paz acompanhem você hoje, {nome}.",
        "Que Deus fortaleça o que está bom e cure o que está doendo, {nome}.",
        "Leve esta palavra com você para o resto do dia, {nome}.",
        "Que o seu coração encontre descanso, {nome}.",
        "Que Deus cuide de cada parte do seu dia, {nome}.",
        "Um passo de cada vez, {nome}, com o coração grato pelo que já é bom.",
        "Que a luz de hoje seja maior do que qualquer sombra, {nome}.",
        "Volte quando quiser, {nome}. Haverá sempre uma palavra para você.",
        "Que a graça de Deus acompanhe você até a noite, {nome}.",
        "Que você termine o dia com mais paz do que começou, {nome}.",
    ],
}

EXPLICACOES_TEMA = {
    "paz_descanso": [
        "Esta palavra lembra {ao_a} {nome} que descansar em Deus também é um ato de fé.",
        "O texto fala de uma calma que vem de dentro, mesmo quando tudo ao redor se agita. Essa paz está disponível para {o_a} {nome}.",
        "Deus convida {o_a} {nome} a soltar o que não precisa carregar e a repousar na presença dEle.",
        "A paz de que esta palavra fala não depende das circunstâncias: ela vem de saber que Deus está no controle.",
        "Aqui, o descanso aparece como presente de Deus para quem está {cansado|cansada}; {o_a} {nome} pode recebê-lo hoje.",
        "Esta passagem mostra que a quietude diante de Deus renova as forças {do_da} {nome}.",
    ],
    "forca_coragem": [
        "O texto lembra que Deus dá força a quem se sente {fraco|fraca}; {o_a} {nome} pode contar com isso hoje.",
        "Coragem, nesta palavra, nasce da certeza de que Deus vai à frente {do_da} {nome}.",
        "Esta passagem encoraja {o_a} {nome} a seguir, mesmo sem enxergar todo o caminho.",
        "Deus não pede que {o_a} {nome} seja {forte|forte} {sozinho|sozinha}: Ele mesmo é a força {dele_dela}.",
        "A palavra de hoje convida {o_a} {nome} a levantar a cabeça e continuar, porque Deus sustenta.",
        "Aqui, a força vem do alto: um ânimo novo para o dia {do_da} {nome}.",
    ],
    "refugio_protecao": [
        "Esta palavra apresenta Deus como um lugar seguro onde {o_a} {nome} pode se esconder quando tudo assusta.",
        "O texto lembra que Deus guarda {o_a} {nome} de dia e de noite, mesmo quando {ele_ela} não percebe.",
        "Aqui, Deus é rocha firme: algo em que {o_a} {nome} pode se apoiar sem medo de cair.",
        "A passagem mostra um cuidado que cerca {o_a} {nome} por todos os lados.",
        "Esta palavra convida {o_a} {nome} a correr para Deus como quem corre para casa.",
        "Deus é abrigo nas tempestades, e esta palavra garante esse abrigo {ao_a} {nome}.",
    ],
    "cura_alivio": [
        "Esta palavra fala de um Deus que se inclina para cuidar de quem sofre, e {o_a} {nome} está nesse cuidado.",
        "O texto lembra que Deus sara, consola e restaura, no tempo dEle e com carinho.",
        "Aqui, o alívio vem como um bálsamo: devagar, mas de verdade, para o coração {do_da} {nome}.",
        "A passagem garante {ao_a} {nome} que nenhuma dor é grande demais para o cuidado de Deus.",
        "Esta palavra convida {o_a} {nome} a entregar a dor a Deus e receber consolo em troca.",
        "Deus não ignora o sofrimento {do_da} {nome}: Ele se aproxima para cuidar.",
    ],
    "alegria_gratidao": [
        "Esta palavra convida {o_a} {nome} a celebrar a bondade de Deus com o coração inteiro.",
        "O texto mostra que a gratidão abre os olhos para bênçãos que passavam despercebidas.",
        "Aqui, a alegria aparece como resposta ao amor de Deus, e {o_a} {nome} tem muitos motivos para ela.",
        "A passagem lembra que louvar a Deus faz bem à alma {do_da} {nome}.",
        "Esta palavra é um convite para {o_a} {nome} agradecer pelo que é simples e cotidiano.",
        "A alegria de que o texto fala é firme, porque está ancorada em Deus, e não nas circunstâncias.",
    ],
    "esperanca_promessa": [
        "Esta palavra lembra {ao_a} {nome} que Deus cumpre o que promete, mesmo quando demora.",
        "O texto aponta para um futuro bom preparado por Deus para {o_a} {nome}.",
        "Aqui, a esperança é como uma luz acesa no fim do túnel: {o_a} {nome} pode caminhar em direção a ela.",
        "A passagem encoraja {o_a} {nome} a não desistir, porque Deus continua agindo.",
        "Esta palavra renova a esperança: o que Deus começou na vida {do_da} {nome}, Ele vai completar.",
        "Deus é fiel ontem, hoje e sempre, e esta promessa vale também para {o_a} {nome}.",
    ],
    "mansidao_perdao": [
        "Esta palavra mostra que a mansidão é força sob controle, e que ela traz paz para {o_a} {nome}.",
        "O texto lembra que Deus perdoa com generosidade e ensina {o_a} {nome} a fazer o mesmo.",
        "Aqui, o perdão aparece como libertação: solta quem foi {ferido|ferida} das correntes da mágoa.",
        "A passagem convida {o_a} {nome} a responder com calma, mesmo quando o coração se agita.",
        "Esta palavra ensina que o amor cobre ofensas e abre caminho para a reconciliação.",
        "Deus é paciente com {o_a} {nome}, e esta palavra convida a ter paciência também com os outros.",
    ],
    "presenca_cuidado": [
        "Esta palavra garante {ao_a} {nome} que Deus está presente em cada momento, até nos mais silenciosos.",
        "O texto mostra um Deus que conhece {o_a} {nome} pelo nome e cuida de cada detalhe.",
        "Aqui, o recado é de companhia: {o_a} {nome} nunca caminha {sozinho|sozinha}.",
        "A passagem lembra {ao_a} {nome} que é {amado|amada} por Deus, sem condições.",
        "Esta palavra é como uma mão no ombro: Deus está ali, com {o_a} {nome}.",
        "Deus se importa com o que {o_a} {nome} sente, e esta palavra é prova desse cuidado.",
    ],
    "confianca_provisao": [
        "Esta palavra convida {o_a} {nome} a confiar que Deus vai prover o necessário.",
        "O texto lembra que Deus cuida até das aves do céu; quanto mais {do_da} {nome}.",
        "Aqui, confiar é descansar: {o_a} {nome} pode entregar o que não controla.",
        "A passagem mostra que Deus conhece as necessidades {do_da} {nome} antes mesmo de {ele_ela} pedir.",
        "Esta palavra encoraja {o_a} {nome} a dar o próximo passo, confiando na fidelidade de Deus.",
        "Deus sustenta quem confia nEle, e esta palavra é um convite a essa confiança.",
    ],
    "sabedoria_direcao": [
        "Esta palavra lembra {ao_a} {nome} que Deus guia quem pede direção com sinceridade.",
        "O texto mostra que a sabedoria de Deus ilumina as escolhas {do_da} {nome}.",
        "Aqui, Deus aparece como um guia paciente que mostra o caminho passo a passo.",
        "A passagem convida {o_a} {nome} a ouvir a voz de Deus antes de decidir.",
        "Esta palavra encoraja {o_a} {nome} a buscar conselho e a confiar na direção do alto.",
        "Mesmo sem enxergar tudo, {o_a} {nome} pode confiar: Deus orienta cada passo.",
    ],
}


def limpar(t: str) -> str:
    # pares com as duas formas iguais ("{feliz|feliz}") viram texto simples
    return re.sub(r"\{([^{}|]+)\|\1\}", r"\1", t)


def juntar(destino: list, novos: list) -> int:
    antes = len(destino)
    for t in map(limpar, novos):
        if t not in destino:
            destino.append(t)
    return len(destino) - antes


def main():
    m = json.load(open(ARQ, encoding="utf-8"))
    total = 0
    for grupo, fonte in (("aberturas", ABERTURAS), ("leitura", LEITURA), ("fechamentos", FECHAMENTOS),
                         ("explicacoes_tema", EXPLICACOES_TEMA)):
        for chave, textos in fonte.items():
            total += juntar(m[grupo].setdefault(chave, []), textos)

    acolhida = m.get("acolhida_sentimento") or m.pop("por_sentimento", {})
    m.pop("por_sentimento", None)
    conselho = m.setdefault("conselho_sentimento", {})
    bencao = m.setdefault("bencao_sentimento", {})
    for s, blocos in ms.POR_SENTIMENTO.items():
        total += juntar(acolhida.setdefault(s, []), blocos["acolhida"])
        total += juntar(conselho.setdefault(s, []), blocos["conselho"])
        total += juntar(bencao.setdefault(s, []), blocos["bencao"])
    m["acolhida_sentimento"] = acolhida

    m["notas"] = [n for n in m.get("notas", []) if not n.startswith("Montagem:")] + [
        "Montagem: abertura (perfil) | leitura (perfil) + acolhida do 1o sentimento | explicacao do versiculo | "
        "conselho do 2o ou 3o sentimento | fechamento (perfil) ou bencao do 1o sentimento."
    ]
    json.dump(m, open(ARQ, "w", encoding="utf-8"), ensure_ascii=False, indent=2)

    def contar(o):
        return sum(len(v) for v in o.values())
    print(f"Textos novos: {total}")
    for g in ("aberturas", "leitura", "fechamentos", "explicacoes_tema", "acolhida_sentimento",
              "conselho_sentimento", "bencao_sentimento"):
        print(f"  {g}: {contar(m[g])}")
    print("  TOTAL:", sum(contar(m[g]) for g in ("aberturas", "leitura", "fechamentos", "explicacoes_tema",
                                               "acolhida_sentimento", "conselho_sentimento", "bencao_sentimento")))


if __name__ == "__main__":
    main()
