package com.example.sixpackgym;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;

public class BmiCalculatorActivity extends AppCompatActivity {

    TextInputEditText etWeight, etHeight;
    MaterialButton btnCalculate;
    MaterialTextView tvBMI, tvCategory;
    View resultLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmi_calculator);

        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        tvBMI = findViewById(R.id.tvBMI);
        tvCategory = findViewById(R.id.tvCategory);
        resultLayout = findViewById(R.id.resultLayout);

        btnCalculate.setOnClickListener(v -> calculateBMI());
    }

    private void calculateBMI() {
        String weightStr = etWeight.getText() != null ? etWeight.getText().toString().trim() : "";
        String heightStr = etHeight.getText() != null ? etHeight.getText().toString().trim() : "";

        if (weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(this, "Please enter both weight and height", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight = Double.parseDouble(weightStr);
        double height = Double.parseDouble(heightStr) / 100; // cm to m
        double bmi = weight / (height * height);

        tvBMI.setText(String.format("BMI: %.1f", bmi));
        resultLayout.setVisibility(View.VISIBLE);

        int bmiValue = (int) Math.min(bmi, 40);

        String category;
        int color;
        if (bmi < 18.5) {
            category = "Underweight";
            color = 0xFF00BFFF;
        } else if (bmi < 24.9) {
            category = "Healthy Weight";
            color = 0xFF00FF7F;
        } else if (bmi < 29.9) {
            category = "Overweight";
            color = 0xFFFFA500;
        } else {
            category = "Obese";
            color = 0xFFFF4444;
        }

        tvCategory.setText(category);
        tvCategory.setTextColor(color);
    }
}
