"""Genera los efectos de sonido (WAV) y la música chiptune (OGG) del juego.
Todo es sintetizado aquí: composiciones originales, sin muestras externas."""
import os, sys, subprocess, random
import numpy as np
from scipy.io import wavfile

SR = 22050
OUT = sys.argv[1]
os.makedirs(os.path.join(OUT, 'sonidos'), exist_ok=True)
os.makedirs(os.path.join(OUT, 'musica'), exist_ok=True)

def t(d): return np.arange(int(SR * d)) / SR

def env(n, a=0.005, d=0.05, s=0.6, r=0.05, total=None):
    n = int(n)
    e = np.ones(n) * s
    A = max(1, int(a * SR)); D = max(1, int(d * SR)); R = max(1, int(r * SR))
    A = min(A, n); e[:A] = np.linspace(0, 1, A)
    if A + D < n: e[A:A + D] = np.linspace(1, s, D)
    if R < n: e[-R:] *= np.linspace(1, 0, R)
    return e

def osc(kind, freq, n, duty=0.5):
    """freq puede ser escalar o arreglo (barridos)."""
    f = np.broadcast_to(np.asarray(freq, dtype=float), (n,))
    ph = np.cumsum(f) / SR
    ph = ph - np.floor(ph)
    if kind == 'sq': return np.where(ph < duty, 1.0, -1.0)
    if kind == 'tri': return 4 * np.abs(ph - 0.5) - 1
    if kind == 'saw': return 2 * ph - 1
    if kind == 'sin': return np.sin(2 * np.pi * ph)
    raise ValueError(kind)

def noise(n, color=1.0, seed=0):
    r = np.random.default_rng(seed).uniform(-1, 1, n)
    if color < 1.0:   # filtro paso bajo simple
        y = np.zeros(n); a = color
        for i in range(1, n): y[i] = y[i - 1] + a * (r[i] - y[i - 1])
        return y / (np.max(np.abs(y)) + 1e-9)
    return r

def lowpass(x, a):
    y = np.zeros_like(x)
    for i in range(1, len(x)): y[i] = y[i - 1] + a * (x[i] - y[i - 1])
    return y

def save_wav(name, x, vol=0.8):
    x = np.asarray(x, dtype=float)
    x = x / (np.max(np.abs(x)) + 1e-9) * vol
    wavfile.write(os.path.join(OUT, 'sonidos', name + '.wav'), SR, (x * 32767).astype(np.int16))

def sweep(f0, f1, n, curve=1.0):
    k = np.linspace(0, 1, n) ** curve
    return f0 * (f1 / f0) ** k

# ------------------------------------------------------------------ SFX
def sfx():
    n = int(0.18 * SR); save_wav('salto', osc('sq', sweep(260, 620, n, 0.6), n, 0.25) * env(n, 0.002, 0.05, 0.5, 0.08), 0.5)
    n = int(0.16 * SR); save_wav('doble_salto', osc('sq', sweep(500, 1100, n, 0.5), n, 0.125) * env(n, 0.002, 0.04, 0.5, 0.06), 0.45)
    # espadazo: ruido filtrado con barrido
    n = int(0.17 * SR); x = noise(n, 1.0, 1) * np.linspace(0.2, 1, n) ** 2
    x = lowpass(x, 0.35) * env(n, 0.005, 0.03, 0.8, 0.08); save_wav('espadazo', x, 0.6)
    n = int(0.35 * SR); x = osc('saw', sweep(900, 300, n), n) * 0.5 + noise(n, 0.3, 2) * 0.5
    save_wav('onda', lowpass(x, 0.25) * env(n, 0.005, 0.1, 0.6, 0.2), 0.55)
    n = int(0.22 * SR); f = sweep(1200, 500, n) * (1 + 0.04 * np.sin(2 * np.pi * 40 * t(0.22)[:n]))
    save_wav('bola_magica', (osc('sin', f, n) + 0.3 * osc('sq', f * 2, n, 0.25)) * env(n, 0.003, 0.05, 0.6, 0.12), 0.5)
    n = int(0.7 * SR); x = noise(n, 0.12, 3) * env(n, 0.002, 0.15, 0.4, 0.4) + osc('sin', sweep(140, 40, n), n) * env(n, 0.002, 0.3, 0.2, 0.3)
    save_wav('explosion', x, 0.8)
    n = int(0.12 * SR); x = noise(n, 0.6, 4) * env(n, 0.001, 0.02, 0.3, 0.08) + osc('tri', sweep(1400, 700, n), n) * 0.4 * env(n, 0.001, 0.05, 0.2, 0.05)
    save_wav('flecha', x, 0.45)
    n = int(0.3 * SR); f = sweep(300, 1800, n, 1.4)
    save_wav('teletransporte', (osc('sin', f, n) + 0.5 * osc('sin', f * 1.5, n)) * env(n, 0.005, 0.1, 0.6, 0.15), 0.45)
    n = int(0.18 * SR); save_wav('dash', lowpass(noise(n, 1.0, 5), 0.5) * env(n, 0.003, 0.05, 0.4, 0.1), 0.5)
    n = int(0.45 * SR); f = 660 * np.ones(n); f[n // 3:] = 880; f[2 * n // 3:] = 1320
    save_wav('escudo', (osc('sq', f, n, 0.5) * 0.5 + osc('sin', f * 2, n) * 0.5) * env(n, 0.003, 0.05, 0.5, 0.15), 0.4)
    n = int(0.1 * SR); x = osc('sq', sweep(400, 120, n), n, 0.5) * 0.6 + noise(n, 0.7, 6) * 0.6
    save_wav('golpe', x * env(n, 0.001, 0.03, 0.4, 0.05), 0.6)
    n = int(0.45 * SR); x = osc('sq', sweep(600, 70, n, 0.7), n, 0.5) * 0.6 + noise(n, 0.25, 7) * 0.5
    save_wav('enemigo_muere', x * env(n, 0.002, 0.1, 0.5, 0.25), 0.6)
    n = int(0.4 * SR); f = sweep(500, 160, n); f = f * (1 + 0.08 * np.sign(np.sin(2 * np.pi * 25 * t(0.4)[:n])))
    save_wav('herido', osc('sq', f, n, 0.5) * env(n, 0.002, 0.1, 0.6, 0.2), 0.55)
    n = int(0.2 * SR); save_wav('bloqueo', (osc('sq', 1500, n, 0.5) * 0.4 + osc('sin', 2250, n) * 0.6) * env(n, 0.001, 0.05, 0.3, 0.12), 0.45)
    # recoger ítem: arpegio ascendente
    notas = [523, 659, 784, 1047]; parts = []
    for fq in notas:
        m = int(0.06 * SR); parts.append(osc('sq', fq, m, 0.25) * env(m, 0.002, 0.02, 0.7, 0.02))
    save_wav('item', np.concatenate(parts), 0.45)
    n = int(0.25 * SR); x = lowpass(noise(n, 1.0, 8), 0.2) * np.linspace(0.3, 1, n)
    save_wav('enemigo_ataque', x * env(n, 0.05, 0.05, 0.8, 0.08), 0.45)
    n = int(0.3 * SR); f = sweep(300, 900, n, 0.5)
    save_wav('enemigo_disparo', (osc('sin', f, n) + 0.4 * osc('tri', f * 0.5, n)) * env(n, 0.005, 0.1, 0.5, 0.15), 0.4)
    n = int(1.4 * SR); base = sweep(110, 60, n)
    x = osc('saw', base, n) * 0.5 + osc('sq', base * 1.01, n, 0.3) * 0.4 + noise(n, 0.15, 9) * 0.6
    x *= 1 + 0.4 * np.sin(2 * np.pi * 9 * t(1.4)[:n])
    save_wav('jefe_rugido', lowpass(x, 0.3) * env(n, 0.08, 0.3, 0.7, 0.5), 0.8)
    n = int(0.6 * SR); x = osc('sin', sweep(90, 30, n), n) * env(n, 0.001, 0.2, 0.3, 0.3) + noise(n, 0.08, 10) * env(n, 0.001, 0.1, 0.2, 0.3)
    save_wav('impacto', x, 0.9)
    n = int(0.5 * SR); x = lowpass(noise(n, 1.0, 11), 0.15) * np.linspace(0.2, 1, n) + osc('saw', sweep(80, 160, n), n) * 0.3
    save_wav('embestida', x * env(n, 0.05, 0.1, 0.8, 0.1), 0.6)
    n = int(0.5 * SR); f = sweep(200, 1400, n, 0.7)
    save_wav('carga_magica', (osc('sin', f, n) * 0.6 + osc('sq', f * 0.5, n, 0.125) * 0.3) * env(n, 0.1, 0.1, 0.8, 0.05), 0.35)
    n = int(0.5 * SR); x = noise(n, 0.2, 12) * env(n, 0.001, 0.12, 0.3, 0.3) + osc('sin', sweep(120, 40, n), n) * env(n, 0.001, 0.2, 0.2, 0.2)
    save_wav('meteoro', x, 0.7)
    n = int(0.6 * SR); f = sweep(200, 900, n, 0.8)
    x = osc('tri', f, n) * 0.5 + lowpass(noise(n, 1.0, 13), 0.3) * 0.5
    save_wav('portal', x * env(n, 0.1, 0.1, 0.8, 0.25), 0.45)
    n = int(0.05 * SR); save_wav('menu_mover', osc('sq', 880, n, 0.25) * env(n, 0.001, 0.02, 0.5, 0.02), 0.3)
    parts = []
    for fq in (660, 990):
        m = int(0.07 * SR); parts.append(osc('sq', fq, m, 0.25) * env(m, 0.001, 0.02, 0.7, 0.03))
    save_wav('menu_aceptar', np.concatenate(parts), 0.35)
    # Jingles
    def melodia(notas, dur, onda='sq', duty=0.25):
        out = []
        for fq, d in notas:
            m = int(d * dur * SR)
            out.append(np.zeros(m) if fq == 0 else osc(onda, fq, m, duty) * env(m, 0.003, 0.05, 0.6, 0.04))
        return np.concatenate(out)
    C5, E5, G5, C6, D5, F5, A5, B4 = 523, 659, 784, 1047, 587, 698, 880, 494
    lead = melodia([(G5, 1), (G5, 1), (G5, 1), (C6, 3), (A5, 1), (B4 * 2, 1), (C6, 6)], 0.11)
    bass = melodia([(131, 3), (131, 3), (175, 2), (196, 2), (262, 6)], 0.11, 'tri')
    m = max(len(lead), len(bass)); v = np.zeros(m); v[:len(lead)] += lead; v[:len(bass)] += bass * 0.8
    save_wav('victoria', v, 0.55)
    lead = melodia([(392, 2), (370, 2), (349, 2), (330, 6)], 0.16, 'sq', 0.5)
    bass = melodia([(98, 4), (92, 4), (82, 6)], 0.16, 'tri')
    m = max(len(lead), len(bass)); v = np.zeros(m); v[:len(lead)] += lead; v[:len(bass)] += bass
    save_wav('game_over', v, 0.5)

# ------------------------------------------------------------------ Música
def midi(n): return 440.0 * 2 ** ((n - 69) / 12)

def nota(onda, n_midi, dur, duty=0.25, vol=1.0, vib=0.0, a=0.005, r=0.04, s=0.7):
    m = int(dur * SR)
    if n_midi is None: return np.zeros(m)
    f = midi(n_midi) * np.ones(m)
    if vib: f = f * (1 + vib * np.sin(2 * np.pi * 5.5 * np.arange(m) / SR) * np.linspace(0, 1, m))
    return osc(onda, f, m, duty) * env(m, a, 0.05, s, min(r, dur * 0.4)) * vol

def bateria(tipo, dur):
    m = int(dur * SR)
    if tipo == 'k':
        x = osc('sin', sweep(150, 45, m, 0.5), m) * env(m, 0.001, 0.08, 0.0, 0.02)
    elif tipo == 's':
        x = noise(m, 0.6, random.randint(0, 999)) * env(m, 0.001, 0.08, 0.0, 0.02) * 0.6 + osc('tri', 190, m) * env(m, 0.001, 0.05, 0, 0.01) * 0.4
    else:
        x = noise(m, 1.0, random.randint(0, 999)) * env(m, 0.001, 0.025, 0.0, 0.01) * 0.25
    return x

def mezclar(pistas, largo):
    v = np.zeros(largo)
    for p, g in pistas:
        v[:min(largo, len(p))] += p[:largo] * g
    return v

def cancion(nombre, bpm, tonica, escala, progresion, compases_seccion, semilla, estilo):
    """progresion: lista de grados (0..6) por compás; escala: intervalos."""
    random.seed(semilla)
    negra = 60.0 / bpm
    semi = negra / 4
    def grado(g, octava=0):
        o, i = divmod(g, len(escala))
        return tonica + escala[i] + 12 * (o + octava)
    def acorde(g): return [grado(g), grado(g + 2), grado(g + 4)]

    secciones = []
    for sec in range(2):          # A y B
        prog = progresion[sec]
        lead, bajo, arp, bat = [], [], [], []
        # Motivo rítmico del lead (en semicorcheas), se repite con variaciones
        motivos = [[4, 2, 2, 4, 4], [2, 2, 2, 2, 4, 4], [6, 2, 4, 4], [4, 4, 2, 2, 2, 2], [8, 4, 4]]
        mot = random.choice(motivos) if sec == 0 else random.choice(motivos)
        pos_melodia = 4 + sec * 2
        for c, g in enumerate(prog * (compases_seccion // len(prog))):
            ac = acorde(g)
            # Bajo
            patron_bajo = estilo['bajo']
            for paso, (desp, dur) in enumerate(patron_bajo):
                n = ac[0] - 24 + (12 if desp == 'o' else 7 if desp == 'q' else 0)
                bajo.append(nota('tri', n, dur * semi, vol=1.0, r=0.02, s=0.9))
            # Arpegio
            for i in range(16):
                n = ac[i % 3] + (12 if (i // 3) % 2 else 0)
                if estilo['arp']:
                    arp.append(nota('sq', n, semi, duty=0.125, vol=0.6, r=0.02, s=0.4))
                else:
                    arp.append(np.zeros(int(semi * SR)))
            # Lead
            ritmo = mot if c % 4 != 3 else [8, 8]
            for j, d in enumerate(ritmo):
                if c % 2 == 1 and j == 0 and random.random() < 0.3:
                    lead.append(nota('sq', None, d * semi)); continue
                objetivo = random.choice([0, 2, 4]) if j == 0 else None
                if objetivo is not None:
                    destino = g + objetivo
                    pos_melodia += max(-2, min(2, destino - pos_melodia))
                else:
                    pos_melodia += random.choice([-1, 1, 1, -2, 2, 0])
                pos_melodia = max(2, min(11, pos_melodia))
                lead.append(nota('sq', grado(pos_melodia, 1), d * semi, duty=estilo['duty'], vol=0.9, vib=0.006 if d >= 4 else 0, r=0.05))
            # Batería
            for i in range(16):
                tipo = estilo['bateria'][i % len(estilo['bateria'])]
                bat.append(bateria(tipo, semi) if tipo != '.' else np.zeros(int(semi * SR)))
        largo = int(compases_seccion * 16 * semi * SR)
        pist = [(np.concatenate(lead), estilo['g_lead']), (np.concatenate(bajo), 0.9),
                (np.concatenate(arp), estilo['g_arp']), (np.concatenate(bat), estilo['g_bat'])]
        secciones.append(mezclar(pist, largo))
    v = np.concatenate([secciones[0], secciones[1], secciones[0], secciones[1]])
    # Eco suave para dar profundidad
    d = int(semi * 3 * SR)
    eco = np.zeros_like(v); eco[d:] = v[:-d] * 0.22
    v = v + eco
    v = v / np.max(np.abs(v)) * 0.6
    tmp = os.path.join(OUT, 'musica', nombre + '.wav')
    wavfile.write(tmp, SR, (v * 32767).astype(np.int16))
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', tmp, '-c:a', 'libvorbis', '-q:a', '3',
                    os.path.join(OUT, 'musica', nombre + '.ogg')], check=True)
    os.remove(tmp)
    print(nombre, round(len(v) / SR, 1), 's')

MAYOR = [0, 2, 4, 5, 7, 9, 11]
MENOR = [0, 2, 3, 5, 7, 8, 10]
FRIGIO_DOM = [0, 1, 4, 5, 7, 8, 10]
ARMONICA = [0, 2, 3, 5, 7, 8, 11]

if __name__ == '__main__':
    sfx()
    suave = {'bajo': [('r', 4), ('q', 4), ('o', 4), ('q', 4)], 'arp': True, 'duty': 0.25,
             'bateria': 'k.h.h.h.s.h.h.h.', 'g_lead': 0.35, 'g_arp': 0.12, 'g_bat': 0.4}
    aventura = {'bajo': [('r', 2), ('r', 2), ('o', 2), ('r', 2), ('q', 2), ('r', 2), ('o', 2), ('q', 2)], 'arp': True,
                'duty': 0.25, 'bateria': 'k.h.s.h.k.k.s.h.', 'g_lead': 0.35, 'g_arp': 0.1, 'g_bat': 0.5}
    exotico = {'bajo': [('r', 3), ('r', 3), ('q', 2), ('r', 3), ('o', 3), ('q', 2)], 'arp': False, 'duty': 0.5,
               'bateria': 'k..hs..hk.k.s.hh', 'g_lead': 0.3, 'g_arp': 0.1, 'g_bat': 0.5}
    misterio = {'bajo': [('r', 8), ('q', 8)], 'arp': True, 'duty': 0.125,
                'bateria': 'k.......s.......', 'g_lead': 0.3, 'g_arp': 0.16, 'g_bat': 0.35}
    batalla = {'bajo': [('r', 1), ('r', 1), ('o', 1), ('r', 1)] * 4, 'arp': True, 'duty': 0.25,
               'bateria': 'k.hhs.hkk.hhs.hh', 'g_lead': 0.38, 'g_arp': 0.1, 'g_bat': 0.55}

    cancion('menu', 92, 60, MAYOR, [[0, 5, 3, 4], [3, 4, 0, 5]], 8, 7, suave)
    cancion('bosque', 128, 67, MAYOR, [[0, 4, 5, 3], [3, 0, 4, 4]], 8, 11, aventura)
    cancion('desierto', 112, 64, FRIGIO_DOM, [[0, 1, 0, 6], [5, 6, 0, 0]], 8, 23, exotico)
    cancion('noche', 96, 62, MENOR, [[0, 5, 3, 4], [0, 3, 6, 4]], 8, 5, misterio)
    cancion('jefe', 160, 57, ARMONICA, [[0, 0, 5, 4], [3, 4, 0, 4]], 8, 99, batalla)
