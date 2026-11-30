package com;

import javax.microedition.m3g.Appearance;
import javax.microedition.m3g.IndexBuffer;
import javax.microedition.m3g.Mesh;
import javax.microedition.m3g.VertexArray;
import javax.microedition.m3g.VertexBuffer;

/** Per-enemy interpolated mesh; legacy models keep their independent frames. */
public final class Morphing {
    private MeshData[] frames;
    private int frame;
    private Mesh interpolated;
    private VertexArray positions;
    private short[] scratch;
    private int lastTime = -1, lastStart = -1, lastCount = -1;

    public Morphing(MeshData[] meshes) { this(meshes, false); }

    // Only opt in for generated assets with identical indices and UVs.
    public Morphing(MeshData[] meshes, boolean compatible) {
        frames = meshes;
        if (!compatible) return;
        Mesh source = meshes[0].getM3GMesh();
        int count = meshes[0].getVerts().length / 3;
        positions = new VertexArray(count, 3, 2);
        scratch = new short[count * 3];
        VertexBuffer old = source.getVertexBuffer();
        VertexBuffer vb = new VertexBuffer();
        vb.setPositions(positions, meshes[0].getScale(), new float[] {0, 0, 0});
        float[] texTransform = new float[4];
        VertexArray tex = old.getTexCoords(0, texTransform);
        if (tex != null) vb.setTexCoords(0, tex, texTransform[0],
            new float[] {texTransform[1], texTransform[2], texTransform[3]});
        vb.setDefaultColor(old.getDefaultColor());
        int submeshCount = source.getSubmeshCount();
        IndexBuffer[] indices = new IndexBuffer[submeshCount];
        Appearance[] appearances = new Appearance[submeshCount];
        for (int i = 0; i < submeshCount; i++) {
            indices[i] = source.getIndexBuffer(i);
            appearances[i] = source.getAppearance(i);
        }
        interpolated = new Mesh(vb, indices, appearances);
        setFrame(0, 0, 8);
    }

    public final void destroy() {
        frames = null; interpolated = null; positions = null; scratch = null;
    }

    public final void setFrame(int time) {
        if (interpolated == null) {
            frame = ((time & 0x7fffffff) / 1024) % frames.length;
        } else setFrame(time, 0, 8);
    }

    /** 1024 units per pose, with a separate looping range for walk/attack. */
    public final void setFrame(int time, int start, int count) {
        int t = time & 0x7fffffff;
        if (t == lastTime && start == lastStart && count == lastCount) return;
        lastTime = t; lastStart = start; lastCount = count;
        int a = start + (t / 1024) % count;
        int b = start + ((t / 1024 + 1) % count);
        int fraction = t & 1023;
        short[] av = frames[a].getVerts(), bv = frames[b].getVerts();
        int ax = frames[a].getOffsetX(), ay = frames[a].getOffsetY(), az = frames[a].getOffsetZ();
        int bx = frames[b].getOffsetX(), by = frames[b].getOffsetY(), bz = frames[b].getOffsetZ();
        for (int i = 0; i < scratch.length; i += 3) {
            scratch[i] = blend(av[i] + ax, bv[i] + bx, fraction);
            scratch[i+1] = blend(av[i+1] + ay, bv[i+1] + by, fraction);
            scratch[i+2] = blend(av[i+2] + az, bv[i+2] + bz, fraction);
        }
        positions.set(0, scratch.length / 3, scratch);
    }

    private static short blend(int a, int b, int fraction) {
        return (short)(a + ((b - a) * fraction >> 10));
    }

    public final Mesh getMesh() {
        return interpolated == null ? frames[frame].getM3GMesh() : interpolated;
    }
}
