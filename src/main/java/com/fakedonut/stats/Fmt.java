package com.fakedonut.stats;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Fmt {
    private static final String[] SUF = {"", "K", "M", "B", "T", "Q"};
    private static final Pattern P = Pattern.compile("^(\\d*\\.?\\d+)([kmbtq]?)$", Pattern.CASE_INSENSITIVE);

    private Fmt() {}

    public static String compact(long v) {
        if (v < 0) v = 0;
        double d = v;
        int i = 0;
        while (d >= 1000 && i < SUF.length - 1) {
            d /= 1000;
            i++;
        }
        if (i == 0) return Long.toString(v);
        String f = d >= 100 ? "%.0f" : (d >= 10 ? "%.1f" : "%.2f");
        return String.format(Locale.ROOT, f, d) + SUF[i];
    }

    public static String exact(long v) {
        return String.format(Locale.ROOT, "%,d", v).replace(',', ' ');
    }

    public static String duration(long s) {
        long d = s / 86400, h = (s % 86400) / 3600, m = (s % 3600) / 60;
        return d + "j " + h + "h " + m + "m";
    }

    /** Retourne -1 si invalide. unit = multiplicateur (3600 pour des heures). */
    public static long parse(String text, long unit) {
        if (text == null) return -1;
        String t = text.trim().replace(",", ".").replace(" ", "").replace("_", "");
        Matcher m = P.matcher(t);
        if (!m.matches()) return -1;
        BigDecimal n = new BigDecimal(m.group(1));
        long mult = switch (m.group(2).toLowerCase(Locale.ROOT)) {
            case "k" -> 1_000L;
            case "m" -> 1_000_000L;
            case "b" -> 1_000_000_000L;
            case "t" -> 1_000_000_000_000L;
            case "q" -> 1_000_000_000_000_000L;
            default -> 1L;
        };
        BigDecimal r = n.multiply(BigDecimal.valueOf(mult)).multiply(BigDecimal.valueOf(unit));
        if (r.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0) return Long.MAX_VALUE;
        return r.longValue();
    }
}
