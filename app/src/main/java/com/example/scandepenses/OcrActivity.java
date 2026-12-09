package com.example.scandepenses;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class OcrActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr);

        TextView tvResultText = findViewById(R.id.tvResultText);
        TextView tvTitle = findViewById(R.id.tvTitle);
        ProgressBar progressBar = findViewById(R.id.progressBar);

        Uri fileUri = getIntent().getData();

        if (fileUri != null) {
            TextRecognitionHelper ocrHelper = new TextRecognitionHelper();
            ocrHelper.recognizeText(this, fileUri, new TextRecognitionHelper.OnTextRecognizedListener() {
                @Override
                public void onSuccess(String extractedText) {
                    // 1. On cache le cercle de chargement
                    progressBar.setVisibility(View.GONE);
                    // 2. On change le texte du haut
                    tvTitle.setText("Analyse terminée");
                    // 3. On affiche le texte
                    tvResultText.setText(extractedText);
                }

                @Override
                public void onFailure(Exception e) {
                    progressBar.setVisibility(View.GONE);
                    tvTitle.setText("Échec de l'analyse");
                    tvResultText.setText("Erreur : Impossible de lire le texte.\n" + e.getMessage());
                }
            });
        }
    }
}