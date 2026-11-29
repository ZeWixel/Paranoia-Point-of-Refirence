#!/usr/bin/env python3
"""Add mottled blood tones to the inherited zombie skin texture (temporary art)."""
from pathlib import Path
from PIL import Image
import random
root=Path(__file__).resolve().parents[1]
image=Image.open(root/'res/zombie.bmp').convert('RGB')
rng=random.Random(891)
for y in range(image.height):
    for x in range(image.width):
        r,g,b=image.getpixel((x,y))
        # Affect skin-toned regions, leaving dark clothing largely unchanged.
        if r > 40 and r > g*1.10 and r > b*1.08 and rng.randrange(5) < 3:
            image.putpixel((x,y),(min(255, int(r*0.75+40)), int(g*0.50), int(b*0.48)))
image.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).save(root/'res/crawler.bmp','BMP')
print('Generated temporary crawler texture from inherited zombie texture')
