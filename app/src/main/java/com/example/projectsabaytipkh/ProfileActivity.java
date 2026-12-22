package com.example.projectsabaytipkh;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserInfo;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private ShapeableImageView ivAvatar;
    private TextView tvName, tvEmail, tvFavoritesCount, tvAuthProvider;
    private EditText etDisplayName;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::saveAvatarLocally);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        ivAvatar = findViewById(R.id.ivAvatar);
        FloatingActionButton btnChangePhoto = findViewById(R.id.btnChangePhoto);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvFavoritesCount = findViewById(R.id.tvFavoritesCount);
        tvAuthProvider = findViewById(R.id.tvAuthProvider);
        etDisplayName = findViewById(R.id.etDisplayName);
        MaterialButton btnSaveProfile = findViewById(R.id.btnSaveProfile);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnBack.setOnClickListener(v -> finish());
        btnChangePhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnSaveProfile.setOnClickListener(v -> updateDisplayName(user));
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        loadLocalAvatar();
        bindUserData(user);
        loadFavoritesCount(user.getUid());
    }

    private void bindUserData(FirebaseUser user) {
        String name = user.getDisplayName();
        if (TextUtils.isEmpty(name)) name = "Traveler";
        tvName.setText(name);
        etDisplayName.setText(name);
        tvEmail.setText(user.getEmail() != null ? user.getEmail() : "No email");

        String providerLabel = "Email";
        for (UserInfo info : user.getProviderData()) {
            if ("google.com".equals(info.getProviderId())) {
                providerLabel = "Google";
                break;
            }
        }
        tvAuthProvider.setText(providerLabel);
    }

    private void loadFavoritesCount(String uid) {
        db.collection("users").document(uid)
                .collection("favorites")
                .get()
                .addOnSuccessListener(snap -> tvFavoritesCount.setText(String.valueOf(snap.size())))
                .addOnFailureListener(e -> tvFavoritesCount.setText("0"));
    }

    private void updateDisplayName(FirebaseUser user) {
        String newName = etDisplayName.getText().toString().trim();
        if (TextUtils.isEmpty(newName)) {
            etDisplayName.setError("Please enter a name");
            return;
        }

        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(newName)
                .build();

        user.updateProfile(profileUpdates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Map<String, Object> data = new HashMap<>();
                data.put("displayName", newName);
                data.put("email", user.getEmail());

                db.collection("users").document(user.getUid()).set(data, com.google.firebase.firestore.SetOptions.merge());
                tvName.setText(newName);
                Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveAvatarLocally(Uri uri) {
        if (uri == null) return;
        File outFile = getAvatarFile();
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(outFile)) {
            if (in == null) return;
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            loadLocalAvatar();
            Toast.makeText(this, "Profile photo updated", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Cannot load image", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadLocalAvatar() {
        File file = getAvatarFile();
        if (file.exists()) {
            ivAvatar.setImageURI(Uri.fromFile(file));
        }
    }

    private File getAvatarFile() {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "guest";
        return new File(getFilesDir(), "avatar_" + uid + ".jpg");
    }
}