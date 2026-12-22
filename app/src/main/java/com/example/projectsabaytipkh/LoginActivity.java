package com.example.projectsabaytipkh;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginEmail, etLoginPassword;
    private ImageView ivTogglePassword;
    private TextView tvForgotPassword, tvGoToRegister;
    private Button btnLogin;
    private LinearLayout btnGmailLogin;
    private ProgressBar progressLogin;

    private boolean isPasswordVisible = false;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private GoogleSignInClient googleSignInClient;

    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getData() == null) {
                    setLoading(false);
                    Toast.makeText(this, "Google sign-in cancelled", Toast.LENGTH_SHORT).show();
                    return;
                }

                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                try {
                    GoogleSignInAccount account = task.getResult(ApiException.class);
                    firebaseAuthWithGoogle(account.getIdToken());
                } catch (ApiException e) {
                    setLoading(false);
                    Toast.makeText(
                            this,
                            "Google sign-in failed (code " + e.getStatusCode() + ")",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
        btnLogin = findViewById(R.id.btnLogin);
        btnGmailLogin = findViewById(R.id.btnGmailLogin);
        progressLogin = findViewById(R.id.progressLogin);

        setupGoogleSignIn();

        ivTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
        btnLogin.setOnClickListener(v -> continueWithEmail());
        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });

        btnGmailLogin.setOnClickListener(v -> startGoogleSignIn());
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void startGoogleSignIn() {
        setLoading(true);
        googleSignInClient.signOut().addOnCompleteListener(task ->
                googleSignInLauncher.launch(googleSignInClient.getSignInIntent())
        );
    }

    private void firebaseAuthWithGoogle(String idToken) {
        if (TextUtils.isEmpty(idToken)) {
            setLoading(false);
            Toast.makeText(this, "Missing Google ID token", Toast.LENGTH_LONG).show();
            return;
        }

        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        setLoading(false);
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "Firebase Google sign-in failed";
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) {
                        setLoading(false);
                        Toast.makeText(this, "User session unavailable", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    syncGoogleUserAndProceed(user);
                });
    }

    private void syncGoogleUserAndProceed(FirebaseUser user) {
        String uid = user.getUid();
        String googleName = !TextUtils.isEmpty(user.getDisplayName()) ? user.getDisplayName().trim() : "Explorer";
        String email = !TextUtils.isEmpty(user.getEmail()) ? user.getEmail().trim() : "";

        db.collection("users")
                .document(uid)
                .get()
                .addOnCompleteListener(task -> {
                    String resolvedName = googleName;
                    String resolvedCity = "Phnom Penh";

                    Map<String, Object> profile = new HashMap<>();
                    profile.put("uid", uid);
                    profile.put("email", email);
                    profile.put("provider", "google");

                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        DocumentSnapshot doc = task.getResult();
                        String existingFullName = doc.getString("fullName");
                        String existingCity = doc.getString("city");

                        if (!TextUtils.isEmpty(existingFullName)) {
                            resolvedName = existingFullName.trim();
                        } else {
                            profile.put("fullName", googleName);
                            profile.put("displayName", googleName);
                        }

                        if (!TextUtils.isEmpty(existingCity)) {
                            resolvedCity = existingCity.trim();
                        } else {
                            profile.put("city", resolvedCity);
                        }
                    } else {
                        profile.put("fullName", googleName);
                        profile.put("displayName", googleName);
                        profile.put("city", resolvedCity);
                    }

                    db.collection("users").document(uid).set(profile, SetOptions.merge());

                    savePrefsForUser(uid, resolvedName, email, resolvedCity);
                    setLoading(false);
                    Toast.makeText(this, "Signed in with Google", Toast.LENGTH_SHORT).show();
                    goToMain();
                });
    }

    private void togglePasswordVisibility() {
        int selection = etLoginPassword.getSelectionEnd();
        if (isPasswordVisible) {
            etLoginPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            isPasswordVisible = false;
        } else {
            etLoginPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            isPasswordVisible = true;
        }
        etLoginPassword.setSelection(Math.max(0, selection));
    }

    /**
     * បន្តជាមួយអ៊ីមែល៖ ពិនិត្យអ៊ីមែល និងពាក្យសម្ងាត់ រួចចូលគណនីតាម Firebase Auth.
     */
    private void continueWithEmail() {
        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etLoginEmail.setError("សូមបញ្ចូលអាសយដ្ឋានអ៊ីមែលឱ្យបានត្រឹមត្រូវ");
            etLoginEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("សូមបញ្ចូលពាក្យសម្ងាត់");
            etLoginPassword.requestFocus();
            return;
        }

        setLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        setLoading(false);
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "ការចូលគណនីបរាជ័យ";
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) {
                        setLoading(false);
                        Toast.makeText(this, "រកមិនឃើញសម័យគណនី", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    syncEmailUserAndProceed(user, email);
                });
    }

    private void syncEmailUserAndProceed(FirebaseUser user, String fallbackEmail) {
        String uid = user.getUid();
        String authName = !TextUtils.isEmpty(user.getDisplayName()) ? user.getDisplayName().trim() : "Explorer";
        String authEmail = !TextUtils.isEmpty(user.getEmail()) ? user.getEmail().trim() : fallbackEmail;

        db.collection("users")
                .document(uid)
                .get()
                .addOnCompleteListener(task -> {
                    String resolvedName = authName;
                    String resolvedEmail = authEmail;
                    String resolvedCity = "Phnom Penh";

                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        DocumentSnapshot doc = task.getResult();
                        String docName = doc.getString("fullName");
                        String docEmail = doc.getString("email");
                        String docCity = doc.getString("city");

                        if (!TextUtils.isEmpty(docName)) {
                            resolvedName = docName.trim();
                        }
                        if (!TextUtils.isEmpty(docEmail)) {
                            resolvedEmail = docEmail.trim();
                        }
                        if (!TextUtils.isEmpty(docCity)) {
                            resolvedCity = docCity.trim();
                        }
                    }

                    savePrefsForUser(uid, resolvedName, resolvedEmail, resolvedCity);
                    setLoading(false);
                    Toast.makeText(this, "ស្វាគមន៍ការត្រឡប់មកវិញ", Toast.LENGTH_SHORT).show();
                    goToMain();
                });
    }

    private void savePrefsForUser(String uid, String name, String email, String city) {
        SharedPreferences prefs = getSharedPreferences(ProfileActivity.PREFS_NAME, MODE_PRIVATE);
        String previousUid = prefs.getString(ProfileActivity.KEY_UID, "");

        SharedPreferences.Editor editor = prefs.edit();
        if (!uid.equals(previousUid)) {
            editor.clear();
        }
        editor.putString(ProfileActivity.KEY_UID, uid)
                .putString(ProfileActivity.KEY_NAME, name)
                .putString(ProfileActivity.KEY_EMAIL, email)
                .putString(ProfileActivity.KEY_CITY, city)
                .apply();
    }

    /**
     * ភ្លេចពាក្យសម្ងាត់៖ បើក Dialog កំណត់ពាក្យសម្ងាត់ឡើងវិញ ដោយបំពេញអ៊ីមែលពីប្រអប់ Login ទុកជាមុន។
     */
    private void showForgotPasswordDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        EditText etResetEmail = new EditText(this);
        etResetEmail.setHint("បញ្ចូលអ៊ីមែលគណនីរបស់អ្នក");
        etResetEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etResetEmail.setText(etLoginEmail.getText().toString().trim());
        container.addView(etResetEmail);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("កំណត់ពាក្យសម្ងាត់ឡើងវិញ")
                .setMessage("យើងនឹងផ្ញើតំណភ្ជាប់សម្រាប់កំណត់ពាក្យសម្ងាត់ថ្មីទៅកាន់អ៊ីមែលរបស់អ្នក។")
                .setView(container)
                .setPositiveButton("ផ្ញើតំណភ្ជាប់", null)
                .setNegativeButton("បោះបង់", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button sendBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            sendBtn.setOnClickListener(v -> {
                String email = etResetEmail.getText().toString().trim();
                if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etResetEmail.setError("សូមបញ្ចូលអាសយដ្ឋានអ៊ីមែលឱ្យបានត្រឹមត្រូវ");
                    etResetEmail.requestFocus();
                    return;
                }

                sendBtn.setEnabled(false);
                sendPasswordReset(email, dialog);
            });
        });

        dialog.show();
    }

    private void sendPasswordReset(String email, AlertDialog dialog) {
        setLoading(true);
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        etLoginEmail.setText(email);
                        dialog.dismiss();
                        Toast.makeText(this, "បានផ្ញើអ៊ីមែលកំណត់ពាក្យសម្ងាត់ទៅ " + email, Toast.LENGTH_LONG).show();
                    } else {
                        Button sendBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                        if (sendBtn != null) sendBtn.setEnabled(true);
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "មិនអាចផ្ញើអ៊ីមែលកំណត់ពាក្យសម្ងាត់បានទេ";
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void goToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnGmailLogin.setEnabled(!loading);
        etLoginEmail.setEnabled(!loading);
        etLoginPassword.setEnabled(!loading);
        tvForgotPassword.setEnabled(!loading);
    }
}