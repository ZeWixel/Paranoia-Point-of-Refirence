#!/usr/bin/env python3
"""Hand-authored low-poly zombie with two poses and an original 128px atlas.

Reference: user-provided Paranoia classic zombie image. Geometry and artwork
are constructed here; the reference image is not embedded or sampled.
"""
from pathlib import Path
from PIL import Image, ImageDraw
import random
import struct
root = Path(__file__).resolve().parents[1]
rng = random.Random(1139)
atlas = Image.new('RGB', (128,128))
# Face, dark jacket, worn trousers, pale skin.
bases=[(150,135,120),(35,36,32),(31,37,35),(140,125,112)]
for tile, base in enumerate(bases):
    ox=(tile%2)*64; oy=(tile//2)*64
    for y in range(64):
        for x in range(64):
            noise=rng.randrange(-19,20)
            atlas.putpixel((ox+x,oy+y),tuple(max(0,min(255,c+noise)) for c in base))
d=ImageDraw.Draw(atlas)
# Bald, emaciated face, dark eyes and mouth; the reference image is not copied.
d.polygon([(4,0),(59,0),(62,24),(57,58),(48,63),(15,63),(5,53),(1,24)], fill=(145,129,115))
for i in range(220):
    x=rng.randrange(4,60); y=rng.randrange(3,61)
    col=rng.choice([(127,112,102),(157,138,124),(110,98,89),(171,153,137)])
    d.point((x,y),fill=col)
d.polygon([(7,22),(26,24),(24,33),(11,32)],fill=(33,30,29))
d.polygon([(38,24),(57,22),(53,32),(40,33)],fill=(33,30,29))
d.line((32,24,29,43,34,44),fill=(91,77,70),width=2)
d.polygon([(17,48),(48,47),(44,55),(20,56)],fill=(46,32,30))
for x in range(21,45,4): d.line((x,49,x+1,52),fill=(172,153,136))
# Jacket seams, pockets, grime.
d.rectangle((65,0,127,63),fill=(27,29,26))
for i in range(500):
    x=rng.randrange(65,128);y=rng.randrange(64);v=rng.randrange(24,60)
    d.point((x,y),fill=(v,v+1,max(0,v-4)))
d.line((96,0,96,63),fill=(65,62,54),width=2)
d.rectangle((72,18,88,31),outline=(68,67,58));d.rectangle((104,18,121,31),outline=(68,67,58))
d.line((68,6,88,14,95,3),fill=(52,51,45),width=2)
d.line((99,4,107,14,124,5),fill=(52,51,45),width=2)
# Trouser folds and stains.
for i in range(24):
    x=rng.randrange(0,64);y=rng.randrange(64,128)
    d.line((x,y,min(63,x+rng.randrange(1,9)),min(127,y+rng.randrange(2,12))),fill=(48,52,47))
atlas.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).save(root/'res/classic_zombie.bmp','BMP')

def mesh(phase):
    vertices=[]; uv=[]; tris=[]
    def quad(points, tile):
        i=len(vertices);vertices.extend(points)
        x=(tile%2)*128+4; y=(tile//2)*128+4
        uv.extend([(x,y+120),(x+120,y+120),(x+120,y),(x,y)])
        tris.extend([(i,i+1,i+2),(i,i+2,i+3)])
    def part(cx, y0, y1, w0, w1, d0, d1, z0, z1, front, side):
        # two rectangular rings and six outward-facing faces
        a=(cx-w0,y0,z0-d0); b=(cx+w0,y0,z0-d0); c=(cx+w0,y0,z0+d0); d=(cx-w0,y0,z0+d0)
        e=(cx-w1,y1,z1-d1); f=(cx+w1,y1,z1-d1); g=(cx+w1,y1,z1+d1); h=(cx-w1,y1,z1+d1)
        quad([d,c,g,h],front)  # front (+Z)
        quad([b,a,e,f],side); quad([a,d,h,e],side); quad([c,b,f,g],side)
        quad([e,h,g,f],side); quad([a,b,c,d],side)
    # Height ~1800 world units, lanky silhouette, asymmetric gait.
    part(0,750,1370,210,245,105,120,0,0,1,1)      # jacket torso
    part(0,1370,1490,75,80,70,75,0,0,3,3)          # neck
    part(0,1490,1770,115,130,90,110,0,0,0,3)       # bald head
    for sign in (-1,1):
        armz=sign*phase*50
        part(sign*300,880,1350,72,85,80,88,armz,0,1,1)
        part(sign*305,735,880,65,70,70,75,armz,armz,3,3)
        legz=-sign*phase*65
        part(sign*115,390,760,90,105,90,95,legz,0,2,2)
        part(sign*115,90,390,75,88,75,85,legz,legz,2,2)
        part(sign*115,0,90,78,75,105,75,legz+25,legz,3,3)
    return vertices,uv,tris
frames=[mesh(-1),mesh(1)]
allv=[v for vs,_,_ in frames for v in vs]
lo=tuple(min(v[i] for v in allv) for i in range(3));hi=tuple(max(v[i] for v in allv) for i in range(3))
out=bytearray(b'3D2\0')+struct.pack('>Hff6hH',0,256.,256.,*lo,*hi,len(frames))
for vertices,uv,tris in frames:
    low=tuple(min(v[i] for v in vertices) for i in range(3)); high=tuple(max(v[i] for v in vertices) for i in range(3))
    axes=[high[i]-low[i]<256 for i in range(3)]
    out+=struct.pack('>I6hH',2,*low,*high,len(vertices))
    for v in vertices:
        for i in range(3): out+=struct.pack('>b',v[i]-low[i]-128) if axes[i] else struct.pack('>h',v[i])
    for t in uv:out+=struct.pack('>2h',*t)
    out+=struct.pack('>HHHHH',0,len(tris),1,0,len(tris))
    for tri in tris:
        for index in tri:out+=struct.pack('>B' if len(vertices)<=256 else '>H', index)
(root/'res/classic_zombie.3d2').write_bytes(out)
print('Generated original low-poly classic zombie with two gait poses')
