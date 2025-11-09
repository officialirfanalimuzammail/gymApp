package com.example.sixpackgym;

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

import java.util.regex.Pattern;

public class LoginActivity extends AppCompatActivity {

    EditText edtPhone, edtPassword;
    TextView tvForgot;
    Button btnLogin;
    CheckBox chkRemember;

    SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "LoginPrefs";

    // Dummy credentials (for testing purpose only)
    private static final String DUMMY_PHONE = "03336182361";
    private static final String DUMMY_PASSWORD = "asAS12!@";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        edtPhone = findViewById(R.id.etPhone);
        edtPassword = findViewById(R.id.etPassword);
        tvForgot = findViewById(R.id.tvForgot);
        btnLogin = findViewById(R.id.btnLogin);
        chkRemember = findViewById(R.id.cbRemember);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        String prefillPhone = getIntent().getStringExtra("prefill_phone");
        String prefillPassword = getIntent().getStringExtra("prefill_password");
        if (prefillPhone != null) {
            edtPhone.setText(prefillPhone);
        }
        if (prefillPassword != null) {
            edtPassword.setText(prefillPassword);
        }

        //  Auto-login if "Remember Me" is true
        if (sharedPreferences.getBoolean("remember", false)) {
            String savedPhone = sharedPreferences.getString("phone", "");
            String savedPassword = sharedPreferences.getString("password", "");

            if (savedPhone.equals(DUMMY_PHONE) && savedPassword.equals(DUMMY_PASSWORD)) {
                goToProfile(savedPhone, savedPassword);
                return;
            } else {
                // Reset saved data if it doesn’t match dummy credentials
                sharedPreferences.edit().clear().apply();
            }
        }

        // forget text listener
        tvForgot.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgetPasswordActivity.class);
            startActivity(intent);
        });

        // Login button click listener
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

            // ✅ Dummy login verification
            if (phone.equals(DUMMY_PHONE) && password.equals(DUMMY_PASSWORD)) {
                if (chkRemember.isChecked()) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("remember", true);
                    editor.putString("phone", phone);
                    editor.putString("password", password);
                    editor.apply();
                }

                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                goToProfile(phone, password);
            } else {
                Toast.makeText(this, "Incorrect phone or password", Toast.LENGTH_SHORT).show();
                edtPassword.setText("");
            }
        });

        // ✅ Handle window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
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
}
