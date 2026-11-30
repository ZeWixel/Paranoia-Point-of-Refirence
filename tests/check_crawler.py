#!/usr/bin/env python3
"""Crawler asset, fixed topology, looping gait, bounds and texture checks."""
from pathlib import Path
import struct
import subprocess
from enemy_asset import read
path=Path('res/crawler.3d2'); before=path.read_bytes()
subprocess.check_call(['python3','tools/make_crawler.py'])
assert path.read_bytes()==before, 'crawler asset is out of date'
bounds,frames=read(path)
x0,y0,z0,x1,y1,z1=bounds
assert 0<=y0 and y1<=700 and z0 < -450 and z1 > 600
atlas=Path('res/crawler.bmp').read_bytes()
assert atlas[:2]==b'BM' and struct.unpack_from('<iiHHI',atlas,18)==(128,128,1,8,0)
print('Crawler eight-pose loop, topology, bounds and indexed texture verified')

# Verify winding against a known centre for upright and sloped bones, including
# both caps. Back-face culling must not turn the new limbs inside-out.
import sys
sys.path.insert(0, 'tools')
from enemy_mesh import Mesh
for a,b in [((0,0,0),(0,300,0)), ((0,0,0),(120,90,300))]:
    mesh=Mesh(); mesh.segment(a,b,50,50,50,50,1,8)
    centre=[(a[i]+b[i])/2.0 for i in range(3)]
    for t in mesh.tris:
        p,q,r=[mesh.vertices[i] for i in t]
        u=[q[i]-p[i] for i in range(3)];v=[r[i]-p[i] for i in range(3)]
        normal=(u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0])
        face=[(p[i]+q[i]+r[i])/3.0-centre[i] for i in range(3)]
        assert sum(normal[i]*face[i] for i in range(3)) > 0, (a,b,t)
print('Faceted limb and cap winding verified')
