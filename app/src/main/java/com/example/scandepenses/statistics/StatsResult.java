package com.example.scandepenses.statistics;

import com.example.scandepenses.database.Expense;

import java.util.ArrayList;
import java.util.List;

/** Résultat des statistiques pour une période, prêt à être affiché. */
public class StatsResult {

    /** Une barre du graphique. */
    public static class Bar {
        private final String label;
        private final double value;

        public Bar(String label, double value) {
            this.label = label;
            this.value = value;
        }

        public String getLabel() { return label; }
        public double getValue() { return value; }
    }

    private final StatsPeriod period;
    private final String startDate;
    private final String endDate;
    private final double total;
    private final List<Bar> bars;
    private final List<Expense> topExpenses;
    private final List<Expense> expenses;

    public StatsResult(StatsPeriod period, String startDate, String endDate, double total,
                       List<Bar> bars, List<Expense> topExpenses, List<Expense> expenses) {
        this.period = period;
        this.startDate = startDate;
        this.endDate = endDate;
        this.total = total;
        this.bars = bars != null ? bars : new ArrayList<Bar>();
        this.topExpenses = topExpenses != null ? topExpenses : new ArrayList<Expense>();
        this.expenses = expenses != null ? expenses : new ArrayList<Expense>();
    }

    public StatsPeriod getPeriod() { return period; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    /** Total des dépenses de la période. */
    public double getTotal() { return total; }
    /** Barres du graphique (vide pour la période "Jour"). */
    public List<Bar> getBars() { return bars; }
    /** Les plus grosses dépenses de la période. */
    public List<Expense> getTopExpenses() { return topExpenses; }
    /** Toutes les dépenses de la période, les plus récentes en premier. */
    public List<Expense> getExpenses() { return expenses; }
    /** Nombre de dépenses dans la période. */
    public int getCount() { return expenses.size(); }
}
