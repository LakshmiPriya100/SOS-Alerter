# SOS Alerter — Geospatial + AI Safety Implementation

This document explains how the SOS Alerter prototype implements the safety workflow represented in the supplied project presentation and reference material.

## Implemented modules

1. **Authentication and OTP demo**
   - Registration/login flow.
   - Local demo OTP verification.
   - Production OTP provider can be connected later.

2. **Real-time location**
   - Android location permissions.
   - Foreground service for continuous monitoring.
   - Current location used for risk assessment and emergency messages.

3. **Crime-risk analysis**
   - Bundled NCRB 2023 city-level crime dataset.
   - Geospatial nearest-city matching.
   - Historical LOW/MEDIUM/HIGH risk classification.
   - Explicit NO DATA state when the location is outside the configured coverage radius.

4. **Proactive danger warning**
   - Current GPS is checked against the configured crime-data coverage.
   - Risk status is shown in the home screen.
   - Vibration is available for danger warnings.

5. **SOS emergency response**
   - One-tap SOS.
   - Countdown/cancel flow.
   - Trusted contacts.
   - SMS with current location.
   - Live location updates during emergency monitoring.
   - Audio and photo evidence capture.

6. **Safety Diary + AI-style NLP**
   - Users can record safety incidents/experiences.
   - Local text analysis identifies danger-related signals.
   - Analysis produces LOW/MEDIUM/HIGH guidance and safety recommendations.

7. **Ask AI Safety Assistant**
   - Safety questions can be entered directly in the app.

8. **Fake Call**
   - Simulated incoming-call screen with ringtone-like tone feedback.
   - Accept/decline controls.

9. **Safer Route Advisor**
   - Combines current GPS with historical risk assessment.
   - Gives safer-action guidance.
   - Provides a shortcut to nearby public-safety destinations through the device's map application.

    - Incident type, description, location and anonymous flag.
    - Local persistence.
    - Dashboard showing incident, contact, SOS and diary statistics.

## Important prototype limitations

- The crime dataset is historical and city-level; it is not live police data.
- The local AI module is deterministic NLP-style analysis, not a trained LLM.
- The OTP is a demo/offline flow and is not a production SMS OTP service.
- The analytics dashboard is local to the device and is not a multi-user cloud administrator console.
- The safer-route feature provides risk-aware guidance and nearby public-safety destinations; it does not claim to compute a guaranteed safest road network path.

These limitations are intentionally documented so that the implementation does not overstate what the prototype can guarantee.
