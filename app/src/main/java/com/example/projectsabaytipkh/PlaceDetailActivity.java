package com.example.projectsabaytipkh;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PlaceDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_PROVINCE = "extra_province";
    public static final String EXTRA_IMAGE_RES = "extra_image_res";
    public static final String EXTRA_HISTORY = "extra_history";
    public static final String EXTRA_CULTURE = "extra_culture";
    public static final String EXTRA_ACTIVITIES = "extra_activities";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String province = getIntent().getStringExtra(EXTRA_PROVINCE);
        int imageRes = getIntent().getIntExtra(EXTRA_IMAGE_RES, 0);
        String history = getIntent().getStringExtra(EXTRA_HISTORY);
        String culture = getIntent().getStringExtra(EXTRA_CULTURE);
        String activities = getIntent().getStringExtra(EXTRA_ACTIVITIES);

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvProvince = findViewById(R.id.tvDetailProvince);
        ImageView ivHero = findViewById(R.id.ivDetailHero);
        TextView tvHistory = findViewById(R.id.tvDetailHistory);
        TextView tvCulture = findViewById(R.id.tvDetailCulture);
        TextView tvActivities = findViewById(R.id.tvDetailActivities);

        if (tvTitle != null && title != null) tvTitle.setText(title);
        if (tvProvince != null && province != null) tvProvince.setText(province);
        if (ivHero != null && imageRes != 0) ivHero.setImageResource(imageRes);
        if (tvHistory != null && history != null) tvHistory.setText(history);
        if (tvCulture != null && culture != null) tvCulture.setText(culture);
        if (tvActivities != null && activities != null) tvActivities.setText(activities);
    }
}