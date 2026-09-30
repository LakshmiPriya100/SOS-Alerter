package org.sosalerter.app;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class RiskMapActivity extends AppCompatActivity {
    private static final int LOCATION_REQUEST = 720;
    private RiskMapView mapView;
    private TextView tvLocation;
    private LocationManager locationManager;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_risk_map);
        mapView = findViewById(R.id.riskMapView);
        tvLocation = findViewById(R.id.tvMapLocation);
        locationManager = (LocationManager)getSystemService(LOCATION_SERVICE);
        loadLocation();
    }

    private void loadLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
            tvLocation.setText("Risk map loaded. Allow GPS to show your live position.");
            return;
        }
        try {
            Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (location == null) location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (location != null) updateMap(location);
            else tvLocation.setText("Risk map loaded. Waiting for current GPS position...");
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000, 20, listener);
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000, 50, listener);
        } catch (Exception e) {
            tvLocation.setText("Risk map loaded. GPS is currently unavailable.");
        }
    }

    private void updateMap(Location location) {
        mapView.setUserLocation(location.getLatitude(), location.getLongitude());
        tvLocation.setText(String.format(java.util.Locale.getDefault(), "Current GPS: %.6f, %.6f • Map contains all available NCRB city records", location.getLatitude(), location.getLongitude()));
    }

    private final LocationListener listener = new LocationListener() {
        @Override public void onLocationChanged(@NonNull Location location) { updateMap(location); }
    };

    @Override public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) loadLocation();
    }

    @Override protected void onDestroy() {
        try { if (locationManager != null) locationManager.removeUpdates(listener); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
