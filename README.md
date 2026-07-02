<div align="center">

# 🔄 SkillSwap — AI-Powered Skill Exchange Platform

### *Learn What You Want. Teach What You Know.*

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Firebase-Firestore%20|%20Auth-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com)
[![Gemini AI](https://img.shields.io/badge/Gemini%202.0-Flash-8E75B2?style=for-the-badge&logo=google&logoColor=white)](https://ai.google.dev)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20|%20Clean-00C853?style=for-the-badge)](https://developer.android.com/topic/architecture)

<br>

> **SkillSwap** is a production-grade Android application that connects people to exchange skills using **AI-powered matching**, **real-time chat**, and **Gemini-powered coaching** — built with modern Android development best practices.

<br>

</div>

---

## ✨ What Makes SkillSwap Special

<table>
<tr>
<td width="50%">

### 🤖 AI-Powered Intelligence
- **Gemini 2.0 Flash** integrated AI Assistant with conversational memory
- LangChain-inspired multi-turn context chains
- Auto-generate profile descriptions & skill recommendations
- Smart career coaching with natural language

</td>
<td width="50%">

### 🎯 Smart Skill Matching
- Complementary skill analysis algorithm
- Endorsement-weighted compatibility scoring
- Real-time match percentage computation
- Animated "Best Match" discovery cards

</td>
</tr>
<tr>
<td width="50%">

### 💬 Real-Time Collaboration
- Instant messaging with Firestore listeners
- Swap request workflow (Send → Accept → Chat)
- Community forums with posts, comments & tags
- Friend system with request management

</td>
<td width="50%">

### 📊 Analytics & Gamification
- Personal analytics dashboard
- Profile completion tracker with tips
- Reputation system (upvotes/downvotes)
- Swap history timeline & engagement metrics

</td>
</tr>
</table>

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────┐
│                    UI Layer                          │
│   Jetpack Compose  ·  Material 3  ·  Navigation     │
├─────────────────────────────────────────────────────┤
│                ViewModel Layer                       │
│   HomeVM · ProfileVM · ChatVM · CommunityVM · AIVM  │
│          StateFlow  ·  Coroutines  ·  LiveData       │
├─────────────────────────────────────────────────────┤
│               Repository Layer                       │
│   UserRepo  ·  CommunityRepo  ·  AIRepo             │
│         Result<T> Wrapping  ·  Error Handling        │
├─────────────────────────────────────────────────────┤
│                 Data Layer                           │
│   Firestore · Firebase Auth · Gemini API · Retrofit  │
│        Cloudinary CDN  ·  OkHttp                     │
└─────────────────────────────────────────────────────┘
```

- **Pattern**: Clean Architecture + MVVM
- **State Management**: Kotlin `StateFlow` with reactive UI
- **DI**: Manual Application-scoped container
- **Error Handling**: `Result<T>` pattern across all repository operations

---

## 🚀 Features at a Glance

| Feature | Description | Tech Used |
|---------|-------------|-----------|
| 🤖 **AI Assistant** | Multi-turn chatbot with skill coaching | Gemini 2.0 Flash, Retrofit |
| 🔄 **Skill Matching** | AI compatibility scoring with % match | Custom algorithm, Firestore |
| 💬 **Real-Time Chat** | Instant messaging between swap partners | Firestore real-time listeners |
| 📊 **Analytics Dashboard** | Profile completion, reputation metrics | Compose animations |
| 🏆 **Premium Plans** | Tiered subscription with animated UI | Material 3 Cards |
| 📅 **Schedule Manager** | Interactive weekly availability grid | Compose Canvas, Firestore |
| 📝 **Community Forums** | Post, comment, filter by category | Firestore pagination |
| 👤 **Portfolio** | Gradient hero card, skills showcase | Compose, Coil |
| 🎓 **Personal Coaching** | AI-curated learning paths | Gemini API |
| 📜 **Swap History** | Timeline of completed exchanges | Firestore batch reads |
| 🔐 **Multi-Auth** | Google SSO + Email/Password | Firebase Auth |
| 🌙 **Dark Mode** | Full Material 3 dark theme support | Dynamic theming |

---

## 🛠️ Tech Stack

<div align="center">

| Category | Technologies |
|----------|-------------|
| **Language** | Kotlin 2.0, Coroutines, Flow |
| **UI Framework** | Jetpack Compose, Material 3, Compose Navigation |
| **Architecture** | MVVM, Clean Architecture, Repository Pattern |
| **Backend** | Firebase Firestore, Firebase Auth |
| **AI/ML** | Google Gemini 2.0 Flash, LangChain-style Chains |
| **Networking** | Retrofit 2, OkHttp, Gson |
| **Image** | Coil (Compose), Cloudinary CDN |
| **State** | StateFlow, MutableStateFlow |
| **Build** | Gradle 8.11, Android Gradle Plugin |
| **Min SDK** | API 24 (Android 7.0) |

</div>

---

## 📁 Project Structure

```
app/src/main/java/com/example/skillswaps/
│
├── 📂 Screens/                    # 15+ Compose screens
│   ├── AIAssistantScreen.kt       # Gemini AI chatbot
│   ├── SkillMatchScreen.kt        # AI matching engine
│   ├── AnalyticsDashboardScreen.kt# Personal analytics
│   ├── PremiumScreen.kt           # Subscription plans
│   ├── TimeTableScreen.kt         # Weekly scheduler
│   ├── PortfolioScreen.kt         # User portfolio
│   ├── PersonalCoachingScreen.kt  # AI coaching
│   ├── HistoryScreen.kt           # Swap timeline
│   └── ...                        # Auth, Chat, Community, etc.
│
├── 📂 viewmodel/                  # MVVM ViewModels
│   ├── HomeViewModel.kt           # Paginated user feed
│   ├── AIAssistantViewModel.kt    # Gemini conversation state
│   ├── CommunityViewModel.kt      # Forum management
│   ├── SwapViewModel.kt           # Request workflows
│   ├── ChatViewModel.kt           # Real-time messaging
│   └── ProfileViewModel.kt       # Profile CRUD
│
├── 📂 data/repository/            # Repository layer
│   ├── UserRepository.kt          # User operations
│   ├── CommunityRepository.kt     # Post operations
│   └── AIRepository.kt            # Gemini AI wrapper
│
├── 📂 ui/
│   ├── 📂 theme/                  # Design system
│   │   ├── Color.kt               # Brand palette (Gold/Brown)
│   │   ├── Theme.kt               # M3 Light + Dark themes
│   │   ├── Type.kt                # Typography system
│   │   ├── Dimens.kt              # Spacing tokens
│   │   └── Shape.kt               # Corner radii
│   └── 📂 components/             # Reusable UI
│       ├── SkillSwapBottomNavBar.kt
│       ├── StateViews.kt          # Empty/Error/Loading/Shimmer
│       └── SkillChip.kt
│
├── 📂 backend/
│   └── FirestoreHelper.kt        # Firebase operations (580+ lines)
│
├── 📂 ImageBackend/
│   ├── GeminiApiService.kt       # Gemini API interface
│   ├── RetrofitClient.kt         # Network client
│   └── ImageHandler.kt           # Cloudinary uploads
│
├── 📂 util/
│   ├── InputValidator.kt         # Form validation
│   └── NetworkMonitor.kt         # Connectivity observer
│
└── MainActivity.kt               # Navigation host (20+ routes)
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17+
- Android SDK 34
- Firebase project with Firestore & Auth enabled

### Setup

```bash
# 1. Clone the repository
git clone https://github.com/yourusername/SkillSwap.git

# 2. Open in Android Studio
# File → Open → select the /frontend directory

# 3. Add your Firebase config
# Place google-services.json in app/

# 4. Create local.properties (auto-generated by Android Studio)
# sdk.dir=C:\\Users\\YourName\\AppData\\Local\\Android\\Sdk

# 5. Build & Run
./gradlew assembleDebug
```

### Environment Variables
Create `Constants.kt` with your API keys:
```kotlin
object Constants {
    const val GEMINI_API_KEY = "your-gemini-api-key"
    const val GEMINI_API_URL = "https://generativelanguage.googleapis.com/"
}
```

---

## 📸 App Highlights

| AI Assistant | Skill Matching | Analytics |
|:---:|:---:|:---:|
| 🤖 Multi-turn Gemini chat | 🎯 % compatibility scoring | 📊 Profile completion tracker |
| Contextual memory | Animated best-match cards | Reputation metrics |
| Career coaching | Complementary skill analysis | Engagement insights |

| Community | Premium | Schedule |
|:---:|:---:|:---:|
| 📝 Forum with filters | 🏆 3-tier plans | 📅 Interactive grid |
| Post, comment, tag | Animated pricing cards | Weekly availability |
| Category browsing | Feature comparison | Firestore sync |

---

## 🔑 Key Technical Highlights

- **🧠 30+ Kotlin files** with production-quality code, documentation, and error handling
- **📐 Custom Design System** — 50+ color tokens, typography scale, spacing constants, shape definitions
- **⚡ Cursor-Based Pagination** — Efficient Firestore queries with `DocumentSnapshot` cursors
- **🔒 Transactional Writes** — Atomic Firestore transactions for swap requests, voting, and friend management
- **🎨 Animated UI** — `animateFloatAsState`, shimmer effects, pulsing loaders, gradient heroes
- **🛡️ Input Validation** — Regex-based validators for email, password strength, phone numbers
- **📡 Network Monitoring** — `ConnectivityManager` Flow-based observer for offline handling
- **☁️ CDN Optimization** — Singleton OkHttpClient with Cloudinary for efficient image uploads

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

---

<div align="center">

**Built with ❤️ using Kotlin & Jetpack Compose**

⭐ Star this repo if you found it helpful!

</div>
