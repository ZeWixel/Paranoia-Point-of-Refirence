#!/usr/bin/env python3
"""Rough prone torso derived from the bundled zombie frames, not a final asset.

Keep only polygons entirely above the original waist and rotate/compress the
remaining body into a low silhouette. Frames have independent indices and UVs.
"""
from pathlib import Path
import struct

root = Path(__file__).resolve().parents[1]
data = (root / 'res/zombie.3d2').read_bytes()
pos = 4

def read(fmt):
    global pos
    values = struct.unpack_from('>' + fmt, data, pos)
    pos += struct.calcsize('>' + fmt)
    return values[0] if len(values) == 1 else values

version = read('H')
pos_scale, uv_scale = read('ff')
read('6h')
count = read('H')
assert (version, pos_scale, uv_scale, count) == (0, 256.0, 256.0, 2)
frames = []
for frame in range(count):
    flags = read('I')
    assert flags == 26
    bounds = read('6h')
    byte = [bounds[i+3] - bounds[i] < 256 for i in range(3)]
    uv_bias = [read('h') + 128 if flags & mask else 0 for mask in (8, 16)]
    n = read('H')
    vertices = [tuple(read('b' if b else 'h') + (bounds[i] + 128 if b else 0)
                      for i, b in enumerate(byte)) for _ in range(n)]
    uv = [tuple(read('b' if flags & mask else 'h') + uv_bias[i]
                for i, mask in enumerate((8, 16))) for _ in range(n)]
    quads, tris, groups = read('HHH')
    assert groups == 1
    nq, nt = read('HH')
    assert (nq, nt) == (quads, tris)
    indexfmt = 'B' if n <= 256 else 'H'
    faces = [[read(indexfmt) for _ in range(4)] for _ in range(nq)]
    faces += [[read(indexfmt) for _ in range(3)] for _ in range(nt)]
    faces = [face for face in faces if all(vertices[i][1] >= 115 for i in face)]
    # Swapping Y and Z mirrors the geometry; reverse both strip triangles.
    faces = [[f[2], f[1], f[0], f[3]] if len(f) == 4 else [f[1], f[0], f[2]] for f in faces]
    used = sorted(set(i for face in faces for i in face))
    mapping = {old: new for new, old in enumerate(used)}
    # Upright Y becomes forward Z; depth becomes low vertical height.
    transformed = [(vertices[i][0], max(0, (vertices[i][2] + 105) * 3 // 5), vertices[i][1] - 180) for i in used]
    frames.append((transformed, [uv[i] for i in used], [[mapping[i] for i in f] for f in faces]))
assert pos == len(data)
all_vertices = [v for vertices, _, _ in frames for v in vertices]
lo = tuple(min(v[i] for v in all_vertices) for i in range(3))
hi = tuple(max(v[i] for v in all_vertices) for i in range(3))
out = bytearray(b'3D2\0')
out += struct.pack('>Hff6hH', 0, 256.0, 256.0, *lo, *hi, len(frames))
for vertices, uv, faces in frames:
    low = tuple(min(v[i] for v in vertices) for i in range(3))
    high = tuple(max(v[i] for v in vertices) for i in range(3))
    axes = [high[i] - low[i] < 256 for i in range(3)]
    out += struct.pack('>I6hH', 2, *low, *high, len(vertices))
    for v in vertices:
        for i in range(3):
            out += struct.pack('>b', v[i] - low[i] - 128) if axes[i] else struct.pack('>h', v[i])
    for tex in uv: out += struct.pack('>2h', *tex)
    q = [f for f in faces if len(f) == 4]
    t = [f for f in faces if len(f) == 3]
    out += struct.pack('>HHHHH', len(q), len(t), 1, len(q), len(t))
    for face in q + t:
        for index in face: out += struct.pack('>B' if len(vertices) <= 256 else '>H', index)
(root / 'res/crawler.3d2').write_bytes(out)
print('Generated experimental crawler:', [(len(v), len(f)) for v, _, f in frames])
