package com.example.scandepenses;

import android.view.View;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.scandepenses.statistics.StatisticsActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvMonthlyTotal;
    private TextView tvMerchantName;
    private TextView tvExpenseDate;
    private TextView tvExpenseAmount;

    private MaterialButton btnScanReceipt;
    private MaterialCardView cardHistory;
    private MaterialCardView cardStats;
    private TextView tvSeeAll;
    private ImageButton btnMenu;
    private ImageButton btnNotifications;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        View topBar = findViewById(R.id.topBar);
        final int basePaddingTop = topBar.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(topBar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), basePaddingTop + bars.top,
                    v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
        setupListeners();
        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_home);
        // Rafraîchit le total et la dernière dépense après un scan ou ajout
        loadDashboardData();
    }

    private void initViews() {
        tvMonthlyTotal = findViewById(R.id.tvMonthlyTotal);
        tvMerchantName = findViewById(R.id.tvMerchantName);
        tvExpenseDate = findViewById(R.id.tvExpenseDate);
        tvExpenseAmount = findViewById(R.id.tvExpenseAmount);

        btnScanReceipt = findViewById(R.id.btnScanReceipt);
        cardHistory = findViewById(R.id.cardHistory);
        cardStats = findViewById(R.id.cardStats);
        tvSeeAll = findViewById(R.id.tvSeeAll);
        btnMenu = findViewById(R.id.btnMenu);
        btnNotifications = findViewById(R.id.btnNotifications);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void setupListeners() {
        btnScanReceipt.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ScannerActivity.class);
            startActivity(intent);
        });

        cardHistory.setOnClickListener(v -> openHistoryScreen());
        tvSeeAll.setOnClickListener(v -> openHistoryScreen());

        cardStats.setOnClickListener(v -> openStatsScreen());

        btnMenu.setOnClickListener(v ->
                Toast.makeText(this, "Menu latéral à connecter", Toast.LENGTH_SHORT).show()
        );

        btnNotifications.setOnClickListener(v ->
                Toast.makeText(this, "Aucune nouvelle notification", Toast.LENGTH_SHORT).show()
        );

        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_history) {
                openHistoryScreen();
                return true;
            } else if (id == R.id.nav_stats) {
                openStatsScreen();
                return true;
            }
            return false;
        });
    }

    private void openHistoryScreen() {
        Toast.makeText(this, "Ouverture de l'Historique", Toast.LENGTH_SHORT).show();
        // Exemple : startActivity(new Intent(this, HistoryActivity.class));
    }

    private void openStatsScreen() {
        startActivity(new Intent(this, StatisticsActivity.class));
    }

    private void loadDashboardData() {
        // TODO : remplacer ces valeurs par une requête sur votre base SQLite
        double monthlySpent = 87500;
        String lastMerchant = "Super U";
        String lastDate = "24/11/2026";
        double lastAmount = 12500;

        tvMonthlyTotal.setText(formatFcfa(monthlySpent));
        tvMerchantName.setText(lastMerchant);
        tvExpenseDate.setText(lastDate);
        tvExpenseAmount.setText(formatFcfa(lastAmount));
    }

    private String formatFcfa(double amount) {
        NumberFormat formatter = NumberFormat.getInstance(Locale.FRANCE);
        return formatter.format((long) amount) + " FCFA";
    }
}