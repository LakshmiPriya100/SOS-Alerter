package org.sosalerter.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.material.button.MaterialButton;

import org.sosalerter.app.util.RiskAssessment;

import java.util.Locale;

/**
 * Offline-first safe-route advisor. It always renders a route plan; GPS and
 * historical risk data improve the recommendation when available.
 */
public class SafeRouteActivity extends AppCompatActivity {
    private static final int LOCATION_REQUEST = 7001;
    private TextView tvStatus;
    private double currentLat = 17.3850;
    private double currentLng = 78.4867;
    private boolean demoLocation = true;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safe_route);
        tvStatus = findViewById(R.id.tvRouteStatus);

        findViewById(R.id.btnPolice).setOnClickListener(v -> openDirections("police station"));
        findViewById(R.id.btnHospital).setOnClickListener(v -> openDirections("hospital"));
        findViewById(R.id.btnPublicPlace).setOnClickListener(v -> openDirections("busy public place"));
        findViewById(R.id.btnRefreshRoute).setOnClickListener(v -> assess());
        findViewById(R.id.btnOpenRoute).setOnClickListener(v -> openDirections("busy public place"));

        // Render immediately so the screen never appears blank/NO_DATA.
        showAssessment();
        assess();
    }

    private void assess() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            useDemoLocation("GPS permission is not granted. Showing Hyderabad demo guidance.");
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            return;
        }
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        Location l = null;
        try {
            l = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (l == null) l = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        } catch (Exception ignored) {}
        if (l == null) {
            useDemoLocation("Current GPS is unavailable. Showing Hyderabad demo guidance instead.");
            return;
        }
        currentLat = l.getLatitude();
        currentLng = l.getLongitude();
        demoLocation = false;
        showAssessment();
    }

    private void useDemoLocation(String note) {
        currentLat = 17.3850;
        currentLng = 78.4867;
        demoLocation = true;
        showAssessment();
        tvStatus.append("\n\n" + note);
    }

    private void showAssessment() {
        RiskAssessment.RiskResult r = RiskAssessment.assessRisk(currentLat, currentLng, false);
        String risk = r.getLevel().name();
        String area = r.getNearestArea() == null ? "nearest available NCRB city record" : r.getNearestArea();
        if ("NO_DATA".equals(risk)) risk = "GENERAL SAFETY GUIDANCE";

        String advice;
        if (r.getLevel() == RiskAssessment.RiskLevel.HIGH) {
            advice = "Use the main road, avoid isolated shortcuts, stay near people and move toward a staffed public location.";
        } else if (r.getLevel() == RiskAssessment.RiskLevel.MEDIUM) {
            advice = "Prefer well-lit main roads, avoid isolated shortcuts, keep your phone ready and share your trip with a trusted contact.";
        } else if (r.getLevel() == RiskAssessment.RiskLevel.LOW) {
            advice = "The matched historical record is lower risk. Continue normal precautions and remain on visible, active routes.";
        } else {
            advice = "No close historical record is available, so use the safer-route checklist: main roads, lighting, active shops/public areas and staffed destinations.";
        }

        String source = demoLocation ? "Demo location: Hyderabad (17.3850, 78.4867)" :
                String.format(Locale.getDefault(), "Live GPS: %.5f, %.5f", currentLat, currentLng);

        String routePlan = "ROUTE PLAN\n" +
                "1. Start from your current location\n" +
                "2. Prefer a well-lit main road and avoid isolated shortcuts\n" +
                "3. Stay close to active shops, people or staffed locations\n" +
                "4. If the situation becomes unsafe, use SOS and share your location\n" +
                "5. Open walking directions below for a nearby public-safety destination";

        tvStatus.setText("ROUTE ASSESSMENT\n\n" + source +
                "\nMatched area: " + area +
                "\nRisk: " + risk +
                "\n\n" + advice +
                "\n\n" + routePlan +
                "\n\nThis is safety guidance based on historical data and public-safety principles; it does not guarantee that a route is safe.");
    }

    private void openDirections(String destination) {
        String url = "https://www.google.com/maps/dir/?api=1&origin=" +
                currentLat + "," + currentLng + "&destination=" + Uri.encode(destination) + "&travelmode=walking";
        Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (web.resolveActivity(getPackageManager()) != null) {
            startActivity(web);
        } else {
            Intent geo = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + currentLat + "," + currentLng + "?q=" + Uri.encode(destination)));
            if (geo.resolveActivity(getPackageManager()) != null) startActivity(geo);
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST) assess();
    }
}
