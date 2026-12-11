package com.example.szukaniemikolaja;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WinActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_win);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvWinScore = findViewById(R.id.tvWinScore);
        Button btnPlayAgain = findViewById(R.id.btnPlayAgain);

        // Odbieramy liczbę prób z ekranu gry
        int attempts = getIntent().getIntExtra("ATTEMPTS", 1);

        if (attempts == 1) {
            tvWinScore.setText("Niesamowite! Trafiłeś w 1. próbie! 🔥");
        } else {
            tvWinScore.setText("Udało Ci się w " + attempts + " próbach!");
        }

        btnPlayAgain.setOnClickListener(v -> {
            Intent intent = new Intent(WinActivity.this, GameActivity.class);
            startActivity(intent);
            finish(); // Zamykamy ekran wygranej, żeby nie robić stosu otwartych okien
        });
    }
}
