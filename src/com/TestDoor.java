package com;

/** A moving M3G panel and collision for the prototype room only. */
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
    void update(boolean activated) { motion.update(activated); }
    void block(GameObject object, int previousZ) {
        Vector3D pos = object.getCharacter().getPosition();
        int newZ = motion.blockedZ(pos.x, previousZ, pos.z, object.getCharacter().getRadius());
        if (newZ != pos.z) {
            pos.z = newZ;
            object.getCharacter().getSpeed().z = 0;
        }
    }
    void rayCast(Ray ray) {
        Vector3D p = ray.getStart(), d = ray.getDir();
        int t = motion.rayFraction(p.x, p.y, p.z, d.x, d.y, d.z);
        if (t < 0) return;
        long lengthSquared = (long)d.x*d.x + (long)d.y*d.y + (long)d.z*d.z;
        int distance = (int)(Math.sqrt((double)lengthSquared) * t / 65536.0);
        if (ray.isCollision() && distance >= ray.getDistance()) return;
        ray.collision = true;
        ray.distance = distance;
        ray.collisionPoint.set(p.x + (int)(((long)d.x * t) >> 16),
                p.y + (int)(((long)d.y * t) >> 16), DoorMotion.PLANE_Z);
        ray.normal.set(0, 0, d.z < 0 ? 4096 : -4096);
    }
    void render(Renderer renderer) {
        offset.x = motion.offsetX();
        renderer.addMesh(meshes[0].getM3GMesh(), offset, null);
    }
    void destroy() { for (int i = 0; i < meshes.length; i++) meshes[i].destroy(); }
}
