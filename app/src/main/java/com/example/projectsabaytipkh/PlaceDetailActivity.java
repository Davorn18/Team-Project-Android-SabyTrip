package com.example.projectsabaytipkh;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PlaceDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_PROVINCE = "extra_province";
    public static final String EXTRA_IMAGE_RES = "extra_image_res";
    public static final String EXTRA_HISTORY = "extra_history";
    public static final String EXTRA_CULTURE = "extra_culture";
    public static final String EXTRA_ACTIVITIES = "extra_activities";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        View root = findViewById(android.R.id.content);
        View btnBack = findViewById(R.id.btnBackDetail);

        if (btnBack != null) {
            applyAmberLeftArrowStyle(btnBack);
        }

        if (root != null && btnBack != null && btnBack.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams baseParams = (ViewGroup.MarginLayoutParams) btnBack.getLayoutParams();
            final int baseTopMargin = baseParams.topMargin;
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) btnBack.getLayoutParams();
                params.topMargin = Math.max(baseTopMargin, statusBars.top + 12);
                btnBack.setLayoutParams(params);
                return insets;
            });
        }

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String province = getIntent().getStringExtra(EXTRA_PROVINCE);
        int imageRes = getIntent().getIntExtra(EXTRA_IMAGE_RES, R.drawable.bayon_temple);
        String history = getIntent().getStringExtra(EXTRA_HISTORY);
        String culture = getIntent().getStringExtra(EXTRA_CULTURE);
        String activities = getIntent().getStringExtra(EXTRA_ACTIVITIES);

        ImageView ivPlace = findViewById(R.id.ivPlaceDetail);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvProvince = findViewById(R.id.tvDetailProvince);
        TextView tvHistory = findViewById(R.id.tvDetailHistory);
        TextView tvCulture = findViewById(R.id.tvDetailCulture);
        TextView tvActivities = findViewById(R.id.tvDetailActivities);

        if (ivPlace != null) ivPlace.setImageResource(imageRes);
        if (tvTitle != null) tvTitle.setText(title != null ? title : "");
        if (tvProvince != null) tvProvince.setText(province != null ? province : "");
        if (tvHistory != null) tvHistory.setText(history != null ? history : "");
        if (tvCulture != null) tvCulture.setText(culture != null ? culture : "");
        if (tvActivities != null) tvActivities.setText(activities != null ? activities : "");

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> navigateToHome());
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateToHome();
            }
        });
    }

    private void applyAmberLeftArrowStyle(View btnBack) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xFFE9BE63);

        Drawable leftArrow = new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            {
                paint.setColor(0xFF123C2F);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(5.5f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
            }

            @Override
            public void draw(@NonNull Canvas canvas) {
                float w = getBounds().width();
                float h = getBounds().height();
                float cy = h / 2f;
                float left = w * 0.24f;
                float right = w * 0.76f;
                float headOffset = w * 0.18f;

                Path path = new Path();
                path.moveTo(right, cy);
                path.lineTo(left, cy);
                path.moveTo(left + headOffset, cy - headOffset);
                path.lineTo(left, cy);
                path.lineTo(left + headOffset, cy + headOffset);
                canvas.drawPath(path, paint);
            }

            @Override
            public void setAlpha(int alpha) {
                paint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(@Nullable ColorFilter colorFilter) {
                paint.setColorFilter(colorFilter);
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };

        if (btnBack instanceof ImageView) {
            ImageView iv = (ImageView) btnBack;
            iv.setBackground(circle);
            iv.setImageDrawable(leftArrow);
            iv.setImageTintList(null);
            int pad = (int) (10 * getResources().getDisplayMetrics().density);
            iv.setPadding(pad, pad, pad, pad);
        } else if (btnBack instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) btnBack;
            group.setBackground(circle);
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof ImageView) {
                    ImageView iv = (ImageView) child;
                    iv.setImageDrawable(leftArrow);
                    iv.setImageTintList(null);
                }
            }
        } else {
            LayerDrawable layers = new LayerDrawable(new Drawable[]{circle, leftArrow});
            int inset = (int) (10 * getResources().getDisplayMetrics().density);
            layers.setLayerInset(1, inset, inset, inset, inset);
            layers.setLayerGravity(1, Gravity.CENTER);
            btnBack.setBackground(layers);
        }
    }

    private void navigateToHome() {
        if (!isTaskRoot()) {
            finish();
            return;
        }
        Intent intent = new Intent(PlaceDetailActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}