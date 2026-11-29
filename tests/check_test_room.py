#!/usr/bin/env python3
"""Verify the tiled test room mesh has inward faces and square, uniform texels."""
from pathlib import Path
import struct

raw = (Path('res') / 'test_room.3d2').read_bytes()
assert raw[:4] == b'3D2\0'
version, pos_scale, uv_scale, *header = struct.unpack_from('>Hff6hH', raw, 4)
assert version == 0 and pos_scale == 256 and uv_scale == 256 and header[-1] == 1
pos = 4 + struct.calcsize('>Hff6hH')
flags, *bounds, count = struct.unpack_from('>I6hH', raw, pos)
assert flags == 2 and count % 4 == 0 and count > 256
pos += struct.calcsize('>I6hH')
verts = [struct.unpack_from('>3h', raw, pos + i * 6) for i in range(count)]
pos += count * 6
uvs = [struct.unpack_from('>2h', raw, pos + i * 4) for i in range(count)]
pos += count * 4
quads, triangles, groups, group_quads, group_triangles = struct.unpack_from('>HHHHH', raw, pos)
pos += 10
assert (quads, triangles, groups, group_quads, group_triangles) == (0, count//2, 1, 0, count//2)
assert len(raw) == pos + triangles * 6
for face in range(count//4):
    indices = struct.unpack_from('>6H', raw, pos + face * 12)
    assert indices == (face*4, face*4+1, face*4+2, face*4, face*4+2, face*4+3)
    points = verts[face*4:face*4+4]
    a, b, c, d = points
    ab = tuple(b[i]-a[i] for i in range(3))
    ac = tuple(c[i]-a[i] for i in range(3))
    normal = (ab[1]*ac[2]-ab[2]*ac[1], ab[2]*ac[0]-ab[0]*ac[2], ab[0]*ac[1]-ab[1]*ac[0])
    if all(p[1] == 0 for p in points): expected = (0,1,0)
    elif all(p[1] == 3600 for p in points): expected = (0,-1,0)
    elif all(p[0] == -5000 for p in points): expected = (1,0,0)
    elif all(p[0] == 5000 for p in points): expected = (-1,0,0)
    elif all(p[2] in (-8000,-7970) for p in points): expected = (0,0,1)
    elif all(p[2] == 8000 for p in points): expected = (0,0,-1)
    elif all(p[2] == -3500 for p in points): expected = (0,0,1)
    elif all(p[2] == -4500 for p in points): expected = (0,0,-1)
    elif all(p[0] == 2300 for p in points): expected = (-1,0,0)
    elif all(p[0] == 3300 for p in points): expected = (1,0,0)
    elif all(p[1] == 1400 for p in points): expected = (0,1,0)
    else: raise AssertionError(('unrecognised face', face, points))
    assert sum(normal[i]*expected[i] for i in range(3)) > 0, ('wrong winding', face)
    # A full 62-pixel atlas tile maps to 2000 units in either direction.
    # UVs are in 1/256 units (half atlas pixels); allow one unit of rounding.
    tex = uvs[face*4:face*4+4]
    u_world = sum(abs(d[i]-a[i]) for i in range(3))
    v_world = sum(abs(b[i]-a[i]) for i in range(3))
    u_uv = abs(tex[3][0]-tex[0][0])
    v_uv = abs(tex[1][1]-tex[0][1])
    assert abs(u_world*124-u_uv*2000) < 2000, ('U texel density', face)
    assert abs(v_world*124-v_uv*2000) < 2000, ('V texel density', face)
print('Test room winding and square uniform texel density verified')
