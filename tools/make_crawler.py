#!/usr/bin/env python3
"""Create an original low-poly legless crawler, two alternating crawl poses.

The independent angular body parts are closed meshes. Coordinates are in world
units at 256 scale; +Z is forward. No imported zombie geometry is used.
"""
from pathlib import Path
import math
import struct

root = Path(__file__).resolve().parents[1]

def mesh(phase):
    verts,uvs,tris=[],[],[]
    def quad(points, tile):
        points=list(reversed(points))  # outward winding for the ring ordering
        start=len(verts); verts.extend([tuple(round(v) for v in p) for p in points])
        x=(tile%2)*128+4; y=(tile//2)*128+4
        uvs.extend([(x,y+120),(x+120,y+120),(x+120,y),(x,y)])
        tris.extend([(start,start+1,start+2),(start,start+2,start+3)])
    def segment(a,b,width_a,width_b,height_a,height_b,tile,front=None):
        # Rectangular cross sections perpendicular to the direction in XZ.
        dx=b[0]-a[0];dz=b[2]-a[2];length=math.hypot(dx,dz)
        if not length: dx,dz,length=0,1,1
        px,pz=dz/length,-dx/length
        def ring(c,w,h):
            x,y,z=c
            return [(x-px*w,y-h,z-pz*w),(x+px*w,y-h,z+pz*w),
                    (x+px*w,y+h,z+pz*w),(x-px*w,y+h,z-pz*w)]
        p=ring(a,width_a,height_a);q=ring(b,width_b,height_b)
        # Closed mesh, facing outwards including both end caps.
        for i in range(4):
            j=(i+1)%4
            quad([p[j],p[i],q[i],q[j]],tile)
        quad([p[0],p[1],p[2],p[3]],tile)
        quad([q[3],q[2],q[1],q[0]],tile if front is None else front)
    # Truncated torso: bloodied waist at the back, clothed chest and neck.
    segment((0,245,-480),(0,420,145),190,265,175,210,1)
    segment((0,245,-510),(0,245,-450),190,190,175,175,2)
    segment((0,440,145),(0,465,250),95,95,90,90,3)
    # Low forward-facing head: a human face, not the HL2 headcrab.
    segment((0,490,220),(0,490,450),120,120,150,150,3,0)
    # Arms reach out and pull alternately. Each is three closed sections.
    for side in (-1,1):
        reach=phase*side*120
        shoulder=(side*225,410,60)
        elbow=(side*365,170,170+reach//2)
        wrist=(side*360,80,390+reach)
        hand=(side*365,65,485+reach)
        segment(shoulder,elbow,90,75,85,70,1)
        segment(elbow,wrist,72,55,70,50,1)
        segment(wrist,hand,65,65,35,30,3)
        # Three short distinct fingertips, kept above the floor.
        for finger in (-1,0,1):
            x=side*365+finger*42
            segment((x,55,470+reach),(x+finger*8,45,565+reach),15,10,16,12,3)
    return verts,uvs,tris

frames=[mesh(-1),mesh(1)]
allv=[v for verts,_,_ in frames for v in verts]
lo=tuple(min(v[i] for v in allv) for i in range(3)); hi=tuple(max(v[i] for v in allv) for i in range(3))
out=bytearray(b'3D2\0')+struct.pack('>Hff6hH',0,256.,256.,*lo,*hi,len(frames))
for verts,uvs,tris in frames:
    low=tuple(min(v[i] for v in verts) for i in range(3)); high=tuple(max(v[i] for v in verts) for i in range(3))
    axes=[high[i]-low[i]<256 for i in range(3)]
    out+=struct.pack('>I6hH',2,*low,*high,len(verts))
    for v in verts:
        for i in range(3): out+=struct.pack('>b',v[i]-low[i]-128) if axes[i] else struct.pack('>h',v[i])
    for uv in uvs: out+=struct.pack('>2h',*uv)
    out+=struct.pack('>HHHHH',0,len(tris),1,0,len(tris))
    for tri in tris:
        for index in tri: out+=struct.pack('>B' if len(verts)<=256 else '>H',index)
(root/'res/crawler.3d2').write_bytes(out)
print('Generated original legless crawler:', [(len(v),len(t)) for v,_,t in frames])
