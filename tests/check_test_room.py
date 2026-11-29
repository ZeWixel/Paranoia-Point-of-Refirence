#!/usr/bin/env python3
"""Check the generated 3D2 triangle winding as seen from inside the room."""
from pathlib import Path
import struct

raw = (Path('res') / 'test_room.3d2').read_bytes()
assert raw[:4] == b'3D2\0'
version, pos_scale, uv_scale, *header = struct.unpack_from('>Hff6hH', raw, 4)
assert version == 0 and pos_scale == 256 and uv_scale == 256 and header[-1] == 1
pos = 4 + struct.calcsize('>Hff6hH')
flags, *bounds, count = struct.unpack_from('>I6hH', raw, pos)
assert flags == 2 and count == 48
pos += struct.calcsize('>I6hH')
verts = [struct.unpack_from('>3h', raw, pos + i * 6) for i in range(count)]
pos += count * 6 + count * 4  # positions and UVs
quads, triangles, groups, group_quads, group_triangles = struct.unpack_from('>HHHHH', raw, pos)
pos += 10
assert (quads, triangles, groups, group_quads, group_triangles) == (0, 24, 1, 0, 24)
expected = [(0,1,0),(0,-1,0),(1,0,0),(-1,0,0),(0,0,1),(0,0,-1),
            (0,0,1),(0,0,1),(0,0,-1),(-1,0,0),(1,0,0),(0,1,0)]
for face, direction in enumerate(expected):
    a, b, c = [verts[i] for i in raw[pos + face * 6:pos + face * 6 + 3]]
    ab = [b[i] - a[i] for i in range(3)]
    ac = [c[i] - a[i] for i in range(3)]
    normal = (ab[1]*ac[2]-ab[2]*ac[1], ab[2]*ac[0]-ab[0]*ac[2], ab[0]*ac[1]-ab[1]*ac[0])
    assert sum(normal[i] * direction[i] for i in range(3)) > 0, ('wrong facing', face, normal)
print('Test room face winding verified')
