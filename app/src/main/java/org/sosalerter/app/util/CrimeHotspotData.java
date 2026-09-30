package org.sosalerter.app.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * NCRB-derived city-level crime data.
 *
 * Source dataset:
 * National Crime Records Bureau (NCRB), Crime in India 2023,
 * Table 3B.1 - Crime against Women (IPC+SLL) in Metropolitan Cities,
 * 2021-2023.
 *
 * The source reports city-level annual cases and crime rate per lakh.
 * The coordinates below are approximate city-center coordinates used to
 * connect the city-level statistic to Android GPS. They are not individual
 * incident coordinates and must not be interpreted as crime hotspots.
 *
 * Risk bands used by this app are relative to the 19-city NCRB 2023 dataset:
 * LOW    < 70.7 cases/lakh
 * MEDIUM 70.7 to 121.2 cases/lakh
 * HIGH   > 121.2 cases/lakh
 *
 * These thresholds are an application classification rule, not an NCRB
 * definition of a dangerous city.
 */
public final class CrimeHotspotData {

    private static final String SOURCE =
            "NCRB Crime in India 2023, Table 3B.1";
    private static final String YEAR = "2023";

    // 75 km is a coverage/matching radius for a city-level statistic only.
    // It is NOT a danger radius and does not mean crimes occurred within 75 km.
    private static final float CITY_COVERAGE_RADIUS_METERS = 75_000f;

    private CrimeHotspotData() {}

    public static List<CrimeHotspot> getHotspots() {
        List<CrimeHotspot> cities = new ArrayList<>();

        add(cities, "Ahmedabad (Gujarat)", 23.0225, 72.5714, 1360, 45.3);
        add(cities, "Bengaluru (Karnataka)", 12.9716, 77.5946, 4870, 120.0);
        add(cities, "Chennai (Tamil Nadu)", 13.0827, 80.2707, 745, 17.3);
        add(cities, "Coimbatore (Tamil Nadu)", 11.0168, 76.9558, 244, 22.7);
        add(cities, "Delhi City", 28.6139, 77.2090, 13366, 176.4);
        add(cities, "Ghaziabad (Uttar Pradesh)", 28.6692, 77.4538, 904, 82.1);
        add(cities, "Hyderabad (Telangana)", 17.3850, 78.4867, 3822, 101.5);
        add(cities, "Indore (Madhya Pradesh)", 22.7196, 75.8577, 1919, 184.9);
        add(cities, "Jaipur (Rajasthan)", 26.9124, 75.7873, 3872, 266.3);
        add(cities, "Kanpur (Uttar Pradesh)", 26.4499, 80.3319, 2071, 155.1);
        add(cities, "Kochi (Kerala)", 9.9312, 76.2673, 783, 72.8);
        add(cities, "Kolkata (West Bengal)", 22.5726, 88.3639, 1746, 25.7);
        add(cities, "Kozhikode (Kerala)", 11.2588, 75.7804, 627, 58.9);
        add(cities, "Lucknow (Uttar Pradesh)", 26.8467, 80.9462, 2902, 209.9);
        add(cities, "Mumbai (Maharashtra)", 19.0760, 72.8777, 6025, 70.7);
        add(cities, "Nagpur (Maharashtra)", 21.1458, 79.0882, 1556, 127.3);
        add(cities, "Patna (Bihar)", 25.5941, 85.1376, 1162, 121.2);
        add(cities, "Pune (Maharashtra)", 18.5204, 73.8567, 2550, 106.7);
        add(cities, "Surat (Gujarat)", 21.1702, 72.8311, 869, 44.1);

        return Collections.unmodifiableList(cities);
    }

    private static void add(
            List<CrimeHotspot> list,
            String city,
            double latitude,
            double longitude,
            int cases,
            double ratePerLakh
    ) {
        list.add(new CrimeHotspot(
                city,
                latitude,
                longitude,
                cases,
                ratePerLakh,
                classify(ratePerLakh),
                CITY_COVERAGE_RADIUS_METERS,
                YEAR,
                SOURCE
        ));
    }

    private static RiskAssessment.RiskLevel classify(double ratePerLakh) {
        if (ratePerLakh > 121.2) {
            return RiskAssessment.RiskLevel.HIGH;
        }
        if (ratePerLakh >= 70.7) {
            return RiskAssessment.RiskLevel.MEDIUM;
        }
        return RiskAssessment.RiskLevel.LOW;
    }
}
