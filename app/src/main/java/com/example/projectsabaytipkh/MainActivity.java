package com.example.projectsabaytipkh;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnExploreNow;
    private ImageView ivBell, ivTopLogo;
    private TextView tvSeeAllGems;
    private LinearLayout cardBousra, cardKohTaKiev, cardKampongPhluk;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnExploreNow = findViewById(R.id.btnExploreNow);
        ivBell = findViewById(R.id.ivBell);
        ivTopLogo = findViewById(R.id.ivTopLogo);
        tvSeeAllGems = findViewById(R.id.tvSeeAllGems);
        cardBousra = findViewById(R.id.cardBousra);
        cardKohTaKiev = findViewById(R.id.cardKohTaKiev);
        cardKampongPhluk = findViewById(R.id.cardKampongPhluk);

        applyPressAnimation(btnExploreNow);
        applyPressAnimation(ivBell);
        applyPressAnimation(ivTopLogo);
        applyPressAnimation(tvSeeAllGems);
        applyPressAnimation(cardBousra);
        applyPressAnimation(cardKohTaKiev);
        applyPressAnimation(cardKampongPhluk);

        btnExploreNow.setOnClickListener(v ->
                Toast.makeText(this, "Exploring Cambodia...", Toast.LENGTH_SHORT).show()
        );

        ivBell.setOnClickListener(v ->
                Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
        );

        tvSeeAllGems.setOnClickListener(v ->
                Toast.makeText(this, "Showing all Hidden Gems", Toast.LENGTH_SHORT).show()
        );

        cardBousra.setOnClickListener(v ->
                Toast.makeText(this, "Bousra Waterfall • Mondulkiri", Toast.LENGTH_SHORT).show()
        );

        cardKohTaKiev.setOnClickListener(v ->
                Toast.makeText(this, "Koh Ta Kiev Island • Sihanoukville", Toast.LENGTH_SHORT).show()
        );

        cardKampongPhluk.setOnClickListener(v ->
                Toast.makeText(this, "Kampong Phluk • Siem Reap", Toast.LENGTH_SHORT).show()
        );
    }

    @SuppressLint("ClickableViewAccessibility")
    private void applyPressAnimation(View targetView) {
        if (targetView == null) return;
        targetView.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.96f)
                            .scaleY(0.96f)
                            .setDuration(110)
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(110)
                            .start();
                    break;
            }
            return false;
        });
    }

}
