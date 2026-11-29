#!/usr/bin/env python3
"""Cut partial first-person weapons from the user-supplied screenshot collage.

Masks are hand traced because the original screenshots include backgrounds and
HUD borders. These are low-resolution, incomplete source sprites, not full art.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageEnhance
root=Path(__file__).resolve().parents[1]
source=Image.open(root/'screenshots.png').convert('RGBA')
def extract(name, box, outline):
    x0,y0,x1,y1=box
    image=source.crop(box)
    mask=Image.new('L',image.size,0)
    ImageDraw.Draw(mask).polygon([(x-x0,y-y0) for x,y in outline],fill=255)
    rgb=ImageEnhance.Brightness(image.convert('RGB')).enhance(1.25)
    rgb.putalpha(mask)
    rgb.save(root/'res'/name,optimize=True)
extract('reference_pistol.png', (411,192,471,251), [
    (413,200),(414,195),(419,194),(427,196),(442,202),(457,207),
    (462,210),(464,221),(462,228),(457,233),(465,239),(469,245),
    (462,249),(450,246),(437,240),(426,234),(420,228),(416,218)])
extract('reference_rifle.png',(147,169,240,251),[
    (149,174),(153,171),(157,174),(159,179),(172,179),(183,181),
    (184,185),(179,188),(190,197),(207,208),(224,218),(239,226),
    (239,247),(233,250),(219,248),(201,245),(183,240),(161,234),
    (151,229),(150,222),(154,212),(158,204),(160,192),(154,187),
    (150,183)])
print('Extracted two partial reference weapon sprites')
