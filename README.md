# Digital Banking KYC Platform - Android Application

A secure, offline-first digital banking KYC identity verification app built with modern Android development standards.

## App Demo

A full video demonstration showcasing the main features (lazy loading list, debounced search, category filters, live bank details resolution from IFSC code, and the CameraX in-app selfie KYC flow) is available here:

* **Video Link**: [media/ProjectDemo.mp4](media/ProjectDemo.mp4)

<video src="media/ProjectDemo.mp4" width="360" height="640" controls></video>

### Screenshots

| Explore Screen (Verified List) | Explore Screen (Pending List) | Search and Category Filter |
| :---: | :---: | :---: |
| <img src="media/Current.jpeg" width="220" alt="Verified List" /> | <img src="media/CurrentPending.jpeg" width="220" alt="Pending List" /> | <img src="media/Search.jpeg" width="220" alt="Search Filter" /> |

| Account Details (KYC Pending) | Account Details (KYC Verified) |
| :---: | :---: |
| <img src="media/preveiw1.jpeg" width="220" alt="Details Pending" /> | <img src="media/preveiw2.jpeg" width="220" alt="Details Verified" /> |

## Setup Instructions

1. **Prerequisites**:
   - Android Studio Koala / Ladybug or newer.
   - JDK 17 configured in Android Studio.
   - Android Device or Emulator running Android 7.0 (API 24) or higher with camera access.

2. **Clone and Build**:
   ```bash
   git clone https://github.com/l1khith/android-kyc-assignment.git
   cd android-kyc-assignment
   ./gradlew assembleDebug
   ```

3. **Running the Application**:
   - Open the project in Android Studio.
   - Click the **Run** button to compile and deploy to your device/emulator.

---

## Architectural Design

This project is built using **MVVM with Clean Architecture** (separated into Domain, Data, and Presentation layers):

```mermaid
graph TD
    Presentation[Presentation Layer: Jetpack Compose / ViewModels] --> Domain[Domain Layer: Models / UseCases / Repository Interfaces]
    Data[Data Layer: Room / Retrofit / Repositories] --> Domain
```

### 1. Domain Layer (`domain/`)
- **Independent**: Contains pure business logic. Absolutely zero dependencies on the Android framework or libraries (e.g., Retrofit, Room).
- **Models**: Defines data structures like `Customer`, `BankInfo`, `KycStatus`, and `AccountType`.
- **Use Cases**: Implements single-purpose components (`GetCustomersUseCase`, `ResolveBankInfoUseCase`, etc.) representing user actions.
- **Repository Interface**: Establishes contract for data access.

### 2. Data Layer (`data/`)
- **Room Database**: Caches customers, metadata timestamps, and bank branch details resolved from IFSC codes.
- **Retrofit**: Fetches customer profiles from DummyJSON and bank details from Razorpay's IFSC resolution API.
- **CustomerRepositoryImpl**: Orchestrates caching logic, seeded random data assignments, and database writes.
- **Hilt DI**: Provides network, database, and repository instances.

### 3. Presentation Layer (`presentation/`)
- **Jetpack Compose**: Multi-screen navigation with dynamic Material3 color palettes.
- **ViewModels**: Exposes read-only `StateFlow` streams.
- **Stateflow Pipelines**: Uses reactive combinations of debounce (300ms) on text search and filter chips.

---

## Libraries Used

| Library | Purpose & Rationale |
| :--- | :--- |
| **Jetpack Compose** | Declarative UI framework for building screens. |
| **Dagger Hilt** | Standard dependency injection library for Android. |
| **Room** | Local caching of API responses and persistence of KYC status. |
| **Retrofit & OkHttp** | REST API calls with body-logging interceptor. |
| **Kotlinx Serialization** | Type-safe JSON serialization. |
| **CameraX** | In-app Camera preview and capture API. |
| **Coil** | Asynchronous and lazy image loader. |
| **Jetpack DataStore** | Lightweight preferences storage for theme selection. |

---

## Caching & Offline Support

- **Customer Profiles**: Stored locally in Room. Valid for **1 hour**. If expired, the app triggers a background API call. If the request fails, it falls back to the expired cache and alerts the user via a subtle **Offline Warning Banner** in the Top Bar.
- **IFSC Bank Details**: Stored locally in Room with a **24-hour expiration**. The details are resolved dynamically when visiting the details page and cached to avoid hitting rate limits.
- **Cache Persistence**: Customer verification states and selfie paths are stored in Room to ensure they survive application restarts.

---

## Brownie Points Implemented

1. **Light / Dark Mode Persistence**: Toggles theme preferences via an icon button in the Top App Bar. Persists choices in DataStore.
2. **Filter Chips**: Filters by "All", "Savings", "Current", and "NRI" alongside the 300ms debounced search query.
3. **Advanced Shimmer Effect**: Interactive loading shimmer for LazyVerticalGrid cells and resolved bank details.
4. **Material3 Dynamic Colors**: Supports Android 12+ wallpaper-based color schemes.
