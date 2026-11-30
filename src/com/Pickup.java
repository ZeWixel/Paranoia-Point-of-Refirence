package com;

/** Static level pickup; kept outside the engine's vector of moving GameObjects. */
final class Pickup {
    final int type;
    final Respawn point;
    private final Sprite sprite;
    boolean collected;

    Pickup(int type, Respawn point, Texture texture) {
        this.type = type;
        this.point = point;
        this.sprite = new Sprite(texture);
        this.sprite.s3d.getAppearance().getCompositingMode().setDepthTestEnable(true);
        this.sprite.setScale(35);
        this.sprite.getPosition().set(point.point.x, point.point.y + 550, point.point.z);
    }

    void render(Renderer renderer, int playerPart) {
        if (!collected && point.part >= 0 && point.part == playerPart) renderer.addSprite(sprite);
    }

    boolean collect(Player player) {
        if (collected || player.isDead() || player.getPart() != point.part || point.part < 0) return false;
        Vector3D pos = player.getCharacter().getPosition();
        if (!PickupRules.near(point.point.x, point.point.y, point.point.z, pos.x, pos.y, pos.z)) return false;
        if (type == PickupRules.HEALTH) {
            if (player.getHp() >= 100) return false;
            player.setHp(PickupRules.healed(player.getHp()));
        } else {
            player.getArsenal().currentWeapon().addAmmo(50);
        }
        collected = true;
        return true;
    }

    void destroy() { sprite.destroy(); }
}
