# EVChargeNext — Full Project Status Report

---

## 1. Core Product Goals & Feature Alignment

This project is built to solve critical challenges faced by Electric Vehicle (EV) owners in India, particularly during long-distance trips (outstation journeys like Chennai to Madurai). Below is a matrix showing how the core business requirements align with the current technical implementation:

| Core Requirement | Implementation Status | Technical Details & File References |
|:---|:---:|:---|
| **Outstation Charging Congestion**<br>*(Handling cases where a station is full during long-distance trips)* | ✅ Fully Supported | <ul><li>**Availability tracking:** Tracks `availablePorts` vs `totalPorts` (in [Models.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/data/model/Models.kt)).</li><li>**Real-time updates:** Port updates (`PUT /api/stations/:id/ports`) and crowd broadcasts (`POST /api/stations/broadcast` in [stations.js](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/backend/src/routes/stations.js)) let users update port statuses on the fly.</li><li>**Long-Trip Planner:** Predefined routes (e.g. Chennai to Madurai) in [TripPlannerScreen.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/ui/screens/TripPlannerScreen.kt) estimate range and recommend charging stops.</li></ul> |
| **Charger Metrics Fetching**<br>*(Retrieving kilowatts power, price, and availability)* | ✅ Fully Supported | <ul><li>**Charger model:** Maps charger capacities (e.g. `60kW DC`, `100kW DC`) and price per kWh (e.g. `₹16/kWh`) using the `Charger` data class in [Models.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/data/model/Models.kt).</li><li>**Availability:** Fetched from Mongoose database ([Station.js](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/backend/src/models/Station.js)) via the MongoDB backend API.</li></ul> |
| **Operator App Redirection**<br>*(Redirecting to respective apps or payment pages)* | ✅ Fully Supported | <ul><li>**Deep linking:** Deep-links and app packages for major operators (Tata Power, Statiq, Relux Electric, ChargeZone, Zeon Charging) are defined in [ChargingNetworksScreen.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/ui/screens/ChargingNetworksScreen.kt).</li><li>**App Launcher:** Tapping "Pay Now" automatically launches the native Android client if installed (e.g., `com.tatapower.ev`), or defaults to their web-payment portals.</li></ul> |
| **City & Highway Categorization**<br>*(Classifying charging points by transit type)* | ✅ Fully Supported | <ul><li>**Station classification:** Handled using `StationType` enum (City or Highway) in [Models.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/data/model/Models.kt).</li><li>**UI Filters:** Tabs in [DashboardScreen.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/ui/screens/dashboard/DashboardScreen.kt) allow owners to toggle between highway corridor stations and city charging points.</li></ul> |
| **Expense & Maintenance Tracking**<br>*(Calculating costs weekly, monthly, and yearly)* | ✅ Fully Supported | <ul><li>**Expense Logging:** Categorizes costs into `charging`, `maintenance`, `parking`, or `other` (in [Expense.js](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/backend/src/models/Expense.js)).</li><li>**Summarization:** `ExpenseRepository.kt` and the Express endpoint (`GET /api/expenses` in [expenses.js](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/backend/src/routes/expenses.js)) aggregate expenditures.</li><li>**Analytics charts:** Plotted in [AnalyticsScreen.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/ui/screens/analytics/AnalyticsScreen.kt) across Weekly/Monthly/Yearly scopes.</li></ul> |
| **Authentication & Profile Details**<br>*(Login using mobile, email, Aadhaar, and vehicle)* | 🟡 Connected (Aadhaar/OTP simulated) | <ul><li>**Identity credentials:** Logins support email and password validations ([LoginScreen.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/ui/screens/LoginScreen.kt)).</li><li>**Aadhaar verification status:** Schema includes an `aadhaarVerified` boolean field (in [User.js](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/backend/src/models/User.js)).</li><li>**Vehicle specifications:** Saves `carModel` and `carBrand` fields for custom range calculations ([AuthViewModel.kt](file:///c:/Users/ASUS/OneDrive/Desktop/EVChargeNext/app/src/main/java/com/evchargenext/app/ui/viewmodel/AuthViewModel.kt)).</li><li>**Simulations:** SMS OTP verification and Aadhaar uploads are currently simulated on the frontend.</li></ul> |

---

## 2. Project Structure Overview

```
EVChargeNext/
├── app/ (Android Frontend - Kotlin + Jetpack Compose + MVVM)
│   ├── build.gradle.kts     # App dependencies & SDK versions
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/com/evchargenext/app/
│       │       ├── MainActivity.kt
│       │       ├── data/
│       │       │   ├── local/
│       │       │   ├── model/
│       │       │   │   ├── Models.kt        # AppUser, ChargingStation, ExpenseRecord, TripResult, etc.
│       │       │   │   └── StationImage.kt  # ChatMessage, Conversation, UserConnection, UserPresence
│       │       │   ├── remote/
│       │       │   │   ├── ApiClient.kt     # Retrofit base client (http://10.0.2.2:3000/api/)
│       │       │   │   ├── ApiService.kt    # API endpoints declaration
│       │       │   │   └── SocketManager.kt # Real-time Socket.io chat client (http://10.0.2.2:3000)
│       │       │   └── repository/
│       │       │       ├── ExpenseRepository.kt
│       │       │       ├── MessageRepository.kt
│       │       │       ├── StationRepository.kt  # Fetches stations from MongoDB via Retrofit API
│       │       │       └── TamilNaduData.kt      # Predefined Tamil Nadu EV metadata (cities, evCars, serviceCenters)
│       │       └── ui/
│       │           ├── navigation/
│       │           │   └── AppNavigation.kt # Navigation Graph (Jetpack Compose Navigation)
│       │           ├── screens/
│       │           │   ├── analytics/
│       │           │   │   └── AnalyticsScreen.kt          # Expense records overview
│       │           │   ├── dashboard/
│       │           │   │   └── DashboardScreen.kt          # Main charging stations map/filters screen
│       │           │   ├── messaging/
│       │           │   │   ├── ChatScreen.kt               # Direct chat messages
│       │           │   │   ├── ConnectionsScreen.kt        # Mechanic & EV owner listing
│       │           │   │   ├── ConversationsScreen.kt      # Active chats log
│       │           │   │   └── SettingsScreen.kt           # Local profile/settings options
│       │           │   ├── ChargingNetworksScreen.kt       # Operators (Tata, Statiq, Relux) pricing/app deep links
│       │           │   ├── ChargingStationsScreen.kt       # Main list view (synced with Firebase Firestore)
│       │           │   ├── CommunityScreen.kt              # Post feed (synced with Firebase Firestore)
│       │           │   ├── CreateAccountScreen.kt
│       │           │   ├── HomeScreen.kt                   # Alternative dashboard dashboard view
│       │           │   ├── LoginScreen.kt                  # Email/password authentication
│       │           │   ├── ProfileScreen.kt                # Car Picker, doc verification upload, edit profile
│       │           │   ├── ServiceCentersScreen.kt         # Predefined EV mechanics
│       │           │   ├── SplashScreen.kt
│       │           │   └── TripPlannerScreen.kt            # Predefined range calculations and charging stop suggestions
│       │           ├── theme/
│       │           └── viewmodel/
│       │               ├── AnalyticsViewModel.kt
│       │               ├── AuthViewModel.kt
│       │               ├── DashboardViewModel.kt
│       │               └── MessageViewModel.kt
│       └── res/ (Icons, styles, drawables, fonts)
│
├── backend/ (Backend Node.js API - Express + MongoDB + Socket.io)
│   ├── src/
│   │   ├── config/
│   │   ├── middleware/
│   │   │   └── auth.js             # Token verification (JWT Bearer strategy)
│   │   ├── models/
│   │   │   ├── Community.js        # CrowdUpdate, CommunityPost Mongoose Schemas
│   │   │   ├── Expense.js          # Charging, Maintenance cost trackers
│   │   │   ├── Social.js           # Message, Conversation, Connection, Presence Schemas
│   │   │   ├── Station.js          # Charging station properties (amenities, coordinates, ports)
│   │   │   └── User.js             # User data, password hash (bcryptjs), vehicle properties, roles
│   │   ├── routes/
│   │   │   ├── auth.js             # Auth endpoints (Register, Login, profile CRUD)
│   │   │   ├── community.js        # Posts feed APIs (MongoDB version)
│   │   │   ├── expenses.js         # Expenses CRUD & summaries
│   │   │   ├── social.js           # Real-time chat threads, user presence, friend connections
│   │   │   └── stations.js         # Stations query, port count update, crowdstatus updates
│   │   ├── seed.js                 # Seeds default charging stations in Tamil Nadu to MongoDB Atlas
│   │   └── server.js               # Starts Express server & Socket.io socket server
│   ├── .env                        # Local configs (port, database URI, jwt keys)
│   └── package.json                # Server configurations and scripts
│
└── Configuration files
    ├── build.gradle.kts            # Root project gradle
    ├── settings.gradle.kts         # Root settings gradle
    └── gradle.properties           # Root build JVM properties
```

### Frontend Routes / Screens

| Composable Screen | Route Name (Routes object) | Description |
|---|---|---|
| `SplashScreen` | `splash` | Animated entry screen; redirects to `dashboard` if logged in, otherwise to `login`. |
| `LoginScreen` | `login` | Standard sign-in page using email/password. |
| `CreateAccountScreen` | `create_account` | Registration page for new users. |
| `DashboardScreen` | `dashboard` | Main screen showing stations filtered by City and Network, with port update controls. |
| `AnalyticsScreen` | `analytics` | Expense summaries and logs. |
| `ConversationsScreen` | `messages` | List of ongoing active chats. |
| `ChatScreen` | `chat/{conversationId}/{conversationName}` | Live conversation thread with messages and typing status. |
| `ConnectionsScreen` | `connections` | Lists of other users and mechanics in the area. |
| `SettingsScreen` | `settings` | Updates application states and preferences. |
| `ProfileScreen` | `profile` | Profiles settings, document uploads, and car options. |
| `ChargingStationsScreen` | `charging_stations` | Displays station list fetched from MongoDB backend via Retrofit API. |
| `ChargingNetworksScreen` | `charging_networks` | Predefined EV Network operators, their prices, and deep links. |
| `TripPlannerScreen` | `trip_planner` | Offline trip stop, range, and charge time planner. |
| `ServiceCentersScreen` | `service_centers` | Predefined offline EV mechanic databases. |
| `CommunityScreen` | `community` | Dynamic posts feed using MongoDB backend. |

### Backend Routes

| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/health` | No | Health check, returns ok status and server timestamp. |
| POST | `/api/auth/register` | No | Creates a new user record in MongoDB and issues JWT token. |
| POST | `/api/auth/login` | No | Validates user details and issues JWT token. |
| GET | `/api/auth/profile` | Yes | Retrieves authenticated user's profile info. |
| PUT | `/api/auth/profile` | Yes | Updates profile parameters (name, email, phone, vehicle). |
| PUT | `/api/auth/password` | Yes | Changes account password. |
| DELETE | `/api/auth/account` | Yes | Deletes account from MongoDB database. |
| GET | `/api/stations` | No | Queries active charging stations in MongoDB. |
| GET | `/api/stations/cities` | No | Lists all distinct cities with active stations. |
| GET | `/api/stations/networks` | No | Lists all distinct charging networks. |
| POST | `/api/stations/broadcast` | Yes | Broadcasts a crowd-sourced status update. |
| PUT | `/api/stations/:id/ports` | Yes | Updates available charging ports at a station. |
| GET | `/api/expenses` | Yes | Fetches recent expenses list and cost summaries. |
| POST | `/api/expenses` | Yes | Adds a new expense record (charging cost, maintenance, etc.). |
| DELETE | `/api/expenses/:id` | Yes | Removes an expense entry by ID. |
| GET | `/api/social/conversations` | Yes | Retrieves list of user's active conversations. |
| POST | `/api/social/conversations` | Yes | Creates or opens a dialog thread with another user. |
| GET | `/api/social/conversations/:id/messages` | Yes | Loads message history for a conversation. |
| POST | `/api/social/conversations/:id/messages` | Yes | Sends a new message in a conversation. |
| GET | `/api/social/connections` | Yes | Fetches connection contacts history. |
| POST | `/api/social/connections` | Yes | Initiates connection requests. |
| PUT | `/api/social/presence` | Yes | Updates active presence status (online/offline). |
| GET | `/api/social/presence/:userId` | Yes | Inspects user presence status. |
| GET | `/api/community/posts` | No | Returns community posts (MongoDB version). |
| POST | `/api/community/posts` | Yes | Creates a post in the community. |
| POST | `/api/community/posts/:id/like` | Yes | Increments post like counter. |
| GET | `/api/community/categories` | No | Returns distinct post categories. |

---

## 3. What Works ✅ (Connected Frontend ↔ Backend)

| Feature | Status | Details |
|---|---|---|
| **Registration** | ✅ Connected | `POST /api/auth/register` — Creates user, hashes password, saves token locally. |
| **Login** | ✅ Connected | `POST /api/auth/login` — Verifies email/password, issues JWT token to `SharedPreferences`. |
| **Profile Fetch & Update** | ✅ Connected | `GET /api/auth/profile`, `PUT /api/auth/profile` — Loads and updates profile fields (name, email, phone, carModel, carBrand). |
| **Change Password** | ✅ Connected | `PUT /api/auth/password` — Matches current password and updates with new password. |
| **Delete Account** | ✅ Connected | `DELETE /api/auth/account` — Completely removes the user document from MongoDB. |
| **Stations Query & Filtering** | ✅ Connected | `GET /api/stations` — Fetches stations with filters (city, network, type) and sorts them by rating. |
| **Metadata Helpers** | ✅ Connected | `GET /api/stations/cities`, `GET /api/stations/networks` — Returns distinct lists of cities and charging operators. |
| **Port Availability status** | ✅ Connected | `PUT /api/stations/:id/ports` — Lets users adjust available charger ports at a station. |
| **Crowd-sourced broadcasts** | ✅ Connected | `POST /api/stations/broadcast` — Allows logged-in users to report current crowd status at a station. |
| **Expense Records CRUD** | ✅ Connected | `GET /api/expenses`, `POST /api/expenses`, `DELETE /api/expenses/:id` — Logs energy charges, categories (charging/maintenance), and costs. Computes weekly, monthly, and yearly summaries. |
| **Chat Threads** | ✅ Connected | `GET /api/social/conversations`, `POST /api/social/conversations` — Opens, retrieves, and updates recent dialog boxes. |
| **Real-time Messages** | ✅ Connected | `GET /api/social/conversations/:id/messages`, `POST /api/social/conversations/:id/messages` — Uses Retrofit to fetch logs and Socket.io to push real-time updates. |
| **Presence & Connections** | ✅ Connected | `PUT /api/social/presence`, `GET /api/social/connections` — Synchronizes online statuses, last seen data, and connection relationships. |
| **Community Feed (Posts)** | ✅ Connected | Syncs posts, categories, and likes to MongoDB via Express backend endpoints (`GET /api/community/posts`). |
| **Charging Stations List** | ✅ Connected | Fetches stations from MongoDB via Express backend API (`GET /api/stations`). |
| **Trip Planner** | ✅ Offline | Calculates ranges, power intakes, and costs for trips between Tamil Nadu cities based on selected EV vehicle specifications. |
| **Service Centers** | ✅ Offline | Lists local EV service centers in Tamil Nadu, filtered by brand (Tata, MG, Hyundai, Mahindra, Ola) and city. |

---

## 4. What's Broken or Incomplete ❌

### A. Compilation Errors
*None — The backend Node server starts cleanly, the script `npm run dev` has no compilation issues, and the Android project compiles successfully with current gradle setups.*

### B. Backend Routes Status

| Feature Area | Current State | Missing Backend Routes / Syncs |
|---|---|---|
| **Community Feed** | Connected to MongoDB backend | Uses Express `/api/community` routes. |
| **Verification Upload** | Simulated | Missing document upload routes (license/RC file upload endpoint not built on backend). |
| **OTP Login** | Simulated | Missing phone verification service (Twilio SMS integration is UI-only). |
| **User Activity Log** | Not Built | Aggregated activity feed of user actions not backed by a model. |

### C. Mock/Simulated Features

| Issue | File | Details |
|---|---|---|
| **Otp Login** | `AuthViewModel.kt` | `sendOtp` and `verifyOtp` are UI stub methods returning errors ("Phone OTP is not available in this version"). |
| **Verification Doc Upload** | `AuthViewModel.kt` | `uploadVerificationDoc` is a stub method returning "Document upload is not available in this version." |
| **Dashboard Activity Stats** | `ProfileScreen.kt` | User statistics ("Driven", "Charges", "Trips") are hardcoded to `"0"`, `"0"`, and `"0 km"`. |

---

## 5. Data Models

### Existing Backend Models (MongoDB)

#### `User`
```
name             String    (required, trim)
email            String    (unique, sparse, lowercase, trim)
phone            String    (unique, sparse, trim)
password         String    (required, min: 6, hashed with bcryptjs)
aadhaarVerified  Boolean   (default: false)
carModel         String    (default: "")
carBrand         String    (default: "")
profilePhotoUrl  String    (default: "")
licenseUrl       String    (default: "")
rcUrl            String    (default: "")
verified         Boolean   (default: false)
role             String    (enum: ['user', 'mechanic', 'showroom', 'admin'], default: 'user')
fcmToken         String    (default: "")
```

#### `Station`
```
name            String     (required)
address         String     (required)
city            String     (required)
network         String     (required)
totalPorts      Number     (required)
availablePorts  Number     (required)
chargers        [{ power: String, price: String }]
amenities       [String]
rating          Number     (default: 4.0)
lat             Number     (required)
lng             Number     (required)
type            String     (enum: ['City', 'Highway'], default: 'City')
imageUrls       [String]
isActive        Boolean    (default: true)
```

#### `Expense`
```
userId          ObjectId   (ref: User, required, indexed)
stationId       String     (default: "")
stationName     String     (default: "")
network         String     (default: "")
energyKwh       Number     (default: 0)
costRs          Number     (required)
category        String     (enum: ['charging', 'maintenance', 'parking', 'other'], default: 'charging')
timestamp       Number     (default: Date.now)
```

#### `Message` (Social Model)
```
conversationId  ObjectId   (ref: Conversation, required)
senderId        ObjectId   (ref: User, required)
senderName      String
senderPhotoUrl  String
text            String     (default: "")
imageUrl        String     (default: "")
messageType     String     (enum: ['TEXT', 'IMAGE', 'LOCATION', 'STATION_SHARE', 'SYSTEM'], default: 'TEXT')
readBy          [ObjectId] (ref: User)
timestamp       Number     (default: Date.now)
```

#### `Conversation` (Social Model)
```
participantIds      [String]
participantNames    Map of String
participantPhotos   Map of String (default: {})
lastMessage         String
lastMessageTime     Number
lastMessageSenderId String
unreadCount         Map of Number
stationContext      Map of String
isGroup             Boolean (default: false)
groupName           String
groupPhotoUrl       String
```

#### `Connection` (Social Model)
```
requesterId         String   (required)
requesterName       String
requesterPhotoUrl   String
recipientId         String   (required)
status              String   (enum: ['PENDING', 'ACCEPTED', 'BLOCKED', 'DECLINED'], default: 'PENDING')
connectionType      String   (enum: ['FRIEND', 'MECHANIC', 'SHOWROOM', 'EV_OWNER', 'FOLLOWING'], default: 'FRIEND')
timestamp           Number   (default: Date.now)
```

#### `Presence` (Social Model)
```
userId              String   (unique)
isOnline            Boolean  (default: false)
lastSeen            Number   (default: Date.now)
currentStationId    String
statusMessage       String
```

---

## 6. Configuration & Environment

### Environment Setup (`backend/.env`)
| Environment Key | Required | Description / Default value |
|---|---|---|
| `PORT` | Yes | `3000` (API endpoint server port) |
| `MONGODB_URI` | Yes | MongoDB Atlas Connection string (pre-configured to Atlas cloud database `evchargenext`) |
| `JWT_SECRET` | Yes | Secret key used to sign Auth tokens (`evchargenext_jwt_secret_key_2026`) |
| `JWT_EXPIRES_IN` | Yes | Expiry interval for session tokens (`30d`) |

### Android app configurations (`app/build.gradle.kts`)
- `compileSdk` / `targetSdk`: `36`
- `minSdk`: `24`
- `namespace`: `com.evchargenext.app`

---

## 7. Tech Stack (Complete)

| Layer | Technology | Description |
|---|---|---|
| **Frontend Framework** | Android KTX + Kotlin | Native Jetpack Compose development |
| **UI Kit & Styling** | Material 3 (Compose) | Modern dark/light-supported native theme components |
| **Image Loader** | Coil Compose | Asynchronous image loader (`io.coil-kt:coil-compose:2.6.0`) |
| **APIs client** | Retrofit 2 + Gson | REST networking client with Gson parser adapter |
| **Realtime Sockets** | Socket.io Client for Java | Handles live chat and typing notification listeners (`io.socket:socket.io-client:2.1.0`) |
| **Cloud Services** | MongoDB Atlas | Cloud-hosted MongoDB database |
| **Map Rendering** | osmdroid | OpenStreetMap implementation for showing station coordinates offline/online |
| **Location Engine** | Google Play Services Location | Triggers GPS city detection on dashboard startup |
| **Backend Runtime** | Node.js | >= 18 |
| **Backend framework** | Express.js | Core routing engine |
| **Backend DB driver** | Mongoose | MongoDB driver schema validation |
| **Realtime Server** | Socket.io | Manages messaging rooms and client registers |
| **Auth Cryptography** | JWT + Bcryptjs | Signs user requests and hashes credentials securely |

---

## 8. How to Run

### Step 1: Start Backend API and Seed Database
Navigate to the `backend/` directory, set up the node dependencies, and seed the MongoDB database:
```bash
cd backend

# Install server packages
npm install

# Seed the default Tamil Nadu charging stations to MongoDB Atlas database
npm run seed

# Launch Express and Socket.io server
npm run dev
```

### Step 2: Running the Android App
Open the project root folder `EVChargeNext` in **Android Studio**:
1. Ensure the Android SDK 36 is installed.
2. Synchronize Gradle configurations.
3. Boot up an Android Emulator or attach a physical USB debugging device.
4. Launch the application (`app`).
5. Ensure the loopback URL `http://10.0.2.2:3000/api/` is accessible (automatically maps to localhost port 3000 from the Android emulator).

---

## 9. Next Steps

1. **Verify Community API alignment** — Ensure the Community Screen uses the Backend Express community router endpoints (`GET /api/community/posts`).
2. **Implement file storage endpoints** — Create multipart file upload middleware using `Multer` on the Express backend, upload license/RC docs to cloud storage (e.g., AWS S3), and update `verified` flags on users.
3. **Wired profile activity counts** — Aggregate user activity (number of logs in `Expense`, number of trips, active connections) and populate real stats on `ProfileScreen.kt` instead of static `0` indicators.
4. **Complete SMS OTP authorization** — Integrate SMS gateways (Twilio, Vonage) into the registration screen.
