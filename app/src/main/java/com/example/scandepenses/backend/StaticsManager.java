package com.example.scandepenses.backend;

import android.content.Context;

import com.example.scandepenses.database.Expense;
import com.example.scandepenses.database.ExpenseRepository;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatisticsManager {

    private final ExpenseRepository expenseRepository;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    public StatisticsManager(Context context) {
        this.expenseRepository = new ExpenseRepository(context.getApplicationContext());
    }

    // =========================================================
    // 1. TOTALS (Today, This Week, This Month)
    // =========================================================

    public double getDailyTotal() {
        try {
            String today = ExpenseRepository.today();
            return expenseRepository.getTotalBetween(today, today);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public double getWeeklyTotal() {
        try {
            String[] range = ExpenseRepository.currentWeekRange();
            return expenseRepository.getTotalBetween(range[0], range[1]);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public double getMonthlyTotal() {
        try {
            String[] range = ExpenseRepository.currentMonthRange();
            return expenseRepository.getTotalBetween(range[0], range[1]);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public double getTotalBetween(String startDate, String endDate) {
        try {
            if (startDate == null || endDate == null) return 0.0;
            return expenseRepository.getTotalBetween(startDate, endDate);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    // =========================================================
    // 2. DAILY TOTALS (Fills missing days with 0.0 for charts)
    // =========================================================

    public Map<String, Double> getCurrentWeekDailyTotals() {
        String[] range = ExpenseRepository.currentWeekRange();
        return getDailyTotalsFilled(range[0], range[1]);
    }

    public Map<String, Double> getCurrentMonthDailyTotals() {
        String[] range = ExpenseRepository.currentMonthRange();
        return getDailyTotalsFilled(range[0], range[1]);
    }

    public Map<String, Double> getDailyTotalsFilled(String startDate, String endDate) {
        Map<String, Double> filled = new LinkedHashMap<>();
        try {
            Map<String, Double> raw = expenseRepository.getDailyTotals(startDate, endDate);

            Calendar current = Calendar.getInstance();
            Calendar end = Calendar.getInstance();
            current.setTime(DATE_FORMAT.parse(startDate));
            end.setTime(DATE_FORMAT.parse(endDate));

            while (!current.after(end)) {
                String dayKey = DATE_FORMAT.format(current.getTime());
                Double amount = raw.get(dayKey);
                filled.put(dayKey, amount != null ? amount : 0.0);
                current.add(Calendar.DAY_OF_MONTH, 1);
            }
        } catch (ParseException | RuntimeException e) {
            e.printStackTrace();
        }
        return filled;
    }

    // =========================================================
    // 3. TOP EXPENSES ("Dépenses les plus importantes")
    // =========================================================

    public List<Expense> getTopMonthlyExpenses(int limit) {
        try {
            String[] range = ExpenseRepository.currentMonthRange();
            return expenseRepository.getTopExpenses(range[0], range[1], Math.max(1, limit));
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Expense getHighestExpenseThisMonth() {
        List<Expense> top = getTopMonthlyExpenses(1);
        return top.isEmpty() ? null : top.get(0);
    }

    // =========================================================
    // 4. CATEGORY BREAKDOWN (Uses Nanfack's category field)
    // =========================================================

    public Map<String, Double> getCurrentMonthTotalsByCategory() {
        Map<String, Double> totals = new LinkedHashMap<>();
        try {
            String[] range = ExpenseRepository.currentMonthRange();
            List<Expense> expenses = expenseRepository.getBetween(range[0], range[1]);

            for (Expense expense : expenses) {
                String cat = expense.getCategory();
                if (cat == null || cat.trim().isEmpty()) {
                    cat = "Autre";
                }
                double previous = totals.containsKey(cat) ? totals.get(cat) : 0.0;
                totals.put(cat, previous + expense.getTotalAmount());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return totals;
    }

    // =========================================================
    // 5. AVERAGE & LATEST (Helpful for Dashboard / Stats UI)
    // =========================================================

    public double getMonthlyAveragePerExpense() {
        try {
            String[] range = ExpenseRepository.currentMonthRange();
            List<Expense> expenses = expenseRepository.getBetween(range[0], range[1]);
            if (expenses.isEmpty()) return 0.0;

            double sum = 0.0;
            for (Expense e : expenses) {
                sum += e.getTotalAmount();
            }
            return sum / expenses.size();
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public List<Expense> getLatestExpenses(int limit) {
        try {
            return expenseRepository.getLatest(Math.max(1, limit));
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}