#!/usr/bin/env python3
"""Author a compact, reference-inspired metro map and its 8-bit atlas.

World geometry, baked light and UVs are generated from scratch; the very small
reference crops are not recovered original textures. Coordinates fit 3D2 shorts.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageEnhance, ImageOps
import struct

root=Path(__file__).resolve().parents[1]; res=root/'res'
ref=Image.open(root/'screenshots.png').convert('RGB')
concrete=Image.open(root/'assets/textures/chipped_concrete_256.png').convert('RGB')
metal=Image.open(root/'assets/textures/green_metal_rust_256.png').convert('RGB')
lab=Image.open(res/'lab_materials.bmp').convert('RGB')
def tile(im): return im.resize((64,64),Image.Resampling.LANCZOS)
brick=tile(ref.crop((484,35,518,195)))
rock=tile(ref.crop((165,303,208,426)))
floor=lab.crop((192,0,256,64))
plain=ImageEnhance.Brightness(tile(concrete)).enhance(.65)
black=Image.new('RGB',(64,64),(5,6,7))
# A coach flank with windows, based on the green-rust photograph and the
# screenshot's blue-green lower band and rusty upper band.
train=tile(metal); train=Image.blend(train,Image.new('RGB',(64,64),(25,70,74)),.55)
d=ImageDraw.Draw(train)
d.rectangle((0,0,63,9),fill=(78,59,49));d.line((0,10,63,10),fill=(20,30,30),width=2)
d.rectangle((7,16,26,37),fill=(4,8,9),outline=(18,27,26),width=2)
d.rectangle((37,16,57,37),fill=(4,8,9),outline=(18,27,26),width=2)
d.line((0,44,63,44),fill=(49,78,74),width=2)
d.line((0,58,63,58),fill=(93,54,43),width=3)
# A luminous, textured portal, not a dynamic light/bloom effect.
door=Image.new('RGB',(64,64),(14,15,16));d=ImageDraw.Draw(door)
d.rectangle((15,2,49,63),fill=(83,86,83),outline=(130,133,130),width=2)
d.rectangle((20,6,44,60),fill=(242,243,235),outline=(185,190,185))
d.line((36,29,36,36),fill=(87,94,91),width=2)
lamp=Image.new('RGB',(64,64),(22,24,24));d=ImageDraw.Draw(lamp)
d.rectangle((5,22,59,42),fill=(155,161,150),outline=(75,78,72));d.rectangle((9,26,55,38),fill=(216,216,192))
atlas=Image.new('RGB',(256,256),(16,16,16))
for i,image in enumerate((brick,rock,floor,plain,black,train,door,lamp)):
    atlas.paste(image,((i%4)*64,(i//4)*64))
atlas.paste(tile(Image.open(res/'industrial_door.bmp').convert('RGB')),(0,128))
ref.crop((241,257,479,484)).resize((160,120),Image.Resampling.LANCZOS).save(res/'preview2.png')
atlas.quantize(colors=256,method=Image.Quantize.MEDIANCUT,dither=Image.Dither.NONE).save(res/'metro_reference.bmp','BMP')

verts=[];uvs=[];colors=[];tris=[]
def face(points, material, light=190, split=True, flip=False):
    if flip: points=list(reversed(points))
    p0,p1,p2,p3=points
    uvec=tuple(p3[i]-p0[i] for i in range(3));vvec=tuple(p1[i]-p0[i] for i in range(3))
    ul=sum(abs(x) for x in uvec);vl=sum(abs(x) for x in vvec)
    assert ul and vl
    step=2000 if split else max(ul,vl)
    def point(u,v): return tuple(p0[i]+uvec[i]*u//ul+vvec[i]*v//vl for i in range(3))
    bu=(material%4)*64+1;bv=(material//4)*64+1
    for u in range(0,ul,step):
        for v in range(0,vl,step):
            du=min(step,ul-u);dv=min(step,vl-v);j=len(verts)
            verts.extend([point(u,v),point(u,v+dv),point(u+du,v+dv),point(u+du,v)])
            uu=bu+(62*du//step if split else 62); vv=bv+(62*dv//step if split else 62)
            uvs.extend([(bu,vv),(bu,bv),(uu,bv),(uu,vv)])
            colors.extend([(light,light,light)]*4);tris.extend([(j,j+1,j+2),(j,j+2,j+3)])

def f(points,material=0,light=190): face(points,material,light)
# Long station concourse: tiled floor, concrete upper walls and ceiling.
f([(-9000,0,4000),(-9000,0,20000),(9000,0,20000),(9000,0,4000)],2)
f([(-9000,3500,20000),(-9000,3500,4000),(9000,3500,4000),(9000,3500,20000)],3,145)
face([(-9000,0,20000),(-9000,3500,20000),(-9000,3500,4000),(-9000,0,4000)],0,185,flip=True)
face([(9000,0,4000),(9000,3500,4000),(9000,3500,20000),(9000,0,20000)],0,185,flip=True)
face([(9000,0,20000),(9000,3500,20000),(-9000,3500,20000),(-9000,0,20000)],0,185,flip=True)
# Entrance bulkhead at the rear of the station.
face([(-1100,0,19980),(-1100,2800,19980),(1100,2800,19980),(1100,0,19980)],8,200,split=False)
# Broken centre opening connects station to the service tunnel.
face([(-9000,0,4000),(-9000,3500,4000),(-3000,3500,4000),(-3000,0,4000)],0,185,flip=True)
face([(3000,0,4000),(3000,3500,4000),(9000,3500,4000),(9000,0,4000)],0,185,flip=True)
face([(-3000,2800,4000),(-3000,3500,4000),(3000,3500,4000),(3000,2800,4000)],0,185,flip=True)
# Main tunnel, with subway-tile walls. The jagged broken wall is at -20500.
f([(-3000,0,-20500),(-3000,0,4000),(3000,0,4000),(3000,0,-20500)],2,150)
f([(-3000,2800,4000),(-3000,2800,-20500),(3000,2800,-20500),(3000,2800,4000)],3,110)
face([(-3000,0,4000),(-3000,2800,4000),(-3000,2800,-20500),(-3000,0,-20500)],0,145,flip=True)
face([(3000,0,-20500),(3000,2800,-20500),(3000,2800,4000),(3000,0,4000)],0,145,flip=True)
# Irregular, genuinely open hole: no face covers its player-height centre.
left=[(0,-1300),(850,-1750),(1800,-1250),(2450,-950)]
right=[(0,1300),(850,1600),(1800,1150),(2450,950)]
for edge,wall in ((left,-3000),(right,3000)):
    for (y0,x0),(y1,x1) in zip(edge,edge[1:]):
        # Trapezoids, not rectangular subdivisions: preserve the jagged edge.
        if wall<0: pts=[(wall,y0,-20500),(wall,y1,-20500),(x1,y1,-20500),(x0,y0,-20500)]
        else: pts=[(x0,y0,-20500),(x1,y1,-20500),(wall,y1,-20500),(wall,y0,-20500)]
        j=len(verts);verts.extend(pts);uvs.extend([(65,127),(65,65),(127,65),(127,127)]);colors.extend([(150,150,150)]*4);tris.extend([(j,j+2,j+1),(j,j+3,j+2)])
face([(-3000,2450,-20500),(-3000,2800,-20500),(3000,2800,-20500),(3000,2450,-20500)],1,145,flip=True)
# Darkness beyond the breach: enclosing black walls instead of relying on an
# uncleared framebuffer; the white door is a bright baked texture at the end.
f([(-3000,0,-32000),(-3000,0,-20500),(3000,0,-20500),(3000,0,-32000)],4,70)
f([(-3000,2800,-20500),(-3000,2800,-32000),(3000,2800,-32000),(3000,2800,-20500)],4,70)
face([(-3000,0,-20500),(-3000,2800,-20500),(-3000,2800,-32000),(-3000,0,-32000)],4,70,flip=True)
face([(3000,0,-32000),(3000,2800,-32000),(3000,2800,-20500),(3000,0,-20500)],4,70,flip=True)
face([(-3000,0,-32000),(-3000,2800,-32000),(3000,2800,-32000),(3000,0,-32000)],4,70,flip=True)
# Bright white door slightly in front of the black wall (no fake hole collision).
face([(-550,0,-31980),(-550,2500,-31980),(550,2500,-31980),(550,0,-31980)],6,255,split=False,flip=True)
# Train at left of station: solid, faceted shell with repeating window panels.
face([(-5500,0,18000),(-5500,2800,18000),(-5500,2800,5500),(-5500,0,5500)],5,205,flip=True)
face([(-9000,0,5500),(-9000,2800,5500),(-5500,2800,5500),(-5500,0,5500)],5,185,flip=True)
face([(-5500,0,18000),(-5500,2800,18000),(-9000,2800,18000),(-9000,0,18000)],5,185,flip=True)
# Ceiling strip lights, made from bright geometry rather than expensive lights.
for z in (16500,11500,6500,-1000,-7000,-14000):
    face([(-500,2790,z+450),(-500,2790,z-450),(500,2790,z-450),(500,2790,z+450)],7,230,split=False)
# 3D2 one-mesh world, two-byte coordinates, vertex colors.
lo=tuple(min(v[i] for v in verts) for i in range(3));hi=tuple(max(v[i] for v in verts) for i in range(3))
assert all(-32768<=a<=32767 and -32768<=b<=32767 for a,b in zip(lo,hi)) and len(verts)<32768
out=bytearray(b'3D2\0')+struct.pack('>Hff6hH',0,256.,256.,*lo,*hi,1)
out+=struct.pack('>I6hH',6,*lo,*hi,len(verts))
for p in verts:out+=struct.pack('>3h',*p)
for uv in uvs:out+=struct.pack('>2h',*uv)
for col in colors:out+=bytes(col)
out+=struct.pack('>HHHHH',0,len(tris),1,0,len(tris))
for tri in tris:out+=struct.pack('>3H',*tri)
(res/'metro_reference.3d2').write_bytes(out)
print('Generated metro:',len(verts),'vertices',len(tris),'triangles',lo,hi)
