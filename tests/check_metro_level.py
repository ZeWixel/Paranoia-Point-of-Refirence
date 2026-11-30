#!/usr/bin/env python3
"""Validate the original metro mesh, atlas and playable configuration."""
import struct
from pathlib import Path
raw=Path('res/metro_reference.3d2').read_bytes(); assert raw[:4]==b'3D2\0'
version,scale,uvscale,*header=struct.unpack_from('>Hff6hH',raw,4)
assert (version,scale,uvscale,header[-1])==(0,256.0,256.0,1)
assert header[:6]==[-9000,0,-32000,9000,3500,20000]
pos=28; flags,*bounds,n=struct.unpack_from('>I6hH',raw,pos);pos+=18
assert flags==6 and n>1000 and n%4==0
verts=[struct.unpack_from('>3h',raw,pos+i*6) for i in range(n)];pos+=n*6
uvs=[struct.unpack_from('>2h',raw,pos+i*4) for i in range(n)];pos+=n*4
colors=[tuple(raw[pos+i*3:pos+i*3+3]) for i in range(n)];pos+=n*3
q,t,groups,gq,gt=struct.unpack_from('>HHHHH',raw,pos);pos+=10
assert (q,t,groups,gq,gt)==(0,n//2,1,0,n//2) and len(raw)==pos+t*6
assert min(c[0] for c in colors)==70 and max(c[0] for c in colors)==255
# Real breach: at the broken-wall plane there is no face across the middle.
for i in range(0,n,4):
    face=verts[i:i+4]
    if all(v[2]==-20500 for v in face):
        assert min(v[1] for v in face)>=2450 or max(v[0] for v in face)<=-950 or min(v[0] for v in face)>=950
# A white portal quad is in front of the black end wall.
portal=[i for i in range(0,n,4) if all(v[2]==-31980 for v in verts[i:i+4])]
assert len(portal)==1 and colors[portal[0]]==(255,255,255)
assert min(v[0] for v in verts[portal[0]:portal[0]+4])==-550
atlas=Path('res/metro_reference.bmp').read_bytes()
assert atlas[:2]==b'BM' and struct.unpack_from('<iiHHI',atlas,18)==(256,256,1,8,0)
level=dict(line.split('=',1) for line in Path('res/level2.txt').read_text().splitlines() if '=' in line)
assert level['WORLD_MODEL']=='/metro_reference.3d2' and level['WORLD_TEXTURE']=='/metro_reference.bmp'
assert len([x for x in level['FIXED_ENEMIES'].split(';') if x])==int(level['REQUIRED_FRAGS'])==4
print('Metro geometry, physical breach, luminous portal and four encounters verified')
