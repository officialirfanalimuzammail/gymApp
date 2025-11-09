package com.example.sixpackgym;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileActivity extends AppCompatActivity {

    TextView userProfileTitle, tvPhone, tvPassword;
    Button btnEditProfile, btnLogout;
    SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "LoginPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        userProfileTitle = findViewById(R.id.userProfileTitle);
        tvPhone = findViewById(R.id.tvPhone);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        String phone = getIntent().getStringExtra("phone");


        String name = "Irfan Ali  ";
        userProfileTitle.setText(name);
        tvPhone.setText(phone);

        btnEditProfile.setOnClickListener(v ->
                Toast.makeText(this, "Edit profile feature coming soon!", Toast.LENGTH_SHORT).show()
        );


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
