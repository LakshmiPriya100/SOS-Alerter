package org.sosalerter.app;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.sosalerter.app.data.db.AppDatabase;
import org.sosalerter.app.data.db.dao.ContactDao;
import org.sosalerter.app.data.db.dao.EmergencySessionDao;

import java.util.concurrent.Executors;

public class AdminDashboardActivity extends AppCompatActivity {
    private TextView stats;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        stats = findViewById(R.id.tvDashboardStats);
        findViewById(R.id.btnRefreshDashboard).setOnClickListener(v -> loadStats());
        loadStats();
    }

    private void loadStats() {
        Executors.newSingleThreadExecutor().execute(() -> {
            ContactDao contacts = AppDatabase.getDatabase(this).contactDao();
            EmergencySessionDao sessions = AppDatabase.getDatabase(this).emergencySessionDao();
            int contactCount = contacts.getContactCount();
            int sosCount = sessions.getSessionCount();
            int diaryCount = getSharedPreferences("safety_diary", MODE_PRIVATE).getInt("count", 0);
            String result = "LOCAL ADMIN / ANALYTICS DASHBOARD\n\n" +
                    "Trusted contacts: " + contactCount + "\n" +
                    "Recorded SOS sessions: " + sosCount + "\n" +
                    "Safety diary entries: " + diaryCount + "\n\n" +
                    "AI dataset: 2,500 bundled safety scenarios\n" +
                    "Analytics modules: crime-risk data, SOS history, diary intelligence and current-location risk.\n\n" +
                    "All analytics shown here are local to this device.";
            runOnUiThread(() -> stats.setText(result));
        });
    }

}
