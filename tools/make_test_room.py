#!/usr/bin/env python3
"""Generate a tiny reference-inspired test room and an indexed texture atlas.

3D2 is the engine's compact big-endian format, not a general-purpose exporter.
The room is a single mesh with inward-facing walls, and all positions are in
engine units. Atlas artwork is procedural and is not extracted from screenshots.
"""
from pathlib import Path
import random
import struct

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'res'


def atlas():
    # Four 64x64 tiles: concrete, green door, rusted metal, checker floor.
    rng = random.Random(1107)
    bases = [(83, 82, 71), (31, 88, 76), (74, 62, 48), (81, 80, 77)]
    palette = []
    for base in bases:
        for level in range(64):
            delta = level - 32
            palette.append(tuple(max(0, min(255, c + delta)) for c in base))
    pixels = []
    for y in range(128):
        row = []
        for x in range(128):
            tile = (x // 64) + 2 * (y // 64)
            xx, yy = x % 64, y % 64
            level = 32 + rng.randrange(-9, 10)
            if tile == 0 and (yy % 32 == 0 or (xx + (yy // 32 % 2) * 32) % 64 == 0): level -= 16
            if tile == 1 and (xx in (0, 2, 31, 32, 62, 63) or yy in (0, 2, 61, 63)): level -= 20
            if tile == 2 and (yy % 22 in (0, 1, 2)): level -= 17
            if tile == 3 and ((xx // 16 + yy // 16) % 2): level -= 22
            row.append(tile * 64 + max(0, min(63, level)))
        pixels.append(bytes(row))
    offset = 14 + 40 + 256 * 4
    header = b'BM' + struct.pack('<IHHI', offset + 128 * 128, 0, 0, offset)
    header += struct.pack('<IiiHHIIiiII', 40, 128, 128, 1, 8, 0, 128 * 128, 2835, 2835, 256, 0)
    table = b''.join(bytes((b, g, r, 0)) for r, g, b in palette)
    (RES / 'test_room.bmp').write_bytes(header + table + b''.join(reversed(pixels)))


def geometry():
    verts, uvs, tris = [], [], []
    def quad(points, tile, flip=False):
        if flip:
            points = list(reversed(points))
        start = len(verts)
        verts.extend(points)
        # Slight inset prevents bleeding into adjacent atlas tiles.
        u0, v0 = ((tile % 2) * 128 + 2, (tile // 2) * 128 + 2)
        u1, v1 = u0 + 124, v0 + 124
        uvs.extend([(u0, v1), (u0, v0), (u1, v0), (u1, v1)])
        tris.extend([(start, start + 1, start + 2), (start, start + 2, start + 3)])

    # M3G front faces point toward the interior. Reverse vertical faces and
    # barrel faces, whose authored points otherwise point the wrong way.
    quad([(-5000,0,-8000),(-5000,0,8000),(5000,0,8000),(5000,0,-8000)], 3)
    quad([(-5000,3600,8000),(-5000,3600,-8000),(5000,3600,-8000),(5000,3600,8000)], 0)
    quad([(-5000,0,8000),(-5000,3600,8000),(-5000,3600,-8000),(-5000,0,-8000)], 0, True)
    quad([(5000,0,-8000),(5000,3600,-8000),(5000,3600,8000),(5000,0,8000)], 0, True)
    quad([(-5000,0,-8000),(-5000,3600,-8000),(5000,3600,-8000),(5000,0,-8000)], 0, True)
    quad([(5000,0,8000),(5000,3600,8000),(-5000,3600,8000),(-5000,0,8000)], 0, True)
    # Door is a decorative panel just in front of the end wall, not yet interactive.
    quad([(-1200,0,-7970),(-1200,3000,-7970),(1200,3000,-7970),(1200,0,-7970)], 1, True)
    # An angular barrel, with solid sides and top for collision.
    x0,x1,z0,z1,y = 2300,3300,-4500,-3500,1400
    quad([(x0,0,z1),(x0,y,z1),(x1,y,z1),(x1,0,z1)], 2, True)
    quad([(x1,0,z0),(x1,y,z0),(x0,y,z0),(x0,0,z0)], 2, True)
    quad([(x0,0,z0),(x0,y,z0),(x0,y,z1),(x0,0,z1)], 2, True)
    quad([(x1,0,z1),(x1,y,z1),(x1,y,z0),(x1,0,z0)], 2, True)
    quad([(x0,y,z1),(x0,y,z0),(x1,y,z0),(x1,y,z1)], 2, True)
    assert len(verts) <= 256
    lo = tuple(min(v[i] for v in verts) for i in range(3))
    hi = tuple(max(v[i] for v in verts) for i in range(3))
    assert all(hi[i] - lo[i] >= 256 for i in range(3))
    data = bytearray(b'3D2\0')
    data += struct.pack('>Hff6hH', 0, 256.0, 256.0, *lo, *hi, 1)
    data += struct.pack('>I6hH', 2, *lo, *hi, len(verts)) # UVs, short components
    for p in verts: data += struct.pack('>3h', *p)
    for uv in uvs: data += struct.pack('>2h', *uv)
    data += struct.pack('>HHHHH', 0, len(tris), 1, 0, len(tris))
    for tri in tris: data += bytes(tri)
    (RES / 'test_room.3d2').write_bytes(data)

if __name__ == '__main__':
    atlas()
    geometry()
    print('Generated res/test_room.3d2 and res/test_room.bmp')
