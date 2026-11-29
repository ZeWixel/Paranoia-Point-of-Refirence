package com;

/** A moving M3G panel and simple player barrier for the prototype room only. */
final class TestDoor {
    private final DoorMotion motion = new DoorMotion();
    private final MeshData[] meshes;
    private final Vector3D offset = new Vector3D();

    TestDoor(String model, String texture) {
        Texture tex = Texture.createTexture(texture);
        meshes = MeshData.loadMeshes3D2(model, tex.img, 256.0F, false, true);
    }
    void reset() { motion.reset(); }
    boolean isOpen() { return motion.isOpen(); }
    void update(boolean activated, Player player) {
        motion.update(activated);
        Vector3D pos = player.getCharacter().getPosition();
        int newZ = motion.blockedZ(pos.x, pos.z, player.getCharacter().getRadius());
        if (newZ != pos.z) {
            pos.z = newZ;
            if (player.getCharacter().getSpeed().z < 0) player.getCharacter().getSpeed().z = 0;
        }
    }
    void render(Renderer renderer) {
        offset.x = motion.offsetX();
        renderer.addMesh(meshes[0].getM3GMesh(), offset, null);
    }
    void destroy() { for (int i = 0; i < meshes.length; i++) meshes[i].destroy(); }
}
