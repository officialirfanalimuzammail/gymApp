package com.example.sixpackgym;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ForgetPasswordActivity extends AppCompatActivity {

    private TextInputEditText etPhone;
    private Button btnReset;
    private TextView tvBackToLogin;

    // Dummy phone for testing
    private static final String DUMMY_PHONE = "03336182361";

    // SharedPreferences (same pref name used by LoginActivity)
    private static final String PREF_NAME = "LoginPrefs";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember";

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forget_password);

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        etPhone = findViewById(R.id.etGymname);
        btnReset = findViewById(R.id.btnReset);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnReset.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();

            if (!isValidPhone(phone)) {
                etPhone.setError("Invalid phone. Must start with 03 and be 11 digits");
                return;
            }

            // If phone matches dummy or is same as saved phone, allow reset
            String savedPhone = prefs.getString(KEY_PHONE, "");
            if (phone.equals(DUMMY_PHONE) || (!savedPhone.isEmpty() && phone.equals(savedPhone))) {
                String tempPassword = generateTempPassword(10); // generate 10-char temp password
                showTempPasswordDialog(phone, tempPassword);
                etPhone.setText("");
            } else {
                Toast.makeText(this, "This phone number is not registered.", Toast.LENGTH_SHORT).show();
            }
        });

        // Back to login
        tvBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(ForgetPasswordActivity.this, LoginActivity.class));
            finish();
        });

        // Handle insets for modern layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // Validate phone: starts with 03 and 11 digits
    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^03\\d{9}$");
    }

    /**
     * Generate a temporary password that satisfies:
     * - At least one upper, one lower, one digit, one special character
     * - Requested length (min 8)
     */
    private String generateTempPassword(int length) {
        if (length < 8) length = 8;

        final String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        final String lower = "abcdefghijklmnopqrstuvwxyz";
        final String digits = "0123456789";
        final String special = "@#$%^&+=!_()-[]{}<>?/\\|;:.,~`";

        SecureRandom rnd = new SecureRandom();
        List<Character> pwd = new ArrayList<>();

        // Ensure at least one of each required category
        pwd.add(upper.charAt(rnd.nextInt(upper.length())));
        pwd.add(lower.charAt(rnd.nextInt(lower.length())));
        pwd.add(digits.charAt(rnd.nextInt(digits.length())));
        pwd.add(special.charAt(rnd.nextInt(special.length())));

        String all = upper + lower + digits + special;
        for (int i = 4; i < length; i++) {
            pwd.add(all.charAt(rnd.nextInt(all.length())));
        }

        // Shuffle to avoid predictable sequences
        Collections.shuffle(pwd, rnd);

        StringBuilder sb = new StringBuilder();
        for (Character c : pwd) sb.append(c);
        return sb.toString();
    }

    /**
     * Show the temporary password to user and offer actions:
     * - Copy to clipboard
     * - Use & Auto-fill (save to SharedPreferences and go to Login with auto-filled fields)
     * - Back to Login
     */
    private void showTempPasswordDialog(String phone, String tempPassword) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Temporary Password Generated");
        builder.setMessage("Temporary password for " + phone + ":\n\n" + tempPassword +
                "\n\nUse this to login, then change your password in profile.");

        builder.setPositiveButton("Copy", (dialog, which) -> {
            copyToClipboard(tempPassword);
            Toast.makeText(this, "Password copied to clipboard.", Toast.LENGTH_SHORT).show();
        });

        builder.setNeutralButton("Use & Auto-fill", (dialog, which) -> {
            // Save temp password into SharedPreferences so Remember Me works (only if user had 'remember' checked previously)
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(KEY_PASSWORD, tempPassword);

            // If phone wasn't stored, store it and mark remember false (so user must check remember if desired)
            if (prefs.getString(KEY_PHONE, "").isEmpty()) {
                editor.putString(KEY_PHONE, phone);
                editor.putBoolean(KEY_REMEMBER, false);
            }
            editor.apply();

            // Launch LoginActivity with extras for auto-fill
            Intent intent = new Intent(ForgetPasswordActivity.this, LoginActivity.class);
            intent.putExtra("prefill_phone", phone);
            intent.putExtra("prefill_password", tempPassword);
            startActivity(intent);
            finish();
        });

        builder.setNegativeButton("Back to Login", (dialog, which) -> {
            startActivity(new Intent(ForgetPasswordActivity.this, LoginActivity.class));
            finish();
        });

        builder.setCancelable(false);
        builder.show();
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Temporary Password", text);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
        }
    }
}
