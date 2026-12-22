package com.example.projectsabaytipkh;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "sabaytip_profile_prefs";
    public static final String KEY_UID = "uid";
    public static final String KEY_NAME = "name";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_CITY = "city";
    public static final String KEY_LANG = "language";
    public static final String KEY_ALERTS = "alerts";

    private SharedPreferences prefs;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvBadge;
    private TextView tvLanguage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        View root = findViewById(android.R.id.content);
        View scrollProfile = findViewById(R.id.scrollProfile);
        if (root != null && scrollProfile != null) {
            final int baseBottomPad = scrollProfile.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) scrollProfile.getLayoutParams();
                if (lp != null) {
                    lp.topMargin = bars.top;
                }
                scrollProfile.setPadding(
                        scrollProfile.getPaddingLeft(),
                        scrollProfile.getPaddingTop(),
                        scrollProfile.getPaddingRight(),
                        Math.max(baseBottomPad, bars.bottom + 80)
                );
                return insets;
            });
        }

        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvBadge = findViewById(R.id.tvProfileBadge);
        tvLanguage = findViewById(R.id.tvCurrentLanguage);

        loadAndSyncProfile();

        View navHome = findViewById(R.id.navHome);
        if (navHome != null) {
            navHome.setOnClickListener(v -> goHome());
        }

        View navSaved = findViewById(R.id.navSaved);
        if (navSaved != null) {
            navSaved.setOnClickListener(v ->
                    Toast.makeText(this, "Saved places coming soon", Toast.LENGTH_SHORT).show());
        }

        View rowSaved = findViewById(R.id.rowSavedPlaces);
        if (rowSaved != null) {
            rowSaved.setOnClickListener(v ->
                    Toast.makeText(this, "Opening saved destinations", Toast.LENGTH_SHORT).show());
        }

        View.OnClickListener editListener = v -> showEditProfileDialog();
        View btnEditTop = findViewById(R.id.btnEditProfileTop);
        View rowEdit = findViewById(R.id.rowEditProfile);
        if (btnEditTop != null) btnEditTop.setOnClickListener(editListener);
        if (rowEdit != null) rowEdit.setOnClickListener(editListener);

        View rowLang = findViewById(R.id.rowLanguage);
        if (rowLang != null) {
            rowLang.setOnClickListener(v -> showLanguageDialog());
        }

        com.google.android.material.switchmaterial.SwitchMaterial switchAlerts = findViewById(R.id.switchAlerts);
        if (switchAlerts != null) {
            switchAlerts.setChecked(prefs.getBoolean(KEY_ALERTS, true));
            switchAlerts.setOnCheckedChangeListener((buttonView, isChecked) ->
                    prefs.edit().putBoolean(KEY_ALERTS, isChecked).apply());
        }

        View rowLogout = findViewById(R.id.rowLogout);
        if (rowLogout != null) {
            rowLogout.setOnClickListener(v -> signOut());
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goHome();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAndSyncProfile();
    }

    private void loadAndSyncProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            bindFallbackFromPrefs(null);
            return;
        }

        String uid = user.getUid();
        String savedUid = prefs.getString(KEY_UID, "");
        if (!uid.equals(savedUid)) {
            prefs.edit()
                    .putString(KEY_UID, uid)
                    .remove(KEY_NAME)
                    .remove(KEY_EMAIL)
                    .remove(KEY_CITY)
                    .apply();
        }

        bindFallbackFromPrefs(user);

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    String fullName = doc.getString("fullName");
                    String email = doc.getString("email");
                    String city = doc.getString("city");

                    String resolvedName = !TextUtils.isEmpty(fullName)
                            ? fullName.trim()
                            : (!TextUtils.isEmpty(user.getDisplayName()) ? user.getDisplayName().trim() : "Explorer");
                    String resolvedEmail = !TextUtils.isEmpty(email)
                            ? email.trim()
                            : (!TextUtils.isEmpty(user.getEmail()) ? user.getEmail().trim() : "No email");
                    String resolvedCity = !TextUtils.isEmpty(city) ? city.trim() : "Phnom Penh";

                    prefs.edit()
                            .putString(KEY_UID, uid)
                            .putString(KEY_NAME, resolvedName)
                            .putString(KEY_EMAIL, resolvedEmail)
                            .putString(KEY_CITY, resolvedCity)
                            .apply();

                    renderUi(resolvedName, resolvedEmail, resolvedCity);
                });
    }

    private void bindFallbackFromPrefs(FirebaseUser user) {
        String authName = (user != null && !TextUtils.isEmpty(user.getDisplayName()))
                ? user.getDisplayName().trim()
                : "Explorer";
        String authEmail = (user != null && !TextUtils.isEmpty(user.getEmail()))
                ? user.getEmail().trim()
                : "No email";

        String name = prefs.getString(KEY_NAME, authName);
        String email = prefs.getString(KEY_EMAIL, authEmail);
        String city = prefs.getString(KEY_CITY, "Phnom Penh");

        renderUi(name, email, city);
    }

    private void renderUi(String name, String email, String city) {
        String lang = prefs.getString(KEY_LANG, "English / ខ្មែរ");
        if (tvName != null) tvName.setText(name);
        if (tvEmail != null) tvEmail.setText(email);
        if (tvBadge != null) tvBadge.setText(city + " · Explorer");
        if (tvLanguage != null) tvLanguage.setText(lang);
    }

    private void showEditProfileDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        EditText etName = new EditText(this);
        etName.setHint("Full name");
        etName.setText(tvName != null ? tvName.getText().toString() : "");
        container.addView(etName);

        EditText etCity = new EditText(this);
        etCity.setHint("Province / City");
        etCity.setText(prefs.getString(KEY_CITY, "Phnom Penh"));
        container.addView(etCity);

        new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(container)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newCity = etCity.getText().toString().trim();

                    String finalName = TextUtils.isEmpty(newName) ? "Explorer" : newName;
                    String finalCity = TextUtils.isEmpty(newCity) ? "Phnom Penh" : newCity;

                    prefs.edit()
                            .putString(KEY_NAME, finalName)
                            .putString(KEY_CITY, finalCity)
                            .apply();

                    FirebaseUser user = auth.getCurrentUser();
                    if (user != null) {
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(finalName)
                                .build();
                        user.updateProfile(profileUpdates);

                        Map<String, Object> updates = new HashMap<>();
                        updates.put("fullName", finalName);
                        updates.put("city", finalCity);
                        db.collection("users")
                                .document(user.getUid())
                                .set(updates, SetOptions.merge());
                    }

                    String email = prefs.getString(KEY_EMAIL, user != null && user.getEmail() != null ? user.getEmail() : "No email");
                    renderUi(finalName, email, finalCity);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLanguageDialog() {
        String[] options = {"English / ខ្មែរ", "ខ្មែរ (Khmer)", "English"};
        new AlertDialog.Builder(this)
                .setTitle("Select Language")
                .setItems(options, (dialog, which) -> {
                    prefs.edit().putString(KEY_LANG, options[which]).apply();
                    renderUi(
                            tvName != null ? tvName.getText().toString() : "Explorer",
                            tvEmail != null ? tvEmail.getText().toString() : "No email",
                            prefs.getString(KEY_CITY, "Phnom Penh")
                    );
                })
                .show();
    }

    private void signOut() {
        auth.signOut();
        prefs.edit().clear().apply();

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void goHome() {
        Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}