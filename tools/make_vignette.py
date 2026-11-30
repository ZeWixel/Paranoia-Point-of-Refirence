#!/usr/bin/env python3
"""Create a subtle transparent J2ME vignette, with a curved lower border."""
from pathlib import Path
from PIL import Image
import math
image = Image.new('RGBA', (128, 128))
for y in range(128):
    for x in range(128):
        nx, ny = abs(x - 63.5) / 63.5, abs(y - 63.5) / 63.5
        # Transparent centre, increasing darkness at the outer edges.
        edge = max(0.0, max(nx, ny) - 0.64) / 0.36
        corner = max(0.0, math.sqrt(nx*nx + ny*ny) - 1.05)
        lower = max(0.0, (y - (120 - 8 * (1 - nx*nx))) / 8.0)
        alpha = int(min(210, 95*edge*edge + 65*corner + 170*lower))
        image.putpixel((x,y),(0,0,0,alpha))
image.save(Path(__file__).resolve().parents[1]/'res/vignette.png', optimize=True)
