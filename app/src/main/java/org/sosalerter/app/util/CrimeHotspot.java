package org.sosalerter.app.util;

/**
 * A geographic crime-risk record derived from a published NCRB city dataset.
 *
 * The coordinates are approximate city-center coordinates used only to map a
 * city-level NCRB statistic to the user's GPS position. They are NOT the
 * locations of individual crimes.
 */
public class CrimeHotspot {

    private final String areaName;
    private final double latitude;
    private final double longitude;
    private final int crimeCount;
    private final double crimeRatePerLakh;
    private final RiskAssessment.RiskLevel riskLevel;
    private final float coverageRadiusMeters;
    private final String sourceYear;
    private final String sourceName;

    public CrimeHotspot(
            String areaName,
            double latitude,
            double longitude,
            int crimeCount,
            double crimeRatePerLakh,
            RiskAssessment.RiskLevel riskLevel,
            float coverageRadiusMeters,
            String sourceYear,
            String sourceName
    ) {
        this.areaName = areaName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.crimeCount = crimeCount;
        this.crimeRatePerLakh = crimeRatePerLakh;
        this.riskLevel = riskLevel;
        this.coverageRadiusMeters = coverageRadiusMeters;
        this.sourceYear = sourceYear;
        this.sourceName = sourceName;
    }

    public String getAreaName() { return areaName; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getCrimeCount() { return crimeCount; }
    public double getCrimeRatePerLakh() { return crimeRatePerLakh; }
    public RiskAssessment.RiskLevel getRiskLevel() { return riskLevel; }
    public float getCoverageRadiusMeters() { return coverageRadiusMeters; }
    public String getSourceYear() { return sourceYear; }
    public String getSourceName() { return sourceName; }
}
