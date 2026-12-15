package com.fakedonut.stats;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FakeStatsScreen extends Screen {
    private static final String[] TABS = {
            "Dashboard", "Money", "Shards", "Kills", "Deaths",
            "Playtime", "Leaderboards", "Fake Economy", "Settings"
    };
    private static final int ACCENT = 0xFF8AD1, ORANGE = 0xFFB347, GREEN = 0x55FF77,
            RED = 0xFF5566, GRAY = 0x8A8AA0, WHITE = 0xFFFFFF;
    private static final int SW = 104;

    private int tab = 0;
    private int lbStat = 0;
    private boolean confirmOff = false;
    private boolean confirmReset = false;
    private String toast = "";
    private long toastUntil = 0;
    private String keepAmount = "";
    private String keepName = "";
    private TextFieldWidget amountField;
    private TextFieldWidget nameField;

    private final double[] shown = new double[5];
    private boolean shownInit = false;
    private float barY = -1;
    private final long openTime = System.currentTimeMillis();

    private int px, py, pw, ph, cx, cw, cy;

    public FakeStatsScreen() {
        super(Text.literal("Fake DonutSMP Stats"));
    }

    // ---------------------------------------------------------------- init

    @Override
    protected void init() {
        amountField = null;
        nameField = null;
        FakeData d = FakeData.get();
        if (d.name == null || d.name.isBlank()) {
            d.name = client.getSession().getUsername();
        }
        pw = Math.min(470, width - 8);
        ph = Math.min(270, height - 8);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cx = px + SW + 12;
        cw = pw - SW - 24;
        cy = py + 34;

        if (confirmOff || confirmReset) {
            buildConfirm();
            return;
        }
        buildSidebar();
        buildFooter();
        switch (tab) {
            case 0 -> buildDashboard(d);
            case 1, 2, 3, 4, 5 -> buildStat(d, Stat.values()[tab - 1]);
            case 6 -> buildLeaderboard();
            case 7 -> buildEconomy();
            default -> buildSettings(d);
        }
    }

    private void rebuild() {
        if (amountField != null) keepAmount = amountField.getText();
        if (nameField != null) keepName = nameField.getText();
        clearAndInit();
    }

    private ButtonWidget btn(Text label, int x, int y, int w, int h, Runnable action) {
        ButtonWidget b = ButtonWidget.builder(label, bb -> action.run()).dimensions(x, y, w, h).build();
        addDrawableChild(b);
        return b;
    }

    private ButtonWidget btn(String label, int x, int y, int w, int h, Runnable action) {
        return btn(Text.literal(label), x, y, w, h, action);
    }

    private TextFieldWidget field(int x, int y, int w, String hint, String text) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, x, y, w, 20, Text.literal(hint));
        f.setMaxLength(40);
        f.setPlaceholder(Text.literal(hint).formatted(Formatting.DARK_GRAY));
        f.setText(text);
        addDrawableChild(f);
        return f;
    }

    private void toast(String s) {
        toast = s;
        toastUntil = System.currentTimeMillis() + 2500;
    }

    private void buildSidebar() {
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            Text label = Text.literal(TABS[i]);
            if (i == tab) label = Text.literal(TABS[i]).formatted(Formatting.YELLOW);
            btn(label, px + 6, py + 34 + i * 22, SW - 12, 20, () -> {
                tab = idx;
                keepAmount = "";
                keepName = "";
                rebuild();
            });
        }
    }

    private void buildFooter() {
        int y = py + ph - 26;
        btn("Sauvegarder", px + pw - 176, y, 82, 20, () -> {
            FakeData.get().save();
            toast("Sauvegarde dans config/fake_donutsmp_stats.json");
        });
        btn("Fermer", px + pw - 88, y, 80, 20, this::close);
    }

    private void buildDashboard(FakeData d) {
        Text t = Text.literal("ACTIVER MA FAUSSE ARGENT : ").formatted(Formatting.GOLD, Formatting.BOLD)
                .append(Text.literal(d.enabled ? "ON" : "OFF").formatted(d.enabled ? Formatting.GREEN : Formatting.RED, Formatting.BOLD));
        btn(t, cx, py + 198, cw, 22, () -> {
            if (d.enabled) {
                confirmOff = true;
            } else {
                d.enabled = true;
                d.save();
            }
            rebuild();
        });
    }

    private void buildStat(FakeData d, Stat s) {
        amountField = field(cx, cy + 60, cw, s.hint, keepAmount);
        int bw = (cw - 8) / 3;
        btn("Definir", cx, cy + 86, bw, 20, () -> apply(s, 0));
        btn("+ Ajouter", cx + bw + 4, cy + 86, bw, 20, () -> apply(s, 1));
        btn("- Retirer", cx + 2 * (bw + 4), cy + 86, bw, 20, () -> apply(s, 2));
        int qw = (cw - 12) / 4;
        for (int i = 0; i < 4; i++) {
            final int k = i;
            btn("+" + s.stepLabels[k], cx + i * (qw + 4), cy + 114, qw, 20, () -> d.add(s.ordinal(), s.steps[k]));
            btn("-" + s.stepLabels[k], cx + i * (qw + 4), cy + 138, qw, 20, () -> d.add(s.ordinal(), -s.steps[k]));
        }
    }

    private void apply(Stat s, int mode) {
        long v = Fmt.parse(amountField.getText(), s.unit);
        if (v < 0) {
            toast("Montant invalide");
            return;
        }
        FakeData d = FakeData.get();
        if (mode == 0) d.set(s.ordinal(), v);
        else if (mode == 1) d.add(s.ordinal(), v);
        else d.add(s.ordinal(), -v);
        toast("Valeur mise a jour");
    }

    private void buildLeaderboard() {
        int bw = (cw - 16) / 5;
        Stat[] all = Stat.values();
        for (int i = 0; i < 5; i++) {
            final int k = i;
            Text label = Text.literal(all[i].label);
            if (i == lbStat) label = Text.literal(all[i].label).formatted(Formatting.YELLOW);
            btn(label, cx + i * (bw + 4), cy, bw, 20, () -> {
                lbStat = k;
                rebuild();
            });
        }
    }

    private void buildEconomy() {
        nameField = field(cx, cy + 30, cw, "Pseudo du joueur", keepName);
        amountField = field(cx, cy + 54, cw, "Montant (ex: 1M, 2.5B)", keepAmount);
        int bw = (cw - 4) / 2;
        btn("Payer", cx, cy + 80, bw, 20, () -> pay(true));
        btn("Recevoir (simule)", cx + bw + 4, cy + 80, bw, 20, () -> pay(false));
    }

    private void pay(boolean send) {
        FakeData d = FakeData.get();
        String n = nameField.getText().trim();
        long a = Fmt.parse(amountField.getText(), 1);
        if (!d.enabled) {
            toast("Active d'abord la fausse monnaie (Dashboard)");
            return;
        }
        if (n.isEmpty()) {
            toast("Entre un pseudo");
            return;
        }
        if (a <= 0) {
            toast("Montant invalide");
            return;
        }
        if (send) {
            if (a > d.values[FakeData.MONEY]) {
                toast("Solde fictif insuffisant");
                return;
            }
            d.add(FakeData.MONEY, -a);
            d.payments.add(new FakeData.Payment(n, a, true));
            toast("Paiement fictif envoye a " + n);
        } else {
            d.add(FakeData.MONEY, a);
            d.payments.add(new FakeData.Payment(n, a, false));
            toast("Argent fictif recu de " + n);
        }
        d.save();
    }

    private void buildSettings(FakeData d) {
        nameField = field(cx, cy + 14, cw, "Pseudo affiche", keepName.isEmpty() ? d.name : keepName);
        btn("Appliquer le pseudo", cx, cy + 40, cw, 20, () -> {
            String n = nameField.getText().trim();
            if (!n.isEmpty()) {
                d.name = n;
                d.save();
                toast("Pseudo applique");
            }
        });
        btn("Reinitialiser toutes les stats", cx, cy + 64, cw, 20, () -> {
            confirmReset = true;
            rebuild();
        });
    }

    private void buildConfirm() {
        int bx = width / 2 - 100, by = height / 2 + 6;
        if (confirmOff) {
            btn("Oui, desactiver", bx, by, 98, 20, () -> {
                FakeData d = FakeData.get();
                d.enabled = false;
                d.save();
                confirmOff = false;
                rebuild();
            });
        } else {
            btn("Oui, reinitialiser", bx, by, 98, 20, () -> {
                FakeData.get().resetAll();
                confirmReset = false;
                rebuild();
            });
        }
        btn("Annuler", bx + 102, by, 98, 20, () -> {
            confirmOff = false;
            confirmReset = false;
            rebuild();
        });
    }

    // -------------------------------------------------------------- render

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        // fond dessine dans render() : evite le flou vanilla
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        FakeData.get().save();
        super.close();
    }

    private static int argb(int a, int rgb) {
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private void txt(DrawContext c, String s, int x, int y, int rgb) {
        c.drawTextWithShadow(textRenderer, s, x, y, 0xFF000000 | rgb);
    }

    private void txtRight(DrawContext c, String s, int xRight, int y, int rgb) {
        txt(c, s, xRight - textRenderer.getWidth(s), y, rgb);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        FakeData d = FakeData.get();
        float fade = Math.min(1f, (System.currentTimeMillis() - openTime) / 220f);
        int fa = Math.max(8, (int) (fade * 255));

        if (!shownInit) {
            for (int i = 0; i < 5; i++) shown[i] = d.values[i];
            shownInit = true;
        }
        for (int i = 0; i < 5; i++) {
            double diff = d.values[i] - shown[i];
            shown[i] = Math.abs(diff) < 1 ? d.values[i] : shown[i] + diff * 0.22;
        }

        c.fill(0, 0, width, height, argb((int) (fade * 165), 0x05050A));
        c.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, argb(fa, ACCENT));
        c.fill(px, py, px + pw, py + ph, argb(fa, 0x12121A));
        c.fill(px, py, px + SW, py + ph, argb(fa, 0x0C0C12));
        c.fill(px, py + 26, px + pw, py + 27, argb(fa, 0x2A2A3A));

        txt(c, "Fake DonutSMP Stats", px + 8, py + 9, ACCENT);
        txt(c, "LOCAL - NON OFFICIEL", px + 130, py + 9, GRAY);
        String st = d.enabled ? "SIMULATION ON" : "SIMULATION OFF";
        txtRight(c, st, px + pw - 8, py + 9, d.enabled ? GREEN : RED);

        if (!confirmOff && !confirmReset) {
            float target = py + 34 + tab * 22;
            if (barY < 0) barY = target;
            barY += (target - barY) * 0.25f;
            c.fill(px + 2, (int) barY, px + 5, (int) barY + 20, argb(255, ACCENT));

            switch (tab) {
                case 0 -> drawDashboard(c, d);
                case 1, 2, 3, 4, 5 -> drawStat(c, d, Stat.values()[tab - 1]);
                case 6 -> drawLeaderboard(c, d);
                case 7 -> drawEconomy(c, d);
                default -> drawSettings(c, d);
            }
            if (System.currentTimeMillis() < toastUntil) {
                txt(c, toast, px + 8, py + ph - 20, GREEN);
            }
        } else {
            c.fill(px, py, px + pw, py + ph, 0xB0000000);
            int bx = width / 2 - 110, by = height / 2 - 40;
            c.fill(bx - 1, by - 1, bx + 221, by + 61, argb(255, ORANGE));
            c.fill(bx, by, bx + 220, by + 60, 0xFF14141C);
            if (confirmOff) {
                txt(c, "Desactiver la fausse monnaie ?", bx + 12, by + 10, WHITE);
                txt(c, "Tes vraies stats ne sont jamais touchees.", bx + 12, by + 24, GRAY);
            } else {
                txt(c, "Remettre toutes les stats a zero ?", bx + 12, by + 10, WHITE);
                txt(c, "Les paiements fictifs seront effaces.", bx + 12, by + 24, GRAY);
            }
        }
        super.render(c, mouseX, mouseY, delta);
    }

    private void drawDashboard(DrawContext c, FakeData d) {
        Stat[] all = Stat.values();
        for (int i = 0; i < 5; i++) {
            Stat s = all[i];
            int y = cy + i * 30;
            c.fill(cx, y, cx + cw, y + 26, 0xFF1B1B26);
            c.fill(cx, y, cx + 2, y + 26, argb(255, d.enabled ? ACCENT : GRAY));
            c.drawItem(s.stack(), cx + 8, y + 5);
            txt(c, s.label, cx + 30, y + 4, WHITE);
            txt(c, s.fmt(Math.round(shown[i])), cx + 30, y + 14, d.enabled ? ORANGE : GRAY);
            String rk = d.enabled ? "#" + Leaderboard.rank(d, i) : "-";
            txtRight(c, rk, cx + cw - 8, y + 9, d.enabled ? GREEN : GRAY);
        }
        if (!d.enabled) {
            txt(c, "Simulation desactivee : stats affichees en gris.", cx, py + 184, GRAY);
        }
    }

    private void drawStat(DrawContext c, FakeData d, Stat s) {
        int i = s.ordinal();
        c.fill(cx, cy, cx + cw, cy + 52, 0xFF1B1B26);
        c.drawItem(s.stack(), cx + 10, cy + 8);
        txt(c, s.label, cx + 34, cy + 8, GRAY);
        txt(c, s.fmt(Math.round(shown[i])), cx + 34, cy + 20, ORANGE);
        txt(c, s.fmtExact(d.values[i]), cx + 34, cy + 33, GRAY);
        txtRight(c, d.enabled ? "Rang simule #" + Leaderboard.rank(d, i) : "Simulation OFF",
                cx + cw - 8, cy + 20, d.enabled ? GREEN : RED);
        txt(c, "Raccourcis (appliques directement) :", cx, cy + 164, GRAY);
    }

    private void drawLeaderboard(DrawContext c, FakeData d) {
        Stat s = Stat.values()[lbStat];
        List<Leaderboard.Row> rows = Leaderboard.build(d, lbStat);
        int y0 = cy + 26;
        for (int i = 0; i < rows.size(); i++) {
            Leaderboard.Row r = rows.get(i);
            int y = y0 + i * 17;
            boolean me = r.me();
            c.fill(cx, y, cx + cw, y + 15, me ? 0x60FFB347 : (i % 2 == 0 ? 0xFF1B1B26 : 0xFF16161F));
            txt(c, "#" + (i + 1), cx + 6, y + 4, i < 3 ? ORANGE : GRAY);
            txt(c, r.name() + (me ? " (toi)" : ""), cx + 36, y + 4, me ? ORANGE : WHITE);
            txtRight(c, s.fmt(r.value()), cx + cw - 6, y + 4, me ? ORANGE : GRAY);
        }
        txt(c, "Classement de simulation local", cx, py + ph - 20 - 0, d.enabled ? GRAY : RED);
        if (!d.enabled) txtRight(c, "(simulation OFF)", cx + cw - 90, py + ph - 20, RED);
    }

    private void drawEconomy(DrawContext c, FakeData d) {
        c.fill(cx, cy, cx + cw, cy + 24, 0xFF1B1B26);
        txt(c, "Solde fictif", cx + 8, cy + 8, GRAY);
        txtRight(c, Stat.MONEY.fmt(Math.round(shown[0])), cx + cw - 8, cy + 8, d.enabled ? ORANGE : GRAY);

        int y = cy + 108;
        int half = cw * 6 / 10;
        txt(c, "Historique", cx, y, ACCENT);
        txt(c, "Joueurs payes", cx + half + 8, y, ACCENT);
        int n = d.payments.size();
        int shownCount = 0;
        for (int i = n - 1; i >= 0 && shownCount < 7; i--, shownCount++) {
            FakeData.Payment p = d.payments.get(i);
            String line = (p.sent ? "-> " : "<- ") + trim(p.player, 11) + " " + (p.sent ? "-" : "+") + Fmt.compact(p.amount);
            txt(c, line, cx, y + 12 + shownCount * 11, p.sent ? RED : GREEN);
        }
        Map<String, Long> totals = new LinkedHashMap<>();
        for (FakeData.Payment p : d.payments) {
            if (p.sent) totals.merge(p.player, p.amount, (a, b) -> a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b);
        }
        List<Map.Entry<String, Long>> es = new ArrayList<>(totals.entrySet());
        es.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        for (int i = 0; i < Math.min(7, es.size()); i++) {
            Map.Entry<String, Long> e = es.get(i);
            txt(c, trim(e.getKey(), 9) + " " + Fmt.compact(e.getValue()), cx + half + 8, y + 12 + i * 11, WHITE);
        }
        if (!d.enabled) txtRight(c, "Simulation OFF : paiements bloques", cx + cw, cy + 8 + 14 - 14, RED);
    }

    private void drawSettings(DrawContext c, FakeData d) {
        txt(c, "Pseudo affiche dans les classements", cx, cy, GRAY);
        int y = cy + 96;
        txt(c, "Fichier : config/fake_donutsmp_stats.json", cx, y, GRAY);
        txt(c, "Ouvrir le panneau : touche , (virgule)", cx, y + 12, GRAY);
        txt(c, "Les rivaux des classements sont reglables", cx, y + 24, GRAY);
        txt(c, "dans le JSON (champ rivalTop).", cx, y + 36, GRAY);
        txt(c, "100% local : rien n'est envoye au serveur.", cx, y + 52, GREEN);
    }

    private static String trim(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }
}
