package org.sosalerter.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin = findViewById(R.id.tvLogin);
        MaterialButton btnContinueOffline = findViewById(R.id.btnContinueOffline);

        SessionManager sessionManager = new SessionManager(this);
        btnRegister.setOnClickListener(v -> {
            String name = ((com.google.android.material.textfield.TextInputEditText) findViewById(R.id.etName)).getText().toString().trim();
            String email = ((com.google.android.material.textfield.TextInputEditText) findViewById(R.id.etEmailReg)).getText().toString().trim();
            String password = ((com.google.android.material.textfield.TextInputEditText) findViewById(R.id.etPasswordReg)).getText().toString().trim();
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                android.widget.Toast.makeText(this, "Please complete all registration fields.", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            sessionManager.saveUserName(name);
            Intent otp = new Intent(RegisterActivity.this, OtpVerificationActivity.class);
            otp.putExtra("name", name);
            otp.putExtra("registrationFlow", true);
            startActivity(otp);
        });

        tvLogin.setOnClickListener(v -> {
            finish(); // Go back to login
        });

        btnContinueOffline.setOnClickListener(v -> {
            if (sessionManager.isSetupCompleted()) {
                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(RegisterActivity.this, SetupActivity.class));
            }
            finishAffinity();
        });
    }
}
