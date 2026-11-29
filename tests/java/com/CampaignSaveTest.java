package com;

public final class CampaignSaveTest {
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }
    public static void main(String[] args) {
        check(CampaignSave.load(2) == null);
        CampaignSave.save(2, new HUDInfo(37, new int[] {42, -1, 18, -1, 0}));
        HUDInfo saved = (HUDInfo) CampaignSave.load(2);
        check(saved != null && saved.money == 37 && saved.ammo[0] == 42 && saved.ammo[1] == -1 && saved.ammo[2] == 18);
        check(CampaignSave.load(1) == null && CampaignSave.load(3) == null);
        CampaignSave.save(3, new HUDInfo(20, new int[] {3, 2, -1, -1, -1}));
        check(CampaignSave.load(2) == null);
        check(((HUDInfo) CampaignSave.load(3)).ammo[1] == 2);
        CampaignSave.save(4, new HUDInfo(0, new int[] {-1, -1, -1, -1, -1}));
        check(CampaignSave.load(4) == null);
        System.out.println("CampaignSave tests passed");
    }
}
