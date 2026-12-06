# -*- coding: utf-8 -*-
"""Compoe a musica de fundo do app: um tapete sonoro calmo, feito so de senoides, que repete sem emenda.

Composicao original deste projeto (sem samples nem trechos de terceiros), sob a mesma licenca do app.
Uso (precisa de numpy e do ffmpeg no PATH):
    python scripts/gerar_musica_fundo.py
Grava app/src/main/res/raw/musica_fundo.ogg (mono, Vorbis).
"""
import os
import subprocess
import tempfile
import wave

import numpy as np

TAXA = 32000
ACORDE_S = 8.0  # cada acorde dura 8 s
# progressao em re maior, bem lenta: D - Bm - G - A - D - F#m - G - A (64 s)
ACORDES = [
    ["D3", "A3", "D4", "F#4"],
    ["B2", "F#3", "B3", "D4"],
    ["G2", "D3", "B3", "D4"],
    ["A2", "E3", "A3", "C#4"],
    ["D3", "A3", "D4", "F#4"],
    ["F#2", "C#3", "A3", "C#4"],
    ["G2", "D3", "B3", "D4"],
    ["A2", "E3", "A3", "E4"],
]
# notas soltas de "sino" por acorde (bem espacadas)
SINOS = [
    ["A5", "F#5"], ["F#5", "D5"], ["B5", "G5"], ["C#6", "A5"],
    ["D6", "A5"], ["C#6", "F#5"], ["B5", "D6"], ["E6", "C#6"],
]
NOMES = {"C": 0, "C#": 1, "D": 2, "D#": 3, "E": 4, "F": 5, "F#": 6, "G": 7, "G#": 8, "A": 9, "A#": 10, "B": 11}


def freq(nota):
    nome, oitava = nota[:-1], int(nota[-1])
    midi = 12 * (oitava + 1) + NOMES[nome]
    return 440.0 * 2 ** ((midi - 69) / 12)


def envelope(n, ataque, soltura):
    env = np.ones(n)
    a, r = int(ataque * TAXA), int(soltura * TAXA)
    env[:a] = np.sin(np.linspace(0, np.pi / 2, a)) ** 2
    env[-r:] *= np.cos(np.linspace(0, np.pi / 2, r)) ** 2
    return env


def pad(f, dur):
    t = np.arange(int(dur * TAXA)) / TAXA
    som = np.zeros_like(t)
    for desafino in (-0.12, 0.0, 0.11):  # leve coro
        ff = f * 2 ** (desafino / 12)
        for h, ganho in ((1, 1.0), (2, 0.28), (3, 0.08)):
            som += ganho * np.sin(2 * np.pi * ff * h * t + np.random.rand() * 6.28)
    tremulo = 1 + 0.06 * np.sin(2 * np.pi * 0.17 * t + np.random.rand() * 6.28)
    return som * tremulo


def sino(f, dur=5.0):
    t = np.arange(int(dur * TAXA)) / TAXA
    som = np.sin(2 * np.pi * f * t) + 0.25 * np.sin(2 * np.pi * f * 2.01 * t)
    return som * np.exp(-t * 1.1) * envelope(len(t), 0.02, 0.5)


def passa_baixa(x, corte):
    a = np.exp(-2 * np.pi * corte / TAXA)
    y = np.empty_like(x)
    acc = 0.0
    for i, v in enumerate(x):  # filtro de um polo (simples e suave)
        acc = (1 - a) * v + a * acc
        y[i] = acc
    return y


def reverb(x):
    saida = x.copy()
    for atraso, ganho in ((0.0297, 0.72), (0.0371, 0.70), (0.0411, 0.68), (0.0437, 0.66)):
        d = int(atraso * TAXA)
        y = x.copy()
        for i in range(d, len(y), d):  # pente realimentado, em blocos
            y[i:i + d] += ganho * y[i - d:i][: len(y[i:i + d])]
        saida += 0.18 * y
    return saida


def main():
    np.random.seed(2026)
    total = ACORDE_S * len(ACORDES)
    cauda = 6.0
    musica = np.zeros(int((total + cauda) * TAXA))
    for i, (acorde, sinos) in enumerate(zip(ACORDES, SINOS)):
        inicio = int(i * ACORDE_S * TAXA)
        dur = ACORDE_S + 3.0  # sobrepoe 3 s com o proximo acorde
        for k, nota in enumerate(acorde):
            som = pad(freq(nota), dur) * envelope(int(dur * TAXA), 2.5, 3.5) * (0.9 if k == 0 else 0.55)
            musica[inicio:inicio + len(som)] += som
        for j, nota in enumerate(sinos):
            pos = inicio + int((1.5 + j * 3.7) * TAXA)
            s = sino(freq(nota)) * 0.22
            musica[pos:pos + len(s)] += s
    # repete sem emenda: a cauda volta para o comeco
    n_total = int(total * TAXA)
    musica[: len(musica) - n_total] += musica[n_total:]
    musica = musica[:n_total]
    musica = passa_baixa(musica, 1800.0)
    musica = reverb(np.concatenate([musica, musica]))[n_total:]  # reverb ja "aquecida" pela volta anterior
    musica /= np.max(np.abs(musica)) / 0.7

    destino = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "raw", "musica_fundo.ogg")
    os.makedirs(os.path.dirname(destino), exist_ok=True)
    with tempfile.TemporaryDirectory() as pasta:
        wav = os.path.join(pasta, "m.wav")
        with wave.open(wav, "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(TAXA)
            w.writeframes((musica * 32767).astype(np.int16).tobytes())
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-c:a", "libvorbis", "-q:a", "2", destino], check=True)
    print("ok:", os.path.abspath(destino), os.path.getsize(destino) // 1024, "KB")


if __name__ == "__main__":
    main()
