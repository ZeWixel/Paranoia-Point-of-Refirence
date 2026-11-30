#!/usr/bin/env python3
"""Ensure the original asset is reproducible and remains a low torso."""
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
assert min_y >= 0 and 0 < max_y - min_y <= 700
assert max_z - min_z > max_y - min_y
assert max_y <= 700 and min_z < -450 and max_z > 600
print('Original crawler asset reproducibility and low profile verified')
# Read the independent frames; each six-face segment is closed and wound outwards.
pos = 28
frames = []
for frame in range(2):
    flags,*bounds,n = struct.unpack_from('>I6hH',before,pos); pos+=18
    assert flags == 2 and n == 384
    axes=[bounds[i+3]-bounds[i] < 256 for i in range(3)]
    vertices=[]
    for _ in range(n):
        xyz=[]
        for i,small in enumerate(axes):
            fmt='>b' if small else '>h'; val=struct.unpack_from(fmt,before,pos)[0]; pos+=struct.calcsize(fmt)
            xyz.append(val+bounds[i]+128 if small else val)
        vertices.append(tuple(xyz))
    pos+=n*4
    q,t,groups,gq,gt=struct.unpack_from('>HHHHH',before,pos);pos+=10
    assert (q,t,groups,gq,gt)==(0,192,1,0,192)
    indices=struct.unpack_from('>'+str(t*3)+'H',before,pos);pos+=t*6
    assert max(indices)<n
    for i in range(0,n,24):
        points=vertices[i:i+24]
        centre=[sum(p[j] for p in points)/24 for j in range(3)]
        for j in range(0,24,4):
            a,b,c=points[j:j+3]
            ab=[b[k]-a[k] for k in range(3)]; ac=[c[k]-a[k] for k in range(3)]
            normal=(ab[1]*ac[2]-ab[2]*ac[1],ab[2]*ac[0]-ab[0]*ac[2],ab[0]*ac[1]-ab[1]*ac[0])
            facecentre=[sum(p[k] for p in points[j:j+4])/4 for k in range(3)]
            assert sum(normal[k]*(facecentre[k]-centre[k]) for k in range(3))>0
    frames.append(vertices)
assert pos==len(before) and frames[0]!=frames[1]
atlas=Path('res/crawler.bmp').read_bytes()
assert atlas[:2]==b'BM' and struct.unpack_from('<iiHHI',atlas,18)==(128,128,1,8,0)
print('Crawler frames, outward faces and indexed texture verified')
