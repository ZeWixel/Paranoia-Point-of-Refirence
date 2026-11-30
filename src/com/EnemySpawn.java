package com;

import java.util.Vector;

/** Explicit non-respawning enemies: TYPE,x,y,z;... */
final class EnemySpawn {
    final String type;
    final int x, y, z;
    private EnemySpawn(String type, int x, int y, int z) { this.type=type; this.x=x; this.y=y; this.z=z; }
    static EnemySpawn[] parse(String text) {
        Vector result = new Vector();
        if (text == null || text.trim().length() == 0) return null;
        int from = 0;
        for (int i=0; i<=text.length(); i++) if (i == text.length() || text.charAt(i)==';') {
            String record = text.substring(from,i).trim(); from=i+1;
            if (record.length()==0) continue;
            String[] parts = new String[4];
            int start=0, part=0;
            for (int j=0; j<=record.length(); j++) if (j==record.length() || record.charAt(j)==',') {
                if (part>=4) throw new IllegalArgumentException("Bad enemy placement");
                parts[part++]=record.substring(start,j).trim(); start=j+1;
            }
            if (part!=4 || !("ZOMBIE".equals(parts[0]) || "CRAWLER".equals(parts[0])))
                throw new IllegalArgumentException("Bad enemy placement: " + record);
            result.addElement(new EnemySpawn(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3])));
        }
        if (result.size()==0) throw new IllegalArgumentException("Empty enemy placements");
        EnemySpawn[] list = new EnemySpawn[result.size()]; result.copyInto(list); return list;
    }
}
