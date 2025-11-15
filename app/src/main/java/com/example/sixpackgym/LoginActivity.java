package com.example.sixpackgym;

import android.app.ProgressDialog;
import android.content.Intent;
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
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;

import java.util.regex.Pattern;

public class LoginActivity extends AppCompatActivity {

    EditText edtPhone, edtPassword;
    TextView tvForgot, tvSignUp;
    Button btnLogin;
    CheckBox chkRemember; // Now used only for UI, not storing anything

    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    private static final String DUMMY_PHONE = "03336182361";
    private static final String DUMMY_PASSWORD = "asAS12!@";

    private String phoneToEmail(String phone) {
        return phone + "@sixpackgym.app";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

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

        tvForgot.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgetPasswordActivity.class))
        );

        tvSignUp.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignupActivity.class))
        );

        btnLogin.setOnClickListener(v -> {
            String phone = edtPhone.getText().toString().trim();
            String password = edtPassword.getText().toString();

            if (!isValidPhone(phone)) {
                edtPhone.setError("Phone must start with 03 and be 11 digits");
                edtPhone.requestFocus();
                return;
            }

            if (!isValidPassword(password)) {
                edtPassword.setError("Password must contain A-Z, a-z, 0-9 & symbol");
                edtPassword.requestFocus();
                return;
            }

            signInWithFirebase(phone, password);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void signInWithFirebase(String phone, String password) {
        String email = phoneToEmail(phone);

        progressDialog.show();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressDialog.dismiss();

                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        goToProfile(phone);
                    } else {
                        Exception e = task.getException();

                        if (e instanceof FirebaseAuthInvalidCredentialsException) {
                            Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Authentication failed: " + (e != null ? e.getMessage() : "Unknown error"),
                                    Toast.LENGTH_LONG).show();
                        }

                        // Local Dummy Login (dev mode only)
                        if (phone.equals(DUMMY_PHONE) && password.equals(DUMMY_PASSWORD)) {
                            Toast.makeText(LoginActivity.this, "Local dummy login accepted (DEV MODE)", Toast.LENGTH_SHORT).show();
                            goToProfile(phone);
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

    private void goToProfile(String phone) {
        Intent intent = new Intent(LoginActivity.this, ProfileActivity.class);
        intent.putExtra("phone", phone);
        startActivity(intent);
        finish();
    }
}
