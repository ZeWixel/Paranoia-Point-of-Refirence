#!/usr/bin/env python3
"""Build a small crawler atlas using samples from the provided screenshots."""
from pathlib import Path
from PIL import Image, ImageDraw
import random
root=Path(__file__).resolve().parents[1]
rng=random.Random(9127)
im=Image.new('RGB',(128,128)); bases=[(146,126,108),(59,62,46),(96,35,29),(141,117,99)]
for tile,base in enumerate(bases):
    ox=(tile%2)*64; oy=(tile//2)*64
    for y in range(64):
        for x in range(64):
            noise=rng.randrange(-21,22)
            im.putpixel((ox+x,oy+y),tuple(max(0,min(255,c+noise)) for c in base))
d=ImageDraw.Draw(im)
# Sickly human face with deep sockets and mouth.
d.polygon([(4,0),(59,0),(62,25),(56,55),(46,63),(17,63),(6,54),(1,25)],fill=(139,119,104))
for _ in range(270):
    x=rng.randrange(4,60); y=rng.randrange(1,63)
    d.point((x,y),fill=rng.choice([(108,91,80),(160,138,121),(126,101,89),(152,126,108)]))
d.polygon([(7,22),(26,23),(24,31),(9,31)],fill=(37,29,27));d.polygon([(38,23),(57,22),(55,31),(40,31)],fill=(37,29,27))
d.line((32,26,29,42,34,43),fill=(80,62,54),width=2)
d.polygon([(17,48),(48,47),(45,55),(20,56)],fill=(49,28,25))
for x in range(20,46,5):d.line((x,49,x+1,52),fill=(171,155,135))
# Camouflage and irregular dark red stains on torn fatigues.
for _ in range(120):
    x=rng.randrange(64,128);y=rng.randrange(64);r=rng.randrange(1,5)
    d.ellipse((x-r,y-r,x+r,y+r),fill=rng.choice([(43,46,33),(76,75,54),(86,75,49),(53,48,37)]))
for _ in range(30):
    x=rng.randrange(64,128); y=rng.randrange(64);r=rng.randrange(1,5)
    d.ellipse((x-r,y-r,x+r,y+r),fill=rng.choice([(75,28,24),(93,34,27),(58,23,21)]))
d.line((96,0,96,63),fill=(25,29,23),width=2)
# Ragged stump and bruised exposed skin.
for _ in range(160):
    x=rng.randrange(64);y=rng.randrange(64,128);r=rng.randrange(1,4)
    d.ellipse((x-r,y-r,x+r,y+r),fill=rng.choice([(59,23,20),(118,45,34),(143,66,47),(77,27,23)]))
for _ in range(100):
    x=rng.randrange(64,128);y=rng.randrange(64,128)
    d.point((x,y),fill=(103,60,49))
# The crawler reference is tiny and viewed from above; the face and exposed
# skin use the standing zombie in the same collage, not an invented face.
reference=Image.open(root/'screenshots.png').convert('RGB')
for box,xy in [((87,367,104,389),(0,0)),
               ((584,392,600,414),(64,0)),
               ((609,408,620,429),(0,64)),
               ((65,410,72,426),(64,64))]:
    im.paste(reference.crop(box).resize((64,64),Image.Resampling.LANCZOS),xy)
im.quantize(colors=256,method=Image.Quantize.MEDIANCUT,dither=Image.Dither.NONE).save(root/'res/crawler.bmp','BMP')
print('Generated original crawler atlas')
