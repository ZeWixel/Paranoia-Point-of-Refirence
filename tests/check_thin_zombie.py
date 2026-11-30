#!/usr/bin/env python3
"""The derived thin model is reproducible and is narrower without losing height."""
from pathlib import Path
import struct
import subprocess
original = Path('res/zombie.3d2').read_bytes()
path = Path('res/thin_zombie.3d2')
before = path.read_bytes()
subprocess.check_call(['python3', 'tools/make_thin_zombie.py'])
assert before == path.read_bytes()
def bounds(raw):
    return struct.unpack_from('>6hH', raw, 14)
o, t = bounds(original), bounds(before)
assert o[6] == t[6] == 2
assert t[3] - t[0] < o[3] - o[0]
assert (t[1],t[4],t[2],t[5]) == (o[1],o[4],o[2],o[5])
print('Thin zombie bounds and reproducibility verified')
