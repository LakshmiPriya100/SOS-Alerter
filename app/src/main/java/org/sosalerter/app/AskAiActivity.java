package org.sosalerter.app;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import org.sosalerter.app.util.SafetyAiEngine;

public class AskAiActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ask_ai);
        TextInputEditText question = findViewById(R.id.etAiQuestion);
        TextView answer = findViewById(R.id.tvAiAnswer);
        findViewById(R.id.btnAskAi).setOnClickListener(v -> {
            String q = question.getText() == null ? "" : question.getText().toString().trim();
            if (q.isEmpty()) return;
            answer.setText(SafetyAiEngine.answer(this, q, "See Risk Map for your current area"));
        });
    }
}
