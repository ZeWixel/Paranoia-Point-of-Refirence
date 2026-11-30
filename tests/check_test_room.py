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
    barrel = all(2300 <= p[0] <= 3300 and -4500 <= p[2] <= -3500 and 0 <= p[1] <= 1400 for p in points)
    lid = barrel and all(p[1] == 1400 for p in points)
    if barrel and not lid:
        expected = (sum(p[0]-2800 for p in points),0,sum(p[2]+4000 for p in points))
    elif all(p[1] == 0 for p in points): expected = (0,1,0)
    elif all(p[1] in (2800, 3600) for p in points) and len({p[1] for p in points}) == 1: expected = (0,-1,0)
    elif all(p[0] in (-5000, -1100) for p in points) and len({p[0] for p in points}) == 1: expected = (1,0,0)
    elif all(p[0] in (5000, 1100) for p in points) and len({p[0] for p in points}) == 1: expected = (-1,0,0)
    elif all(p[2] in (-8000,-12000) for p in points): expected = (0,0,1)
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
    if lid: continue  # lid fan is not a parallelogram
    tex = uvs[face*4:face*4+4]
    u_world = sum(abs(d[i]-a[i]) for i in range(3))
    v_world = sum(abs(b[i]-a[i]) for i in range(3))
    u_uv = abs(tex[3][0]-tex[0][0])
    v_uv = abs(tex[1][1]-tex[0][1])
    assert abs(u_world*124-u_uv*2000) < 2000, ('U texel density', face)
    assert abs(v_world*124-v_uv*2000) < 2000, ('V texel density', face)
print('Test room winding and square uniform texel density verified')
# The separately-rendered, sliding door is planar in Z and uses compact byte
# positions on that axis. Verify its front faces and UV density too.
door = (Path('res') / 'test_door.3d2').read_bytes()
assert door[:4] == b'3D2\0'
off = 4 + struct.calcsize('>Hff6hH')
flags, *bounds, count = struct.unpack_from('>I6hH', door, off)
assert flags == 2 and 0 < count < 256 and count % 4 == 0
off += struct.calcsize('>I6hH')
dverts = []
for i in range(count):
    x, y, z = struct.unpack_from('>hhb', door, off)
    off += 5
    dverts.append((x, y, z + bounds[2] + 128))
duvs = [struct.unpack_from('>2h', door, off + i*4) for i in range(count)]
off += count*4
q, tri, groups, gq, gt = struct.unpack_from('>HHHHH', door, off)
off += 10
assert (q, tri, groups, gq, gt) == (0, count//2, 1, 0, count//2)
for i in range(count//4):
    a, b, c, d = dverts[i*4:i*4+4]
    normal_z = (b[0]-a[0])*(c[1]-a[1]) - (b[1]-a[1])*(c[0]-a[0])
    assert normal_z > 0 and a[2] == b[2] == c[2] == d[2] == -7970
    uv = duvs[i*4:i*4+4]
    uw = sum(abs(d[j]-a[j]) for j in range(3))
    vw = sum(abs(b[j]-a[j]) for j in range(3))
    assert abs(uw*124-abs(uv[3][0]-uv[0][0])*2000) < 2000
    assert abs(vw*124-abs(uv[1][1]-uv[0][1])*2000) < 2000
print('Sliding door winding and square texel density verified')

# Exact drum footprint, six outward sides and a sealed upward lid.
drum_faces=[]
for i in range(len(verts)//4):
    pts=verts[i*4:i*4+4]
    if all(2300 <= v[0] <= 3300 and -4500 <= v[2] <= -3500 and 0 <= v[1] <= 1400 for v in pts): drum_faces.append(pts)
sides=[f for f in drum_faces if min(v[1] for v in f)==0 and max(v[1] for v in f)==1400]
lid=[f for f in drum_faces if all(v[1]==1400 for v in f)]
assert len(sides)==6 and len(lid)==3
assert len({(v[0],v[2]) for f in sides for v in f})==6
print('Six-sided drum and closed lid verified')
