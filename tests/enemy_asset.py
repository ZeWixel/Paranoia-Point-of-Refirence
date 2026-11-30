"""3D2 animation validation shared by the two reference-inspired enemies."""
import struct
from pathlib import Path

def read(path):
    data=Path(path).read_bytes()
    assert data[:4] == b'3D2\0'
    version, scale, uvscale, *header = struct.unpack_from('>Hff6hH',data,4)
    assert (version,scale,uvscale,header[-1]) == (0,256.,256.,12)
    pos=28; frames=[]; uv0=indices0=None
    for frame in range(12):
        flags,*bounds,n=struct.unpack_from('>I6hH',data,pos); pos+=18
        assert flags==2 and 256<n<1500
        axes=[bounds[i+3]-bounds[i]<256 for i in range(3)]
        verts=[]
        for _ in range(n):
            v=[]
            for i,small in enumerate(axes):
                value=struct.unpack_from('>b' if small else '>h',data,pos)[0]; pos+=1 if small else 2
                v.append(value+bounds[i]+128 if small else value)
            verts.append(tuple(v))
        uv=data[pos:pos+n*4]; pos+=n*4
        q,t,groups,gq,gt=struct.unpack_from('>HHHHH',data,pos); pos+=10
        assert q==gq==0 and t==gt and groups==1
        indices=struct.unpack_from('>'+str(t*3)+'H',data,pos); pos+=t*6
        assert max(indices)<n
        if uv0 is not None:
            assert uv==uv0 and indices==indices0 and len(verts)==len(frames[0]), 'pose topology or UV mismatch'
        uv0,indices0=uv,indices
        for i in range(0,len(indices),3):
            a,b,c=[verts[index] for index in indices[i:i+3]]
            ab=[b[k]-a[k] for k in range(3)]; ac=[c[k]-a[k] for k in range(3)]
            normal=(ab[1]*ac[2]-ab[2]*ac[1],ab[2]*ac[0]-ab[0]*ac[2],ab[0]*ac[1]-ab[1]*ac[0])
            assert normal != (0,0,0), (frame,i,'degenerate face')
        frames.append(verts)
    assert pos==len(data)
    # Adjacent triangle normals must not reverse: interpolating corresponding
    # vertices through an inside-out frame would collapse the mesh.
    def normal(vertices, a, b, c):
        a,b,c=vertices[a],vertices[b],vertices[c]
        ab=[b[k]-a[k] for k in range(3)]; ac=[c[k]-a[k] for k in range(3)]
        return (ab[1]*ac[2]-ab[2]*ac[1],ab[2]*ac[0]-ab[0]*ac[2],ab[0]*ac[1]-ab[1]*ac[0])
    for a,b in [(i,(i+1)%8) for i in range(8)]+[(8,9),(9,10),(10,11),(11,8)]:
        for i in range(0,len(indices0),3):
            n1=normal(frames[a],*indices0[i:i+3]); n2=normal(frames[b],*indices0[i:i+3])
            assert sum(n1[j]*n2[j] for j in range(3)) > 0, (a,b,i)
    assert len({tuple(f) for f in frames[:8]})>=6
    assert frames[8] == frames[0] and frames[9] != frames[10] and frames[10] != frames[11]
    # Including the cycle wrap, adjacent poses may not teleport a limb.
    changes=[]
    for i in range(8):
        distances=[sum((a[j]-b[j])**2 for j in range(3))**.5 for a,b in zip(frames[i],frames[(i+1)%8])]
        changes.append(max(distances))
    assert min(changes)>20 and max(changes)<180, changes
    return header[:6],frames
