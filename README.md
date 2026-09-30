# SOS Alerter — AI-Powered Women Safety Application

**Protect. Alert. Respond.**


## Features aligned with the project presentation

### Prevention and risk awareness
- Real-time GPS acquisition and continuous foreground monitoring.
- NCRB 2023 city-level crime dataset bundled with the application.
- Geospatial matching of the user's location to the nearest supported city reference point.
- LOW / MEDIUM / HIGH / NO DATA historical risk classification.
- Proximity-based risk warning and vibration feedback.
- Risk Map screen with all available NCRB city records, an auto-fitted India-region view, risk legend and live user marker.
- Safer Route Advisor that avoids a blank NO_DATA experience by falling back to general safety guidance/demo Hyderabad location when GPS is unavailable, and can open nearby police stations, hospitals and busy public places in Maps.

### Emergency response
- One-tap SOS with countdown and cancellation.
- Emergency SMS with current location to configured trusted contacts.
- Live location updates during an active emergency.
- Background audio evidence recording.
- Front/rear evidence photo capture where supported by the device.
- Emergency calling and configurable alarm/flashlight options.

### AI and safety intelligence
- Safety Diary for recording safety experiences.
- Dataset-backed on-device NLP-style safety analysis using a bundled **2,500-record safety scenario dataset**; it matches diary text against the corpus and produces explainable risk/advice summaries without requiring a cloud account.
- Ask AI Safety Assistant for context-aware safety guidance.
- Risk explanations that distinguish historical crime-data assessment from a prediction of an actual crime.

> The offline AI layer is deterministic and demo-friendly. It is not a trained large language model. A production deployment can replace it with a verified cloud AI/NLP service without changing the rest of the safety workflow.

### Emergency-support tools
- Fake Call simulation for discreet distraction.
- OTP verification demo flow for registration/login. The OTP is generated locally and displayed in demo mode because no SMS OTP provider is bundled with this prototype.

## Safety pipeline

```text
GPS + NCRB Data
      ↓
Risk Assessment
      ↓
Danger Warning / Vibration
      ↓
User Safety Guidance
      ↓
SOS Trigger
      ↓
Current GPS Location
      ↓
Emergency SMS
      ↓
Trusted Contacts
      ↓
Audio / Photo Evidence
```

## Important data note

The bundled crime data is historical, city-level NCRB information. It is used for **risk awareness**, not as a guarantee that a particular location is safe or unsafe and not as a prediction that a crime will occur.

## Build requirements

- Android Studio
- Android SDK 34
- JDK 21 (the project is configured for Java 21)
- Gradle wrapper included in the project

## Build

Open the project in Android Studio and allow Gradle to sync.

```bash
./gradlew assembleDebug
```

The debug APK is generated under:

```text
app/build/outputs/apk/debug/
```

## GitHub

The repository URL should be added **after the project is published to GitHub**. Do not use another developer's repository URL.

Recommended README section after publishing:

```markdown
## GitHub Repository

[View the source code](https://github.com/SatyaSri251/SOS-alerter)
```

## License

This repository retains the license supplied with the original project. Preserve the license and any required attribution when redistributing modified source.

## Project Author

**SatyaSri**

## Reference alignment

