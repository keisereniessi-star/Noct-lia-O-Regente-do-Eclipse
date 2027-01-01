"""Original sound effects, synthesised from scratch and encoded as Ogg Vorbis."""
import os, subprocess, tempfile, wave
import numpy as np
from lib import path, wj, LANG_PT, LANG_EN

SR = 44100
rng = np.random.default_rng(1234)

def t(dur):
    return np.linspace(0, dur, int(SR * dur), endpoint=False)

def env(n, attack=0.01, release=0.15, power=1.0):
    e = np.ones(n)
    a, r = max(1, int(SR * attack)), max(1, int(SR * release))
    a, r = min(a, n), min(r, n)
    e[:a] = np.linspace(0, 1, a)
    e[-r:] *= np.linspace(1, 0, r) ** power
    return e

def sweep(dur, f0, f1, shape='sine', vib=0.0, vib_rate=6.0):
    x = t(dur)
    f = np.geomspace(max(f0, 1), max(f1, 1), len(x)) * (1 + vib * np.sin(2 * np.pi * vib_rate * x))
    ph = 2 * np.pi * np.cumsum(f) / SR
    if shape == 'sine':
        return np.sin(ph)
    if shape == 'saw':
        return sum(np.sin(k * ph) / k for k in range(1, 14)) * 0.6
    if shape == 'square':
        return sum(np.sin(k * ph) / k for k in range(1, 16, 2)) * 0.8
    if shape == 'bell':
        return (np.sin(ph) + 0.5 * np.sin(2.76 * ph) + 0.25 * np.sin(5.4 * ph)) / 1.6
    raise ValueError(shape)

def noise(dur):
    return rng.uniform(-1, 1, int(SR * dur))

def band(sig, lo, hi):
    spec = np.fft.rfft(sig)
    f = np.fft.rfftfreq(len(sig), 1 / SR)
    mask = 1 / (1 + (lo / np.maximum(f, 1)) ** 6) / (1 + (f / hi) ** 6)
    out = np.fft.irfft(spec * mask, len(sig))
    peak = np.max(np.abs(out)) or 1
    return out / peak

def mix(*layers):
    """layers: (start_seconds, signal, gain)"""
    n = max(int(s * SR) + len(sig) for s, sig, g in layers)
    out = np.zeros(n)
    for s, sig, g in layers:
        i = int(s * SR)
        out[i:i + len(sig)] += sig * g
    return out

def reverb(sig, size=0.6, wet=0.35):
    n = int(SR * size)
    ir = rng.uniform(-1, 1, n) * np.exp(-np.linspace(0, 6, n))
    m = len(sig) + n
    size_fft = 1 << int(np.ceil(np.log2(m)))
    tail = np.fft.irfft(np.fft.rfft(sig, size_fft) * np.fft.rfft(ir, size_fft), size_fft)[:m]
    tail /= (np.max(np.abs(tail)) or 1)
    dry = np.concatenate([sig, np.zeros(n)])
    return dry * (1 - wet) + tail * wet

def tone(dur, f0, f1, shape='sine', attack=0.01, release=None, vib=0.0, vib_rate=6.0):
    s = sweep(dur, f0, f1, shape, vib, vib_rate)
    return s * env(len(s), attack, release or dur * 0.6)

def hiss(dur, lo, hi, attack=0.02, release=None):
    s = band(noise(dur), lo, hi)
    return s * env(len(s), attack, release or dur * 0.6)

def clicks(count, spacing, lo, hi, jitter=0.4):
    layers = []
    at = 0.0
    for _ in range(count):
        layers.append((at, hiss(0.025, lo * rng.uniform(0.8, 1.2), hi, 0.001, 0.02), rng.uniform(0.6, 1.0)))
        at += spacing * rng.uniform(1 - jitter, 1 + jitter)
    return mix(*layers)

def bubbles(dur, base, count):
    layers = [(0.0, hiss(dur, 80, 500), 0.35)]
    for _ in range(count):
        f = base * rng.uniform(0.7, 2.2)
        layers.append((rng.uniform(0, dur * 0.8), tone(0.07, f, f * 1.9, 'sine', 0.005, 0.04), rng.uniform(0.4, 0.9)))
    return mix(*layers)

# ------------------------------------------------------------ voices
def stag(kind, v):
    base = 520 * (1 + 0.08 * v)
    if kind == 'ambient':
        return reverb(mix((0, tone(0.5, base, base * 1.26, 'bell'), 0.7), (0.22, tone(0.6, base * 1.5, base * 1.33, 'bell'), 0.5),
                          (0, hiss(0.5, 900, 2500), 0.12)), 0.9, 0.4)
    if kind == 'hurt':
        return reverb(mix((0, tone(0.22, base * 1.9, base * 0.9, 'bell'), 0.9), (0, hiss(0.12, 1200, 4000), 0.3)), 0.4, 0.25)
    return reverb(mix((0, tone(1.1, base * 1.3, base * 0.4, 'bell', vib=0.03), 0.8), (0.3, tone(0.9, base * 0.8, base * 0.3, 'bell'), 0.4)), 1.4, 0.45)

def glimmer(kind, v):
    base = 1500 * (1 + 0.1 * v)
    notes = {'ambient': (1, 1.25, 1.5, 2.0), 'hurt': (1.8, 1.1), 'death': (2.0, 1.5, 1.2, 0.9, 0.6)}[kind]
    step = {'ambient': 0.07, 'hurt': 0.04, 'death': 0.12}[kind]
    return reverb(mix(*[(i * step, tone(0.18, base * n, base * n * 1.04, 'sine'), 0.55) for i, n in enumerate(notes)]), 0.8, 0.45)

def myco(kind, v):
    base = 170 * (1 + 0.15 * v)
    if kind == 'ambient':
        return reverb(bubbles(0.8, base * 2, 9), 0.4, 0.2)
    if kind == 'hurt':
        return mix((0, bubbles(0.25, base * 3.5, 6), 1.0), (0, tone(0.2, base * 1.6, base * 0.8, 'square'), 0.35))
    return reverb(mix((0, bubbles(1.2, base * 1.6, 14), 0.8), (0, tone(1.2, base, base * 0.35, 'saw'), 0.4)), 0.7, 0.3)

def golem(kind, v):
    base = 68 * (1 + 0.1 * v)
    if kind == 'ambient':
        return reverb(mix((0, hiss(0.9, 60, 600, 0.15), 0.7), (0, tone(0.9, base, base * 0.9, 'saw', 0.2), 0.5),
                          (0.45, tone(0.3, 1350, 1330, 'bell'), 0.18)), 0.8, 0.3)
    if kind == 'hurt':
        return reverb(mix((0, hiss(0.25, 100, 1800, 0.002), 0.9), (0, tone(0.3, base * 2, base, 'square'), 0.5),
                          (0, tone(0.25, 1900, 1750, 'bell'), 0.3)), 0.5, 0.25)
    return reverb(mix((0, hiss(1.5, 40, 900, 0.02), 0.8), (0, tone(1.5, base * 1.4, base * 0.45, 'saw'), 0.6),
                      (0.4, clicks(12, 0.07, 700, 5000), 0.5)), 1.2, 0.35)

def weaver(kind, v):
    if kind == 'ambient':
        return reverb(mix((0, clicks(9, 0.045 * (1 + 0.2 * v), 1800, 7000), 0.8), (0.35, hiss(0.4, 3000, 9000), 0.3)), 0.4, 0.2)
    if kind == 'hurt':
        return mix((0, hiss(0.25, 2000, 9000, 0.003), 0.8), (0, tone(0.2, 900, 400, 'square'), 0.3))
    return reverb(mix((0, hiss(0.9, 1200, 7000), 0.6), (0.1, clicks(20, 0.04, 1200, 6000), 0.7), (0, tone(0.8, 700, 120, 'saw'), 0.3)), 0.7, 0.3)

def stalker(kind, v):
    base = 300 * (1 + 0.12 * v)
    if kind == 'ambient':
        whisper = hiss(1.4, 700, 2600, 0.4) * (0.6 + 0.4 * np.sin(2 * np.pi * 5.5 * t(1.4)))
        return reverb(mix((0, whisper, 0.7), (0.1, tone(1.2, base, base * 0.97, 'sine', 0.4, vib=0.02), 0.25),
                          (0.1, tone(1.2, base * 1.06, base * 1.02, 'sine', 0.4), 0.2)), 1.5, 0.5)
    if kind == 'hurt':
        return reverb(mix((0, tone(0.3, base * 4, base * 1.5, 'sine', vib=0.08, vib_rate=30), 0.7), (0, hiss(0.2, 1500, 6000), 0.5)), 0.6, 0.3)
    return reverb(mix((0, tone(1.8, base * 3, base * 0.5, 'sine', vib=0.05, vib_rate=9), 0.6), (0, hiss(1.8, 500, 3000, 0.1), 0.5)), 1.8, 0.5)

def herald(kind, v):
    base = 130 * (1 + 0.1 * v)
    def choir(dur, f0, f1):
        return mix(*[(0, tone(dur, f0 * d, f1 * d, 'saw', dur * 0.25, vib=0.008, vib_rate=4.5 + d), 0.3) for d in (1.0, 1.007, 1.5, 2.01)])
    if kind == 'ambient':
        return reverb(band(choir(1.3, base, base * 1.02), 90, 1600), 1.6, 0.5)
    if kind == 'hurt':
        return reverb(mix((0, band(choir(0.35, base * 2.2, base * 1.4), 150, 3000), 0.9), (0, hiss(0.15, 800, 5000), 0.3)), 0.6, 0.3)
    return reverb(mix((0, band(choir(2.2, base * 1.6, base * 0.4), 60, 2200), 0.9), (1.4, tone(0.9, 1200, 2400, 'bell'), 0.25)), 2.0, 0.5)

def regent(kind, v):
    def roar(dur, f0, f1):
        core = tone(dur, f0, f1, 'saw', 0.08, dur * 0.5, vib=0.06, vib_rate=23)
        grit = hiss(dur, 80, 900, 0.1)
        return np.tanh(2.6 * (mix((0, core, 0.9), (0, grit, 0.55), (0, tone(dur, f0 * 1.51, f1 * 1.5, 'saw', 0.1), 0.35))))
    if kind == 'ambient':
        return reverb(band(roar(1.2, 82 + 8 * v, 66), 40, 1800), 1.6, 0.4)
    if kind == 'hurt':
        return reverb(band(roar(0.45, 170, 110), 60, 3000), 0.8, 0.3)
    return reverb(mix((0, band(roar(3.2, 120, 34), 30, 2500), 1.0), (2.0, tone(1.6, 900, 140, 'bell'), 0.3)), 2.6, 0.5)

VOICES = {'lumen_stag': (stag, 'Cervo Lúmen', 'Lumen Stag'), 'glimmerling': (glimmer, 'Cintilante', 'Glimmerling'),
          'mycelid': (myco, 'Micélide', 'Mycelid'), 'geode_golem': (golem, 'Golem de Geodo', 'Geode Golem'),
          'abyss_weaver': (weaver, 'Tecelã do Abismo', 'Abyss Weaver'), 'mist_stalker': (stalker, 'Espreitador da Névoa', 'Mist Stalker'),
          'eclipse_herald': (herald, 'Arauto do Eclipse', 'Eclipse Herald'), 'vaelgar': (regent, 'Vaelgar', 'Vaelgar')}
KINDS = {'ambient': ('faz um som', 'makes a sound', 2), 'hurt': ('é ferido', 'hurts', 2), 'death': ('morre', 'dies', 1)}

def effects():
    ring = lambda f, d: tone(d, f, f, 'bell', 0.003, d * 0.9)
    return {
        'vaelgar.slam': (reverb(mix((0, hiss(0.8, 25, 300, 0.002), 1.0), (0, tone(0.7, 110, 28), 1.0), (0.05, clicks(14, 0.035, 300, 2500), 0.4)), 1.2, 0.35), 'Impacto', 'Slam'),
        'vaelgar.beam': (reverb(mix((0, tone(0.9, 200, 1400, 'saw', 0.3, 0.1), 0.5), (0.8, hiss(0.7, 900, 8000, 0.003), 0.8), (0.8, tone(0.7, 1800, 300, 'square'), 0.4)), 0.9, 0.3), 'Raio do eclipse', 'Eclipse beam'),
        'vaelgar.meteor': (reverb(mix((0, hiss(0.7, 200, 2000, 0.5, 0.05), 0.6), (0.68, hiss(0.8, 30, 700, 0.002), 1.0), (0.68, tone(0.6, 90, 30), 0.8)), 1.0, 0.3), 'Meteoro', 'Meteor'),
        'portal.open': (reverb(mix((0, tone(1.6, 110, 440, 'saw', 0.6, 0.6, vib=0.03), 0.4), (0.3, tone(1.4, 330, 990, 'bell'), 0.5), (0, hiss(1.6, 400, 3000, 0.8), 0.25)), 1.6, 0.45), 'Portal se abre', 'Portal opens'),
        'portal.travel': (reverb(mix((0, tone(1.8, 660, 82, 'bell', vib=0.05), 0.6), (0, hiss(1.8, 300, 2500, 0.5), 0.4)), 2.0, 0.5), 'Travessia', 'Crossing'),
        'waystone.activate': (reverb(mix((0, ring(523, 0.7), 0.6), (0.12, ring(659, 0.7), 0.6), (0.24, ring(784, 0.9), 0.6), (0.36, ring(1047, 1.1), 0.5)), 1.2, 0.4), 'Waystone ativada', 'Waystone activated'),
        'waystone.teleport': (reverb(mix((0, tone(0.7, 250, 1500, 'sine', 0.2), 0.6), (0.55, ring(1500, 0.6), 0.5), (0, hiss(0.8, 1000, 6000, 0.4), 0.3)), 1.0, 0.4), 'Teleporte', 'Teleport'),
        'scepter.cast': (reverb(mix((0, tone(1.2, 900, 45, 'saw', 0.01), 0.55), (0, hiss(1.0, 100, 1500, 0.3), 0.4), (0, tone(1.2, 60, 40), 0.7)), 1.5, 0.45), 'Singularidade', 'Singularity'),
        'house.build': (mix((0, clicks(18, 0.07, 150, 1800, 0.6), 0.9), (1.2, reverb(mix((0, ring(784, 0.5), 0.5), (0.1, ring(988, 0.8), 0.5)), 0.8, 0.3), 0.8)), 'Casa construída', 'House built'),
        'compass.ping': (reverb(mix((0, ring(1319, 0.25), 0.6), (0.09, ring(1760, 0.45), 0.5)), 0.5, 0.3), 'Bússola', 'Compass'),
        'corpse.recover': (reverb(mix((0, ring(392, 0.6), 0.6), (0.1, ring(587, 0.8), 0.5), (0, hiss(0.4, 500, 2000, 0.05), 0.25)), 0.9, 0.35), 'Pertences recuperados', 'Belongings recovered'),
        'altar.call': (reverb(mix((0, tone(3.0, 55, 55, 'saw', 0.8, 1.2, vib=0.01), 0.5), (0.4, ring(220, 2.2), 0.6), (1.4, ring(208, 2.0), 0.6), (0, hiss(3.0, 100, 700, 2.0), 0.35)), 2.2, 0.45), 'O eclipse desperta', 'The eclipse awakens'),
    }

def write_ogg(name, sig):
    sig = sig / (np.max(np.abs(sig)) or 1) * 0.89
    target = path('assets/noctelia/sounds/%s.ogg' % name)
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(tmp, 'a.wav')
        with wave.open(wav, 'wb') as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(SR)
            w.writeframes((sig * 32767).astype('<i2').tobytes())
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', wav, '-c:a', 'libvorbis', '-q:a', '3', target], check=True)

def build():
    table = {}
    for mob, (voice, pt, en) in VOICES.items():
        for kind, (vpt, ven, variants) in KINDS.items():
            files = []
            for v in range(variants):
                name = 'mob/%s_%s%d' % (mob, kind, v + 1)
                write_ogg(name, voice(kind, v))
                files.append('noctelia:' + name)
            sub = 'noctelia.subtitle.%s.%s' % (mob, kind)
            LANG_PT[sub] = '%s %s' % (pt, vpt)
            LANG_EN[sub] = '%s %s' % (en, ven)
            table['mob.%s.%s' % (mob, kind)] = {'subtitle': sub, 'sounds': files}
    for event, (sig, pt, en) in effects().items():
        name = 'fx/' + event.replace('.', '_')
        write_ogg(name, sig)
        sub = 'noctelia.subtitle.' + event
        LANG_PT[sub] = pt
        LANG_EN[sub] = en
        table[event] = {'subtitle': sub, 'sounds': ['noctelia:' + name]}
    wj('assets/noctelia/sounds.json', table)
    return sorted(table)
