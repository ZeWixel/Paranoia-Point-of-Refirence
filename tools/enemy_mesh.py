"""Low-poly articulated 3D2 mesh writer. Positions in world units, +Z forward.

Each pose has the same face ordering and UVs. Segments overlap slightly at
joints, so the frame animation doesn't open gaps as limbs move.
"""
import math
import struct


def cross(a, b):
    return (a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0])


def norm(v):
    length=math.sqrt(sum(x*x for x in v))
    return tuple(x/length for x in v)


class Mesh:
    def __init__(self):
        self.vertices=[]; self.uv=[]; self.tris=[]

    def face(self, points, tile, uv=None):
        i=len(self.vertices)
        self.vertices.extend(tuple(round(v) for v in point) for point in points)
        x=(tile%2)*128+4; y=(tile//2)*128+4
        if uv is None:
            uv=[(0,120),(120,120),(120,0),(0,0)] if len(points)==4 else [(60,60),(0,0),(120,0)]
        self.uv.extend((x+u,y+v) for u,v in uv)
        self.tris.append((i,i+1,i+2))
        if len(points)==4: self.tris.append((i,i+2,i+3))

    def segment(self, a, b, wa, wb, da, db, tile, sides=6, face_tile=None, front_cap=None):
        # Elliptical polygonal sections normal to the bone's direction.
        axis=norm(tuple(b[i]-a[i] for i in range(3)))
        ref=(0,0,1) if abs(axis[2]) < .85 else (0,1,0)
        u=norm(cross(axis, ref)); v=cross(axis,u)
        def ring(center,w,d):
            return [tuple(center[k]+u[k]*w*math.cos(2*math.pi*i/sides)+v[k]*d*math.sin(2*math.pi*i/sides) for k in range(3)) for i in range(sides)]
        p=ring(a,wa,da); q=ring(b,wb,db)
        for i in range(sides):
            j=(i+1)%sides
            # On the upright head, the two +Z facets share one face image.
            if face_tile is not None and i in (5,6) and sides == 8:
                x0=(i-5)*60; x1=x0+60
                self.face([p[i],p[j],q[j],q[i]],face_tile,[(x0,120),(x1,120),(x1,0),(x0,0)])
            else: self.face([p[i],p[j],q[j],q[i]],tile)
        for i in range(sides):
            j=(i+1)%sides
            self.face([a,p[j],p[i]],tile)
            if front_cap is None:
                self.face([b,q[i],q[j]],tile)
            else:
                def radial(index):
                    angle=2*math.pi*index/sides
                    return (round(60+60*math.cos(angle)), round(60+60*math.sin(angle)))
                self.face([b,q[i],q[j]],front_cap,[(60,60),radial(i),radial(j)])


def write(path, frames):
    allv=[v for frame in frames for v in frame.vertices]
    lo=tuple(min(v[i] for v in allv) for i in range(3)); hi=tuple(max(v[i] for v in allv) for i in range(3))
    out=bytearray(b'3D2\0')+struct.pack('>Hff6hH',0,256.,256.,*lo,*hi,len(frames))
    for mesh in frames:
        vertices=mesh.vertices; uv=mesh.uv; tris=mesh.tris
        assert len(vertices)<65536 and len(uv)==len(vertices)
        low=tuple(min(v[i] for v in vertices) for i in range(3)); high=tuple(max(v[i] for v in vertices) for i in range(3))
        axes=[high[i]-low[i]<256 for i in range(3)]
        out+=struct.pack('>I6hH',2,*low,*high,len(vertices))
        for point in vertices:
            for i in range(3): out+=struct.pack('>b',point[i]-low[i]-128) if axes[i] else struct.pack('>h',point[i])
        for coord in uv: out+=struct.pack('>2h',*coord)
        out+=struct.pack('>HHHHH',0,len(tris),1,0,len(tris))
        for tri in tris:
            for index in tri: out+=struct.pack('>B' if len(vertices)<=256 else '>H',index)
    path.write_bytes(out)
