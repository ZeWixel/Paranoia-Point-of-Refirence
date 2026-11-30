#!/usr/bin/env python3
"""Hand-authored low-poly zombie with eight poses and a reference-derived atlas.

Geometry is original. The atlas uses small crops from the zombie in the
user-provided screenshots.png, with necessarily limited source detail.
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
# Sample directly from the in-game figure. The inset rectangles avoid the
# crosshair and background as far as the tiny source allows. Each is scaled
# into the existing 64px atlas layout, preserving the model's UV contract.
reference=Image.open(root/'screenshots.png').convert('RGB')
for box, xy in [((87,367,104,389),(0,0)),
                ((83,391,106,419),(64,0)),
                ((82,427,105,465),(0,64)),
                ((65,410,72,426),(64,64))]:
    atlas.paste(reference.crop(box).resize((64,64),Image.Resampling.LANCZOS),xy)
atlas.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).save(root/'res/classic_zombie.bmp','BMP')

# Eight shared-topology key poses: shoulder sway, elbow bends, knees and
# staggered foot lift. The motion is baked to avoid per-frame allocations.
import math
from enemy_mesh import Mesh, write

def mesh(phase, attack=0):
    m=Mesh()
    sway=math.sin(phase)
    twist=math.cos(phase)*14
    bob=abs(sway)*16
    # Tapered body and head. A separate neck prevents a cuboid silhouette.
    m.segment((0,730+bob,-20),(0,1380+bob,15),195,245,95,125,1,8)
    m.segment((0,1355+bob,15),(twist,1500+bob,25),75,78,65,75,3)
    m.segment((twist,1470+bob,25),(twist,1770,35),100,118,85,100,3,8,face_tile=0)
    for side in (-1,1):
        swing=side*sway
        # Limbs overlap at the joints while moving in opposite directions.
        shoulder=(side*235,1325+bob,5)
        elbow=(side*300,1060+bob+160*attack,-65+swing*95+150*attack)
        wrist=(side*320,820+bob+350*attack,15+swing*155+370*attack)
        hand=(side*320,735+bob+400*attack,45+swing*155+430*attack)
        m.segment(elbow,shoulder,76,92,72,85,1)
        m.segment(wrist,elbow,58,75,60,72,1)
        m.segment(hand,wrist,55,61,55,60,3)
        hip=(side*105,780+bob,-20)
        knee=(side*120,415+bob,-swing*105)
        foot=(side*120,85+max(0,swing)*45,-swing*190)
        m.segment(knee,hip,86,103,78,95,2)
        m.segment(foot,knee,72,86,67,78,2)
        m.segment((side*120,55+max(0,swing)*45,foot[2]-75),
                  (side*120,55+max(0,swing)*45,foot[2]+105),70,65,45,40,2)
    return m
frames=[mesh(2*math.pi*i/8) for i in range(8)]
frames += [mesh(0, amount) for amount in (0, .45, 1, .35)]
write(root/'res/classic_zombie.3d2',frames)
print('Generated faceted classic zombie with gait and attack poses')
