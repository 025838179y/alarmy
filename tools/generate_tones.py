#!/usr/bin/env python3
"""Generate eight original, non-voice alarm tones as bundled WAV resources."""
import math
import os
import struct
import wave

RATE = 11025
SECONDS = 20
TOTAL = RATE * SECONDS
OUT = os.path.join("app", "src", "main", "res", "raw")
os.makedirs(OUT, exist_ok=True)

def sample(kind, t):
    # Every sound is synthesized locally: no recordings, voices, or network assets.
    if kind == 0:
        phase = t % 0.60
        if phase < 0.22:
            f = 1350
        elif phase < 0.44:
            f = 1850
        else:
            return 0.0
        return math.sin(2 * math.pi * f * t)
    if kind == 1:
        f = 650 + 1050 * (0.5 + 0.5 * math.sin(2 * math.pi * 1.15 * t))
        return math.sin(2 * math.pi * f * t)
    if kind == 2:
        phase = t % 0.36
        if phase < 0.11:
            f = 1050
        elif phase < 0.22:
            f = 1550
        else:
            return 0.0
        return math.sin(2 * math.pi * f * t)
    if kind == 3:
        step = int((t % 1.0) * 4)
        f = (760, 980, 1260, 1640)[step]
        return math.sin(2 * math.pi * f * t)
    if kind == 4:
        step = int((t % 1.0) * 4)
        f = (1640, 1260, 980, 760)[step]
        return math.sin(2 * math.pi * f * t)
    if kind == 5:
        gate = 1.0 if (t % 0.8) < 0.52 else 0.0
        return gate * (0.55 * math.sin(2 * math.pi * 1120 * t) +
                       0.45 * math.sin(2 * math.pi * 1490 * t))
    if kind == 6:
        phase = t % 0.9
        gate = 1.0 if phase < 0.12 or 0.24 < phase < 0.36 or 0.48 < phase < 0.60 else 0.0
        return gate * math.sin(2 * math.pi * 1780 * t)
    # A buzzy, pulsing electronic alarm.
    mod = 0.25 + 0.75 * (0.5 + 0.5 * math.sin(2 * math.pi * 9 * t))
    return mod * (0.6 * math.sin(2 * math.pi * 420 * t) +
                  0.4 * math.sin(2 * math.pi * 630 * t))

for kind in range(8):
    path = os.path.join(OUT, f"alarm_{kind}.wav")
    with wave.open(path, "wb") as wav:
        wav.setnchannels(1)
        wav.setsampwidth(1)
        wav.setframerate(RATE)
        frames = bytearray()
        for i in range(TOTAL):
            t = i / RATE
            # Soft 8 ms edges avoid clicks when the 20-second loop repeats.
            edge = min(1.0, (i % RATE) / (RATE * 0.008),
                       (RATE - (i % RATE)) / (RATE * 0.008))
            value = max(-1.0, min(1.0, sample(kind, t) * 0.48 * edge))
            frames.append(max(0, min(255, int(128 + value * 120))))
        wav.writeframes(frames)
    print(path, os.path.getsize(path))
