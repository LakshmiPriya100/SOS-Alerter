package org.sosalerter.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.sosalerter.app.util.SafetyAiEngine;

public class SafetyDiaryActivity extends AppCompatActivity {
    private SharedPreferences prefs;
    private LinearLayout history;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safety_diary);
        prefs = getSharedPreferences("safety_diary", MODE_PRIVATE);

        TextInputEditText title = findViewById(R.id.etDiaryTitle);
        TextInputEditText description = findViewById(R.id.etDiaryDescription);
        TextView analysis = findViewById(R.id.tvDiaryAnalysis);
        history = findViewById(R.id.diaryHistory);

        findViewById(R.id.btnAnalyzeDiary).setOnClickListener(v -> {
            String t = title.getText() == null ? "" : title.getText().toString().trim();
            String d = description.getText() == null ? "" : description.getText().toString().trim();
            if (d.isEmpty()) {
                Toast.makeText(this, "Enter a safety experience first.", Toast.LENGTH_SHORT).show();
                return;
            }
            analysis.setText(SafetyAiEngine.analyzeDiary(this, t, d));
        });

        MaterialButton save = findViewById(R.id.btnSaveDiary);
        save.setOnClickListener(v -> {
            String t = title.getText() == null ? "" : title.getText().toString().trim();
            String d = description.getText() == null ? "" : description.getText().toString().trim();
            if (d.isEmpty()) {
                Toast.makeText(this, "Enter a description.", Toast.LENGTH_SHORT).show();
                return;
            }
            int count = prefs.getInt("count", 0) + 1;
            prefs.edit().putInt("count", count).putString("title_" + count, t).putString("description_" + count, d).apply();
            analysis.setText(SafetyAiEngine.analyzeDiary(this, t, d));
            title.setText("");
            description.setText("");
            renderHistory();
            Toast.makeText(this, "Safety diary entry saved.", Toast.LENGTH_SHORT).show();
        });
        renderHistory();
    }

    private void renderHistory() {
        history.removeAllViews();
        int count = prefs.getInt("count", 0);
        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("No diary entries yet.");
            empty.setTextColor(getColor(org.sosalerter.app.R.color.text_secondary));
            history.addView(empty);
            return;
        }
        for (int i = count; i >= Math.max(1, count - 4); i--) {
            TextView item = new TextView(this);
            String t = prefs.getString("title_" + i, "Safety entry");
            String d = prefs.getString("description_" + i, "");
            item.setText("• " + t + "\n" + d + "\n" + SafetyAiEngine.analyzeDiary(t, d).split("\\n\\n")[2]);
            item.setTextColor(getColor(org.sosalerter.app.R.color.text_primary));
            item.setTextSize(14);
            item.setPadding(0, 12, 0, 12);
            history.addView(item);
        }
    }
}
