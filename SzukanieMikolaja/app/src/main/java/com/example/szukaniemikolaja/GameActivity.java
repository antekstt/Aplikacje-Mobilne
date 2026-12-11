package com.example.szukaniemikolaja;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private Button[] buttons = new Button[12];
    private TextView tvStatus, tvAttempts;
    private int santaPosition;
    private int attempts = 0;
    private boolean gameWon = false;
    private MediaPlayer mediaPlayer;

    // Świąteczne emotki pod pustymi polami
    private final String[] decoys = {"🎄", "🦌", "🏠", "⛄", "🍪", "🔔"};
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvStatus = findViewById(R.id.tvStatus);
        tvAttempts = findViewById(R.id.tvAttempts);

        // Losujemy pozycję Mikołaja (liczba od 0 do 11)
        santaPosition = random.nextInt(12);

        // Podpinamy wszystkie 12 przycisków z siatki
        for (int i = 0; i < 12; i++) {
            int resID = getResources().getIdentifier("btn" + i, "id", getPackageName());
            buttons[i] = findViewById(resID);

            final int index = i;
            buttons[i].setOnClickListener(v -> handleTileClick(index));
        }
    }

    private void handleTileClick(int index) {
        // Blokada klikania, jeśli Mikołaj już został znaleziony
        if (gameWon) return;

        Button clickedBtn = buttons[index];
        clickedBtn.setEnabled(false); // Wyłączamy odkryty kafelek
        attempts++;
        tvAttempts.setText("Liczba prób: " + attempts);

        // Efekt wizualny: krótkie powiększenie kafelka przy kliknięciu
        clickedBtn.animate()
                .scaleX(1.12f)
                .scaleY(1.12f)
                .setDuration(120)
                .withEndAction(() -> clickedBtn.animate().scaleX(1f).scaleY(1f).setDuration(120).start())
                .start();

        if (index == santaPosition) {
            // TRAFIENIE!
            gameWon = true;
            clickedBtn.setText("🎅");
            clickedBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#15803D"))); // Zielony kafelek
            tvStatus.setText("Brawo! Znalazłeś Mikołaja! 🎉");
            tvStatus.setTextColor(Color.parseColor("#4ADE80"));

            playSound(R.raw.wygrana);

            // Czekamy 1.3 sekundy i przechodzimy na ekran gratulacyjny
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Intent intent = new Intent(GameActivity.this, WinActivity.class);
                intent.putExtra("ATTEMPTS", attempts); // Przekazujemy wynik na kolejny ekran
                startActivity(intent);
                finish(); // Zamykamy ekran gry, żeby przycisk "Wstecz" nie cofał do wygranej planszy
            }, 1300);

        } else {
            // PUDŁO!
            String randomDecoy = decoys[random.nextInt(decoys.length)];
            clickedBtn.setText(randomDecoy);
            clickedBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E293B"))); // Ciemny odkryty kafelek
            tvStatus.setText("Pudło! Szukaj dalej...");

            playSound(R.raw.pudlo);
        }
    }

    private void playSound(int soundResId) {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, soundResId);
        if (mediaPlayer != null) {
            mediaPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
