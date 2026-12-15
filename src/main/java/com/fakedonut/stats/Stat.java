package com.fakedonut.stats;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public enum Stat {
    MONEY("Money", Items.GOLD_INGOT, "$", 1L,
            new long[]{1_000_000L, 1_000_000_000L, 1_000_000_000_000L, 1_000_000_000_000_000L},
            new String[]{"1M", "1B", "1T", "1Q"}, "Montant (ex: 500M, 2.5B, 1T)"),
    SHARDS("Shards", Items.AMETHYST_SHARD, "", 1L,
            new long[]{100L, 1_000L, 10_000L, 100_000L},
            new String[]{"100", "1K", "10K", "100K"}, "Quantite (ex: 5000, 2.5K)"),
    KILLS("Kills", Items.DIAMOND_SWORD, "", 1L,
            new long[]{1L, 10L, 100L, 1_000L},
            new String[]{"1", "10", "100", "1K"}, "Quantite (ex: 250)"),
    DEATHS("Deaths", Items.SKELETON_SKULL, "", 1L,
            new long[]{1L, 10L, 100L, 1_000L},
            new String[]{"1", "10", "100", "1K"}, "Quantite (ex: 40)"),
    PLAYTIME("Playtime", Items.CLOCK, "", 3600L,
            new long[]{3600L, 21_600L, 86_400L, 604_800L},
            new String[]{"1h", "6h", "1j", "7j"}, "Heures (ex: 12, 1.5)");

    public final String label;
    public final Item item;
    public final String prefix;
    public final long unit;
    public final long[] steps;
    public final String[] stepLabels;
    public final String hint;
    private ItemStack stack;

    Stat(String label, Item item, String prefix, long unit, long[] steps, String[] stepLabels, String hint) {
        this.label = label;
        this.item = item;
        this.prefix = prefix;
        this.unit = unit;
        this.steps = steps;
        this.stepLabels = stepLabels;
        this.hint = hint;
    }

    public ItemStack stack() {
        if (stack == null) stack = new ItemStack(item);
        return stack;
    }

    public String fmt(long v) {
        if (this == PLAYTIME) return Fmt.duration(v);
        return prefix + Fmt.compact(v);
    }

    public String fmtExact(long v) {
        if (this == PLAYTIME) return Fmt.exact(v) + " s";
        return prefix + Fmt.exact(v);
    }
}
