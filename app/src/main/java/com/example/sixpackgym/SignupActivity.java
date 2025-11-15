package com.example.sixpackgym;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Random;
import java.util.regex.Pattern;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText etPhone, etPassword, etOtp;
    private Button btnSendOtp, btnVerifyOtp, btnSignUp;
    private TextView tvLogin, tvCreateGym;
    private CheckBox cbGymOwner;
    private LinearLayout otpSection;

    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    private String generatedOtp = "";
    private DatabaseReference gymRef;


    // Password validation pattern (8+ chars, one upper, one lower, one digit, one special)
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#\\$%^&+=!()\\-_*\\[\\]{};:'\"\\\\|,.<>/?`~])(?=\\S+$).{8,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        gymRef = FirebaseDatabase.getInstance().getReference("gym");
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating your account...");
        progressDialog.setCancelable(false);
        // Reference to AutoCompleteTextView
        AutoCompleteTextView gymSpinner = findViewById(R.id.gymSpinner);

        // Dummy gym list
        String[] gyms = {
                "Six Pack Gym",
                "Iron Paradise",
                "Gold Muscle Club",
                "Power Zone Fitness",
                "Alpha Strength Hub"
        };

        // Create adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                gyms
        );

        // Attach adapter
        gymSpinner.setAdapter(adapter);

        // Optional: always show dropdown when clicked
        gymSpinner.setOnClickListener(v -> gymSpinner.showDropDown());

        bindViews();
        setupListeners();
        setSignUpEnabled(false);
    }

    private void bindViews() {
        etPhone = findViewById(R.id.etGymname);
        etPassword = findViewById(R.id.etPassword);
        etOtp = findViewById(R.id.etOtp);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        btnSignUp = findViewById(R.id.btnSignUp);
        cbGymOwner = findViewById(R.id.cbGymOwner);
        tvCreateGym = findViewById(R.id.tvCreateGym);
        otpSection = findViewById(R.id.otpSection);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupListeners() {
        tvCreateGym.setOnClickListener(v -> {
            if (cbGymOwner.isChecked()) {
                Toast.makeText(this, "Opening Gym Account Creation Page...", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SignupActivity.this, CreateGymActivity.class));
            } else {
                Toast.makeText(this, "Please check 'Are you a Gym Owner?'", Toast.LENGTH_SHORT).show();
            }
        });

        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnVerifyOtp.setOnClickListener(v -> verifyOtp());

        btnSignUp.setOnClickListener(v -> {
            if (cbGymOwner.isChecked()) {
                startActivity(new Intent(SignupActivity.this, CreateGymActivity.class));
                finish();
            } else {
                validateAndSignUp();
            }
        });

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
            finish();
        });
    }

    // Simulated OTP sending (for now)
    private void sendOtp() {
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(phone)) {
            setFieldErrorAndFocus(etPhone, "Phone number is required");
            return;
        }
        if (!phone.startsWith("03") || phone.length() != 11) {
            setFieldErrorAndFocus(etPhone, "Phone must start with 03 and be 11 digits (e.g. 03XXXXXXXXX)");
            return;
        }

        generatedOtp = String.format("%06d", new Random().nextInt(1_000_000));
        Toast.makeText(this, "OTP sent to your phone: " + generatedOtp, Toast.LENGTH_LONG).show();

        otpSection.setVisibility(View.VISIBLE);
        etOtp.requestFocus();
        showKeyboard(etOtp);
    }

    private void verifyOtp() {
        String enteredOtp = etOtp.getText().toString().trim();

        if (TextUtils.isEmpty(enteredOtp)) {
            setFieldErrorAndFocus(etOtp, "Enter OTP");
            return;
        }

        if (!enteredOtp.equals(generatedOtp)) {
            setFieldErrorAndFocus(etOtp, "Incorrect OTP. Try again.");
            return;
        }

        Toast.makeText(this, "OTP Verified Successfully!", Toast.LENGTH_SHORT).show();
        setSignUpEnabled(true);

        btnSendOtp.setEnabled(false);
        btnSendOtp.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#B0B0B0")));
        btnSendOtp.setTextColor(Color.parseColor("#FFFFFF"));
    }

    // Firebase registration after validations
    private void validateAndSignUp() {

        String gymName = ((AutoCompleteTextView) findViewById(R.id.gymSpinner))
                .getText().toString().trim();

        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Gym name required
        if (TextUtils.isEmpty(gymName)) {
            Toast.makeText(this, "Please select your Gym", Toast.LENGTH_SHORT).show();
            return;
        }

        // Phone
        if (TextUtils.isEmpty(phone)) {
            setFieldErrorAndFocus(etPhone, "Phone number is required");
            return;
        }
        if (!phone.startsWith("03") || phone.length() != 11) {
            setFieldErrorAndFocus(etPhone, "Phone must start with 03 and be 11 digits");
            return;
        }

        // Password
        if (TextUtils.isEmpty(password)) {
            setFieldErrorAndFocus(etPassword, "Password is required");
            return;
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            setFieldErrorAndFocus(etPassword,
                    "Password must be 8+ chars with uppercase, lowercase, digit & special character");
            return;
        }

        // Must verify OTP first
        if (!btnSignUp.isEnabled()) {
            Toast.makeText(this, "Please verify OTP first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        String email = phone + "@sixpackgym.app"; // synthetic email

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressDialog.dismiss();

                    if (task.isSuccessful()) {

                        // Create user object
                        UserModel user = new UserModel(
                                phone,
                                password,
                                System.currentTimeMillis()
                        );

                        // Save to database
                        gymRef.child(gymName).child(phone)
                                .setValue(user)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {

                                        Toast.makeText(this,
                                                "Account created & gym data saved!",
                                                Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(SignupActivity.this,
                                                LoginActivity.class);
                                        intent.putExtra("prefill_phone", phone);
                                        intent.putExtra("prefill_password", password);
                                        startActivity(intent);
                                        finish();

                                    } else {
                                        Toast.makeText(this,
                                                "Database error: " + dbTask.getException(),
                                                Toast.LENGTH_LONG).show();
                                    }
                                });

                    } else {
                        Toast.makeText(this,
                                        "Signup failed: " +
                                                task.getException().getMessage(),
                                        Toast.LENGTH_LONG)
                                .show();
                    }
                });
    }

    private void setFieldErrorAndFocus(TextInputEditText field, String message) {
        field.setError(message);
        field.requestFocus();
        showKeyboard(field);
    }

    private void showKeyboard(View view) {
        if (view == null) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        view.post(() -> {
            view.requestFocus();
            if (imm != null) imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        });
    }

    private void setSignUpEnabled(boolean enabled) {
        btnSignUp.setEnabled(enabled);
        if (enabled) {
            btnSignUp.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#D7FB65"))); // bright
            btnSignUp.setTextColor(Color.parseColor("#000000"));
        } else {
            btnSignUp.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#B0B0B0"))); // dim
            btnSignUp.setTextColor(Color.parseColor("#666666"));
        }
    }

}
