#!/usr/bin/env python3
"""Low-poly legless infected: eight hand-authored, jointed crawl poses."""
from pathlib import Path
import math
from enemy_mesh import Mesh, write
root=Path(__file__).resolve().parents[1]

def mesh(phase, attack=0):
    m=Mesh(); wave=math.sin(phase); lift=abs(wave)*18; twist=math.cos(phase)*14
    # Truncated and faceted torso with a ragged exposed rear cross-section.
    m.segment((0,230,-500),(0,395+lift,130),185,240,150,185,1,8)
    m.segment((0,230,-520),(0,230,-465),175,180,145,150,2,8)
    m.segment((0,400+lift,100),(0,445+lift,240),78,85,70,78,3)
    m.segment((twist,470+lift,210),(twist,470+lift,450),108,115,130,140,3,8,front_cap=0)
    for side in (-1,1):
        reach=side*wave*150 + (240*attack if side == 1 else 0)
        raise_arm=105*attack if side == 1 else 0
        shoulder=(side*220,390+lift,65)
        elbow=(side*340,175+lift+raise_arm*.5,165+reach*.5)
        wrist=(side*350,80+raise_arm,365+reach)
        palm=(side*350,65+raise_arm,475+reach)
        m.segment(shoulder,elbow,85,70,80,65,1)
        m.segment(elbow,wrist,68,53,63,46,1)
        m.segment(wrist,palm,58,55,35,28,3)
        for finger in (-1,0,1):
            x=side*350+finger*38
            m.segment((x,48+raise_arm,455+reach),(x+finger*8,35+raise_arm,535+reach),13,10,13,10,3)
    return m
frames=[mesh(2*math.pi*i/8) for i in range(8)]
frames += [mesh(0, amount) for amount in (0, .5, 1, .35)]
write(root/'res/crawler.3d2',frames)
print('Generated faceted crawler with crawl and attack poses')
