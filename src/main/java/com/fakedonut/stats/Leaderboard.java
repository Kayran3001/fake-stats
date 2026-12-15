package com.fakedonut.stats;

import java.util.ArrayList;
import java.util.List;

/** Faux classements locaux : 9 rivaux fictifs + le joueur. */
public final class Leaderboard {
    private static final String[] NAMES = {
            "Notch_Fan", "xX_Donut_Xx", "SkyBlockKing", "CrystalPvP", "ShardHunter",
            "TheGrinder", "IronGolem99", "VoidWalker", "LootGoblin"
    };

    public record Row(String name, long value, boolean me) {}

    private Leaderboard() {}

    public static List<Row> build(FakeData d, int stat) {
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            long v = (long) (d.rivalTop[stat] * Math.pow(0.78, i));
            rows.add(new Row(NAMES[(i + stat * 2) % NAMES.length], v, false));
        }
        rows.add(new Row(d.name, d.values[stat], true));
        rows.sort((a, b) -> {
            int c = Long.compare(b.value(), a.value());
            if (c != 0) return c;
            return a.me() ? -1 : (b.me() ? 1 : 0);
        });
        return rows;
    }

    public static int rank(FakeData d, int stat) {
        List<Row> rows = build(d, stat);
        for (int i = 0; i < rows.size(); i++) if (rows.get(i).me()) return i + 1;
        return rows.size();
    }
}
