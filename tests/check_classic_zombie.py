#!/usr/bin/env python3
"""Check the hand-authored 3D2 model's bounds, frames and indices."""
from pathlib import Path
import struct
p=Path('res/classic_zombie.3d2').read_bytes()
assert p[:4] == b'3D2\0'
x0,y0,z0,x1,y1,z1,frames=struct.unpack_from('>6hH',p,14)
assert frames==2 and y0==0 and y1==1770 and x1-x0 < y1-y0
pos=28
for _ in range(frames):
    flags,*bounds,n=struct.unpack_from('>I6hH',p,pos);pos+=18
    assert flags==2 and n<65536
    pos+=sum(n*(1 if bounds[i+3]-bounds[i]<256 else 2) for i in range(3))
    pos+=n*4
    quads,tris,textures,q,t=struct.unpack_from('>HHHHH',p,pos);pos+=10
    assert quads==q==0 and tris==t and textures==1
    size=1 if n<=256 else 2
    indices=struct.unpack_from(">" + ("B" if size==1 else "H")*(tris*3),p,pos); assert max(indices)<n
    pos+=tris*3*size
assert pos==len(p)
print('Original classic zombie model bounds, frames and indices verified')
