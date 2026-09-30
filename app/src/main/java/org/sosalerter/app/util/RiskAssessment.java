package org.sosalerter.app.util;

/**
 * Risk assessment based on the real NCRB city-level dataset bundled with the
 * application. This is a historical-data risk estimate, not a prediction that
 * a crime will occur.
 */
public class RiskAssessment {

    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH,
        NO_DATA
    }

    public static class RiskResult {
        private final RiskLevel level;
        private final String message;
        private final String nearestArea;
        private final float distanceMeters;

        public RiskResult(RiskLevel level, String message) {
            this(level, message, null, -1f);
        }

        public RiskResult(
                RiskLevel level,
                String message,
                String nearestArea,
                float distanceMeters
        ) {
            this.level = level;
            this.message = message;
            this.nearestArea = nearestArea;
            this.distanceMeters = distanceMeters;
        }

        public RiskLevel getLevel() { return level; }
        public String getMessage() { return message; }
        public String getNearestArea() { return nearestArea; }
        public float getDistanceMeters() { return distanceMeters; }
    }

    public static RiskResult assessRisk(
            double latitude,
            double longitude,
            boolean isNightTime
    ) {
        // Night time is intentionally not used to change the NCRB-derived risk.
        // The user asked for the location risk to come from real crime data.
        return GeospatialRiskAnalyzer.assess(
                latitude,
                longitude,
                CrimeHotspotData.getHotspots()
        );
    }
}
