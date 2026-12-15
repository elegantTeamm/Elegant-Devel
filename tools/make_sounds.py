"""
뽑아라! 체스왕 효과음 생성기

외부 음원 없이 파형을 직접 합성해서 sounds/*.wav 를 만든다. (저작권 걱정 없음)
규격: WAV, PCM 16bit, 44100Hz, 모노 (Java javax.sound.sampled 에서 바로 재생 가능)

사용법 (프로젝트 루트에서):
    python3 tools/make_sounds.py

소리를 바꾸고 싶으면 아래 각 함수의 음 높이(Hz), 길이(초), 음량 숫자를 고친 뒤 다시 실행하면 된다.
필요 패키지: numpy
"""
import os
import wave

import numpy as np

SR = 44100
OUT_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "sounds")
rng = np.random.default_rng(7)  # 매번 같은 소리가 나오도록 고정


# ───────────────────────── 기본 재료 ─────────────────────────

def note(name):
    """'C5', 'F#4' 같은 음 이름을 주파수(Hz)로."""
    names = {"C": 0, "C#": 1, "D": 2, "D#": 3, "E": 4, "F": 5, "F#": 6,
             "G": 7, "G#": 8, "A": 9, "A#": 10, "B": 11}
    pitch, octave = name[:-1], int(name[-1])
    midi = 12 * (octave + 1) + names[pitch]
    return 440.0 * 2 ** ((midi - 69) / 12)


def tt(dur):
    return np.arange(int(SR * dur)) / SR


def osc(freq, dur, wave_type="sine"):
    """freq 는 숫자 또는 (시작, 끝) 튜플(글라이드)."""
    t = tt(dur)
    if isinstance(freq, tuple):
        f = np.geomspace(freq[0], freq[1], len(t))
    else:
        f = np.full(len(t), float(freq))
    phase = 2 * np.pi * np.cumsum(f) / SR
    if wave_type == "sine":
        return np.sin(phase)
    if wave_type == "tri":
        return 2 / np.pi * np.arcsin(np.sin(phase))
    if wave_type == "square":
        return np.tanh(4 * np.sin(phase))  # 부드러운 사각파
    if wave_type == "saw":
        return 2 * ((phase / (2 * np.pi)) % 1.0) - 1
    raise ValueError(wave_type)


def noise(dur):
    return rng.uniform(-1, 1, int(SR * dur))


def env(sig, attack=0.005, decay=None, release=0.02):
    """attack 후, decay(초)가 있으면 지수 감소, 끝에는 짧은 release."""
    n = len(sig)
    e = np.ones(n)
    a = max(1, int(SR * attack))
    e[:a] = np.linspace(0, 1, a)
    if decay:
        t = np.arange(n - a) / SR
        e[a:] = np.exp(-t / decay)
    r = min(n, max(1, int(SR * release)))
    e[-r:] *= np.linspace(1, 0, r)
    return sig * e


def lowpass(sig, cutoff):
    """1차 저역 통과. cutoff 는 숫자 또는 샘플별 배열."""
    cut = np.broadcast_to(np.asarray(cutoff, dtype=float), sig.shape)
    alpha = 1 - np.exp(-2 * np.pi * cut / SR)
    out = np.empty_like(sig)
    y = 0.0
    for i in range(len(sig)):
        y += alpha[i] * (sig[i] - y)
        out[i] = y
    return out


def highpass(sig, cutoff):
    return sig - lowpass(sig, cutoff)


def bandpass(sig, low, high):
    return lowpass(highpass(sig, low), high)


def bell(freq, dur, decay=0.35):
    """종/실로폰 같은 맑은 소리."""
    partials = [(1.0, 1.0, 1.0), (2.0, 0.45, 0.6), (3.01, 0.2, 0.4), (4.17, 0.12, 0.25)]
    out = np.zeros(int(SR * dur))
    for ratio, amp, dk in partials:
        out += amp * env(osc(freq * ratio, dur), 0.002, decay * dk)
    return out


def knock(freq, dur=0.15, noise_amt=0.6, decay=0.035):
    """나무 말을 판에 내려놓는 '탁' 소리."""
    body = env(osc((freq * 1.4, freq), dur), 0.001, decay)
    body2 = 0.4 * env(osc(freq * 2.3, dur), 0.001, decay * 0.6)
    click = noise_amt * env(bandpass(noise(dur), 800, 4000), 0.0005, 0.006)
    return body + body2 + click


def mix(length, *parts):
    """parts: (시작시간초, 신호, 음량)"""
    out = np.zeros(int(SR * length))
    for start, sig, vol in parts:
        s = int(SR * start)
        e = min(len(out), s + len(sig))
        out[s:e] += vol * sig[: e - s]
    return out


def echo(sig, delay=0.12, feedback=0.35, taps=4):
    d = int(SR * delay)
    out = np.concatenate([sig, np.zeros(d * taps)])
    for k in range(1, taps + 1):
        out[d * k: d * k + len(sig)] += sig * (feedback ** k)
    return out


def finish(sig, peak=0.85):
    """앞쪽 무음 제거 없이(이미 0초부터 시작) 음량 정규화 + 끝 페이드."""
    sig = sig - np.mean(sig)
    m = np.max(np.abs(sig))
    if m > 0:
        sig = sig / m * peak
    f = min(len(sig), int(SR * 0.01))
    sig[-f:] *= np.linspace(1, 0, f)
    return sig


def save(name, sig, peak=0.85):
    sig = finish(sig, peak)
    data = (np.clip(sig, -1, 1) * 32767).astype("<i2")
    path = os.path.join(OUT_DIR, name + ".wav")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(data.tobytes())
    print(f"  {name}.wav  ({len(sig) / SR:.2f}s)")


def arpeggio(notes, step, dur_each, maker=bell, **kw):
    length = step * (len(notes) - 1) + dur_each
    return mix(length, *[(i * step, maker(note(n), dur_each, **kw), 1.0) for i, n in enumerate(notes)])


def sparkle(dur, count, low=2000, high=5000):
    parts = []
    for _ in range(count):
        start = rng.uniform(0, dur * 0.8)
        f = rng.uniform(low, high)
        parts.append((start, env(osc(f, 0.12), 0.001, 0.03), rng.uniform(0.3, 0.7)))
    return mix(dur, *parts)


# ───────────────────────── 1차: 필수 ─────────────────────────

def game_start():
    arp = arpeggio(["G4", "C5", "E5", "G5", "C6"], 0.07, 0.5, decay=0.4)
    chord = sum(env(osc(note(n), 0.6, "tri"), 0.01, 0.3) for n in ["C5", "E5", "G5"])
    return echo(mix(0.95, (0, arp, 1.0), (0.32, chord, 0.35), (0.3, sparkle(0.6, 6), 0.3)), 0.1, 0.25, 3)


def click():
    return mix(0.06, (0, env(osc(1800, 0.05), 0.001, 0.008), 1.0),
               (0, env(highpass(noise(0.01), 3000), 0.0005, 0.002), 0.3))


def select():
    return mix(0.12, (0, env(osc(note("A5"), 0.12), 0.002, 0.03), 1.0),
               (0, env(osc(note("A6"), 0.12), 0.002, 0.015), 0.3))


def move():
    return knock(190, 0.16)


def capture():
    return mix(0.3, (0, knock(140, 0.25, noise_amt=0.9, decay=0.05), 1.0),
               (0.05, knock(260, 0.15, noise_amt=0.5, decay=0.03), 0.6),
               (0, env(lowpass(noise(0.2), 600), 0.001, 0.04), 0.5))


def invalid():
    beep = lambda: env(lowpass(osc(note("D3"), 0.09, "square"), 1500), 0.003, None, 0.015)
    return mix(0.23, (0, beep(), 1.0), (0.13, beep(), 1.0))


def turn_change():
    n = noise(0.4)
    cut = np.concatenate([np.geomspace(300, 3000, len(n) // 2), np.geomspace(3000, 300, len(n) - len(n) // 2)])
    whoosh = lowpass(n, cut) * np.hanning(len(n))
    glide = env(osc((note("E5"), note("B5")), 0.4), 0.05, 0.12) * 0.5
    return whoosh * 2.5 + glide


def check():
    def two():
        return mix(0.24, (0, env(osc(note("A5"), 0.12, "tri"), 0.003, None, 0.02), 1.0),
                   (0.12, env(osc(note("E5"), 0.12, "tri"), 0.003, None, 0.02), 1.0))
    s = mix(0.55, (0, two(), 1.0), (0.27, two(), 1.0))
    return s * (1 + 0.15 * np.sin(2 * np.pi * 12 * tt(0.55)))


def checkmate():
    arp = arpeggio(["C5", "E5", "G5", "C6"], 0.12, 0.4, maker=lambda f, d: env(osc(f, d, "square") * 0.5 + osc(f, d, "tri"), 0.005, 0.15))
    chord_notes = ["C5", "E5", "G5", "C6"]
    t = tt(1.6)
    vib = 1 + 0.004 * np.sin(2 * np.pi * 5.5 * t)
    chord = sum(np.sin(2 * np.pi * np.cumsum(note(n) * vib) / SR) for n in chord_notes)
    chord = env(chord, 0.02, 0.9)
    return echo(mix(2.2, (0, arp, 1.0), (0.48, chord, 0.6), (0.5, sparkle(1.2, 14), 0.35)), 0.13, 0.25, 3)


def card_cell():
    thump = lambda: env(osc((90, 55), 0.15), 0.002, 0.05)
    rise = arpeggio(["E6", "G#6", "B6", "E7"], 0.05, 0.3, decay=0.25)
    return mix(0.75, (0, thump(), 1.0), (0.18, thump(), 0.8), (0.36, rise, 0.6), (0.36, sparkle(0.35, 6), 0.25))


def card_flip():
    swish = lambda: env(bandpass(noise(0.07), 1500, 6000), 0.005, 0.02)
    return mix(0.2, (0, swish(), 1.0), (0.07, swish(), 0.8), (0.12, env(osc(2200, 0.05), 0.001, 0.008), 0.3))


# ───────────────────────── 2차: 등급 연출 ─────────────────────────

def grade_normal():
    return bell(note("E6"), 0.6, 0.3)


def grade_rare():
    return echo(mix(0.9, (0, bell(note("B5"), 0.5, 0.25), 1.0), (0.12, bell(note("E6"), 0.7, 0.35), 1.0)), 0.11, 0.25, 2)


def grade_epic():
    arp = arpeggio(["E5", "G#5", "B5", "E6", "G#6"], 0.08, 0.7, decay=0.4)
    return echo(mix(1.3, (0, arp, 1.0), (0.3, sparkle(0.9, 12), 0.4)), 0.12, 0.3, 3)


def grade_legendary():
    arp = arpeggio(["C5", "E5", "G5", "C6", "E6", "G6"], 0.07, 0.6, decay=0.4)
    t = tt(2.3)
    vib = 1 + 0.005 * np.sin(2 * np.pi * 5 * t)
    pad = sum(np.sin(2 * np.pi * np.cumsum(note(n) * vib) / SR) + 0.3 * osc(note(n), 2.3, "saw")
              for n in ["C4", "G4", "C5", "E5", "G5"])
    pad = env(lowpass(pad, 3000), 0.15, 1.2)
    boom = env(osc((120, 50), 0.5), 0.002, 0.15)
    return echo(mix(2.8, (0, arp, 1.0), (0.4, boom, 0.9), (0.4, pad, 0.35), (0.4, sparkle(2.0, 30, 2500, 6000), 0.4)), 0.15, 0.25, 3)


def grade_danger():
    a = env(osc(note("G4"), 0.18, "tri"), 0.005, None, 0.03)
    b = env(osc((note("D#4"), note("C#4")), 0.3, "tri"), 0.005, 0.15)
    return mix(0.5, (0, a, 1.0), (0.18, b, 1.0))


def grade_fatal():
    thud = env(osc((80, 40), 0.6), 0.002, 0.2)
    cluster = sum(osc(note(n), 1.0, "square") for n in ["C3", "F#3", "C#4"])
    cluster = env(lowpass(cluster, 1200), 0.01, 0.35)
    return mix(1.0, (0, thud, 1.0), (0, cluster, 0.35), (0, env(lowpass(noise(0.3), 400), 0.001, 0.08), 0.6))


def grade_despair():
    dur = 2.5
    drone = sum(osc((note(n) * d, note(n) * d * 0.7), dur, "saw")
                for n in ["A2", "C3", "D#3"] for d in (1.0, 1.006))
    drone = env(lowpass(drone, np.geomspace(1500, 200, int(SR * dur))), 0.05, 1.0)
    bell_low = bell(note("A3"), 2.0, 0.8)
    return mix(dur, (0, drone, 0.5), (0, bell_low, 0.8), (0, env(osc((70, 35), 1.0), 0.002, 0.3), 0.8))


# ───────────────────────── 3차: 카드 효과 ─────────────────────────

def card_use():
    sweep = env(osc((400, 1600), 0.4), 0.02, 0.15)
    return mix(0.55, (0, sweep, 0.8), (0.15, sparkle(0.4, 8), 0.5))


def ice():
    pings = mix(0.7, *[(i * 0.04, env(osc(f, 0.4), 0.001, 0.12), 0.6)
                       for i, f in enumerate([3200, 4100, 2750, 5300, 3650])])
    crack = env(highpass(noise(0.15), 4000), 0.001, 0.03)
    return mix(0.7, (0, crack, 0.8), (0, pings, 1.0))


def wall():
    thud = lambda f: env(lowpass(noise(0.2), 500), 0.001, 0.05) + env(osc((f, f * 0.6), 0.2), 0.001, 0.05)
    return mix(0.6, (0, thud(110), 1.0), (0.16, thud(100), 1.0), (0.32, thud(90), 1.1))


def shield():
    t = tt(0.9)
    chord = sum(osc(note(n), 0.9) for n in ["E5", "G#5", "B5", "E6"])
    chord = env(chord * (1 + 0.3 * np.sin(2 * np.pi * 9 * t)), 0.03, 0.35)
    return mix(0.9, (0, chord, 1.0), (0, sparkle(0.6, 8), 0.4))


def earthquake():
    dur = 2.0
    rumble = lowpass(noise(dur), 90) * 6
    t = tt(dur)
    rumble *= 0.6 + 0.4 * np.sin(2 * np.pi * 7 * t) ** 2
    sub = osc((45, 30), dur)
    s = env(rumble + 0.6 * sub, 0.15, 0.7)
    return mix(dur, (0, s, 1.0), (0, env(lowpass(noise(0.4), 300), 0.001, 0.1), 0.8))


def march():
    snare = lambda: env(bandpass(noise(0.12), 1000, 5000), 0.001, 0.03) + 0.5 * env(osc(200, 0.12), 0.001, 0.03)
    kick = lambda: env(osc((150, 50), 0.25), 0.001, 0.08)
    return mix(0.95, (0, snare(), 0.8), (0.15, snare(), 0.8), (0.3, snare(), 0.8), (0.48, kick(), 1.0), (0.48, snare(), 0.6))


def promotion():
    sweep = env(osc((300, 1200), 0.35, "tri"), 0.02, None, 0.05)
    return echo(mix(1.0, (0, sweep, 0.6), (0.33, bell(note("C6"), 0.6, 0.35), 1.0),
                    (0.33, bell(note("G6"), 0.6, 0.3), 0.5)), 0.1, 0.25, 2)


def piece_remove():
    return env(osc((900, 180), 0.35), 0.003, 0.12)


# ───────────────────────── 4차: 잡힌 말별 소리 ─────────────────────────
# 공통으로 '탁' 잡는 소리 위에 말마다 성격을 얹는다

def capture_base():
    return mix(0.25, (0, knock(150, 0.22, noise_amt=0.8, decay=0.045), 1.0),
               (0, env(lowpass(noise(0.15), 700), 0.001, 0.03), 0.4))


def capture_pawn():
    """폰: 가볍고 짧은 '톡'"""
    pop = env(osc((1400, 700), 0.08), 0.001, 0.02)
    return mix(0.25, (0, knock(240, 0.18, noise_amt=0.7, decay=0.03), 1.0), (0.02, pop, 0.35))


def capture_knight():
    """나이트: 말발굽 '따각 따각'"""
    hoof = lambda f: knock(f, 0.1, noise_amt=0.4, decay=0.018)
    return mix(0.5, (0, capture_base(), 0.8), (0.12, hoof(620), 0.9), (0.21, hoof(520), 0.8),
               (0.34, hoof(620), 0.6), (0.43, hoof(520), 0.5))


def capture_bishop():
    """비숍: 잡는 소리 뒤로 맑은 종소리"""
    return echo(mix(0.8, (0, capture_base(), 0.9), (0.06, bell(note("E6"), 0.7, 0.3), 0.6),
                    (0.12, bell(note("B6"), 0.6, 0.25), 0.4)), 0.11, 0.25, 2)


def capture_rook():
    """룩: 무거운 돌탑이 무너지는 소리"""
    boom = env(osc((90, 45), 0.5), 0.002, 0.14)
    grains = [(0.05 + i * 0.045 + rng.uniform(0, 0.02),
               env(lowpass(noise(0.12), rng.uniform(500, 1400)), 0.001, 0.025), rng.uniform(0.4, 0.8))
              for i in range(8)]
    return mix(0.6, (0, capture_base(), 0.9), (0, boom, 1.0), *grains)


def capture_queen():
    """퀸: 쿵! 하고 유리가 흩어지며 내려가는 소리"""
    boom = mix(0.7, (0, env(osc((120, 40), 0.7), 0.002, 0.2), 1.0), (0, env(lowpass(noise(0.4), 400), 0.001, 0.08), 1.0))
    fall = arpeggio(["E7", "B6", "G6", "E6", "B5"], 0.06, 0.4, decay=0.25)
    return echo(mix(1.0, (0, capture_base(), 1.0), (0, boom, 1.0), (0.08, fall, 0.5),
                    (0.05, sparkle(0.5, 10, 3000, 7000), 0.35)), 0.13, 0.3, 3)


SOUNDS = [
    # 1차
    game_start, click, select, move, capture, invalid, turn_change, check, checkmate, card_cell, card_flip,
    # 2차
    grade_normal, grade_rare, grade_epic, grade_legendary, grade_danger, grade_fatal, grade_despair,
    # 3차
    card_use, ice, wall, shield, earthquake, march, promotion, piece_remove,
    # 4차
    capture_pawn, capture_knight, capture_bishop, capture_rook, capture_queen,
]

if __name__ == "__main__":
    os.makedirs(OUT_DIR, exist_ok=True)
    print(f"효과음 {len(SOUNDS)}개 생성 → {os.path.normpath(OUT_DIR)}")
    for fn in SOUNDS:
        save(fn.__name__, fn())
