package com;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import javax.microedition.rms.RecordStore;

/** One checkpoint at a level boundary, separate from settings and level unlocks. */
final class CampaignSave {
    private static final String STORE = "POR_CHECKPOINT";
    private static final int VERSION = 1;
    private static final int WEAPONS = 5;

    static void save(int level, Object state) {
        if (!(state instanceof HUDInfo)) return;
        HUDInfo hud = (HUDInfo) state;
        if (hud.ammo.length != WEAPONS || level < 2) return;
        RecordStore store = null;
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeInt(VERSION);
            out.writeInt(level);
            out.writeInt(hud.money);
            for (int i = 0; i < WEAPONS; i++) out.writeInt(hud.ammo[i]);
            out.close();
            byte[] data = bytes.toByteArray();
            store = RecordStore.openRecordStore(STORE, true);
            if (store.getNumRecords() == 0) store.addRecord(data, 0, data.length);
            else store.setRecord(1, data, 0, data.length);
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            if (store != null) try { store.closeRecordStore(); } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    static Object load(int level) {
        RecordStore store = null;
        try {
            store = RecordStore.openRecordStore(STORE, false);
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(store.getRecord(1)));
            if (in.readInt() != VERSION || in.readInt() != level) return null;
            int money = in.readInt();
            int[] ammo = new int[WEAPONS];
            for (int i = 0; i < ammo.length; i++) {
                ammo[i] = in.readInt();
                if (ammo[i] < -1) return null;
            }
            // Player always starts with a pistol, and needs at least one weapon.
            if (money < 0 || ammo[0] < 0) return null;
            return new HUDInfo(money, ammo);
        } catch (Exception ex) {
            return null;
        } finally {
            if (store != null) try { store.closeRecordStore(); } catch (Exception ex) { ex.printStackTrace(); }
        }
    }
}
