# Rakta Seva Connect

**Emergency Blood Donor Network Android Application**

An AI-powered Emergency Blood Donor Android application built with Kotlin and Jetpack Compose. The app bridges the gap between hospitals that urgently need blood and nearby voluntary donors in real time. All data is stored locally as JSON files — no Firebase or external backend required.

---

## Features

### Authentication
- **Login** — Email + password authentication against local JSON storage
- **Register** — Create account as Donor or Hospital role
- **Session Management** — Auto-login on app restart (session persisted in JSON)
- **Password Security** — SHA-256 hashed passwords (never stored in plaintext)

### Donor Management
- **Donor Profile Setup** — Blood group, phone, age, weight, gender, city
- **Availability Toggle** — Turn on/off to receive blood requests
- **90-Day Cooldown** — After donating, donor is automatically hidden from the alert pool for 90 days
- **Cooldown Counter** — Shows how many days remain until eligible to donate again

### Emergency Blood Requests
- **Post Blood Request** — Hospital/user posts urgent request with:
  - Patient name
  - Blood group needed
  - Units required
  - Hospital name
  - Contact phone
  - Urgency level (Critical / Urgent / Normal)
  - Additional notes
- **View Active Requests** — Home dashboard shows all active emergency requests
- **Request Expiry** — Requests auto-expire after 24 hours

### Accept / Decline Flow
- **One-tap Response** — Donors can accept or decline blood requests
- **Privacy Protection** — Donor phone number is ONLY revealed to the requester after the donor explicitly accepts
- **Response Tracking** — Request owner can see all responses (accepted/declined)

### Proximity Filter
- **Haversine Formula** — Calculates real-world distance between donor and hospital
- **10 km Radius** — Only donors within 10 km are shown for emergency requests
- **Location-aware** — Uses GPS coordinates for accurate distance calculation

### Profile Management
- **View Profile** — Blood group badge, personal info, donation history
- **Mark Donation** — Record a new donation (triggers 90-day cooldown)
- **Toggle Availability** — Go offline/online for receiving requests
- **Logout** — Securely end session

### Data Storage (Local JSON)
- All data stored as readable JSON files on device
- No internet connection required
- No Firebase, Supabase, or any cloud service needed
- Files accessible from device file system

---

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin 1.9.x |
| UI Framework | Jetpack Compose (Material 3) |
| Architecture | MVVM + Clean Architecture |
| State Management | StateFlow + collectAsStateWithLifecycle |
| Navigation | Navigation Compose |
| Data Storage | Local JSON files (via custom JsonFileManager) |
| Serialization | Kotlin Serialization (kotlinx.serialization) |
| Async Operations | Kotlin Coroutines |
| Location | Google Play Services Location |
| Min SDK | API 26 (Android 8.0) |
| Target SDK | API 34 (Android 14) |
| Build System | Gradle (Kotlin DSL) |
| IDE | Android Studio Hedgehog 2023.1.1+ |

---

## Project Structure

```
app/
├── src/main/
│   ├── java/com/raktaseva/
│   │   ├── MainActivity.kt              # Entry point
│   │   ├── RaktaSevaApp.kt              # Application class
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   └── JsonFileManager.kt   # JSON read/write engine
│   │   │   ├── model/
│   │   │   │   ├── User.kt              # User data model
│   │   │   │   ├── Donor.kt             # Donor profile model
│   │   │   │   ├── BloodRequest.kt      # Blood request model
│   │   │   │   └── DonorResponse.kt     # Accept/Decline response model
│   │   │   └── repository/
│   │   │       ├── UserRepository.kt    # Auth & user operations
│   │   │       ├── DonorRepository.kt   # Donor CRUD + proximity
│   │   │       └── BloodRequestRepository.kt  # Requests + responses
│   │   ├── navigation/
│   │   │   └── RaktaSevaNavGraph.kt     # Full app navigation
│   │   ├── ui/
│   │   │   ├── screens/
│   │   │   │   ├── LoginScreen.kt
│   │   │   │   ├── RegisterScreen.kt
│   │   │   │   ├── DonorRegistrationScreen.kt
│   │   │   │   ├── HomeScreen.kt
│   │   │   │   ├── PostRequestScreen.kt
│   │   │   │   ├── RequestDetailScreen.kt
│   │   │   │   ├── MyRequestsScreen.kt
│   │   │   │   └── ProfileScreen.kt
│   │   │   └── theme/
│   │   │       └── Theme.kt             # Material 3 theme
│   │   ├── utils/
│   │   │   ├── DateUtils.kt             # Date formatting + cooldown calc
│   │   │   ├── HashUtils.kt             # SHA-256 password hashing
│   │   │   ├── HaversineUtils.kt        # Distance calculation
│   │   │   └── Validators.kt            # Input validation
│   │   └── viewmodel/
│   │       ├── AuthViewModel.kt         # Login/Register state
│   │       ├── DonorViewModel.kt        # Donor profile state
│   │       └── RequestViewModel.kt      # Blood requests state
│   ├── assets/
│   │   ├── users.json                   # Seed file (empty array)
│   │   ├── donors.json                  # Seed file (empty array)
│   │   └── blood_requests.json          # Seed file (empty array)
│   └── res/
│       ├── values/
│       │   ├── colors.xml
│       │   ├── strings.xml
│       │   └── themes.xml
│       ├── drawable/
│       │   ├── ic_launcher_foreground.xml
│       │   └── ic_launcher_background.xml
│       └── mipmap-hdpi/
│           ├── ic_launcher.xml
│           └── ic_launcher_round.xml
├── build.gradle.kts                      # App-level build config
└── proguard-rules.pro                    # ProGuard rules
```

---

## How to Run

### Prerequisites
1. **Android Studio** — Hedgehog (2023.1.1) or newer
2. **JDK 17** — Required for Android builds
3. **Android SDK** — API 34 installed
4. **Android Emulator** — Pixel 7 (API 34) recommended, OR a physical device (Android 8.0+)

### Steps

1. **Open the project in Android Studio**
   ```
   File → Open → Select the "untitled folder" directory
   ```

2. **Wait for Gradle Sync**
   - Android Studio will automatically download all dependencies
   - This may take 2-5 minutes on first sync

3. **Run the app**
   - Select an emulator or connected device
   - Click the green "Run" button (or press `Shift + F10`)
   - The app will build and install on the device

4. **First-time usage**
   - Register a new account (Donor or Hospital role)
   - Complete the Donor Profile setup
   - You'll land on the Home Dashboard

### If Gradle Sync Fails
- Ensure JDK 17 is set: `File → Settings → Build → Gradle → Gradle JDK → 17`
- Ensure Android SDK 34 is installed: `Tools → SDK Manager → API 34`
- Try: `File → Invalidate Caches → Restart`

---

## JSON Data Files

At runtime, data is stored in the app's internal storage directory:
```
/data/data/com.raktaseva/files/raktaseva_data/
├── users.json           # All registered users
├── donors.json          # All donor profiles
├── blood_requests.json  # All blood requests
├── responses.json       # All accept/decline responses
└── session.json         # Current logged-in user ID
```

### Sample Data Formats

**users.json**
```json
[
  {
    "id": "uuid-string",
    "name": "Naresh.R",
    "email": "naresh@example.com",
    "passwordHash": "sha256-hash-string",
    "role": "DONOR",
    "createdAt": 1715000000000
  }
]
```

**donors.json**
```json
[
  {
    "id": "uuid-string",
    "userId": "user-uuid",
    "name": "Naresh.R",
    "bloodGroup": "O+",
    "phone": "9876543210",
    "latitude": 12.9716,
    "longitude": 77.5946,
    "lastDonationDate": 0,
    "isAvailable": true,
    "isPhoneVisible": false,
    "city": "Bangalore",
    "age": 22,
    "weight": 55.0,
    "gender": "Female",
    "registeredAt": 1715000000000
  }
]
```

**blood_requests.json**
```json
[
  {
    "requestId": "uuid-string",
    "requestedBy": "user-uuid",
    "patientName": "Patient Name",
    "bloodGroup": "A+",
    "unitsNeeded": 2,
    "hospitalName": "MS Hospital",
    "hospitalLatitude": 12.9716,
    "hospitalLongitude": 77.5946,
    "urgency": "CRITICAL",
    "contactPhone": "9876543210",
    "notes": "Needed for surgery",
    "status": "ACTIVE",
    "createdAt": 1715000000000,
    "expiresAt": 1715086400000
  }
]
```

**responses.json**
```json
[
  {
    "responseId": "uuid-string",
    "requestId": "request-uuid",
    "donorId": "donor-uuid",
    "donorName": "Donor Name",
    "donorBloodGroup": "A+",
    "donorPhone": "9876543210",
    "status": "ACCEPTED",
    "respondedAt": 1715000000000
  }
]
```

---

## App Flow

```
Splash → Login/Register
             │
             ▼
      Donor Profile Setup (first time only)
             │
             ▼
      Home Dashboard ──────────────────────────────┐
        │           │           │                  │
        ▼           ▼           ▼                  ▼
  View Requests  Post Request  My Requests     Profile
        │                         │                │
        ▼                         ▼                ▼
  Request Detail           View Responses    Toggle Availability
   (Accept/Decline)                          Mark Donation
                                             Logout
```

---

## Key Business Logic

### 90-Day Cooldown Rule
- When a donor marks "I Donated Today", their `lastDonationDate` is set to current time
- `isAvailable` is set to `false`
- The donor is automatically excluded from all blood request matches for 90 days
- After 90 days, availability is automatically restored on next app check

### Proximity Filter (Haversine)
- Uses the Haversine formula to calculate great-circle distance between two GPS points
- Only donors within 10 km of the requesting hospital are matched
- Earth radius: 6371 km

### Privacy-First Design
- Donor phone numbers are NEVER shown to requesters by default
- Phone is only revealed in the response list AFTER the donor explicitly accepts
- Declined donors' phone numbers remain hidden

---

## Screens Overview

| # | Screen | Description |
|---|--------|-------------|
| 1 | Login | Email + password login |
| 2 | Register | Create account (Donor/Hospital) |
| 3 | Donor Registration | Complete donor profile (blood group, phone, etc.) |
| 4 | Home Dashboard | Active emergency requests + donor status card |
| 5 | Post Request | Create new emergency blood request |
| 6 | Request Detail | View full request + Accept/Decline buttons |
| 7 | My Requests | Track posted requests + see responses |
| 8 | Profile | View/edit profile, toggle availability, logout |

---

## Dependencies

```kotlin
// Core Android
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-runtime-ktx:2.7.0
androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0
androidx.activity:activity-compose:1.8.2

// Jetpack Compose (BOM 2024.01.00)
androidx.compose.ui:ui
androidx.compose.material3:material3
androidx.compose.material:material-icons-extended

// Navigation
androidx.navigation:navigation-compose:2.7.6

// Kotlin Serialization
org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2

// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3

// Location
com.google.android.gms:play-services-location:21.0.1
```

---

## Future Enhancements (Planned)

- [ ] Firebase Cloud Messaging (FCM) for real-time push notifications
- [ ] Google Maps integration for visual donor/hospital map
- [ ] Gemini AI integration for post-donation health insights
- [ ] Multi-language support (Kannada, Hindi, Tamil)
- [ ] Hospital verification with badge system
- [ ] Blood bank API integration
- [ ] Analytics dashboard
- [ ] Gamification (badges, leaderboards, donation streaks)

---

## Author

**Naresh.R** — 1ME22CS095
MS Engineering College, Bangalore
VTU Internship 2025-2026
MindMatrix — Android App Development using Generative AI

---

## License

This project is developed as part of an academic internship. For educational purposes only.
