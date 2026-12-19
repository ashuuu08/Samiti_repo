# श्री कृष्ण उत्सव समिति, पसला, अनूपपुर — Samiti Management Android Application

**Organization Name (Hindi):** श्री कृष्ण उत्सव समिति, पसला, अनूपपुर  
**Organization Name (English):** Shree Krishna Utsav Samiti, Pasla, Anuppur  
**Document Type:** Software Architecture, Database Design & Implementation Specification  
**Target Platform:** Native Android (Java + XML + Gradle Groovy)

---

## 1. Executive Summary

This document defines the complete architecture, feature specifications, database schema, UI/UX guidelines, project structure, and CI/CD build pipeline for the **श्री कृष्ण उत्सव समिति, पसला, अनूपपुर** (**Shree Krishna Utsav Samiti, Pasla, Anuppur**) Android application.

The application is designed to run on commonly used Android smartphones, built strictly with **Java** and **XML layouts** (no Kotlin, Flutter, React Native, or Expo), and compiled automatically into an APK via **GitHub Actions** without requiring Android Studio on the developer's machine.

---

## 2. Technology Stack

| Layer | Technology | Notes |
| :--- | :--- | :--- |
| **Language** | Java (JDK 17) | Strict Java-only codebase; no Kotlin |
| **UI Framework** | Android XML Layouts + Material Design Components | `MaterialCardView`, `RecyclerView`, `TextInputLayout` |
| **Architecture** | MVVM / Repository Pattern | Activities, Adapters, Models, Repositories, Network, Utils |
| **Build System** | Gradle (Groovy `build.gradle`) | Wrapper included (`gradlew`, `gradlew.bat`) |
| **Android Libraries** | AndroidX (`AppCompat`, `ConstraintLayout`, `RecyclerView`, `SwipeRefreshLayout`) | Stable, lightweight dependencies |
| **Backend Database** | Supabase PostgreSQL | With Row Level Security (RLS) & PL/pgSQL functions |
| **Authentication** | Supabase Auth | Email/Password or Phone/OTP + Role-based access |
| **File Storage** | Supabase Storage | Member profile photographs (`member-photos` bucket) |
| **Networking** | Retrofit 2 + OkHttp 4 + Gson | REST API communication with Supabase PostgREST & Auth |
| **QR Code** | ZXing (`core` + `zxing-android-embedded`) | Generation on Digital Card & scanning for verification |
| **Image Loading** | Glide | Lightweight caching and display of member photos |
| **CI/CD** | GitHub Actions | Automated `./gradlew assembleDebug` APK builds |

---

## 3. Application Features

### A. Member Registration
Members can register through a dedicated registration form with strict client-side and server-side validation:
- **Full Name** (Required)
- **Father's / Husband's Name** (Required)
- **Mobile Number** (Required, 10-digit Indian mobile validation, unique)
- **Date of Birth** (Required, DatePicker dialog)
- **Gender** (Required: Male / Female / Other)
- **Village** (Required, e.g., पसला / Pasla)
- **District** (Required, e.g., अनूपपुर / Anuppur)
- **State** (Required, e.g., मध्य प्रदेश / Madhya Pradesh)
- **Full Address** (Required)
- **Profile Photograph** (Required, camera/gallery picker, compressed & uploaded to Supabase Storage)
- **Joining Date** (Required, DatePicker dialog, defaults to current date)

**Rules:**
- Validate all required fields before submission.
- Prevent duplicate registrations (enforced via unique constraints on `mobile_number` and `user_id` in PostgreSQL).
- Upon successful submission, application status is set to **`PENDING`**.

### B. Atomic Membership Number Generation
When an Admin approves a `PENDING` application:
- A unique membership number is automatically generated in the format:
  - Example: **`SAM-2026-0001`**
- Generation MUST occur inside a **PostgreSQL database-side atomic function** (`SECURITY DEFINER`) using `membership_counters` with row-level locking (`INSERT ... ON CONFLICT DO UPDATE` / `SELECT ... FOR UPDATE`) so concurrent approvals never produce duplicate numbers.

### C. Digital Membership Card
Every approved member receives a digital membership card displaying:
- **Samiti Header & Logo:** **श्री कृष्ण उत्सव समिति, पसला, अनूपपुर**
- **Member Photograph**
- **Member Name**
- **Unique Membership Number** (e.g., `SAM-2026-0001`)
- **Joining Date**
- **Village**
- **QR Code** (encodes only a safe verification token/URL or public membership ID)
- **Membership Status** (`APPROVED` / `SUSPENDED`)

**Export & Share:**
- Save card as a high-resolution **PNG/JPEG image** to device storage.
- Export card as a **PDF** using `android.graphics.pdf.PdfDocument`.
- Share directly via Android `Intent.ACTION_SEND` (WhatsApp, etc.).

### D. Admin Dashboard
Accessible via a separate Admin Login (verified against `admin_roles` in Supabase):
- **Dashboard Statistics:**
  - Total Members
  - Approved Members
  - Pending Members
  - Rejected Members
- **Admin Capabilities:**
  - View all registrations filtered by status (`PENDING`, `APPROVED`, `REJECTED`, `SUSPENDED`)
  - Approve or Reject applications (approval triggers atomic membership number generation)
  - Edit member information
  - Suspend / Reactivate memberships
  - Search members (by name, mobile, village, or membership number)
  - View full member profiles
  - **Export member data to CSV** (saved/shared via `FileProvider`)
  - **Manage Announcements** (create, edit, delete announcements)
  - **Manage Meeting Information** (create, update, cancel upcoming meetings)

### E. Member Dashboard
Authenticated members can:
- View their profile details
- View, download, and share their Digital Membership Card
- Check registration status (`PENDING`, `APPROVED`, `REJECTED`, `SUSPENDED`)
- View Samiti announcements
- View upcoming meetings (date, time, venue, agenda)
- Request profile corrections (submitted to admins for review)

### F. QR Code Verification
- Every approved member's Digital Card includes a QR code.
- Scanning the QR code opens a **Member Verification Screen** inside the app.
- **Privacy Rule:** Do **not** embed or expose private member information (such as mobile number, full address, or date of birth) in the QR code or public verification response. Only display:
  - Samiti Name (**श्री कृष्ण उत्सव समिति, पसला, अनूपपुर**)
  - Membership Number
  - Member Name
  - Village
  - Membership Status (`APPROVED` / `SUSPENDED`)
  - Verified Timestamp / Photo (optional public badge)

---

## 4. Database Design (Supabase PostgreSQL)

All tables reside in the `public` schema with **Row Level Security (RLS)** enabled. The Android app uses **only** the `SUPABASE_URL` and `SUPABASE_ANON_KEY` — **never** the `service_role` key.

### Tables Overview

1. **`profiles`**
   - `id` (`uuid`, PK, references `auth.users(id)` ON DELETE CASCADE)
   - `full_name` (`text`, NOT NULL)
   - `mobile_number` (`text`, UNIQUE, NOT NULL)
   - `preferred_language` (`text`, DEFAULT `'hi'`)
   - `created_at` (`timestamptz`, DEFAULT `now()`)
   - `updated_at` (`timestamptz`, DEFAULT `now()`)

2. **`admin_roles`**
   - `user_id` (`uuid`, PK, references `auth.users(id)` ON DELETE CASCADE)
   - `role` (`text`, NOT NULL, CHECK `role IN ('SUPER_ADMIN', 'ADMIN')`)
   - `assigned_at` (`timestamptz`, DEFAULT `now()`)

3. **`membership_counters`**
   - `year` (`integer`, PK)
   - `last_sequence` (`integer`, NOT NULL, DEFAULT `0`)

4. **`members`**
   - `id` (`uuid`, PK, DEFAULT `gen_random_uuid()`)
   - `user_id` (`uuid`, UNIQUE, references `auth.users(id)` ON DELETE CASCADE)
   - `membership_number` (`text`, UNIQUE, nullable until approved)
   - `verification_token` (`uuid`, UNIQUE, DEFAULT `gen_random_uuid()`)
   - `full_name` (`text`, NOT NULL)
   - `guardian_name` (`text`, NOT NULL) — Father's / Husband's Name
   - `mobile_number` (`text`, UNIQUE, NOT NULL)
   - `date_of_birth` (`date`, NOT NULL)
   - `gender` (`text`, NOT NULL, CHECK `gender IN ('MALE', 'FEMALE', 'OTHER')`)
   - `village` (`text`, NOT NULL)
   - `district` (`text`, NOT NULL)
   - `state` (`text`, NOT NULL)
   - `full_address` (`text`, NOT NULL)
   - `photo_url` (`text`, NOT NULL)
   - `joining_date` (`date`, NOT NULL)
   - `status` (`text`, NOT NULL, DEFAULT `'PENDING'`, CHECK `status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED')`)
   - `rejection_reason` (`text`)
   - `approved_by` (`uuid`, references `auth.users(id)`)
   - `approved_at` (`timestamptz`)
   - `created_at` (`timestamptz`, DEFAULT `now()`)
   - `updated_at` (`timestamptz`, DEFAULT `now()`)

5. **`announcements`**
   - `id` (`uuid`, PK, DEFAULT `gen_random_uuid()`)
   - `title` (`text`, NOT NULL)
   - `body` (`text`, NOT NULL)
   - `is_active` (`boolean`, DEFAULT `true`)
   - `created_by` (`uuid`, references `auth.users(id)`)
   - `created_at` (`timestamptz`, DEFAULT `now()`)

6. **`meetings`**
   - `id` (`uuid`, PK, DEFAULT `gen_random_uuid()`)
   - `title` (`text`, NOT NULL)
   - `agenda` (`text`, NOT NULL)
   - `meeting_date` (`date`, NOT NULL)
   - `meeting_time` (`text`, NOT NULL)
   - `venue` (`text`, NOT NULL)
   - `status` (`text`, DEFAULT `'SCHEDULED'`, CHECK `status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED')`)
   - `created_by` (`uuid`, references `auth.users(id)`)
   - `created_at` (`timestamptz`, DEFAULT `now()`)

7. **`profile_correction_requests`**
   - `id` (`uuid`, PK, DEFAULT `gen_random_uuid()`)
   - `member_id` (`uuid`, references `members(id)` ON DELETE CASCADE)
   - `requested_changes` (`jsonb`, NOT NULL)
   - `reason` (`text`, NOT NULL)
   - `status` (`text`, DEFAULT `'PENDING'`, CHECK `status IN ('PENDING', 'RESOLVED', 'REJECTED')`)
   - `created_at` (`timestamptz`, DEFAULT `now()`)

### Indexes
- `idx_members_status` on `members(status)`
- `idx_members_village` on `members(village)`
- `idx_members_membership_number` on `members(membership_number)`
- `idx_members_verification_token` on `members(verification_token)`
- `idx_meetings_date` on `meetings(meeting_date)`

### Key Database Functions (`SECURITY DEFINER`)
1. **`is_admin(uid uuid)`**: Returns `boolean` checking if `uid` exists in `admin_roles`.
2. **`approve_member(p_member_id uuid)`**:
   - Verifies `is_admin(auth.uid())` is true (raises exception otherwise).
   - Locks the member row (`FOR UPDATE`) and ensures status is `PENDING`.
   - Atomically increments `membership_counters` for the current year (`EXTRACT(YEAR FROM CURRENT_DATE)`).
   - Formats `SAM-<YEAR>-<LPAD(seq, 4, '0')>` (e.g., `SAM-2026-0001`).
   - Updates `status = 'APPROVED'`, `membership_number`, `approved_by`, and `approved_at`.
3. **`verify_member_by_token(p_token uuid)`**:
   - Public-safe RPC returning **only** `membership_number`, `full_name`, `village`, `status`, and `photo_url` (no mobile, DOB, or address).

---

## 5. UI Design & Localization

### Visual Identity
- **Theme:** Professional **Blue & White** Material Design palette:
  - Primary Blue: `#1565C0`
  - Primary Dark Blue: `#0D47A1`
  - Accent / Secondary Blue: `#1E88E5`
  - Surface / Background: `#FFFFFF` / `#F5F8FC`
  - Status Colors: Approved (`#2E7D32`), Pending (`#EF6C00`), Rejected/Suspended (`#C62828`)
- **Branding Header:** Displays **श्री कृष्ण उत्सव समिति, पसला, अनूपपुर** prominently on Splash, Login, Dashboards, and Digital Membership Card.

### Bilingual Support & Themes
- **Default Language:** English (`values/strings.xml`), switchable anytime to Hindi (`values-hi/strings.xml`) from Login or Settings.
- **Warm Cream Light Theme (`values/colors.xml`):** Background `#FAF6EE`, Cards `#FFFDF8`, Royal Navy `#163A6B`, Saffron-Gold `#D9822B`.
- **Midnight Dark Theme (`values-night/colors.xml`):** Background `#0F172A`, Cards `#1E293B`, Sky Blue `#3B82F6`, Amber `#F59E0B`.
- **Material Vector Icons:** Custom vector drawables (`ic_home`, `ic_committee`, `ic_qr`, `ic_finance`, `ic_gallery`, `ic_notices`, `ic_meetings`, `ic_support`, `ic_settings`) across bottom navigation and dashboard tiles.
- **Settings & Support (`SettingsActivity`):** Account profile, Language toggle, Dark/Light mode switch, Share App, Login/Logout, and Help & Support (`9691207533` Call & WhatsApp).

### UX States
Every list and network screen implements:
- Loading state (`ProgressBar` / `SwipeRefreshLayout`)
- Error state (user-friendly message + Retry button)
- Empty state (illustration/icon + descriptive text)
- Inline form validation (`TextInputLayout.setError(...)`)

---

## 6. Project Directory Structure

```text
shree-krishna-samiti/
├── .github/
│   └── workflows/
│       └── build-apk.yml
├── app/
│   ├── build.gradle
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/samiti/app/
│           │   ├── activities/
│           │   │   ├── SplashActivity.java
│           │   │   ├── LoginActivity.java
│           │   │   ├── AdminLoginActivity.java
│           │   │   ├── RegisterMemberActivity.java
│           │   │   ├── MemberDashboardActivity.java
│           │   │   ├── AdminDashboardActivity.java
│           │   │   ├── MemberListActivity.java
│           │   │   ├── MemberDetailActivity.java
│           │   │   ├── DigitalCardActivity.java
│           │   │   ├── QrScannerActivity.java
│           │   │   ├── VerifyMemberActivity.java
│           │   │   ├── AnnouncementsActivity.java
│           │   │   └── MeetingsActivity.java
│           │   ├── adapters/
│           │   │   ├── MemberAdapter.java
│           │   │   ├── AnnouncementAdapter.java
│           │   │   └── MeetingAdapter.java
│           │   ├── models/
│           │   │   ├── Member.java
│           │   │   ├── Announcement.java
│           │   │   ├── Meeting.java
│           │   │   ├── AdminStats.java
│           │   │   ├── CorrectionRequest.java
│           │   │   └── VerificationResult.java
│           │   ├── repositories/
│           │   │   ├── AuthRepository.java
│           │   │   ├── MemberRepository.java
│           │   │   ├── AdminRepository.java
│           │   │   └── ContentRepository.java
│           │   ├── network/
│           │   │   ├── SupabaseClient.java
│           │   │   ├── SupabaseAuthService.java
│           │   │   ├── SupabaseRestService.java
│           │   │   └── SupabaseStorageService.java
│           │   └── utils/
│           │       ├── SessionManager.java
│           │       ├── LocaleHelper.java
│           │       ├── QrCodeGenerator.java
│           │       ├── CardExporter.java
│           │       ├── CsvExporter.java
│           │       └── ValidationUtils.java
│           └── res/
│               ├── layout/
│               ├── drawable/
│               ├── mipmap/
│               ├── values/
│               │   ├── colors.xml
│               │   ├── strings.xml
│               │   └── themes.xml
│               └── values-hi/
│                   └── strings.xml
├── supabase/
│   └── migrations/
│       ├── 001_initial_schema.sql
│       ├── 002_rls_policies.sql
│       └── 003_functions_and_storage.sql
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── .env.example
└── README.md
```

---

## 7. GitHub Actions APK Build Pipeline

Because Android Studio is not installed locally, **GitHub Actions** serves as the build server.

### Workflow Specification (`.github/workflows/build-apk.yml`)
- **Triggers:**
  - `push` to `main` branch
  - `workflow_dispatch` (manual trigger from GitHub Actions UI)
- **Steps:**
  1. `actions/checkout@v4` — Checkout repository
  2. `actions/setup-java@v4` — Setup JDK 17 (`temurin`)
  3. `android-actions/setup-android@v3` — Setup Android SDK & accept licenses
  4. `gradle/actions/setup-gradle@v3` — Cache & configure Gradle
  5. Inject Supabase config (`SUPABASE_URL`, `SUPABASE_ANON_KEY`) from GitHub Secrets into `local.properties` or `BuildConfig`
  6. Make `gradlew` executable (`chmod +x gradlew`)
  7. Run `./gradlew assembleDebug`
  8. `actions/upload-artifact@v4` — Upload `app/build/outputs/apk/debug/app-debug.apk`

### Signed Release APK (Separate Process)
To build a signed release APK in GitHub Actions:
1. Generate a keystore locally using `keytool -genkey -v -keystore samiti-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias samiti`.
2. Base64-encode the `.jks` file and store it in GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
3. Configure `signingConfigs.release` in `app/build.gradle` reading from environment variables.
4. Run `./gradlew assembleRelease` in a separate release workflow or manual dispatch job.

---

## 8. Security & Development Rules

1. **No Kotlin or Cross-Platform Frameworks:** 100% Java + XML + Groovy Gradle.
2. **No Hardcoded Secrets:** `SUPABASE_URL` and `SUPABASE_ANON_KEY` are injected via `BuildConfig` from `local.properties` / GitHub Secrets.
3. **No Service-Role Key in Client:** Admin privilege checks happen strictly via Supabase Auth JWT + PostgreSQL RLS + `SECURITY DEFINER` RPCs.
4. **No Fake Data or Placeholder Buttons:** Every button, form, filter, export, and QR scan connects to live repository/network logic.
5. **Minimal QR Payload:** QR codes never expose phone numbers, addresses, or DOB.

---

## 9. Deliverables Checklist

- [ ] Complete Java Android source code (`app/src/main/java/com/samiti/app/...`)
- [ ] XML layouts & bilingual resources (`values/` & `values-hi/`)
- [ ] Gradle configuration (`build.gradle`, `app/build.gradle`, `settings.gradle`, `gradle.properties`)
- [ ] Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`)
- [ ] Supabase SQL migrations (`supabase/migrations/*`)
- [ ] GitHub Actions workflow (`.github/workflows/build-apk.yml`)
- [ ] `.env.example` & `README.md`
- [ ] Verified Debug APK (`app-debug.apk`) built via GitHub Actions
