#!/usr/bin/env python3
"""Check lab chamber winding, passage openings and square world-space texels."""
from pathlib import Path
import struct
raw = Path('res/lab_entry.3d2').read_bytes()
assert raw[:4] == b'3D2\0'
version, scale, uvscale, *head = struct.unpack_from('>Hff6hH', raw, 4)
assert (version, scale, uvscale, head[-1]) == (0, 256.0, 256.0, 1)
p = 4 + struct.calcsize('>Hff6hH')
flags, *bounds, n = struct.unpack_from('>I6hH', raw, p)
p += struct.calcsize('>I6hH')
assert flags == 6 and n > 256 and n % 4 == 0
verts = [struct.unpack_from('>3h', raw, p + i*6) for i in range(n)]
p += n*6
uvs = [struct.unpack_from('>2h', raw, p + i*4) for i in range(n)]
p += n*4
colors = [tuple(raw[p+i*3:p+i*3+3]) for i in range(n)]
p += n*3
assert all(110 <= c[0] <= 255 for c in colors) and len({c[0] for c in colors}) > 20
q,t,groups,gq,gt = struct.unpack_from('>HHHHH', raw, p)
p += 10
assert (q,t,groups,gq,gt) == (0,n//2,1,0,n//2) and len(raw) == p + t*6
for i in range(n//4):
    assert struct.unpack_from('>6H', raw, p+i*12) == (i*4,i*4+1,i*4+2,i*4,i*4+2,i*4+3)
    a,b,c,d = verts[i*4:i*4+4]
    ab = tuple(b[j]-a[j] for j in range(3)); ac = tuple(c[j]-a[j] for j in range(3))
    norm = (ab[1]*ac[2]-ab[2]*ac[1], ab[2]*ac[0]-ab[0]*ac[2], ab[0]*ac[1]-ab[1]*ac[0])
    points=(a,b,c,d)
    barrel=all(2300 <= v[0] <= 3300 and -4500 <= v[2] <= -3500 and 0 <= v[1] <= 1400 for v in points)
    lid=barrel and all(v[1] == 1400 for v in points)
    boxes = [(-4000,-2800,0,1600,-15100,-14400), (2800,4000,0,1600,-15100,-14400),
             (-1650,-1450,0,2800,-20250,-20000), (1450,1650,0,2800,-20250,-20000),
             (-5000,-4600,2900,3400,-6000,5000), (4600,5000,2900,3400,-6000,5000),
             (-1400,-1220,0,1500,-25100,-24400), (1220,1400,0,1100,-22500,-21700)]
    box = next((box for box in boxes if all(box[0] <= v[0] <= box[1] and box[2] <= v[1] <= box[3] and box[4] <= v[2] <= box[5] for v in points)), None)
    in_wing = all(-22000 <= v[2] <= -12000 and (v[0] <= -4000 or v[0] >= 9000) for v in points)
    if in_wing and not (a[1] == b[1] == c[1] == d[1]):
        # Shared walls/partitions are deliberately double-sided.
        if all(v[0] == -28500 for v in points): expected=(1,0,0)
        elif all(v[0] == 28500 for v in points): expected=(-1,0,0)
        elif all(v[2] == -22000 for v in points): expected=(0,0,1)
        elif all(v[2] == -12000 for v in points): expected=(0,0,-1)
        else: expected=norm
    elif box is not None:
        centre=((box[0]+box[1])/2, (box[2]+box[3])/2, (box[4]+box[5])/2)
        expected=tuple(sum(v[j] for v in points)/4-centre[j] for j in range(3))
    elif barrel and not lid:
        expected=(sum(v[0]-2800 for v in points),0,sum(v[2]+4000 for v in points))
    elif a[1] == b[1] == c[1] == d[1]:
        expected = (0, -1 if a[1] in (2790,2800,3590,3600) else 1, 0)
    elif a[0] == b[0] == c[0] == d[0]:
        expected = ((1 if a[0] in (-5000,-4000,-1400,-1100,3300,3500,-2750,3650,8700,-1300,1390) else -1), 0, 0)
        if a[0] == 4000:
            # Opposite sides of the shared wall face opposite rooms.
            assert min(v[1] for v in (a,b,c,d)) >= 2800 or max(v[2] for v in (a,b,c,d)) <= -18000 or min(v[2] for v in (a,b,c,d)) >= -16000
            expected = (1 if norm[0] > 0 else -1, 0, 0)
    elif a[2] == b[2] == c[2] == d[2]:
        expected = (0,0, -1 if a[2] in (6500,7000,8000,-12000,-26000,-4500,-14000,-15000,-18500,-25300,-30000,-31000) else 1)
        # Neither of the two door openings may be sealed at player height.
        if a[2] in (-8000,-12000,-20000,-26000):
            gap = 1100 if a[2] in (-8000,-12000) else 1400
            assert min(v[1] for v in (a,b,c,d)) >= 2800 or max(v[0] for v in (a,b,c,d)) <= -gap or min(v[0] for v in (a,b,c,d)) >= gap
    else: raise AssertionError(('non-planar face', i))
    assert sum(norm[j]*expected[j] for j in range(3)) > 0, ('winding', i, a, norm, expected)
    panel = all(v[2] in (7000,-32500) for v in points)
    if panel:
        assert {u for u,v in uvs[i*4:i*4+4]} == {65,127}
        assert {v for u,v in uvs[i*4:i*4+4]} == {193,255}
        continue
    if lid: continue  # lid fan is not a parallelogram
    uv = uvs[i*4:i*4+4]
    assert abs(sum(abs(d[j]-a[j]) for j in range(3))*62-abs(uv[3][0]-uv[0][0])*2000) < 2000
    assert abs(sum(abs(b[j]-a[j]) for j in range(3))*62-abs(uv[1][1]-uv[0][1])*2000) < 2000
print('Lab entry winding, open passages and square texels verified')
# New material atlas remains compatible with the engine's 8-bit BMP loader.
atlas = Path('res/lab_materials.bmp').read_bytes()
assert atlas[:2] == b'BM'
assert struct.unpack_from('<iiHHI', atlas, 18) == (256, 256, 1, 8, 0)
level = dict(line.split('=', 1) for line in Path('res/level1.txt').read_text().splitlines() if '=' in line)
assert len([s for s in level['FIXED_ENEMIES'].split(';') if s]) == 6
assert level['REQUIRED_FRAGS'] == '2' and level['DOOR_TEXTURE'] == '/industrial_door.bmp'
assert min(v[0] for v in verts) == -28500 and max(v[0] for v in verts) == 28500
print('Lab atlas, enlarged wings and six fixed encounters verified')

# Exact drum footprint, six outward sides and a sealed upward lid.
drum_faces=[]
for i in range(len(verts)//4):
    pts=verts[i*4:i*4+4]
    if all(2300 <= v[0] <= 3300 and -4500 <= v[2] <= -3500 and 0 <= v[1] <= 1400 for v in pts): drum_faces.append(pts)
sides=[f for f in drum_faces if min(v[1] for v in f)==0 and max(v[1] for v in f)==1400]
lid=[f for f in drum_faces if all(v[1]==1400 for v in f)]
assert len(sides)==6 and len(lid)==3
assert len({(v[0],v[2]) for f in sides for v in f})==6
print('Six-sided drum and closed lid verified')

# The reference-derived entry materials are distinct atlas tiles: floor,
# ceiling and walls must not silently revert to the laboratory checkerboard.
def material_at(face):
    u, v = uvs[face * 4]
    return (u // 64) + 4 * (v // 64)
assert material_at(0) == 10  # first floor quad
# Find the large chamber's ceiling and wall tiles by their positions.
assert any(all(v[1] == 3600 and -8000 <= v[2] <= 8000 for v in verts[i*4:i*4+4])
           and material_at(i) == 11 for i in range(n//4))
assert any(all(v[0] == -5000 for v in verts[i*4:i*4+4])
           and material_at(i) == 12 for i in range(n//4))
print('Reference-derived entry floor, ceiling and wall materials assigned')

# Test the actual indexed output at the inset UV boundaries. Palette indices
# are compared after quantization, not just the source photographs.
offset=struct.unpack_from('<I',atlas,10)[0]
def pixel(x,y): return atlas[offset+(255-y)*256+x]
for tile in (0,1,2,4,5,9,10,11,12):
    x=(tile%4)*64; y=(tile//4)*64
    for i in range(1,64):
        assert pixel(x+1,y+i)==pixel(x+63,y+i), (tile,'horizontal',i)
        assert pixel(x+i,y+1)==pixel(x+i,y+63), (tile,'vertical',i)
print('Repeating architectural atlas tiles have matching inset edges')

# The 4x4 checker is deliberately sharp and larger (500 world units per cell,
# rather than eight tiny squares per tile). Alternating samples stay distinct.
palette=atlas[54:54+1024]
def luminance(index):
    b,g,r,_=palette[index*4:index*4+4]
    return (r*30+g*59+b*11)//100
samples=[8,24,40,55]
white=[]; black=[]
for row, y in enumerate(samples):
    for col, x in enumerate(samples):
        value=luminance(pixel(192+x,y))
        (black if (row+col)%2 else white).append(value)
assert min(white)>max(black), (white,black)
assert sum(white) > sum(black)*1.5, (white,black)
print('Large crisp 4x4 checker pattern verified')

# Recesses really have panels behind openings, rather than only a painted wall.
for z, facing in [(7000,-1),(-32500,1)]:
    faces=[verts[i:i+4] for i in range(0,n,4)
           if all(v[2]==z for v in verts[i:i+4])]
    assert len(faces)==1 and min(v[0] for v in faces[0])==-1100 and max(v[0] for v in faces[0])==1100
    a,b,c=faces[0][:3]
    assert ((b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0]))*facing>0
# At the front of each recess the wall is split around the opening.
for z in (6500,-32000):
    for i in range(0,n,4):
        face=verts[i:i+4]
        if all(v[2]==z for v in face):
            assert min(v[1] for v in face) >= 2800 or max(v[0] for v in face) <= -1100 or min(v[0] for v in face) >= 1100
assert level['FINISH']=='0,0,-31800;'
door = Path('res/industrial_door.bmp').read_bytes()
assert door[:2]==b'BM' and struct.unpack_from('<iiHHI',door,18)==(128,128,1,8,0)
print('Entrance and exit bulkheads and indexed steel door verified')
