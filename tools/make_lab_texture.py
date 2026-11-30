#!/usr/bin/env python3
"""Build a J2ME-friendly 256x256 atlas from credited CC0 concrete photos."""
from pathlib import Path
from PIL import Image, ImageEnhance, ImageOps, ImageDraw
from seamless import seamless
root = Path(__file__).resolve().parents[1]
base = root / 'assets/textures'
wall = Image.open(base / 'chipped_concrete_256.png').convert('RGB').resize((64,64), Image.Resampling.LANCZOS)
floor = Image.open(base / 'concrete_floor_03_256.png').convert('RGB').resize((64,64), Image.Resampling.LANCZOS)
def tinted(image, colour, strength, brightness):
    gray = ImageOps.grayscale(image).convert('RGB')
    return ImageEnhance.Brightness(Image.blend(gray, Image.new('RGB', image.size, colour), strength)).enhance(brightness)
plaster = tinted(wall, (115, 113, 97), .35, .90)
stone = tinted(wall, (72, 76, 75), .30, .75)
metal = tinted(wall, (67, 65, 56), .40, .70)
paint = tinted(wall, (42, 63, 77), .55, .75)
ceiling = tinted(floor, (48, 52, 54), .35, .70)
# Four large alternating squares across the 62-pixel sampled interior. The
# checker pattern wraps naturally; it must not be blurred across its edges.
checker_base = seamless(tinted(floor, (110,112,106), .30, .85))
checker=Image.new('RGB',(64,64))
for y in range(64):
    for x in range(64):
        xx=(x-1)%62; yy=(y-1)%62
        col=checker_base.getpixel((xx+1,yy+1))
        dark=((xx*4//62)+(yy*4//62))%2
        # Narrow mortar lines at actual tile boundaries, not a blurry blend.
        grout=(xx*4%62 < 4 or yy*4%62 < 4)
        factor=.48 if dark else .92
        if grout: factor*=.65
        checker.putpixel((x,y),tuple(round(v*factor) for v in col))
# Painted steel seams, piping and ceiling panel joins.
d = ImageDraw.Draw(metal)
for y in (1,31,62): d.line((0,y,63,y),fill=(36,38,36),width=2)
for x in (3,60):
    for y in (6,26,37,58): d.point((x,y),fill=(137,124,98))
d = ImageDraw.Draw(ceiling)
for y in (0,32,63): d.line((0,y,63,y),fill=(26,28,27),width=2)
for x in (0,63): d.line((x,0,x,63),fill=(26,28,27))
lamp=Image.new('RGB',(64,64),(25,28,29))
d=ImageDraw.Draw(lamp)
d.rectangle((4,7,59,56),fill=(45,48,45),outline=(95,95,80),width=2)
d.rectangle((9,25,54,38),fill=(184,183,153),outline=(97,98,84),width=2)
d.line((14,31,49,31),fill=(226,220,188),width=2)
# Separate material tiles for cabinets, drums and pipes, all retaining photo detail.
cabinet=tinted(wall,(66,75,70),.65,.75)
d=ImageDraw.Draw(cabinet)
d.rectangle((1,1,62,62),outline=(19,23,21),width=2)
d.line((32,2,32,61),fill=(28,32,30),width=2)
d.rectangle((26,26,28,36),fill=(157,148,119))
d.rectangle((36,26,38,36),fill=(157,148,119))
# Match the rusted drum tile used in the test room atlas.
# Generate the test atlas first with make_test_room.py, then copy its tile.
barrel=Image.open(root/'res/test_room.bmp').convert('RGB').crop((0,64,64,128))
pipe=tinted(wall,(76,78,73),.55,.7)
d=ImageDraw.Draw(pipe)
for y in (7,22,37,52):
    d.rectangle((0,y,63,y+5),fill=(38,42,40))
    d.line((0,y+1,63,y+1),fill=(114,119,107))
# The first screenshot contains only small unobstructed samples. These crops
# deliberately avoid the HUD, weapon, door and barrel; they are perspective-
# distorted reference material, not recovered original game textures.
reference = Image.open(root / 'screenshots.png').convert('RGB')
def reference_tile(box):
    return reference.crop(box).resize((64,64), Image.Resampling.LANCZOS)
entry_floor = reference_tile((5, 164, 78, 193))
entry_ceiling = reference_tile((30, 18, 100, 57))
entry_wall = reference_tile((4, 78, 43, 143))
# Door panel shares the reference-based texture with the movable door.
door=Image.open(root/'res/industrial_door.bmp').convert('RGB').resize((64,64),Image.Resampling.LANCZOS)
# Use 4x4 atlas so new materials do not affect the separate door atlas.
atlas=Image.new('RGB',(256,256),(30,30,30))
for index,image in enumerate([plaster,stone,metal,checker,paint,ceiling,lamp,cabinet,barrel,pipe,entry_floor,entry_ceiling,entry_wall,door]):
    # Architectural surfaces repeat; individual lamp, cabinet and drum images
    # intentionally retain their designed edges and are not tiling materials.
    if index in (0,1,2,4,5,9,10,11,12): image=seamless(image)
    atlas.paste(image,((index%4)*64,(index//4)*64))
atlas.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).save(root/'res/lab_materials.bmp','BMP')
print('Generated photographic lab material atlas')
