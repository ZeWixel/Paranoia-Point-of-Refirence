#!/usr/bin/env python3
"""Ensure the experimental asset is reproducible and remains a low torso."""
from pathlib import Path
import struct
import subprocess

path = Path('res/crawler.3d2')
before = path.read_bytes()
subprocess.check_call(['python3', 'tools/make_crawler.py'])
assert path.read_bytes() == before, 'crawler asset is out of date'
assert before[:4] == b'3D2\0'
version, pos_scale, uv_scale, *rest = struct.unpack_from('>Hff6hH', before, 4)
assert (version, pos_scale, uv_scale, rest[-1]) == (0, 256.0, 256.0, 2)
min_x, min_y, min_z, max_x, max_y, max_z = rest[:6]
assert min_y >= 0 and 0 < max_y - min_y < 160
assert max_z - min_z > max_y - min_y
print('Experimental crawler asset reproducibility and low profile verified')
