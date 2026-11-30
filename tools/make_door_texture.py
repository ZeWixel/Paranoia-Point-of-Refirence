#!/usr/bin/env python3
"""Reference-based worn steel double door, for the two 3D2 door meshes."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageEnhance

root=Path(__file__).resolve().parents[1]
# The original screenshot is tiny and already perspective-distorted. Use its
# painted steel as the underlying surface, then reconstruct the hardware.
sample=Image.open(root/'screenshots.png').convert('RGB').crop((47,92,88,151))
reference=sample.resize((128,128), Image.Resampling.LANCZOS)
metal=Image.open(root/'assets/textures/green_metal_rust_256.png').convert('RGB').resize((128,128),Image.Resampling.LANCZOS)
# Photographic scratches and rust restore the detail lost in the tiny crop.
im=Image.blend(metal,reference,0.22)
im=ImageEnhance.Contrast(im).enhance(1.08)
im=ImageEnhance.Brightness(im).enhance(1.12)
d=ImageDraw.Draw(im)
# Dark, recessed frame and two worn leaves; narrow highlights suggest depth.
d.rectangle((0,0,127,127),outline=(19,28,27),width=4)
d.rectangle((4,4,123,123),outline=(91,102,91),width=1)
d.line((63,5,63,122),fill=(17,26,25),width=3)
d.line((65,6,65,122),fill=(104,113,101),width=1)
for x in (8,59,68,119):
    d.line((x,7,x,119),fill=(48,65,59),width=1)
for y in (8,119): d.line((7,y,120,y),fill=(46,59,54),width=1)
# A pair of short steel pull handles with mounting plates and bolts.
for x in (52,75):
    d.rectangle((x-3,53,x+3,78),fill=(26,38,35),outline=(91,102,91))
    d.line((x,56,x,75),fill=(158,161,143),width=2)
    d.point((x,52),fill=(167,168,148)); d.point((x,79),fill=(167,168,148))
for x in (8,59,69,119):
    for y in (12,36,92,116):
        d.point((x,y),fill=(125,135,119))
        d.point((x+1,y+1),fill=(22,34,30))
# Small lower kick plates and shallow scraped-metal highlights.
for x0,x1 in ((10,58),(69,117)):
    d.rectangle((x0,103,x1,116),outline=(92,101,87))
    d.line((x0+2,105,x1-2,105),fill=(114,120,103))
im.quantize(colors=256,method=Image.Quantize.MEDIANCUT,dither=Image.Dither.NONE).save(root/'res/industrial_door.bmp','BMP')
print('Generated reference-based steel door')
