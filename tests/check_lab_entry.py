#!/usr/bin/env python3
"""Check lab chamber winding, passage openings and square world-space texels."""
from pathlib import Path
import struct
raw = Path('res/lab_entry.3d2').read_bytes()
assert raw[:4] == b'3D2\0'
version, scale, uvscale, *head = struct.unpack_from('>Hff6hH', raw, 4)
assert (version, scale, uvscale, head[-1]) == (0, 256.0, 256.0, 1)
p = 4 + struct.calcsize('>Hff6hH')
flags, *bounds, n = struct.unpack_from('>I6hH', raw, p)
p += struct.calcsize('>I6hH')
assert flags == 2 and n > 256 and n % 4 == 0
verts = [struct.unpack_from('>3h', raw, p + i*6) for i in range(n)]
p += n*6
uvs = [struct.unpack_from('>2h', raw, p + i*4) for i in range(n)]
p += n*4
q,t,groups,gq,gt = struct.unpack_from('>HHHHH', raw, p)
p += 10
assert (q,t,groups,gq,gt) == (0,n//2,1,0,n//2) and len(raw) == p + t*6
for i in range(n//4):
    assert struct.unpack_from('>6H', raw, p+i*12) == (i*4,i*4+1,i*4+2,i*4,i*4+2,i*4+3)
    a,b,c,d = verts[i*4:i*4+4]
    ab = tuple(b[j]-a[j] for j in range(3)); ac = tuple(c[j]-a[j] for j in range(3))
    norm = (ab[1]*ac[2]-ab[2]*ac[1], ab[2]*ac[0]-ab[0]*ac[2], ab[0]*ac[1]-ab[1]*ac[0])
    if a[1] == b[1] == c[1] == d[1]:
        expected = (0, -1 if a[1] in (2800,3600) else 1, 0)
    elif a[0] == b[0] == c[0] == d[0]:
        expected = ((1 if a[0] in (-5000,-4000,-1100,3300,3500) else -1), 0, 0)
    elif a[2] == b[2] == c[2] == d[2]:
        expected = (0,0, -1 if a[2] in (8000,-12000,-4500,-17500) else 1)
        # Neither of the two door openings may be sealed at player height.
        if a[2] in (-8000,-12000):
            assert min(v[1] for v in (a,b,c,d)) >= 2800 or max(v[0] for v in (a,b,c,d)) <= -1100 or min(v[0] for v in (a,b,c,d)) >= 1100
    else: raise AssertionError(('non-planar face', i))
    assert sum(norm[j]*expected[j] for j in range(3)) > 0, ('winding', i, a, norm, expected)
    uv = uvs[i*4:i*4+4]
    assert abs(sum(abs(d[j]-a[j]) for j in range(3))*124-abs(uv[3][0]-uv[0][0])*2000) < 2000
    assert abs(sum(abs(b[j]-a[j]) for j in range(3))*124-abs(uv[1][1]-uv[0][1])*2000) < 2000
print('Lab entry winding, open passages and square texels verified')
