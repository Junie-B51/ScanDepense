package com.example.scandepenses.statistics;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Petits outils d'affichage, sans dépendance Android (donc testables sur PC).
 */
public final class StatsFormat {

    private StatsFormat() { }

    /** 12500 -> "12 500 FCFA" */
    public static String formatFcfa(double amount) {
        NumberFormat f = NumberFormat.getInstance(Locale.FRANCE);
        return f.format(Math.round(amount)) + " FCFA";
    }

    /** 2026-11-24 -> 24/11/2026 (renvoie le texte tel quel s'il n'est pas au format ISO). */
    public static String toDisplayDate(String isoDate) {
        if (isoDate == null) return "";
        String[] p = isoDate.split("-");
        return p.length == 3 ? p[2] + "/" + p[1] + "/" + p[0] : isoDate;
    }

    /**
     * Pas des lignes de repère de l'axe vertical du graphique (1, 2, 5 x 10^n),
     * pour environ 3 à 4 lignes. Ex. : max 25000 -> pas de 10000 (axe 0, 10k, 20k, 30k).
     */
    public static double niceStep(double maxValue) {
        if (maxValue <= 0) return 1000;
        double raw = maxValue / 4.0;
        double exp = Math.pow(10, Math.floor(Math.log10(raw)));
        double f = raw / exp;
        double nf = f <= 1 ? 1 : f <= 2 ? 2 : f <= 5 ? 5 : 10;
        return nf * exp;
    }

    /** Étiquette de l'axe : 0 -> "0", 500 -> "500", 10000 -> "10k", 2500 -> "2.5k". */
    public static String axisLabel(double v) {
        if (v == 0) return "0";
        if (v >= 1000) {
            double k = v / 1000.0;
            return k == Math.floor(k)
                    ? ((long) k) + "k"
                    : String.format(Locale.US, "%.1fk", k);
        }
        return String.valueOf((long) v);
    }
}
