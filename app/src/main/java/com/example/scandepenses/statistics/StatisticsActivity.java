package com.example.scandepenses.statistics;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.scandepenses.R;

/**
 * Écran Statistiques (écran 8 de la maquette).
 * Les identifiants attendus dans activity_statistics.xml sont décrits dans CONTRAT-Ondoh.md.
 */
public class StatisticsActivity extends AppCompatActivity {

    private StatisticsManager manager;
    private StatsPeriod current = StatsPeriod.WEEK;

    private View tabDay, tabWeek, tabMonth;
    private TextView tvTotalLabel, tvTotalValue, tvListTitle, tvEmpty;
    private BarChartView barChart;
    private StatsExpenseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        manager = new StatisticsManager(this);
        applyStatusBarInset(findViewById(R.id.headerBar));

        tabDay = findViewById(R.id.tabDay);
        tabWeek = findViewById(R.id.tabWeek);
        tabMonth = findViewById(R.id.tabMonth);
        tvTotalLabel = findViewById(R.id.tvTotalLabel);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        tvListTitle = findViewById(R.id.tvListTitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        barChart = findViewById(R.id.barChart);

        RecyclerView rv = findViewById(R.id.rvExpenses);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StatsExpenseAdapter();
        rv.setAdapter(adapter);

        tabDay.setOnClickListener(v -> select(StatsPeriod.DAY));
        tabWeek.setOnClickListener(v -> select(StatsPeriod.WEEK));
        tabMonth.setOnClickListener(v -> select(StatsPeriod.MONTH));

        View back = findViewById(R.id.btnBack);     // facultatif
        if (back != null) back.setOnClickListener(v -> finish());

        refresh();
    }

    /**
     * Android 15+ dessine l'application sous la barre d'état. On ajoute donc la hauteur de cette
     * barre au padding du haut de l'en-tête (identifiant headerBar), pour que le titre et le
     * bouton retour ne soient plus recouverts.
     */
    private void applyStatusBarInset(View header) {
        if (header == null) return;
        final int basePaddingTop = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), basePaddingTop + bars.top,
                    v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();   // met à jour les chiffres si des dépenses ont changé entre-temps
    }

    private void select(StatsPeriod period) {
        current = period;
        refresh();
    }

    private void refresh() {
        StatsResult r = manager.compute(current);

        // Onglet actif (à styler avec un sélecteur "state_selected" dans le XML)
        tabDay.setSelected(current == StatsPeriod.DAY);
        tabWeek.setSelected(current == StatsPeriod.WEEK);
        tabMonth.setSelected(current == StatsPeriod.MONTH);

        tvTotalLabel.setText("Total (" + current.displayName() + ")");
        tvTotalValue.setText(StatsFormat.formatFcfa(r.getTotal()));

        if (current == StatsPeriod.DAY) {
            // Les dates n'ont pas d'heure : pas de graphique, on liste les dépenses du jour.
            barChart.setVisibility(View.GONE);
            tvListTitle.setText("Dépenses du jour");
            adapter.setItems(r.getExpenses());
        } else {
            barChart.setVisibility(View.VISIBLE);
            barChart.setBars(r.getBars());
            tvListTitle.setText("Dépenses les plus importantes");
            adapter.setItems(r.getTopExpenses());
        }

        tvEmpty.setVisibility(r.getCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
