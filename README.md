# DocSheba (Android — Kotlin)

**DocSheba** is the Android mobile companion for the **DocSheba** healthcare platform, built with **Kotlin**, **XML Layouts + ViewBinding**, and **Material 3** (no Jetpack Compose). It mirrors the Next.js web experience while adding role-based workspaces, bilingual support (**English & Bangla**), **Light/Dark** theming, **Firebase** integration (Auth, Firestore, Realtime Database, optional FCM), compatibility with the Express/MongoDB backend, and an end-to-end **Digital Prescription** workflow.

---

## Key Features

- **Guest Discovery & Smart Auth Redirect:** Browse Home, interactive body-region/symptom selector (`Male` / `Female` and regions such as `head`, `chest`, `abdomen`, `pelvis`, `arms`, `legs`), specialty departments, and the Doctor Directory without signing in. Tapping **Book Appointment** as a guest redirects to `SignInActivity` with a `callbackUrl` (`/book-appointment?doctor=...`) and resumes booking after login.
- **Role-Based Workspaces & Isolation:**
  - **Patient:** View/edit profile, track appointments, and view/share prescriptions.
  - **Doctor:** Manage chamber queue, update appointment status (`pending`, `confirmed`, `done`, `cancelled`), and create prescriptions when a visit is marked **Done**.
  - **Admin:** Manage users and update roles (`patient`, `doctor`, `admin`).
- **Digital Prescription Flow (App Extension):** After marking an appointment **Done**, doctors enter medicines (dosage, schedule, instructions), clinical advice, and follow-up notes, save to the database, and expose the prescription in the Patient Dashboard with detail viewing, sharing, and PDF/print export support.
- **Bilingual & Theme System:** Switch between **English** (`res/values/strings.xml`) and **Bangla** (`res/values-bn/strings.xml`) via `LocaleHelper` and `SessionManager`, with Light (`#F8FAFC` / `#172033`, primary `#0F766E`) and Dark (`#020617` / `#F1F5F9`, primary `#2DD4BF`) themes.
- **Backend & Firebase Sync:** Connects to the Express/MongoDB API (`https://doc-sheba-server.vercel.app/`) via Retrofit + `AuthInterceptor`, alongside Firebase Authentication, Cloud Firestore, Realtime Database (live queue/status sync), and optional Firebase Cloud Messaging (FCM).

---

## Project Architecture (`com.example.docsheba`)

```text
app/src/main/java/com/example/docsheba/
├── DocShebaApp.kt
├── core/
│   ├── locale/LocaleHelper.kt
│   ├── network/
│   │   ├── ApiService.kt
│   │   ├── AuthInterceptor.kt
│   │   └── RetrofitClient.kt
│   ├── session/SessionManager.kt
│   └── utils/RoleRouter.kt
├── data/
│   ├── model/
│   │   ├── AppointmentDto.kt
│   │   ├── DoctorDto.kt
│   │   ├── PrescriptionDto.kt
│   │   └── UserRoleDto.kt
│   └── repository/
│       ├── AppointmentRepository.kt
│       ├── DoctorRepository.kt
│       └── PrescriptionRepository.kt
├── push/DocShebaMessagingService.kt
└── ui/
    ├── auth/SignInActivity.kt
    ├── booking/BookAppointmentActivity.kt
    ├── doctors/DoctorDirectoryActivity.kt
    ├── home/
    │   ├── MainActivity.kt
    │   └── SymptomSelectorFragment.kt
    ├── prescription/
    │   ├── CreatePrescriptionActivity.kt
    │   └── PrescriptionDetailActivity.kt
    └── workspace/
        ├── AdminDashboardActivity.kt
        ├── DoctorDashboardActivity.kt
        └── PatientDashboardActivity.kt
```

### Resource Layout (`app/src/main/res/`)

- `values/colors.xml` — Brand, surface, text, and dark-mode color tokens.
- `values/themes.xml` & `values-night/themes.xml` — `Theme.DocSheba` Material 3 DayNight styles.
- `values/strings.xml` — Default English strings.
- `values-bn/strings.xml` — Bangla (`bn`) localized strings.
- `layout/` — XML layouts for activities, fragments, and card/list items.

---

## Setup & Dependencies

1. **Enable ViewBinding & Libraries (`app/build.gradle.kts`):**
   - `buildFeatures { viewBinding = true }`
   - Kotlin Coroutines & Lifecycle (`kotlinx-coroutines-android`, `lifecycle-runtime-ktx`)
   - Networking (`retrofit`, `converter-gson`, `okhttp`, `logging-interceptor`)
   - Secure storage (`security-crypto` for `EncryptedSharedPreferences`)
   - Firebase BOM + `firebase-auth`, `firebase-firestore`, `firebase-database`, and optional `firebase-messaging`
2. **Firebase Console:**
   - Enable **Email/Password Authentication**, **Cloud Firestore**, and **Realtime Database**.
   - Place `google-services.json` under `app/`.
3. **AndroidManifest.xml:**
   - Add `<uses-permission android:name="android.permission.INTERNET" />`.
   - Set `android:name=".DocShebaApp"` and `android:theme="@style/Theme.DocSheba"` on `<application>`.
   - Register all Activities and (if using FCM) `DocShebaMessagingService`.
4. **Sync & Run:**
   - Click **File → Sync Project with Gradle Files**, then run on an emulator or physical device.

---

## Backend & Security Notes

- **Base URL:** `https://doc-sheba-server.vercel.app/`
- **Prescription Endpoints:** Ensure your Express/MongoDB server exposes `POST /api/prescriptions` and `GET /api/patient/my-prescriptions` backed by `prescriptionCollection`.
- **Auth & Role Verification:** Verify user roles server-side and in Firestore/Realtime Database security rules rather than trusting client-selected roles.
- **Realtime Listeners:** Detach `ValueEventListener` / `ChildEventListener` callbacks in `onStop()` or `onDestroyView()` to prevent leaks.