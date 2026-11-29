package com;

import javax.microedition.m3g.Mesh;

/** Frame-by-frame animation for 3D2 meshes with independent topology and UVs. */
public final class Morphing {
    private MeshData[] frames;
    private int frame;

    public Morphing(MeshData[] meshes) {
        frames = meshes;
    }

    public final void destroy() {
        frames = null;
    }

    public final void setFrame(int time) {
        // Each source frame owns its topology, UV coordinates and position bias.
        // Morphing their vertex buffers by index tears these particular models apart.
        // Masking keeps the animation valid even after the integer clock wraps.
        frame = ((time & 0x7fffffff) / 1024) % frames.length;
    }

    public final Mesh getMesh() {
        return frames[frame].getM3GMesh();
    }
}
