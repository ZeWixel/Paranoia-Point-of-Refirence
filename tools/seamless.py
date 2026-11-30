"""Make repeatable atlas surfaces continuous at the geometry's inset UV edges."""
from PIL import Image

def seamless(image, border=8):
    im=image.convert('RGB').copy()
    # Mesh samples texels 1 through 63 of each 64px tile. Blend opposing
    # strips symmetrically, so both sampled boundaries are identical.
    for axis in (0,1):
        src=im.copy()
        for k in range(border):
            weight=(border-k)/(2.0*border)
            lo,hi=1+k,63-k
            for other in range(1,64):
                a=(lo,other) if axis==0 else (other,lo)
                b=(hi,other) if axis==0 else (other,hi)
                pa,pb=src.getpixel(a),src.getpixel(b)
                im.putpixel(a,tuple(round(pa[c]*(1-weight)+pb[c]*weight) for c in range(3)))
                im.putpixel(b,tuple(round(pb[c]*(1-weight)+pa[c]*weight) for c in range(3)))
    # Atlas gutters also match the opposite edge for filtered sampling.
    for i in range(1,64):
        im.putpixel((0,i),im.getpixel((63,i)))
        im.putpixel((i,0),im.getpixel((i,63)))
    im.putpixel((0,0),im.getpixel((63,63)))
    return im
