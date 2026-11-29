package com;

import java.util.Random;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;

public class Scene {

	private final Random random;
	private Vector respawns;
	private Bot[] bots;
	private int frame;
	private Renderer g3d;
	private House house;
	private int miny;
	private Respawn start;
	private Respawn finish;
	private Respawn[] enemies; // респауны ботов
	private final int frequency;
	private final int max_enemy_count; // Максимально возможное кол-во ботов на сцене
	private int enemy_count; // Кол-во добавленных ботов
	private int part;
    private Pickup[] pickups = new Pickup[0];
    private int pickupMessage;
    private Scenario scenario = new Scenario(null);
    private int scenarioEvent;
    private int requiredFrags;
    private final EnemySpawn[] fixedEnemies;
    void setRequiredFrags(int count) { requiredFrags = Math.max(0, count); }
    private ExitGate exitGate = new ExitGate(false);
    private TestDoor testDoor;
    private Vector3D interactionPoint;

    void setTestDoor(String model, String texture) {
        if (model != null && model.length() > 0) {
            testDoor = new TestDoor(model, texture);
            house.setTestDoor(testDoor);
            interactionPoint = new Vector3D(0, 0, -7000);
        }
    }

    void setExitInteraction(boolean enabled) { exitGate = new ExitGate(enabled); }

    boolean canInteractWithExit(Player player) {
        if (!exitGate.requiresInteraction() || exitGate.isActivated() || player.isDead()) return false;
        Vector3D p = player.getCharacter().getPosition();
        Vector3D e = interactionPoint == null ? finish.point : interactionPoint;
        return PickupRules.near(e.x, e.y, e.z, p.x, p.y, p.z);
    }

    void interact(Player player) {
        Vector3D p = player.getCharacter().getPosition();
        Vector3D e = interactionPoint == null ? finish.point : interactionPoint;
        exitGate.interact(!player.isDead(), p.x, p.y, p.z, e.x, e.y, e.z);
    }

    void setScenario(String definition) { scenario = new Scenario(definition); }
    int takeScenarioEvent() {
        int event = scenarioEvent;
        scenarioEvent = 0;
        return event;
    }

    void setPickups(Respawn[] health, Respawn[] ammo) {
        int h = health == null ? 0 : health.length;
        int a = ammo == null ? 0 : ammo.length;
        pickups = new Pickup[h + a];
        Texture healthTexture = h == 0 ? null : Texture.createTexture("/pickup_health.png");
        Texture ammoTexture = a == 0 ? null : Texture.createTexture("/pickup_ammo.png");
        for (int i = 0; i < h; i++) pickups[i] = new Pickup(PickupRules.HEALTH, health[i], healthTexture);
        for (int i = 0; i < a; i++) pickups[h + i] = new Pickup(PickupRules.AMMO, ammo[i], ammoTexture);
    }

    int takePickupMessage() {
        int result = pickupMessage;
        pickupMessage = 0;
        return result;
    }

	Scene(int width, int height, House house, Respawn start, Respawn finish, Respawn[] enemies, int max_enemy_count, int frequency, boolean crawlerEnabled, EnemySpawn[] fixedEnemies) {
		this.random = new Random();
		this.respawns = new Vector();
		this.frame = 0;
		this.g3d = new Renderer(width, height);
		this.house = house;
		this.start = start;
		this.finish = finish;
		this.enemies = enemies;
		this.fixedEnemies = fixedEnemies;
		this.max_enemy_count = fixedEnemies == null ? max_enemy_count : fixedEnemies.length;
		this.frequency = frequency;
		this.countWorldSize(house);
		
        if (fixedEnemies != null) {
            this.bots = new Bot[fixedEnemies.length];
            for (int i = 0; i < bots.length; i++) {
                Vector3D pos = new Vector3D(fixedEnemies[i].x, fixedEnemies[i].y, fixedEnemies[i].z);
                bots[i] = "CRAWLER".equals(fixedEnemies[i].type) ? (Bot)new Crawler(pos) : (Bot)new Zombie(pos);
                house.addObject(bots[i]);
            }
            this.enemy_count = bots.length;
        } else {
            this.bots = new Bot[Math.min(max_enemy_count, 5)];
            if (bots.length > 0 && crawlerEnabled) this.bots[0] = new Crawler(new Vector3D());
            else if (bots.length == 1) this.bots[0] = new Zombie(new Vector3D());
            else if (bots.length > 1) this.bots[0] = new BigZombie(new Vector3D());
            for (int i = 1; i < bots.length; i++) this.bots[i] = new Zombie(new Vector3D());
        }

	}

	public final void reset() {
		Vector var1 = this.house.getObjects();
		int var2 = 0;

		while(var2 < var1.size()) {
			if(var1.elementAt(var2) instanceof Bot) {
				var1.removeElementAt(var2);
			} else {
				++var2;
			}
		}

        for (int i = 0; i < pickups.length; i++) pickups[i].collected = false;
        pickupMessage = 0;
        scenario.reset();
        scenarioEvent = 0;
        exitGate.reset();
        if (testDoor != null) testDoor.reset();
		this.frame = 0;
		this.enemy_count = 0;
		this.part = -1;
        if (fixedEnemies != null) {
            for (int i = 0; i < bots.length; i++) {
                EnemySpawn spawn = fixedEnemies[i];
                bots[i].set(new Vector3D(spawn.x, spawn.y, spawn.z));
                house.addObject(bots[i]);
            }
            enemy_count = bots.length;
        }
	}

	public final void destroy() {
        for (int i = 0; i < pickups.length; i++) pickups[i].destroy();
        pickups = null;
        if (testDoor != null) { house.setTestDoor(null); testDoor.destroy(); testDoor = null; }
		this.g3d.destroy();
		this.g3d = null;
		this.house.destroy();
		this.house = null;

		for(int var1 = 0; var1 < this.bots.length; ++var1) {
			this.bots[var1].destroy();
			this.bots[var1] = null;
		}

		this.bots = null;
	}

	private void countWorldSize(House house) {
		int minX = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE;
		int minY = Integer.MAX_VALUE;
		int maxY = Integer.MIN_VALUE;
		int minZ = Integer.MAX_VALUE;
		int maxZ = Integer.MIN_VALUE;
		
		Room[] rooms = house.getRooms();

		for(int i = 0; i < rooms.length; ++i) {
			Room room = rooms[i];
			
			minX = Math.min(minX, room.getMinX());
			minY = Math.min(minY, room.getMinY());
			minZ = Math.min(minZ, room.getMinZ());
			maxX = Math.max(maxX, room.getMaxX());
			maxY = Math.max(maxY, room.getMaxY());
			maxZ = Math.max(maxZ, room.getMaxZ());
		}

		System.out.println("World size:");
		System.out.println("Size X " + (maxX - minX));
		System.out.println("Size Y " + (maxY - minY));
		System.out.println("Size Z " + (maxZ - minZ));
		this.miny = minY;
	}

	private int random(int x) {
		return (this.random.nextInt() & 0x7fffffff) % x;
	}

	public final Vector3D getStartPoint() {
		return this.start.point;
	}

	// добавляет в Vector respawns респауны ботов из комнаты (?) под номером part 
	private void addRespawn(int part, Vector respawns) {
		for(int var3 = 0; var3 < this.enemies.length; ++var3) {
			Respawn var4;
			if((var4 = this.enemies[var3]).part == part) {
				respawns.addElement(var4);
			}
		}

	}

	public final int render(Graphics g, int x, int y, int part, Vector3D camPos) {
		g3d.prepareRender(g, x, y);
        int visibleRooms = this.house.render(this.g3d, part, camPos);
        this.g3d.setClip(0, 0, this.g3d.getWidth(), this.g3d.getHeight());
        if (testDoor != null && part >= 0) testDoor.render(this.g3d);
        for (int i = 0; i < pickups.length; i++) pickups[i].render(this.g3d, part);
        return visibleRooms;
	}

	public final void flush(Graphics g, int x, int y) {
		this.g3d.flush(g);
	}

	public final void update(Player player) {
		int var2 = player.getPart();
		Vector var3 = this.house.getObjects();
		int var5 = var2;
		Scene var4 = this;
		Vector var6 = this.house.getObjects();
		int var7;
		GameObject var8;
		int var10;

		// Уборка ботов из дальних комнат и провалившихся ботов 
		if(fixedEnemies == null && this.frame % 5 == 0) { // 5
			for(var7 = 0; var7 < var6.size(); ++var7) {
				var8 = (GameObject) var6.elementAt(var7);
				if(!(var8 instanceof Bot)) continue;
				
				House var10000 = var4.house;
				int var10001 = var8.getPart();
				int var11 = var5;
				var10 = var10001;
				House var9 = var10000;

				// Проверка, в той же комнате или в соседней находится игрок
				boolean var21;
				if(var10 != -1 && var5 != -1) {
					if(var10 == var5) {
						var21 = true;
					} else {
						Room[] var12 = var9.getNeighbourRooms(var10);
						int var13 = 0;

						while(true) {
							if(var13 >= var12.length) {
								var21 = false;
								break;
							}

							if(var12[var13].getId() == var11) {
								var21 = true;
								break;
							}

							++var13;
						}
					}
				} else {
					var21 = false;
				}

				// Если игрок и бот в разных комнатах, или бот провалился, то убрать его
				if(!var21 || var8.getPart() == -1 || var8.getCharacter().getPosition().y < var4.miny << 1) {
					if(!var8.isDead()) {
						--var4.enemy_count;
					}

					var4.house.removeObject(var8);
                    --var7;
				}
			}
		}

		var7 = 0;

		// Уборка трупов, если подошло убирать
		while(var7 < var6.size()) {
			if((var8 = (GameObject) var6.elementAt(var7)).isTimeToRenew()) {
				var4.house.removeObject(var8);
			} else {
				++var7;
			}
		}

		// Расстановка ботов
		int var24;
		int var26;
		if(fixedEnemies == null && (this.part != var2 || this.frame % this.frequency == 0)) {
			int var10002 = player.getPosX();
			int var10003 = player.getPosZ();
			var26 = player.getCharacter().getRadius() * 7;
			var7 = var10003;
			var24 = var10002;
			var5 = var2;
			var4 = this;

			// Если кол-во добавленных ботов < макс. кол-ва ботов, то 
			if(this.enemy_count < this.max_enemy_count) {
				Vector var27 = this.house.getObjects();

				for(var10 = 0; var10 < var4.bots.length && var4.enemy_count < var4.max_enemy_count; ++var10) {
					Bot var29;
					if((!((var29 = var4.bots[var10]) instanceof BigZombie) || var4.random(8) == 0) && !var27.contains(var29)) {
						Scene var18 = var4;
						Respawn var20;
						if(var5 == -1) {
							var20 = null;
						} else {
							var4.respawns.removeAllElements();
							// Расстановка респаунов ботов в той комнате, где нажодится игрок
							var4.addRespawn(var5, var4.respawns);
							Room[] var14 = var4.house.getNeighbourRooms(var5);

							// Расстановка респаунов ботов в соседних от игрока комнатах
							for(int var15 = 0; var15 < var14.length; ++var15) {
								var18.addRespawn(var14[var15].getId(), var18.respawns);
							}

							// Выбор рандомного респауна
							var20 = var18.respawns.isEmpty() ? null : (Respawn) var18.respawns.elementAt(var18.random(var18.respawns.size()));
						}

						// Если респаун не нулевой, 
						// тогда, если крадрат растояния от игрока до респауна > (радиус_игрока*7)^2,
						// то добавить бота в комнату
						Respawn var30 = var20;
						if(var20 != null) {
							Vector3D var32 = var30.point;
							int var31 = var32.z;
							int var19 = var30.point.x;
							var19 = var24 - var19;
							var31 = var7 - var31;
							if((long)var19 * var19 + (long)var31 * var31 > (long)var26 * var26) {
								var29.set(var32);
								var4.house.addObject((RoomObject) var29);
								++var4.enemy_count;
							}
						}
					}
				}
			}

			this.part = var2;
		}

		Vector var23 = var3;
		var4 = this;

		// recomputePart
		GameObject var25;
		for(var24 = 0; var24 < var23.size(); ++var24) {
			var25 = (GameObject) var23.elementAt(var24);
			var4.house.recomputePart(var25);
		}

		Vector var22 = var3;

		// collisionTest
		for(var24 = 0; var24 < var22.size(); ++var24) {
			if(!(var25 = (GameObject) var22.elementAt(var24)).isDead()) {
				for(var26 = var24 + 1; var26 < var22.size(); ++var26) {
					GameObject var28;
					if(!(var28 = (GameObject) var22.elementAt(var26)).isDead()) {
						Character.collisionTest(var25.getCharacter(), var28.getCharacter());
					}
				}
			}
		}

		var23 = var3;
		var4 = this;

		// update
		for(var24 = 0; var24 < var23.size(); ++var24) {
            var25 = (GameObject) var23.elementAt(var24);
            int previousZ = var25.getPosZ();
			Vector3D var17 = var25.getCharacter().getSpeed();
			var17.y -= 20;
			var25.update(var4);
            if (testDoor != null) testDoor.block(var25, previousZ);
		}

        if (testDoor != null) testDoor.update(exitGate.isActivated());
        for (int i = 0; i < pickups.length; i++) {
            if (pickups[i].collect(player)) pickupMessage = pickups[i].type;
        }
        if (!player.isDead()) {
            Vector3D position = player.getCharacter().getPosition();
            scenarioEvent = scenario.update(position.x, position.y, position.z);
        }
		++this.frame;
	}

	public final House getHouse() {
		return this.house;
	}

	public final Renderer getG3D() {
		return this.g3d;
	}

	public final int getFrame() {
		return this.frame;
	}

	public final int getEnemyCount() {
		return this.max_enemy_count;
	}

	public final boolean isLevelCompleted(Player player) {
        if (player.isDead()) return false;
        if (exitGate.requiresInteraction() && testDoor == null) return exitGate.isActivated() && this.isWinner(player);
        if (testDoor != null && !testDoor.isOpen()) return false;
		Character var3;
		Vector3D var4 = (var3 = player.getCharacter()).getPosition();
		Vector3D var2 = this.finish.point;
		int var10000 = var4.x;
		int var10001 = var4.y;
		int var10002 = var4.z;
		int var10003 = var2.x;
		int var10004 = var2.y;
		int var10005 = var2.z;
		int var8 = var3.getRadius();
		int var7 = var10005;
		int var6 = var10004;
		int var5 = var10003;
		int var11 = var10002;
		int var10 = var10001;
		int var9 = var10000;
		var9 = var5 - var9;
		var10 = var6 - var10;
		var11 = var7 - var11;
		return (Math.abs(var9) <= var8 && Math.abs(var10) <= var8 && Math.abs(var11) <= var8 ? var9 * var9 + var10 * var10 + var11 * var11 <= var8 * var8 : false) && this.isWinner(player);
	}

	public final boolean isWinner(Player player) {
        return player.getFrags() >= requiredFrags;
	}
}
