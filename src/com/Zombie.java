package com;

import java.util.Vector;

public final class Zombie extends Bot {

	private static final int maxHp = IniFile.createFromResource("/setting.txt").getInt("LIFE_ZOMBIE");
	private static int damageValue = 1;
	private static final int modelHeight;
	private static MeshData[] meshes;
	
	private int state = -1;
    private int attackTick;
	private Morphing anim;
	private Player enemy = null;
	private Vector3D targetPos = new Vector3D();

	static {
		Texture tex = Texture.createTexture("/classic_zombie.bmp");
		meshes = MeshData.loadMeshes3D2("/classic_zombie.3d2", tex.img, 256.0F, true, false);
		
		MeshData mesh = meshes[0];

		Vector3D min = mesh.getAABBMin(), max = mesh.getAABBMax();
		modelHeight = max.y - min.y;
	}

	public Zombie(Vector3D pos) {
		anim = new Morphing(meshes, true);
		set(pos);
	}

	public final void set(Vector3D pos) {
		super.set(pos);
        state = -1;
        attackTick = 0;
        enemy = null;
		setHp(maxHp);
		setCharacterSize(modelHeight);
	}

	public final void destroy() {
		super.destroy();
		enemy = null;
		//anim.getMesh().destroy();
		anim.destroy();
		anim = null;
	}

	public final void render(Renderer g3d) {
		//Matrix var6 = getCharacter().getTransform();
		//var6 = g3d.computeFinalMatrix(var6);
		if(state == 1) {
			anim.setFrame(getFrame() * 360);
		} else if(state == 2) {
			anim.setFrame(attackTick * 1024 / 3, 8, 4);
        } else {
            anim.setFrame(0);
		}

		//g3d.transformAndProjectVertices(animation.getMesh(), var6);
		Character ch = character;
		Vector3D pos = ch.getPosition();
		Vector3D rot = ch.getRotation();
		g3d.addMesh(anim.getMesh(), pos, rot);
		//increaseMeshSz(animation.getMesh(), 1000);
		renderBlood(g3d, 1500);
	}

	protected final void action(Scene scene) {
		if(getFrame() % 8 == 0) {
			House house = scene.getHouse();
			Vector objs = house.getObjects();
			Character ch = getCharacter();

			if(enemy != null && enemy.isDead()) enemy = null;
			if(enemy == null) enemy = find(objs);

			if(enemy == null) {
				state = -1;
			} else {
				Player target = enemy;

				boolean targetVisible = false;

				if(visbilityCheck(house, target)) {
					//Walk towards target
					targetPos.set(target.getCharacter().getPosition());

					targetVisible = true;
				} else {
					//Walk towards portal
					Portal portal = commonPortal(house, getPart(), target.getPart());
					if(portal != null) targetPos.set(portal.getCenter());
				}

				lookAt(targetPos.x, targetPos.z);
				long distance = ch.distanceSquared(enemy.getCharacter());

				if(targetVisible && distance <= sqr(ch.getRadius() + enemy.getCharacter().getRadius()) * 1.2F) {
					state = 2;
				} else {
					if(ch.isColDetected()) ch.jump(140, 1.2F);
					state = 1;
				}
			}
		}

		if(state == 1) {
			moveZ(140);
		}

        if (state == 2 && enemy != null) {
            attackTick = (attackTick + 1) % 12;
            if (attackTick == 6 && canHit(enemy, scene.getHouse())) enemy.damage(this, damageValue * 3);
        } else attackTick = 0;

	}

	protected final void drop(Scene scene) {
		super.drop(scene);
		state = -1;
	}
}
