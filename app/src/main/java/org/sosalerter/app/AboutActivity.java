package org.sosalerter.app;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AboutActivity extends AppCompatActivity {

    private static final String GITHUB_REPO_URL = "";
    private static final String LEAD_GITHUB_URL = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        setupAppInfo();
        setupClickListeners();
        runStaggeredEntranceAnimation();
    }

    private void setupAppInfo() {
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String versionName = packageInfo.versionName;
            long versionCode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? packageInfo.getLongVersionCode() : packageInfo.versionCode;

            TextView tvVersion = findViewById(R.id.tv_app_version);
            TextView tvBuild = findViewById(R.id.tv_app_build);
            if (tvVersion != null) tvVersion.setText(versionName);
            if (tvBuild != null) tvBuild.setText(String.valueOf(versionCode));
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void setupClickListeners() {
        View btnLeadGithub = findViewById(R.id.btn_lead_github);
        if (btnLeadGithub != null) {
            btnLeadGithub.setOnClickListener(v -> openRepositoryUrl(LEAD_GITHUB_URL));
        }

        View cardSupport = findViewById(R.id.card_support_dev);
        if (cardSupport != null) {
            cardSupport.setOnClickListener(v -> showSupportDialog());
        }
    }

    private void runStaggeredEntranceAnimation() {
        final View[] cards = new View[] {
                findViewById(R.id.card_about_app),
                findViewById(R.id.card_app_info),
                findViewById(R.id.card_project_info),
                findViewById(R.id.card_project_lead),
                findViewById(R.id.card_support_dev)
        };

        Handler handler = new Handler();
        for (int i = 0; i < cards.length; i++) {
            final View card = cards[i];
            if (card != null) {
                card.setVisibility(View.INVISIBLE);
                final int delay = i * 70;
                handler.postDelayed(() -> {
                    card.setVisibility(View.VISIBLE);
                    Animation anim = AnimationUtils.loadAnimation(AboutActivity.this, R.anim.slide_up_fade);
                    card.startAnimation(anim);
                }, delay);
            }
        }
    }

    private void openRepositoryUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            Toast.makeText(this,
                    "GitHub repository link will be added after the project is published.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        openUrl(url);
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Could not open URL link", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSupportDialog() {
        if (isFinishing() || isDestroyed()) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Support SOS Alerter")
                .setMessage("SOS Alerter is a free safety utility.\n\n"
                        + "The project is maintained by SatyaSri.\n\n"
                        + "The GitHub repository link can be added after the project is published.")
                .setPositiveButton("Close", null)
                .show();
    }
}
