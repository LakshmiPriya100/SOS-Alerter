package org.sosalerter.app.util;

import android.location.Location;

import java.util.List;
import java.util.Locale;

/**
 * Matches the user's real GPS position to the nearest city for which NCRB
 * city-level crime-against-women statistics are available.
 */
public final class GeospatialRiskAnalyzer {

    private GeospatialRiskAnalyzer() {}

    public static RiskAssessment.RiskResult assess(
            double userLatitude,
            double userLongitude,
            List<CrimeHotspot> hotspots
    ) {
        if (hotspots == null || hotspots.isEmpty()) {
            return new RiskAssessment.RiskResult(
                    RiskAssessment.RiskLevel.NO_DATA,
                    "No NCRB city-level crime data is configured."
            );
        }

        CrimeHotspot nearest = null;
        float nearestDistance = Float.MAX_VALUE;

        for (CrimeHotspot city : hotspots) {
            float[] result = new float[1];
            Location.distanceBetween(
                    userLatitude,
                    userLongitude,
                    city.getLatitude(),
                    city.getLongitude(),
                    result
            );

            if (result[0] < nearestDistance) {
                nearestDistance = result[0];
                nearest = city;
            }
        }

        if (nearest == null) {
            return new RiskAssessment.RiskResult(
                    RiskAssessment.RiskLevel.NO_DATA,
                    "Unable to match the GPS position to the crime dataset."
            );
        }

        if (nearestDistance > nearest.getCoverageRadiusMeters()) {
            return new RiskAssessment.RiskResult(
                    RiskAssessment.RiskLevel.NO_DATA,
                    String.format(
                            Locale.getDefault(),
                            "No NCRB city-level data is available within %.0f km of your location.",
                            nearestDistance / 1000f
                    ),
                    nearest.getAreaName(),
                    nearestDistance
            );
        }

        String message = String.format(
                Locale.getDefault(),
                "%s: %d reported cases in %s; crime rate %.1f per lakh. GPS is %.1f km from the city reference point.",
                nearest.getRiskLevel().name(),
                nearest.getCrimeCount(),
                nearest.getSourceYear(),
                nearest.getCrimeRatePerLakh(),
                nearestDistance / 1000f
        );

        return new RiskAssessment.RiskResult(
                nearest.getRiskLevel(),
                message,
                nearest.getAreaName(),
                nearestDistance
        );
    }
}
