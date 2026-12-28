package com.example.scandepenses.statistics;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Les trois périodes des statistiques et leur calcul de dates.
 * Aucune dépendance Android : testable sur PC.
 *
 * - DAY   : le jour (pas de graphique : les dates n'ont pas d'heure)
 * - WEEK  : lundi -> dimanche, une barre par jour (Lun ... Dim)
 * - MONTH : le mois, une barre par tranche de 7 jours (1-7, 8-14, 15-21, 22-28, 29-fin)
 */
public enum StatsPeriod {
    DAY, WEEK, MONTH;

    private static final String[] DAY_LABELS = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

    /** Une tranche du graphique : une étiquette et un intervalle de dates inclus. */
    public static final class Bucket {
        public final String label;
        public final String startDate;
        public final String endDate;

        Bucket(String label, String startDate, String endDate) {
            this.label = label;
            this.startDate = startDate;
            this.endDate = endDate;
        }
    }

    /** Nom affiché à côté du total : "Jour", "Semaine" ou "Mois". */
    public String displayName() {
        switch (this) {
            case DAY:  return "Jour";
            case WEEK: return "Semaine";
            default:   return "Mois";
        }
    }

    /** {date de début, date de fin} incluses, au format yyyy-MM-dd. */
    public String[] range(Calendar ref) {
        switch (this) {
            case DAY: {
                String d = format(ref);
                return new String[]{d, d};
            }
            case WEEK: {
                Calendar start = mondayOf(ref);
                Calendar end = (Calendar) start.clone();
                end.add(Calendar.DAY_OF_MONTH, 6);
                return new String[]{format(start), format(end)};
            }
            default: {
                Calendar start = (Calendar) ref.clone();
                start.set(Calendar.DAY_OF_MONTH, 1);
                Calendar end = (Calendar) start.clone();
                end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
                return new String[]{format(start), format(end)};
            }
        }
    }

    /** Tranches du graphique (liste vide pour DAY). */
    public List<Bucket> buckets(Calendar ref) {
        List<Bucket> list = new ArrayList<>();
        if (this == WEEK) {
            Calendar day = mondayOf(ref);
            for (int i = 0; i < 7; i++) {
                String d = format(day);
                list.add(new Bucket(DAY_LABELS[i], d, d));
                day.add(Calendar.DAY_OF_MONTH, 1);
            }
        } else if (this == MONTH) {
            Calendar c = (Calendar) ref.clone();
            int lastDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);
            for (int s = 1; s <= lastDay; s += 7) {
                int e = Math.min(s + 6, lastDay);
                c.set(Calendar.DAY_OF_MONTH, s);
                String startDate = format(c);
                c.set(Calendar.DAY_OF_MONTH, e);
                String endDate = format(c);
                list.add(new Bucket(s == e ? String.valueOf(s) : s + "-" + e, startDate, endDate));
            }
        }
        return list;
    }

    /**
     * Barres du graphique à partir des totaux par jour.
     * Les tranches sans dépense reçoivent 0 (getDailyTotals ne renvoie que les jours avec dépenses).
     */
    public List<StatsResult.Bar> buildBars(Calendar ref, Map<String, Double> dailyTotals) {
        List<StatsResult.Bar> bars = new ArrayList<>();
        for (Bucket b : buckets(ref)) {
            bars.add(new StatsResult.Bar(b.label, sumInRange(dailyTotals, b.startDate, b.endDate)));
        }
        return bars;
    }

    /** Somme des totaux dont la date est comprise (incluse) entre start et end. */
    public static double sumInRange(Map<String, Double> dailyTotals, String start, String end) {
        double sum = 0;
        for (Map.Entry<String, Double> e : dailyTotals.entrySet()) {
            String d = e.getKey();
            if (d.compareTo(start) >= 0 && d.compareTo(end) <= 0) {
                sum += e.getValue();
            }
        }
        return sum;
    }

    // ------------------------------------------------------------------

    /** Lundi de la semaine qui contient ref (copie : ref n'est pas modifié). */
    private static Calendar mondayOf(Calendar ref) {
        Calendar c = (Calendar) ref.clone();
        int dow = c.get(Calendar.DAY_OF_WEEK);        // dimanche = 1 ... samedi = 7
        int daysSinceMonday = (dow + 5) % 7;          // lundi = 0 ... dimanche = 6
        c.add(Calendar.DAY_OF_MONTH, -daysSinceMonday);
        return c;
    }

    static String format(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }
}
