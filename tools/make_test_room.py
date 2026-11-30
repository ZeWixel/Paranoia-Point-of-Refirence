#!/usr/bin/env python3
"""Generate a tiny reference-inspired test room and an indexed texture atlas.

3D2 is the engine's compact big-endian format, not a general-purpose exporter.
The room is a single mesh with inward-facing walls, and all positions are in
engine units. The atlas uses CC0 concrete photos and procedural door/metal tiles.
"""
from pathlib import Path
from PIL import Image, ImageEnhance
import random
import struct
import math

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'res'


def atlas():
    # Four 64x64 tiles: concrete, green door, rusted metal, checker floor.
    rng = random.Random(1107)
    bases = [(83, 82, 71), (31, 88, 76), (74, 62, 48), (81, 80, 77)]
    palette = []
    for base in bases:
        for level in range(64):
            delta = level - 32
            palette.append(tuple(max(0, min(255, c + delta)) for c in base))
    pixels = []
    for y in range(128):
        row = []
        for x in range(128):
            tile = (x // 64) + 2 * (y // 64)
            xx, yy = x % 64, y % 64
            level = 32 + rng.randrange(-9, 10)
            if tile == 0 and (yy % 32 == 0 or (xx + (yy // 32 % 2) * 32) % 64 == 0): level -= 16
            if tile == 1 and (xx in (0, 2, 31, 32, 62, 63) or yy in (0, 2, 61, 63)): level -= 20
            if tile == 2 and (yy % 22 in (0, 1, 2)): level -= 17
            if tile == 3 and ((xx // 16 + yy // 16) % 2): level -= 22
            row.append(tile * 64 + max(0, min(63, level)))
        pixels.append(bytes(row))
    offset = 14 + 40 + 256 * 4
    header = b'BM' + struct.pack('<IHHI', offset + 128 * 128, 0, 0, offset)
    header += struct.pack('<IiiHHIIiiII', 40, 128, 128, 1, 8, 0, 128 * 128, 2835, 2835, 256, 0)
    table = b''.join(bytes((b, g, r, 0)) for r, g, b in palette)
    output = RES / 'test_room.bmp'
    output.write_bytes(header + table + b''.join(reversed(pixels)))
    # Replace procedural concrete/floor with CC0 photographic materials.
    image = Image.open(output).convert('RGB')
    for source, xy in [('chipped_concrete_256.png', (0, 0)), ('concrete_floor_03_256.png', (64, 64))]:
        tex = Image.open(ROOT / 'assets' / 'textures' / source).convert('RGB')
        tex = ImageEnhance.Brightness(tex.resize((64, 64), Image.Resampling.LANCZOS)).enhance(0.72)
        image.paste(tex, xy)
    image.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).save(output, 'BMP')


def geometry(mission=False):
    verts, uvs, tris, colors = [], [], [], []
    # A 62-pixel tile spans 2000 world units in both directions, across all
    # surfaces. Atlas sub-rectangles cannot repeat independently in M3G, so
    # geometry is split at the tile boundaries instead of repeating the atlas.
    tile_world = 2000
    uv_span = 62 if mission else 124  # 62 texels, in atlas UV units

    def quad(points, tile, flip=False):
        if flip:
            points = list(reversed(points))
        p0, p1, p2, p3 = points
        u_vec = tuple(p3[i] - p0[i] for i in range(3))
        v_vec = tuple(p1[i] - p0[i] for i in range(3))
        # The authored surfaces are axis-aligned rectangles.
        u_len, v_len = sum(map(abs, u_vec)), sum(map(abs, v_vec))
        assert u_len and v_len
        def point(u, v):
            return tuple(p0[i] + u_vec[i] * u // u_len + v_vec[i] * v // v_len for i in range(3))
        base_u = (tile % 4) * 64 + 1 if mission else (tile % 2) * 128 + 2
        base_v = (tile // 4) * 64 + 1 if mission else (tile // 2) * 128 + 2
        for u in range(0, u_len, tile_world):
            du = min(tile_world, u_len - u)
            for v in range(0, v_len, tile_world):
                dv = min(tile_world, v_len - v)
                start = len(verts)
                verts.extend([point(u,v), point(u,v+dv), point(u+du,v+dv), point(u+du,v)])
                if mission:
                    # Baked vertex lighting: ambient plus local ceiling lamps.
                    for px,py,pz in verts[-4:]:
                        intensity = 0.48
                        for lx,ly,lz,radius in [(0,3100,2600,10500),(0,3300,-15500,8500),(0,2650,-22000,5200),(0,2650,-24500,5200),(0,3450,-29000,6500),(6500,3200,-17000,5500),(-23000,3300,-17000,9500),(-12000,3300,-17000,8500),(15500,3300,-17000,8000),(25500,3300,-17000,7000)]:
                            distance = math.sqrt((px-lx)**2 + (py-ly)**2 + (pz-lz)**2)
                            intensity += max(0.0, 1.0-distance/radius) * 0.42
                        level = int(255 * min(1.0, intensity))
                        colors.append((level, level, int(level * 0.96)))
                # Partial edge tiles sample only the matching part of the image.
                uu = base_u + uv_span * du // tile_world
                vv = base_v + uv_span * dv // tile_world
                uvs.extend([(base_u,vv), (base_u,base_v), (uu,base_v), (uu,vv)])
                tris.extend([(start,start+1,start+2), (start,start+2,start+3)])

    # M3G front faces point toward the interior. Reverse vertical faces and
    # barrel faces, whose authored points otherwise point the wrong way.
    rear = 6500 if mission else 8000
    quad([(-5000,0,-8000),(-5000,0,rear),(5000,0,rear),(5000,0,-8000)], 10 if mission else 3)
    quad([(-5000,3600,rear),(-5000,3600,-8000),(5000,3600,-8000),(5000,3600,rear)], 11 if mission else 0)
    quad([(-5000,0,rear),(-5000,3600,rear),(-5000,3600,-8000),(-5000,0,-8000)], 12 if mission else 0, True)
    quad([(5000,0,-8000),(5000,3600,-8000),(5000,3600,rear),(5000,0,rear)], 12 if mission else 0, True)
    # End wall around a real opening. The passage is 2200 units wide.
    quad([(-5000,0,-8000),(-5000,3600,-8000),(-1100,3600,-8000),(-1100,0,-8000)], 12 if mission else 0, True)
    quad([(1100,0,-8000),(1100,3600,-8000),(5000,3600,-8000),(5000,0,-8000)], 12 if mission else 0, True)
    quad([(-1100,2800,-8000),(-1100,3600,-8000),(1100,3600,-8000),(1100,2800,-8000)], 12 if mission else 0, True)
    # Short passage behind the door, with inward-facing surfaces.
    quad([(-1100,0,-12000),(-1100,0,-8000),(1100,0,-8000),(1100,0,-12000)], 10 if mission else 3)
    quad([(-1100,2800,-8000),(-1100,2800,-12000),(1100,2800,-12000),(1100,2800,-8000)], 11 if mission else 0)
    quad([(-1100,0,-8000),(-1100,2800,-8000),(-1100,2800,-12000),(-1100,0,-12000)], 12 if mission else 0, True)
    quad([(1100,0,-12000),(1100,2800,-12000),(1100,2800,-8000),(1100,0,-8000)], 12 if mission else 0, True)
    if not mission:
        quad([(-1100,0,-12000),(-1100,2800,-12000),(1100,2800,-12000),(1100,0,-12000)], 12 if mission else 0, True)
    if mission:
        # Recessed entrance behind the spawn: the closed door represents where
        # the squad entered, rather than placing the player beside a blank wall.
        quad([(5000,0,rear),(5000,3600,rear),(1100,3600,rear),(1100,0,rear)],12,True)
        quad([(-1100,0,rear),(-1100,3600,rear),(-5000,3600,rear),(-5000,0,rear)],12,True)
        quad([(1100,2800,rear),(1100,3600,rear),(-1100,3600,rear),(-1100,2800,rear)],12,True)
        quad([(-1100,0,rear),(-1100,0,7000),(1100,0,7000),(1100,0,rear)],10)
        quad([(-1100,2800,7000),(-1100,2800,rear),(1100,2800,rear),(1100,2800,7000)],11)
        quad([(-1100,0,7000),(-1100,2800,7000),(-1100,2800,rear),(-1100,0,rear)],12,True)
        quad([(1100,0,rear),(1100,2800,rear),(1100,2800,7000),(1100,0,7000)],12,True)
    else:
        quad([(5000,0,rear),(5000,3600,rear),(-5000,3600,rear),(-5000,0,rear)],0,True)
    # Six-sided upright drum: radius 500, solid sides and a closed top.
    # The ring is counterclockwise viewed from above. Side faces point out.
    cx, cz, y = 2800, -4000, 1400
    ring = [(cx+500,cz), (cx+250,cz+433), (cx-250,cz+433),
            (cx-500,cz), (cx-250,cz-433), (cx+250,cz-433)]
    tile = 8 if mission else 2
    for i in range(6):
        x0,z0 = ring[i]; x1,z1 = ring[(i+1)%6]
        quad([(x0,0,z0),(x0,y,z0),(x1,y,z1),(x1,0,z1)], tile)
    # Three fan quads cover the hexagonal lid without extending the collision
    # surface outside the footprint. Distinct vertices retain simple UVs.
    base_u = (tile % 4)*64+1 if mission else (tile % 2)*128+2
    base_v = (tile // 4)*64+1 if mission else (tile // 2)*128+2
    for i in (0,2,4):
        points = [(cx,y,cz)] + [(ring[j%6][0],y,ring[j%6][1]) for j in (i+2,i+1,i)]
        start=len(verts)
        verts.extend(points)
        uvs.extend([(base_u+15,base_v+15),(base_u+30,base_v+15),
                    (base_u+30,base_v),(base_u,base_v)])
        tris.extend([(start,start+1,start+2),(start,start+2,start+3)])
        if mission:
            for px,py,pz in points:
                intensity=0.48
                for lx,ly,lz,radius in [(0,3100,2600,10500),(0,3300,-15500,8500),(0,2650,-22000,5200),(0,2650,-24500,5200),(0,3450,-29000,6500),(6500,3200,-17000,5500),(-23000,3300,-17000,9500),(-12000,3300,-17000,8500),(15500,3300,-17000,8000),(25500,3300,-17000,7000)]:
                    intensity += max(0.0, 1.0-math.sqrt((px-lx)**2+(py-ly)**2+(pz-lz)**2)/radius)*0.42
                level=int(255*min(1.0,intensity))
                colors.append((level,level,int(level*.96)))
    if mission:
        # Second chamber beyond the passage. An open throat at z=-12000
        # connects it to the first room; the rest of that wall faces inward.
        quad([(-4000,0,-20000),(-4000,0,-12000),(4000,0,-12000),(4000,0,-20000)], 3)
        quad([(-4000,3600,-12000),(-4000,3600,-20000),(4000,3600,-20000),(4000,3600,-12000)], 0)
        # Opening to the western laboratory wing.
        quad([(-4000,0,-12000),(-4000,3600,-12000),(-4000,3600,-16000),(-4000,0,-16000)],0,True)
        quad([(-4000,0,-18000),(-4000,3600,-18000),(-4000,3600,-20000),(-4000,0,-20000)],0,True)
        quad([(-4000,2800,-16000),(-4000,3600,-16000),(-4000,3600,-18000),(-4000,2800,-18000)],0,True)
        # East doorway opens into a side equipment store, not a painted-on door.
        quad([(4000,0,-20000),(4000,3600,-20000),(4000,3600,-18000),(4000,0,-18000)], 0, True)
        quad([(4000,0,-16000),(4000,3600,-16000),(4000,3600,-12000),(4000,0,-12000)], 0, True)
        quad([(4000,2800,-18000),(4000,3600,-18000),(4000,3600,-16000),(4000,2800,-16000)], 0, True)
        # Store room, floor and ceiling plus walls facing its interior.
        quad([(4000,0,-19000),(4000,0,-15000),(9000,0,-15000),(9000,0,-19000)],3)
        quad([(4000,3600,-15000),(4000,3600,-19000),(9000,3600,-19000),(9000,3600,-15000)],5)
        # Opening through the storeroom into the eastern wing.
        quad([(9000,0,-19000),(9000,3600,-19000),(9000,3600,-18000),(9000,0,-18000)],0,True)
        quad([(9000,0,-16000),(9000,3600,-16000),(9000,3600,-15000),(9000,0,-15000)],0,True)
        quad([(9000,2800,-18000),(9000,3600,-18000),(9000,3600,-16000),(9000,2800,-16000)],0,True)
        quad([(4000,0,-19000),(4000,3600,-19000),(9000,3600,-19000),(9000,0,-19000)],0,True)
        quad([(9000,0,-15000),(9000,3600,-15000),(4000,3600,-15000),(4000,0,-15000)],0,True)
        quad([(4000,0,-15000),(4000,3600,-15000),(4000,3600,-16000),(4000,0,-16000)],0,True)
        quad([(4000,0,-18000),(4000,3600,-18000),(4000,3600,-19000),(4000,0,-19000)],0,True)
        quad([(4000,2800,-16000),(4000,3600,-16000),(4000,3600,-18000),(4000,2800,-18000)],0,True)
        # Two substantial optional wings. Each partition has a 2000-unit
        # opening; duplicated wall faces keep both sides visible in M3G.
        def wing(x0,x1,join):
            quad([(x0,0,-22000),(x0,0,-12000),(x1,0,-12000),(x1,0,-22000)],3)
            quad([(x0,3600,-12000),(x0,3600,-22000),(x1,3600,-22000),(x1,3600,-12000)],5)
            quad([(x0,0,-22000),(x0,3600,-22000),(x1,3600,-22000),(x1,0,-22000)],0,True)
            quad([(x1,0,-12000),(x1,3600,-12000),(x0,3600,-12000),(x0,0,-12000)],0,True)
            if join=='east':
                quad([(x1,0,-22000),(x1,3600,-22000),(x1,3600,-12000),(x1,0,-12000)],0,True)
            else:
                quad([(x0,0,-12000),(x0,3600,-12000),(x0,3600,-22000),(x0,0,-22000)],0,True)
            # Shared wall: face back into the wing, leaving the same doorway.
            for z0,z1 in [(-22000,-18000),(-16000,-12000)]:
                quad([(x1 if join=='west' else x0,0,z0),(x1 if join=='west' else x0,3600,z0),
                      (x1 if join=='west' else x0,3600,z1),(x1 if join=='west' else x0,0,z1)],0,join=='west')
            x = x1 if join=='west' else x0
            quad([(x,2800,-18000),(x,3600,-18000),(x,3600,-16000),(x,2800,-16000)],0,join=='west')
            for px in ((-20000,-12000) if join=='west' else (15000,22000)):
                for z0,z1,y0,y1 in [(-22000,-18000,0,3600),(-16000,-12000,0,3600),(-18000,-16000,2800,3600)]:
                    pts=[(px,y0,z0),(px,y1,z0),(px,y1,z1),(px,y0,z1)]
                    quad(pts,0);quad(pts,0,True)
            for lx in ((-24000,-16000,-8000) if join=='west' else (12000,18500,25500)):
                quad([(lx-700,3590,-16600),(lx-700,3590,-17400),(lx+700,3590,-17400),(lx+700,3590,-16600)],6)
        wing(-28500,-4000,'west')
        wing(9000,28500,'east')
        # Opening from the second room into a longer tiled corridor.
        quad([(-4000,0,-20000),(-4000,3600,-20000),(-1400,3600,-20000),(-1400,0,-20000)], 0, True)
        quad([(1400,0,-20000),(1400,3600,-20000),(4000,3600,-20000),(4000,0,-20000)], 0, True)
        quad([(-1400,2800,-20000),(-1400,3600,-20000),(1400,3600,-20000),(1400,2800,-20000)], 0, True)
        # Corridor ends in a third room. Blue lower walls echo the reference.
        quad([(-1400,0,-26000),(-1400,0,-20000),(1400,0,-20000),(1400,0,-26000)], 3)
        quad([(-1400,2800,-20000),(-1400,2800,-26000),(1400,2800,-26000),(1400,2800,-20000)], 5)
        for y0,y1,tile in [(0,1000,4),(1000,2800,0)]:
            quad([(-1400,y0,-20000),(-1400,y1,-20000),(-1400,y1,-26000),(-1400,y0,-26000)],tile,True)
            quad([(1400,y0,-26000),(1400,y1,-26000),(1400,y1,-20000),(1400,y0,-20000)],tile,True)
        # Back laboratory, with an unobstructed 2800-unit opening.
        quad([(-4000,0,-32000),(-4000,0,-26000),(4000,0,-26000),(4000,0,-32000)],3)
        quad([(-4000,3600,-26000),(-4000,3600,-32000),(4000,3600,-32000),(4000,3600,-26000)],5)
        quad([(-4000,0,-26000),(-4000,3600,-26000),(-4000,3600,-32000),(-4000,0,-32000)],0,True)
        quad([(4000,0,-32000),(4000,3600,-32000),(4000,3600,-26000),(4000,0,-26000)],0,True)
        # A framed, recessed exit bulkhead terminates the route. The level
        # transition point sits in front of it; the visible panel stays shut.
        quad([(-4000,0,-32000),(-4000,3600,-32000),(-1100,3600,-32000),(-1100,0,-32000)],1,True)
        quad([(1100,0,-32000),(1100,3600,-32000),(4000,3600,-32000),(4000,0,-32000)],1,True)
        quad([(-1100,2800,-32000),(-1100,3600,-32000),(1100,3600,-32000),(1100,2800,-32000)],1,True)
        quad([(-1100,0,-32500),(-1100,0,-32000),(1100,0,-32000),(1100,0,-32500)],3)
        quad([(-1100,2800,-32000),(-1100,2800,-32500),(1100,2800,-32500),(1100,2800,-32000)],5)
        quad([(-1100,0,-32000),(-1100,2800,-32000),(-1100,2800,-32500),(-1100,0,-32500)],1,True)
        quad([(1100,0,-32500),(1100,2800,-32500),(1100,2800,-32000),(1100,0,-32000)],1,True)
        quad([(4000,0,-26000),(4000,3600,-26000),(1400,3600,-26000),(1400,0,-26000)],0,True)
        quad([(-1400,0,-26000),(-1400,3600,-26000),(-4000,3600,-26000),(-4000,0,-26000)],0,True)
        quad([(1400,2800,-26000),(1400,3600,-26000),(-1400,3600,-26000),(-1400,2800,-26000)],0,True)
        quad([(4000,0,-12000),(4000,3600,-12000),(1100,3600,-12000),(1100,0,-12000)], 0, True)
        quad([(-1100,0,-12000),(-1100,3600,-12000),(-4000,3600,-12000),(-4000,0,-12000)], 0, True)
        quad([(1100,2800,-12000),(1100,3600,-12000),(-1100,3600,-12000),(-1100,2800,-12000)], 0, True)
        # A single UV-mapped panel per doorway: never repeat door hardware.
        def doorway_panel(points):
            start=len(verts)
            verts.extend(points)
            # Atlas tile 13: one complete door image, inset from neighbouring tiles.
            uvs.extend([(65 if x < 0 else 127, 255 if y == 0 else 193) for x,y,z in points])
            tris.extend([(start,start+1,start+2),(start,start+2,start+3)])
            colors.extend([(205,205,196)]*4)
        doorway_panel([(1100,0,7000),(-1100,0,7000),(-1100,2800,7000),(1100,2800,7000)])
        doorway_panel([(1100,0,-32500),(1100,2800,-32500),(-1100,2800,-32500),(-1100,0,-32500)])
        # Low equipment crate against the right-hand wall.
        x0,x1,z0,z1,y = 2500,3500,-14000,-12500,1000
        quad([(x0,0,z1),(x0,y,z1),(x1,y,z1),(x1,0,z1)], 2, True)
        quad([(x1,0,z0),(x1,y,z0),(x0,y,z0),(x0,0,z0)], 2, True)
        quad([(x0,0,z0),(x0,y,z0),(x0,y,z1),(x0,0,z1)], 2, True)
        quad([(x1,0,z1),(x1,y,z1),(x1,y,z0),(x1,0,z0)], 2, True)
        quad([(x0,y,z1),(x0,y,z0),(x1,y,z0),(x1,y,z1)], 2, True)


        # Cabinets and overhead utility beams, keeping the main route clear.
        def block(x0, x1, y0, y1, z0, z1, tile):
            quad([(x0,y0,z1),(x0,y1,z1),(x1,y1,z1),(x1,y0,z1)],tile,True)
            quad([(x1,y0,z0),(x1,y1,z0),(x0,y1,z0),(x0,y0,z0)],tile,True)
            quad([(x0,y0,z0),(x0,y1,z0),(x0,y1,z1),(x0,y0,z1)],tile,True)
            quad([(x1,y0,z1),(x1,y1,z1),(x1,y1,z0),(x1,y0,z0)],tile,True)
            quad([(x0,y1,z1),(x0,y1,z0),(x1,y1,z0),(x1,y1,z1)],tile,True)
        # Reworked entry: low partitions make the second chamber read as an
        # abandoned checkpoint, while preserving a 5600-unit central lane.
        # At the next doorway, shallow masonry jambs frame the narrow hall.
        block(-4000,-2800,0,1600,-15100,-14400,2)
        block(2800,4000,0,1600,-15100,-14400,2)
        block(-1650,-1450,0,2800,-20250,-20000,1)
        block(1450,1650,0,2800,-20250,-20000,1)
        # Ceiling ribs and broken wall projections are outside the walking lane.
        block(-5000,-4600,2900,3400,-6000,5000,2)
        block(4600,5000,2900,3400,-6000,5000,2)
        block(-1400,-1220,0,1500,-25100,-24400,1)
        block(1220,1400,0,1100,-22500,-21700,1)
        block(7700,8700,0,2100,-18500,-17000,7)
        block(-3650,-2750,0,2100,-30000,-28000,7)
        block(2750,3650,0,1400,-31000,-29500,7)
        # Parallel utility pipes and vents just inside the corridor wall.
        for y in (2180, 2400):
            block(-1390,-1300,y,y+90,-25300,-20700,9)
            block(1300,1390,y,y+90,-25300,-20700,9)
        # Down-facing light panels, with the same square texel density.
        for z in (-22000,-24500):
            quad([(-700,2790,z+400),(-700,2790,z-400),(700,2790,z-400),(700,2790,z+400)],6)
        quad([(-700,3590,-28600),(-700,3590,-29400),(700,3590,-29400),(700,3590,-28600)],6)

    def write_mesh(filename):
        assert len(verts) <= 32767
        lo = tuple(min(v[i] for v in verts) for i in range(3))
        hi = tuple(max(v[i] for v in verts) for i in range(3))
        byte_axes = [hi[i] - lo[i] < 256 for i in range(3)]
        data = bytearray(b'3D2\0')
        data += struct.pack('>Hff6hH', 0, 256.0, 256.0, *lo, *hi, 1)
        data += struct.pack('>I6hH', 6 if mission else 2, *lo, *hi, len(verts))
        for point in verts:
            for i, value in enumerate(point):
                data += struct.pack('>b', value - lo[i] - 128) if byte_axes[i] else struct.pack('>h', value)
        for uv in uvs: data += struct.pack('>2h', *uv)
        if mission:
            assert len(colors) == len(verts)
            for color in colors: data += bytes(color)
        data += struct.pack('>HHHHH', 0, len(tris), 1, 0, len(tris))
        for tri in tris:
            data += bytes(tri) if len(verts) <= 256 else struct.pack('>3H', *tri)
        (RES / filename).write_bytes(data)

    write_mesh('lab_entry.3d2' if mission else 'test_room.3d2')
    if mission: return
    verts[:], uvs[:], tris[:] = [], [], []
    # The sliding panel is a single, double-sided door, not four repeating
    # pieces. It maps the full 128x128 door texture once on each side.
    verts.extend([(1100,0,-7970),(1100,2800,-7970),(-1100,2800,-7970),(-1100,0,-7970),
                  (-1100,0,-7970),(-1100,2800,-7970),(1100,2800,-7970),(1100,0,-7970)])
    uvs.extend([(254,254),(254,2),(2,2),(2,254),(254,254),(254,2),(2,2),(2,254)])
    tris.extend([(0,1,2),(0,2,3),(4,5,6),(4,6,7)])
    write_mesh('test_door.3d2')

if __name__ == '__main__':
    atlas()
    geometry()
    geometry(mission=True)
    print('Generated test room, lab entry, sliding door and texture atlas')
