# 🧹 TidyNamma — Bengaluru's Debris Reporter

A mockup Android application to report debris across Bengaluru's ~500 wards.
Citizens can photograph debris, auto-detect their ward, pick the right vendor, and raise a ticket.

> **App ID:** `com.tidynamma.app` · **Package:** `com.tidynamma.app`

## Features
- 📷 Photo capture with automatic GPS geotagging
- 🗺️ Ward auto-detection from GPS coordinates (500 mock wards)
- 🏢 Pre-assigned vendors per ward with contact details
- 🧾 Create → Review → Submit ticket flow
- 📋 My Tickets history with status tracking
- 💾 Fully local — no backend required (mockup)

## Tech Stack
| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM |
| Camera | CameraX |
| Location | FusedLocationProvider |
| Local DB | Room |
| DI | Hilt |
| Navigation | Compose Navigation |

## Project Structure
```
app/src/main/java/com/cleanblr/app/
├── data/
│   ├── model/          # Ward, Vendor, Ticket data classes
│   ├── local/          # Room DB, DAOs
│   └── repository/     # Data access layer
├── ui/
│   ├── screens/        # All Compose screens
│   ├── navigation/     # NavGraph
│   └── theme/          # Colors, Typography, Theme
├── viewmodel/          # ViewModels per screen
└── MainActivity.kt
app/src/main/assets/
└── mock_data.json      # 500 wards + vendors mock data
```

## How to Run
1. Open in Android Studio (Hedgehog or newer)
2. Sync Gradle
3. Run on emulator or physical device (API 26+)
4. Grant Camera and Location permissions when prompted

## Screens
1. **Home** — Ward summary + action buttons
2. **Camera** — Capture debris photo with live GPS
3. **Create Ticket** — Fill debris type + description, see assigned vendor
4. **Review Ticket** — Full preview before submission
5. **Ticket Submitted** — Confirmation with ticket ID
6. **My Tickets** — List of all submitted tickets with status

## Mock Data
- 50 sample Bengaluru wards (representative of the full 500)
- 2–3 vendors per ward with realistic names and phone numbers
- Tickets stored locally in Room DB

## Status
🚧 **Mockup** — No real backend, notifications, or BBMP integration.
