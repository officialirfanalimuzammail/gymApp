package com.example.sixpackgym;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;

import java.util.regex.Pattern;

public class LoginActivity extends AppCompatActivity {

    EditText edtPhone, edtPassword;
    TextView tvForgot, tvSignUp;
    Button btnLogin;
    CheckBox chkRemember;

    SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "LoginPrefs";

    // For local debugging only — no longer used for auth with Firebase but kept for quick local fallback
    private static final String DUMMY_PHONE = "03336182361";
    private static final String DUMMY_PASSWORD = "asAS12!@";

    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    // map phone to email domain for Firebase email/password auth
    private String phoneToEmail(String phone) {
        return phone + "@sixpackgym.app";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // init FirebaseAuth
        mAuth = FirebaseAuth.getInstance();

        edtPhone = findViewById(R.id.etGymname);
        edtPassword = findViewById(R.id.etPassword);
        tvForgot = findViewById(R.id.tvForgot);
        btnLogin = findViewById(R.id.btnLogin);
        chkRemember = findViewById(R.id.cbRemember);
        tvSignUp = findViewById(R.id.tvSignUp);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Signing in...");
        progressDialog.setCancelable(false);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        String prefillPhone = getIntent().getStringExtra("prefill_phone");
        String prefillPassword = getIntent().getStringExtra("prefill_password");
        if (prefillPhone != null) {
            edtPhone.setText(prefillPhone);
        }
        if (prefillPassword != null) {
            edtPassword.setText(prefillPassword);
        }

        // Auto-login if "Remember Me" is true
        if (sharedPreferences.getBoolean("remember", false)) {
            String savedPhone = sharedPreferences.getString("phone", "");
            String savedPassword = sharedPreferences.getString("password", "");
            if (!TextUtils.isEmpty(savedPhone) && !TextUtils.isEmpty(savedPassword)) {
                // attempt Firebase login automatically
                signInWithFirebase(savedPhone, savedPassword, true);
                return;
            }
        }

        tvForgot.setOnClickListener(v -> {
            // open forget password activity (we'll show how to implement it below)
            Intent intent = new Intent(LoginActivity.this, ForgetPasswordActivity.class);
            startActivity(intent);
        });

        btnLogin.setOnClickListener(v -> {
            String phone = edtPhone.getText().toString().trim();
            String password = edtPassword.getText().toString();

            // Validation checks
            if (!isValidPhone(phone)) {
                edtPhone.setError("Invalid phone. Must be 11 digits & start with 03");
                return;
            }

            if (!isValidPassword(password)) {
                edtPassword.setError("Password must have 8+ chars, upper, lower, digit & symbol");
                return;
            }

            // Use Firebase authentication
            signInWithFirebase(phone, password, false);
        });

        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
            startActivity(intent);
        });

        // Handle window insets (unchanged)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void signInWithFirebase(String phone, String password, boolean fromAutoLogin) {
        String email = phoneToEmail(phone);

        progressDialog.show();
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    progressDialog.dismiss();
                    if (task.isSuccessful()) {
                        // success
                        if (chkRemember.isChecked() || fromAutoLogin) {
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putBoolean("remember", true);
                            editor.putString("phone", phone);
                            editor.putString("password", password); // not secure — consider encrypted prefs
                            editor.apply();
                        }
                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        goToProfile(phone, password);
                    } else {
                        // failed
                        Exception e = task.getException();
                        if (e instanceof FirebaseAuthInvalidCredentialsException) {
                            Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(LoginActivity.this, "Authentication failed: " + (e != null ? e.getMessage() : "Unknown error"), Toast.LENGTH_LONG).show();
                        }

                        // If it's not a Firebase user but matches your DUMMY credentials, let developer test:
                        if (!fromAutoLogin && phone.equals(DUMMY_PHONE) && password.equals(DUMMY_PASSWORD)) {
                            Toast.makeText(LoginActivity.this, "Local dummy login accepted", Toast.LENGTH_SHORT).show();
                            goToProfile(phone, password);
                        } else {
                            edtPassword.setText("");
                        }
                    }
                });
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^03\\d{9}$");
    }

    private boolean isValidPassword(String password) {
        Pattern pattern = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$");
        return !TextUtils.isEmpty(password) && pattern.matcher(password).matches();
    }

    private void goToProfile(String phone, String password) {
        Intent intent = new Intent(LoginActivity.this, ProfileActivity.class);
        intent.putExtra("phone", phone);
        intent.putExtra("password", password);
        startActivity(intent);
        finish();
    }

    private void showGymSelectionDialog() {
        // Dummy data
        String[] gyms = {"Iron Gym", "Powerhouse Fitness", "Elite Gym", "Muscle Factory", "ProFit Center"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Gym");
        builder.setCancelable(false);

        // Single choice list
        final int[] selectedIndex = {-1}; // store selected index
        builder.setSingleChoiceItems(gyms, -1, (dialog, which) -> selectedIndex[0] = which);

        builder.setPositiveButton("Continue", (dialog, which) -> {
            if (selectedIndex[0] == -1) {
                android.widget.Toast.makeText(this, "Please select a gym", android.widget.Toast.LENGTH_SHORT).show();
                showGymSelectionDialog(); // reopen if none selected
            } else {
                String selectedGym = gyms[selectedIndex[0]];
                android.widget.Toast.makeText(this, "Selected Gym: " + selectedGym, android.widget.Toast.LENGTH_SHORT).show();

                // TODO: Save selected gym in SharedPreferences or proceed to next activity
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

}
