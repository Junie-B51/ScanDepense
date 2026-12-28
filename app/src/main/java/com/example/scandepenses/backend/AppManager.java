package com.example.scandepenses.backend;

import android.content.Context;
import android.net.Uri;

import com.example.scandepenses.scanner.TextRecognitionHelper;
import com.example.scandepenses.database.Expense;
import com.example.scandepenses.database.ExpenseRepository;
import com.example.scandepenses.receipt.ReceiptData;
import com.example.scandepenses.receipt.ReceiptParser;

import java.util.Collections;
import java.util.List;

public class AppManager {

    private static AppManager instance;

    private final TextRecognitionHelper ocrHelper;
    private final ExpenseRepository expenseRepository;

    public interface ScanCallback {
        void onReceiptParsed(ReceiptData data, boolean needsCorrection, String issuesText);
        void onError(String errorMessage);
    }

    private AppManager(Context context) {
        Context appContext = context.getApplicationContext();
        this.ocrHelper = new TextRecognitionHelper();
        this.expenseRepository = new ExpenseRepository(appContext);
    }

    public static synchronized AppManager getInstance(Context context) {
        if (instance == null) {
            instance = new AppManager(context);
        }
        return instance;
    }

    // =========================================================
    // 1. PIPELINE: Junielle (OCR) -> Julie (Static Parser + Validator)
    // =========================================================
    public void processReceiptImage(Context context, Uri fileUri, ScanCallback callback) {
        if (fileUri == null) {
            callback.onError("Aucune image ou PDF sélectionné.");
            return;
        }

        ocrHelper.recognizeText(context, fileUri, new TextRecognitionHelper.OnTextRecognizedListener() {
            @Override
            public void onSuccess(String extractedText) {
                try {
                    if (extractedText == null || extractedText.trim().isEmpty()) {
                        callback.onError("Aucun texte détecté. Essayez avec une photo plus nette.");
                        return;
                    }

                    // ReceiptParser.parse() is static and runs ReceiptValidator.recompute() internally
                    ReceiptData data = ReceiptParser.parse(extractedText);

                    callback.onReceiptParsed(
                            data,
                            data.needsCorrection(),
                            data.getIssuesText()
                    );
                } catch (Exception e) {
                    callback.onError("Erreur lors de l'analyse du reçu : " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Exception e) {
                callback.onError("Échec de l'OCR : " + (e != null ? e.getMessage() : "erreur inconnue"));
            }
        });
    }

    // =========================================================
    // 2. BRIDGE: Julie (ReceiptData) -> Nanfack (Expense / SQLite)
    // =========================================================
    public boolean saveExpense(String shopName, String expenseDate, double totalAmount,
                               String imagePath, String category) {
        try {
            if (shopName == null || shopName.trim().isEmpty() || totalAmount <= 0d) {
                return false;
            }

            Expense expense = new Expense(
                    shopName.trim(),
                    expenseDate != null ? expenseDate.trim() : "",
                    totalAmount,
                    imagePath != null ? imagePath : "",
                    (category == null || category.trim().isEmpty()) ? "Autre" : category.trim()
            );

            long id = expenseRepository.insert(expense);
            return id != -1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveReceiptData(ReceiptData data, String imagePath, String category) {
        if (data == null) return false;
        return saveExpense(
                data.getShopName(),
                data.getExpenseDate(),
                data.getTotalAmount(),
                imagePath,
                category
        );
    }

    // =========================================================
    // 3. CRUD: Nanfack (SQLite) -> Ondoh (HistoryActivity)
    // =========================================================
    public List<Expense> getAllExpenses() {
        try {
            return expenseRepository.getAll();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Expense getExpenseById(long expenseId) {
        try {
            return expenseRepository.getById(expenseId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean updateExpense(Expense expense) {
        try {
            if (expense == null) return false;
            return expenseRepository.update(expense) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteExpense(long expenseId) {
        try {
            return expenseRepository.delete(expenseId) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}