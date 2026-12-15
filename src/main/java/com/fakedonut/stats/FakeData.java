package com.fakedonut.stats;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Donnees de simulation locales. Jamais envoyees au serveur. */
public final class FakeData {
    public static final int MONEY = 0, SHARDS = 1, KILLS = 2, DEATHS = 3, PLAYTIME = 4;
    private static final Logger LOG = LoggerFactory.getLogger("FakeDonutStats");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static FakeData instance;

    public boolean enabled = false;
    public String name = "";
    public long[] values = new long[5];
    /** Valeur du 1er joueur du faux classement, pour chaque stat (modifiable dans le JSON). */
    public long[] rivalTop = {100_000_000L, 50_000L, 12_000L, 8_000L, 900L * 3600L};
    public List<Payment> payments = new ArrayList<>();

    public static final class Payment {
        public String player;
        public long amount;
        public boolean sent;
        public long time;

        public Payment() {}

        public Payment(String player, long amount, boolean sent) {
            this.player = player;
            this.amount = amount;
            this.sent = sent;
            this.time = System.currentTimeMillis();
        }
    }

    public static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("fake_donutsmp_stats.json");
    }

    public static FakeData get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        FakeData loaded = null;
        try {
            Path f = file();
            if (Files.exists(f)) {
                try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
                    loaded = GSON.fromJson(r, FakeData.class);
                }
            }
        } catch (Exception e) {
            LOG.error("Lecture de la config impossible", e);
        }
        instance = loaded != null ? loaded : new FakeData();
        instance.sanitize();
    }

    private void sanitize() {
        if (values == null || values.length != 5) values = new long[5];
        if (rivalTop == null || rivalTop.length != 5) rivalTop = new FakeData().rivalTop;
        if (payments == null) payments = new ArrayList<>();
        if (name == null) name = "";
        for (int i = 0; i < 5; i++) if (values[i] < 0) values[i] = 0;
    }

    public void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOG.error("Sauvegarde impossible", e);
        }
    }

    public void set(int stat, long v) {
        values[stat] = Math.max(0, v);
        save();
    }

    public void add(int stat, long delta) {
        long cur = values[stat];
        long r;
        if (delta >= 0) {
            r = cur > Long.MAX_VALUE - delta ? Long.MAX_VALUE : cur + delta;
        } else {
            r = cur + delta;
            if (r < 0) r = 0;
        }
        values[stat] = r;
        save();
    }

    public void resetAll() {
        values = new long[5];
        payments.clear();
        save();
    }
}
