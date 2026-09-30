package org.sosalerter.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Random;

/** Offline/demo OTP verification flow. The generated OTP is displayed so the project works without an SMS backend. */
public class OtpVerificationActivity extends AppCompatActivity {
    private String otp;
    private String name;
    private boolean registrationFlow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        name = getIntent().getStringExtra("name");
        registrationFlow = getIntent().getBooleanExtra("registrationFlow", true);
        otp = String.format("%06d", new Random().nextInt(1_000_000));

        TextView tvOtp = findViewById(R.id.tvDemoOtp);
        TextInputEditText etOtp = findViewById(R.id.etOtp);
        MaterialButton btnVerify = findViewById(R.id.btnVerifyOtp);
        MaterialButton btnResend = findViewById(R.id.btnResendOtp);

        tvOtp.setText("Demo OTP: " + otp);
        btnVerify.setOnClickListener(v -> {
            if (otp.equals(etOtp.getText() == null ? "" : etOtp.getText().toString().trim())) {
                SessionManager session = new SessionManager(this);
                if (name != null && !name.isEmpty()) session.saveUserName(name);
                session.setLoggedIn(true);
                if (session.isSetupCompleted()) {
                    startActivity(new Intent(this, MainActivity.class));
                } else {
                    startActivity(new Intent(this, SetupActivity.class));
                }
                finishAffinity();
            } else {
                Toast.makeText(this, "Incorrect OTP. Use the demo OTP shown above.", Toast.LENGTH_SHORT).show();
            }
        });
        btnResend.setOnClickListener(v -> {
            otp = String.format("%06d", new Random().nextInt(1_000_000));
            tvOtp.setText("Demo OTP: " + otp);
            Toast.makeText(this, "New demo OTP generated.", Toast.LENGTH_SHORT).show();
        });
    }
}
