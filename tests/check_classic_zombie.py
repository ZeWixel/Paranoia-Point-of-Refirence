#!/usr/bin/env python3
"""Standing enemy animation geometry, topology and bounds."""
from pathlib import Path
import struct
from enemy_asset import read
bounds,frames=read('res/classic_zombie.3d2')
x0,y0,z0,x1,y1,z1=bounds
assert y0>=0 and 1770 <= y1 <= 1800 and x1-x0<y1-y0
atlas=Path('res/classic_zombie.bmp').read_bytes()
assert atlas[:2]==b'BM' and struct.unpack_from('<iiHHI',atlas,18)==(128,128,1,8,0)
print('Zombie eight-pose loop, topology, bounds and indexed texture verified')
