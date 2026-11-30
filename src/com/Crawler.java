package com;

/** Low, fast enemy with an original eight-pose legless model. */
public final class Crawler extends Bot {
    private static MeshData[] meshes;
    private Morphing anim;
    private Player enemy;
    private Vector3D target = new Vector3D();
    private int state;
    private int attackTick;

    public Crawler(Vector3D pos) {
        if (meshes == null) {
            Texture texture = Texture.createTexture("/crawler.bmp");
            meshes = MeshData.loadMeshes3D2("/crawler.3d2", texture.img, 256.0F, true, false);
        }
        anim = new Morphing(meshes, true);
        set(pos);
    }

    public final void set(Vector3D pos) {
        super.set(pos);
        enemy = null;
        state = 0;
        attackTick = 0;
        setHp(IniFile.createFromResource("/setting.txt").getInt("LIFE_ZOMBIE"));
        // Shot sphere centred low, but with enough radius to move quickly.
        character.set(400, 450);
    }

    public final void destroy() {
        super.destroy();
        enemy = null;
        anim.destroy();
        anim = null;
    }

    public final void render(Renderer renderer) {
        if (state == 1) anim.setFrame(getFrame() * 470);
        else if (state == 2) anim.setFrame(attackTick * 1024 / 3, 8, 4);
        else anim.setFrame(0);
        renderer.addMesh(anim.getMesh(), character.getPosition(), character.getRotation());
        renderBlood(renderer, 700);
    }

    protected final void action(Scene scene) {
        if (getFrame() % 4 == 0) {
            House house = scene.getHouse();
            if (enemy != null && enemy.isDead()) enemy = null;
            if (enemy == null) enemy = find(house.getObjects());
            if (enemy == null) state = 0;
            else {
                boolean visible = visbilityCheck(house, enemy);
                if (visible) target.set(enemy.getCharacter().getPosition());
                else {
                    Portal portal = commonPortal(house, getPart(), enemy.getPart());
                    if (portal != null) target.set(portal.getCenter());
                    else { state = 0; return; }
                }
                lookAt(target.x, target.z);
                long dist = character.distanceSquared(enemy.getCharacter());
                state = visible && dist <= sqr(character.getRadius() + enemy.getCharacter().getRadius()) * 1.2F ? 2 : 1;
            }
        }
        if (state == 1) moveZ(260);
        if (state == 2 && enemy != null) {
            attackTick = (attackTick + 1) % 12;
            if (attackTick == 6 && canHit(enemy, scene.getHouse())) enemy.damage(this, 3);
        } else attackTick = 0;
    }

    // Already prone; do not rotate the corpse through the floor.
    protected final void drop(Scene scene) { state = 0; }
}
