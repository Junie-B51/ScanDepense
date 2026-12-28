package com.example.scandepenses.statistics;

import android.content.Context;

import com.example.scandepenses.database.Expense;
import com.example.scandepenses.database.ExpenseRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

/**
 * Prépare les chiffres de l'écran Statistiques à partir de la base SQLite.
 *
 * Utilisation :
 *   StatisticsManager manager = new StatisticsManager(context);
 *   StatsResult r = manager.compute(StatsPeriod.WEEK);
 *   r.getTotal(); r.getBars(); r.getTopExpenses();
 */
public class StatisticsManager {

    /** Nombre de dépenses affichées dans "Dépenses les plus importantes". */
    public static final int TOP_COUNT = 3;

    private final ExpenseRepository repository;

    public StatisticsManager(Context context) {
        this.repository = new ExpenseRepository(context);
    }

    public StatisticsManager(ExpenseRepository repository) {
        this.repository = repository;
    }

    /** Statistiques de la période en cours (aujourd'hui, cette semaine ou ce mois). */
    public StatsResult compute(StatsPeriod period) {
        return compute(period, Calendar.getInstance());
    }

    /** Statistiques de la période qui contient la date de référence. */
    public StatsResult compute(StatsPeriod period, Calendar reference) {
        String[] range = period.range(reference);
        String start = range[0];
        String end = range[1];

        double total = repository.getTotalBetween(start, end);
        List<Expense> expenses = repository.getBetween(start, end);
        List<Expense> top = repository.getTopExpenses(start, end, TOP_COUNT);

        List<StatsResult.Bar> bars = new ArrayList<>();
        if (period != StatsPeriod.DAY) {
            Map<String, Double> daily = repository.getDailyTotals(start, end);
            bars = period.buildBars(reference, daily);
        }
        return new StatsResult(period, start, end, total, bars, top, expenses);
    }
}
